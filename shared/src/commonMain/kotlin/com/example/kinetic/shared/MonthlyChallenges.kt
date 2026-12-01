package com.example.kinetic.shared

import androidx.room.*

/** Provocare lunară (3 pe lună: Forță, Pași, Km). */
@Entity(
    tableName = "monthly_challenges",
    indices = [Index(value = ["monthStartMs", "monthEndMs"]), Index("monthEndMs")]
)
data class MonthlyChallengeEntity(
    @PrimaryKey val id: String,
    val slug: String,
    val title: String,
    val description: String,
    /** "strength" | "steps" | "distance" */
    val type: String,
    val targetValue: Int,
    /** "reps" | "steps" | "km" */
    val unit: String,
    val monthStartMs: Long,
    val monthEndMs: Long,
    val imageUrl: String = "",
    val createdAt: Long
)

/** Progresul propriu la o provocare lunară. */
@Entity(
    tableName = "monthly_challenge_progress",
    primaryKeys = ["userId", "challengeId"],
    indices = [Index("challengeId")]
)
data class MonthlyChallengeProgressEntity(
    val userId: String,
    val challengeId: String,
    val totalValue: Int = 0,
    /** Pentru "strength": "push" | "pull" | "legs" (ales de utilizator). */
    val chosenSplit: String = "",
    val isVerified: Boolean = false,
    val lastUpdatedAt: Long = 0L
)

/** Log zilnic (pentru calendarul de 30 de zile). */
@Entity(
    tableName = "monthly_challenge_day_logs",
    primaryKeys = ["userId", "challengeId", "dayIndex"],
    indices = [Index("challengeId")]
)
data class MonthlyChallengeDayLogEntity(
    val userId: String,
    val challengeId: String,
    /** 1..31 (ziua lunii). */
    val dayIndex: Int,
    val value: Int = 0,
    val isVerified: Boolean = false,
    val loggedAt: Long = 0L
)

/** Membru înscris la o provocare lunară (utilizator real sau bot comunitar). */
@Entity(
    tableName = "monthly_challenge_members",
    primaryKeys = ["challengeId", "userId"],
    indices = [Index("challengeId")]
)
data class MonthlyChallengeMemberEntity(
    val challengeId: String,
    val userId: String,
    val displayName: String = "",
    val avatarUrl: String = "",
    val isBot: Boolean = false,
    val joinedAt: Long = 0L
)

@Dao
interface MonthlyChallengeDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertChallenge(challenge: MonthlyChallengeEntity)

    @Query("DELETE FROM monthly_challenges WHERE id = :id")
    suspend fun deleteChallenge(id: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMember(member: MonthlyChallengeMemberEntity)

    @Query("SELECT * FROM monthly_challenge_members WHERE challengeId = :challengeId ORDER BY isBot DESC, joinedAt ASC")
    suspend fun membersFor(challengeId: String): List<MonthlyChallengeMemberEntity>

    @Query("SELECT COUNT(*) FROM monthly_challenge_members WHERE challengeId = :challengeId")
    suspend fun memberCount(challengeId: String): Int

    @Query("SELECT * FROM monthly_challenges WHERE monthStartMs <= :now AND monthEndMs > :now ORDER BY createdAt ASC")
    suspend fun currentChallenges(now: Long = System.currentTimeMillis()): List<MonthlyChallengeEntity>

    @Query("SELECT * FROM monthly_challenges WHERE id = :id")
    suspend fun byId(id: String): MonthlyChallengeEntity?

    @Query("DELETE FROM monthly_challenges WHERE monthEndMs < :cutoff")
    suspend fun pruneOlderThan(cutoff: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProgress(p: MonthlyChallengeProgressEntity)

    @Query("SELECT * FROM monthly_challenge_progress WHERE userId = :userId AND challengeId = :challengeId")
    suspend fun progressFor(userId: String, challengeId: String): MonthlyChallengeProgressEntity?

    @Query("SELECT * FROM monthly_challenge_progress WHERE challengeId = :challengeId ORDER BY totalValue DESC, lastUpdatedAt ASC")
    suspend fun progressForChallenge(challengeId: String): List<MonthlyChallengeProgressEntity>

    @Query("SELECT * FROM monthly_challenge_progress WHERE userId = :userId")
    suspend fun allProgressForUser(userId: String): List<MonthlyChallengeProgressEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDayLog(log: MonthlyChallengeDayLogEntity)

    @Query("SELECT * FROM monthly_challenge_day_logs WHERE userId = :userId AND challengeId = :challengeId ORDER BY dayIndex ASC")
    suspend fun dayLogsFor(userId: String, challengeId: String): List<MonthlyChallengeDayLogEntity>

    @Query("DELETE FROM monthly_challenge_day_logs WHERE userId = :userId AND challengeId = :challengeId")
    suspend fun clearDayLogs(userId: String, challengeId: String)
}
