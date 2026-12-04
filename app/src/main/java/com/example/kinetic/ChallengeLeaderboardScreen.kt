package com.example.kinetic

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import kotlinx.coroutines.withTimeoutOrNull
import com.example.kinetic.ui.components.InPageTopActions
import com.example.kinetic.ui.theme.JetBrainsMono
import com.example.kinetic.ui.theme.appPalette

/** Pozele locale (file://, content://) nu se văd pe alte dispozitive — acceptăm doar URL-uri web. */
private fun String.usablePhotoUrl(): String =
    trim().takeIf { it.startsWith("http://") || it.startsWith("https://") }.orEmpty()

private fun String.isUsablePhotoUrl(): Boolean = usablePhotoUrl().isNotEmpty()

@Composable
fun ChallengeLeaderboardScreen(
    challengeId: String,
    userId: String,
    isDark: Boolean,
    strings: Strings,
    onBack: () -> Unit,
    onMenuClick: () -> Unit = {}
) {
    val context = LocalContext.current
    val p = appPalette(isDark)
    val repo = remember { MonthlyChallengeRepository(AppDatabase.getDatabase(context)) }

    var entries by remember { mutableStateOf<List<ChallengeLeaderboardEntry>>(emptyList()) }
    var title by remember { mutableStateOf("") }
    var unit by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(true) }
    var showFriendsOnly by remember { mutableStateOf(false) }
    var friendIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    val profileManager = remember { UserProfileManager(context) }
    val ownProfile = remember { profileManager.getOwnProfile() }
    // Numele propriu: profil local → Firebase Auth → email (displayName e gol la login cu email).
    val ownName = remember { profileManager.getOwnDisplayName() }
    val ownPhoto = remember {
        ownProfile?.photoUri?.takeIf { it.isNotBlank() }
            ?: runCatching { AuthManager(context).getPhotoUrl() }.getOrDefault("")
    }

    LaunchedEffect(challengeId, userId, showFriendsOnly) {
        val ch = repo.challengeById(challengeId)
        title = if (ch != null) MonthlyChallengeGenerator.localizedTitle(ch.slug, strings) else ""
        unit = if (ch != null) MonthlyChallengeGenerator.localizedUnit(ch.unit, strings) else ""
        friendIds = repo.friendIds(userId)
        val all = repo.leaderboard(challengeId, userId, ownName)
        val filtered = if (showFriendsOnly) {
            all.filter { it.isYou || it.userId in friendIds }
        } else all
        // 1) Numele cunoscute local (propriul profil + profilele prietenilor salvați la
        // adăugare/acceptare) se aplică ÎNAINTE de afișare: sunt în SharedPreferences, deci
        // instant, fără rețea. Așa nu rămâne „—" când numele există deja local.
        val withLocalNames = filtered.map { e ->
            if (e.isBot) e else {
                val local = profileManager.getProfile(e.userId)
                val localPhoto = local?.photoUri?.usablePhotoUrl().orEmpty()
                // La rândul propriu profilul local e autoritar (poate fi mai nou decât numele
                // din tabelă); la ceilalți păstrăm numele existent și completăm doar dacă lipsește.
                val resolvedName = if (e.userId == userId) {
                    ownName.ifBlank { e.displayName }
                } else {
                    e.displayName.ifBlank { local?.name?.trim().orEmpty() }
                }
                e.copy(
                    displayName = resolvedName,
                    avatarUrl = e.avatarUrl.ifBlank { localPhoto }
                )
            }
        }
        // Ce s-a aflat local se persistă în tabelul de membri, ca rândurile să aibă numele
        // și la următoarea deschidere, chiar fără rețea.
        withLocalNames
            .filter { !it.isBot && it.displayName.isNotBlank() }
            .forEach { e -> repo.updateMemberName(challengeId, e.userId, e.displayName, e.avatarUrl) }
        // re-numără rangul după filtrare
        entries = withLocalNames.mapIndexed { i, e -> e.copy(rank = i + 1) }
        loading = false
        val firestore = FirestoreHelper()
        // Numele propriu se trimite pe server dacă sunt înscris în provocare — inclusiv pentru
        // înscrierile mai vechi, făcute când numele nu era cunoscut — ca să apară pe orice telefon.
        if (ownName.isNotBlank() && repo.progressFor(userId, challengeId) != null) {
            runCatching {
                withTimeoutOrNull(4000) {
                    firestore.saveChallengeMembership(userId, challengeId, ownName, ownPhoto)
                }
            }
        }
        // Completează numele și poza lipsă din profilul public (membri vechi/prieteni salvați doar cu ID).
        val incomplete = entries.filter { !it.isBot && (it.displayName.isBlank() || !it.avatarUrl.isUsablePhotoUrl()) }
        if (incomplete.isNotEmpty()) {
            val social = SocialRepository(AppDatabase.getDatabase(context))
            val found = incomplete.mapNotNull { entry ->
                var name = entry.displayName
                var photo = entry.avatarUrl.usablePhotoUrl()
                if (entry.userId == userId) {
                    if (name.isBlank()) name = ownName
                    if (photo.isBlank()) photo = ownPhoto.usablePhotoUrl()
                }
                if (name.isBlank() || photo.isBlank()) {
                    val profile = runCatching {
                        withTimeoutOrNull(4000) { firestore.getUserProfile(entry.userId) }
                    }.getOrNull()
                    // Numele salvat pe server pentru această provocare (înscriere făcută de pe alt telefon).
                    val membership = (profile?.get("challengeMembers") as? Map<*, *>)
                        ?.get(challengeId) as? Map<*, *>
                    if (name.isBlank()) name = (membership?.get("name") as? String)?.trim().orEmpty()
                    if (photo.isBlank()) photo = (membership?.get("avatarUrl") as? String).orEmpty().usablePhotoUrl()
                    if (name.isBlank()) name = (profile?.get("name") as? String)?.trim().orEmpty()
                    if (photo.isBlank()) photo = (profile?.get("photoUri") as? String).orEmpty().usablePhotoUrl()
                }
                if (name.isBlank() || photo.isBlank()) {
                    val (remoteName, remotePhoto) = runCatching {
                        withTimeoutOrNull(4000) { social.getUserPublic(entry.userId) }
                    }.getOrNull() ?: ("" to "")
                    if (name.isBlank()) name = remoteName
                    if (photo.isBlank()) photo = remotePhoto.usablePhotoUrl()
                }
                if (name == entry.displayName && photo == entry.avatarUrl) null
                else entry.userId to (name to photo)
            }
            if (found.isNotEmpty()) {
                found.forEach { (uid, pair) -> repo.updateMemberName(challengeId, uid, pair.first, pair.second) }
                val byId = found.toMap()
                entries = entries.map { e ->
                    byId[e.userId]?.let { (n, ph) ->
                        // Poza existentă (ex. file:// de pe acest device) nu se pierde dacă serverul nu are una.
                        e.copy(displayName = n.ifBlank { e.displayName }, avatarUrl = ph.ifBlank { e.avatarUrl })
                    } ?: e
                }
            }
        }
    }

    BackHandler { onBack() }

    Scaffold(containerColor = Color.Transparent) { pv ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(pv)
        ) {
            InPageTopActions(onBack = onBack, onMenuClick = onMenuClick)
            Spacer(Modifier.height(8.dp))
            Text(
                strings.challengeLeaderboard,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = p.tp,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(Modifier.height(4.dp))
            Text(
                title,
                fontSize = 13.sp,
                color = p.ts,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = !showFriendsOnly,
                    onClick = { showFriendsOnly = false },
                    label = { Text(strings.leaderboardAll) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = p.ac,
                        selectedLabelColor = Color.White,
                        containerColor = p.ts.copy(alpha = 0.12f),
                        labelColor = p.tp
                    )
                )
                FilterChip(
                    selected = showFriendsOnly,
                    onClick = { showFriendsOnly = true },
                    label = { Text(strings.leaderboardFriends) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = p.ac,
                        selectedLabelColor = Color.White,
                        containerColor = p.ts.copy(alpha = 0.12f),
                        labelColor = p.tp
                    )
                )
            }
            Spacer(Modifier.height(10.dp))

            if (loading) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) { CircularProgressIndicator(color = p.ac) }
            } else if (entries.isEmpty()) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(strings.leaderboardEmpty, color = p.ts, fontSize = 13.sp)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(entries, key = { it.userId }) { e ->
                        LeaderboardRow(e = e, unit = unit, strings = strings, isDark = isDark)
                    }
                    item { Spacer(Modifier.height(96.dp)) }
                }
            }
        }
    }
}

