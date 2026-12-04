package com.example.kinetic

import com.example.kinetic.shared.MonthlyChallengeDao
import com.example.kinetic.shared.MonthlyChallengeDayLogEntity
import com.example.kinetic.shared.MonthlyChallengeEntity
import com.example.kinetic.shared.MonthlyChallengeMemberEntity
import com.example.kinetic.shared.MonthlyChallengeProgressEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Calendar

class MonthlyChallengeRepository(private val db: AppDatabase) {

    private val dao = db.monthlyChallengeDao()

    private data class Bot(val id: String, val name: String, val avatar: String)

    /** Cei 5 boți comunitari, prezenți în fiecare provocare. */
    private val bots = listOf(
        Bot("bot_1", "Alex", "https://i.pravatar.cc/150?img=12"),
        Bot("bot_2", "Maria", "https://i.pravatar.cc/150?img=47"),
        Bot("bot_3", "Andrei", "https://i.pravatar.cc/150?img=33"),
        Bot("bot_4", "Sofia", "https://i.pravatar.cc/150?img=45"),
        Bot("bot_5", "Vlad", "https://i.pravatar.cc/150?img=68")
    )

    /** Asigură că există provocările lunii curente + boții + membrii (idempotent). */
    suspend fun ensureCurrentMonth(
        userId: String,
        displayName: String = "",
        avatarUrl: String = ""
    ) = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val desired = MonthlyChallengeGenerator.currentMonthChallenges()

        // Elimină provocările vechi ale lunii (ex. steps_month / km_month) care nu mai fac parte din set.
        dao.currentChallenges(now)
            .filter { it.slug !in MonthlyChallengeGenerator.allSlugs }
            .forEach { dao.deleteChallenge(it.id) }

        // Upsert pe cele 5 provocări (reîmprospătează ținta/unitatea).
        desired.forEach { dao.upsertChallenge(it) }

        // Boții comunitari, în fiecare provocare.
        desired.forEach { ch ->
            bots.forEachIndexed { idx, bot ->
                dao.upsertMember(
                    MonthlyChallengeMemberEntity(
                        challengeId = ch.id,
                        userId = bot.id,
                        displayName = bot.name,
                        avatarUrl = bot.avatar,
                        isBot = true,
                        joinedAt = 0L
                    )
                )
                // Progres simulat pentru boți (sub pragul medaliei, deterministic), ca clasamentul să nu fie gol.
                dao.upsertProgress(
                    MonthlyChallengeProgressEntity(
                        userId = bot.id,
                        challengeId = ch.id,
                        totalValue = botValue(ch.slug, idx + 1, ch.targetValue),
                        chosenSplit = "",
                        isVerified = false,
                        lastUpdatedAt = 1L
                    )
                )
            }
        }

        // Utilizatorul real care era deja înscris (înainte de tabelul de membri).
        // Numele deja salvat nu se pierde dacă acum vine gol (altfel clasamentul arată ID-ul).
        desired.forEach { ch ->
            if (dao.progressFor(userId, ch.id) != null) {
                val existing = dao.membersFor(ch.id).firstOrNull { it.userId == userId }
                dao.upsertMember(
                    MonthlyChallengeMemberEntity(
                        challengeId = ch.id,
                        userId = userId,
                        displayName = displayName.ifBlank { existing?.displayName ?: "" },
                        avatarUrl = avatarUrl.ifBlank { existing?.avatarUrl ?: "" },
                        isBot = false,
                        joinedAt = existing?.joinedAt ?: now
                    )
                )
            }
        }

        val cutoff = now - 60L * 24 * 60 * 60 * 1000
        dao.pruneOlderThan(cutoff)
    }

    suspend fun currentChallenges(): List<MonthlyChallengeEntity> = withContext(Dispatchers.IO) {
        dao.currentChallenges(System.currentTimeMillis())
    }

    suspend fun progressFor(userId: String, challengeId: String): MonthlyChallengeProgressEntity? =
        withContext(Dispatchers.IO) { dao.progressFor(userId, challengeId) }

    suspend fun allProgress(userId: String): List<MonthlyChallengeProgressEntity> =
        withContext(Dispatchers.IO) { dao.allProgressForUser(userId) }

    suspend fun join(
        userId: String,
        challengeId: String,
        chosenSplit: String = "",
        displayName: String = "",
        avatarUrl: String = ""
    ) = withContext(Dispatchers.IO) {
        val existing = dao.progressFor(userId, challengeId)
        if (existing == null) {
            dao.upsertProgress(
                MonthlyChallengeProgressEntity(
                    userId = userId,
                    challengeId = challengeId,
                    chosenSplit = chosenSplit,
                    lastUpdatedAt = System.currentTimeMillis()
                )
            )
        } else if (chosenSplit.isNotBlank() && existing.chosenSplit != chosenSplit) {
            dao.upsertProgress(existing.copy(chosenSplit = chosenSplit, lastUpdatedAt = System.currentTimeMillis()))
        }
        // Nu suprascriem un nume deja cunoscut cu unul gol (ex. cont fără displayName setat).
        val existingMember = dao.membersFor(challengeId).firstOrNull { it.userId == userId }
        val memberName = displayName.ifBlank { existingMember?.displayName ?: "" }
        val memberAvatar = avatarUrl.ifBlank { existingMember?.avatarUrl ?: "" }
        dao.upsertMember(
            MonthlyChallengeMemberEntity(
                challengeId = challengeId,
                userId = userId,
                displayName = memberName,
                avatarUrl = memberAvatar,
                isBot = false,
                joinedAt = existingMember?.joinedAt ?: System.currentTimeMillis()
            )
        )
        // Numele merge și pe server la înscriere, ca membrii provocării să apară cu nume
        // pe orice telefon (nu doar pe cel care are profilul salvat local).
        if (memberName.isNotBlank()) {
            runCatching {
                FirestoreHelper().saveChallengeMembership(
                    userId = userId,
                    challengeId = challengeId,
                    name = memberName,
                    avatarUrl = memberAvatar
                )
            }
        }
    }

    /** Loghează o valoare (manual sau verificată). Adaugă la total și la ziua curentă. */
    suspend fun logValue(
        userId: String,
        challengeId: String,
        value: Int,
        isVerified: Boolean
    ) = withContext(Dispatchers.IO) {
        val progress = dao.progressFor(userId, challengeId) ?: return@withContext
        val newValue = (progress.totalValue + value).coerceAtLeast(0)
        dao.upsertProgress(
            progress.copy(
                totalValue = newValue,
                isVerified = progress.isVerified || isVerified,
                lastUpdatedAt = System.currentTimeMillis()
            )
        )
        val dayIndex = Calendar.getInstance().get(Calendar.DAY_OF_MONTH)
        val existingLog = dao.dayLogsFor(userId, challengeId).firstOrNull { it.dayIndex == dayIndex }
        val newDayValue = (existingLog?.value ?: 0) + value
        dao.upsertDayLog(
            MonthlyChallengeDayLogEntity(
                userId = userId,
                challengeId = challengeId,
                dayIndex = dayIndex,
                value = newDayValue,
                isVerified = (existingLog?.isVerified ?: false) || isVerified,
                loggedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun dayLogs(userId: String, challengeId: String): List<MonthlyChallengeDayLogEntity> =
        withContext(Dispatchers.IO) { dao.dayLogsFor(userId, challengeId) }

    /** Înlocuiește valoarea zilei curente și recalculează totalul. */
    suspend fun syncDayValue(userId: String, challengeId: String, value: Int, isVerified: Boolean) =
        withContext(Dispatchers.IO) {
            val progress = dao.progressFor(userId, challengeId) ?: return@withContext
            val dayIndex = Calendar.getInstance().get(Calendar.DAY_OF_MONTH)
            val existingLog = dao.dayLogsFor(userId, challengeId).firstOrNull { it.dayIndex == dayIndex }
            dao.upsertDayLog(
                MonthlyChallengeDayLogEntity(
                    userId = userId,
                    challengeId = challengeId,
                    dayIndex = dayIndex,
                    value = value,
                    isVerified = (existingLog?.isVerified ?: false) || isVerified,
                    loggedAt = System.currentTimeMillis()
                )
            )
            val allLogs = dao.dayLogsFor(userId, challengeId)
            val total = allLogs.sumOf { it.value }
            dao.upsertProgress(
                progress.copy(totalValue = total, lastUpdatedAt = System.currentTimeMillis())
            )
        }

    suspend fun challengeById(id: String): MonthlyChallengeEntity? =
        withContext(Dispatchers.IO) { dao.byId(id) }

    suspend fun members(challengeId: String): List<MonthlyChallengeMemberEntity> =
        withContext(Dispatchers.IO) { dao.membersFor(challengeId) }

    suspend fun memberCount(challengeId: String): Int =
        withContext(Dispatchers.IO) { dao.memberCount(challengeId) }

    /**
     * Salvează numele (și poza) unui membru după ce au fost aflate din profilul lui —
     * ca clasamentul să afișeze numele, nu ID-ul Firebase, și la următoarea deschidere.
     */
    suspend fun updateMemberName(
        challengeId: String,
        userId: String,
        displayName: String,
        avatarUrl: String = ""
    ) = withContext(Dispatchers.IO) {
        if (displayName.isBlank() && avatarUrl.isBlank()) return@withContext
        val existing = dao.membersFor(challengeId).firstOrNull { it.userId == userId }
        dao.upsertMember(
            existing?.copy(
                displayName = displayName.ifBlank { existing.displayName },
                avatarUrl = avatarUrl.ifBlank { existing.avatarUrl }
            ) ?: MonthlyChallengeMemberEntity(
                challengeId = challengeId,
                userId = userId,
                displayName = displayName,
                avatarUrl = avatarUrl,
                isBot = false,
                joinedAt = System.currentTimeMillis()
            )
        )
    }

    /** Prietenii acceptați ai utilizatorului (id-uri). */
    suspend fun friendIds(userId: String): Set<String> = withContext(Dispatchers.IO) {
        db.friendshipDao().getFriendsFor(userId).flatMap {
            listOf(it.userId, it.friendId)
        }.filter { it != userId }.toSet()
    }

    /**
     * Clasament per provocare: membri (toți + boți + prieteni) ordonați după
     * totalValue desc, apoi lastUpdatedAt asc. Include % țintă + streak.
     */
    suspend fun leaderboard(
        challengeId: String,
        currentUserId: String,
        currentUserName: String = ""
    ): List<ChallengeLeaderboardEntry> =
        withContext(Dispatchers.IO) {
            val challenge = dao.byId(challengeId)
            val target = challenge?.targetValue ?: 1
            val memberList = dao.membersFor(challengeId)
            val memberById = memberList.associateBy { it.userId }
            val progress = dao.progressForChallenge(challengeId).associateBy { it.userId }
            val friends = friendIds(currentUserId)

            // Toate persoanele din baza de date locală: membri, oricine are progres, prieteni + tu. Nu doar boți.
            val ids = (
                memberList.map { it.userId } +
                    progress.keys +
                    memberById.keys +
                    friends +
                    listOf(currentUserId)
                )
                .filter { it.isNotBlank() }
                .toSet()

            ids.map { uid ->
                val m = memberById[uid]
                val prog = progress[uid]
                val total = prog?.totalValue ?: 0
                val logs = dao.dayLogsFor(uid, challengeId)
                val streak = computeStreak(logs)
                // Numele cunoscut al membrului; "tu" primești numele din profilul curent.
                // Fallback-ul NU mai e ID-ul brut — ecranul completează din profilul public.
                val knownName = m?.displayName?.takeIf { it.isNotBlank() }
                    ?: currentUserName.takeIf { it.isNotBlank() && uid == currentUserId }
                ChallengeLeaderboardEntry(
                    userId = uid,
                    displayName = knownName ?: "",
                    avatarUrl = m?.avatarUrl ?: "",
                    isBot = m?.isBot ?: false,
                    isYou = uid == currentUserId,
                    totalValue = total,
                    targetValue = target,
                    percent = if (target > 0) ((total.toFloat() / target) * 100f).coerceIn(0f, 100f) else 0f,
                    streak = streak,
                    lastUpdatedAt = prog?.lastUpdatedAt ?: 0L
                )
            }.sortedWith(
                compareByDescending<ChallengeLeaderboardEntry> { it.totalValue }
                    .thenBy { it.lastUpdatedAt }
                    .thenBy { it.displayName.lowercase() }
            ).mapIndexed { i, e -> e.copy(rank = i + 1) }
        }

    private fun computeStreak(logs: List<MonthlyChallengeDayLogEntity>): Int {
        val active = logs.filter { it.value > 0 }.map { it.dayIndex }.toSet()
        if (active.isEmpty()) return 0
        var streak = 0
        var d = active.max()
        while (d >= 1 && d in active) { streak++; d-- }
        return streak
    }

    private fun botValue(slug: String, botIndex: Int, target: Int): Int {
        val base = when (botIndex) {
            1 -> 0.34f; 2 -> 0.27f; 3 -> 0.21f; 4 -> 0.16f; 5 -> 0.11f; else -> 0.18f
        }
        val noise = (slug.hashCode() % 5 + 5) % 5 // 0..4
        return ((target * base) + noise).toInt().coerceIn(1, (target * 0.5f).toInt().coerceAtLeast(1))
    }
}

/** Intrare în clasamentul unei provocări. */
data class ChallengeLeaderboardEntry(
    val rank: Int = 0,
    val userId: String,
    val displayName: String,
    val avatarUrl: String,
    val isBot: Boolean,
    val isYou: Boolean,
    val totalValue: Int,
    val targetValue: Int,
    val percent: Float,
    val streak: Int,
    val lastUpdatedAt: Long
)