@Composable
private fun LeaderboardRow(
    e: ChallengeLeaderboardEntry,
    unit: String,
    strings: Strings,
    isDark: Boolean
) {
    val p = appPalette(isDark)
    val medal = when (e.rank) {
        1 -> Color(0xFFFFC107)
        2 -> Color(0xFFC0C0C0)
        3 -> Color(0xFFCD7F32)
        else -> null
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (e.isYou) p.ac.copy(alpha = 0.12f) else p.card
        ),
        border = if (e.isYou) androidx.compose.foundation.BorderStroke(1.dp, p.ac) else null
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // rang
            Box(modifier = Modifier.width(34.dp), contentAlignment = Alignment.Center) {
                Text(
                    "${e.rank}",
                    color = medal ?: p.ts,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = JetBrainsMono
                )
            }
            // avatar
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF232326))
                    .border(2.dp, p.card, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    e.displayName.take(1).ifBlank { "?" }.uppercase(),
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                if (e.avatarUrl.isNotBlank()) {
                    AsyncImage(
                        model = e.avatarUrl,
                        contentDescription = e.displayName,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
            }
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        e.displayName.ifBlank { "—" },
                        color = p.tp,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                    if (e.isYou) {
                        Spacer(Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .background(p.ac, RoundedCornerShape(6.dp))
                                .padding(horizontal = 5.dp, vertical = 1.dp)
                        ) {
                            Text(strings.leaderboardYou, color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    if (e.isBot) {
                        Spacer(Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .background(p.ts.copy(alpha = 0.18f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 5.dp, vertical = 1.dp)
                        ) {
                            Text("BOT", color = p.ts, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    "${e.percent.toInt()}% · ${e.streak} ${strings.challengeStreakWord}",
                    color = p.ts,
                    fontSize = 11.sp
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    "${e.totalValue}",
                    color = p.tp,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = JetBrainsMono
                )
                Text(
                    "$unit · /${e.targetValue}",
                    color = p.ts,
                    fontSize = 10.sp
                )
            }
        }
    }
}
