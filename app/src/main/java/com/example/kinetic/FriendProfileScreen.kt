package com.example.kinetic

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.kinetic.ui.components.AppGlassCard
import com.example.kinetic.ui.components.AppSectionLabel
import com.example.kinetic.ui.components.InPageTopActions
import com.example.kinetic.ui.components.glassBottomNavOccupiedHeight
import com.example.kinetic.AppConstants
import com.example.kinetic.shared.MonthlyChallengeEntity
import com.example.kinetic.ui.theme.AppPalette
import com.example.kinetic.ui.theme.JetBrainsMono
import com.example.kinetic.ui.theme.Volcanico
import com.example.kinetic.ui.theme.appPalette
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Profilul unui prieten + chat live (Firestore) + ranking în provocarea lunară comună.
 * Deschis din FriendsScreen la tap pe cardul unui prieten.
 */
@Composable
fun FriendProfileScreen(
    friendId: String,
    isDark: Boolean,
    isLbs: Boolean,
    strings: Strings,
    onBack: () -> Unit,
    onMenuClick: () -> Unit = {},
    onOpenChallenge: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val p = appPalette(isDark)

    val db = remember { AppDatabase.getDatabase(context) }
    val socialRepository = remember { SocialRepository(db) }
    val challengeRepo = remember { MonthlyChallengeRepository(db) }
    val chatRepository = remember { ChatRepository() }
    val userProfileManager = remember { UserProfileManager(context) }
    val me = remember { userProfileManager.getOwnUserId() }

    val cachedProfile = remember { userProfileManager.getProfile(friendId) }
    var name by remember { mutableStateOf(cachedProfile?.name?.ifBlank { "" } ?: "") }
    var photo by remember { mutableStateOf(cachedProfile?.photoUri ?: "") }
    var bio by remember { mutableStateOf("") }
    var memberSince by remember { mutableLongStateOf(0L) }
    var lastSeen by remember { mutableLongStateOf(0L) }

    var volumeKg by remember { mutableStateOf(0.0) }
    var workouts by remember { mutableIntStateOf(0) }

    var challengeTitle by remember { mutableStateOf("") }
    var challengeId by remember { mutableStateOf<String?>(null) }
    var myEntry by remember { mutableStateOf<ChallengeLeaderboardEntry?>(null) }
    var friendEntry by remember { mutableStateOf<ChallengeLeaderboardEntry?>(null) }

    var messages by remember { mutableStateOf<List<ChatMessage>>(emptyList()) }
    var input by remember { mutableStateOf("") }
    var confirmRemove by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(true) }

    // Alegerea provocării pentru butonul „Provocă": listă de provocări + selecție, apoi trimitere.
    var showChallengePicker by remember { mutableStateOf(false) }
    var challengeOptions by remember { mutableStateOf<List<MonthlyChallengeEntity>>(emptyList()) }
    var pickedChallengeId by remember { mutableStateOf<String?>(null) }

    val listState = rememberLazyListState()

    LaunchedEffect(friendId) {
        // Profil: local (cache) → rețea (nume/poză) → Firestore (bio, dată înscriere, lastSeen).
        runCatching {
            val user = NetworkClient.api.getUser(friendId)
            val remoteName = (user["name"] as? String)?.takeIf { it.isNotBlank() }
            val remotePhoto = (user["photoUri"] as? String).orEmpty()
            if (remoteName != null) {
                name = remoteName
                userProfileManager.saveProfile(
                    UserProfileManager.UserProfile(userId = friendId, name = remoteName, photoUri = remotePhoto)
                )
            } else if (name.isBlank()) {
                name = "#${userProfileManager.getShortId(friendId)}"
            }
            if (remotePhoto.isNotBlank()) photo = remotePhoto
        }.onFailure {
            if (name.isBlank()) name = "#${userProfileManager.getShortId(friendId)}"
        }

        runCatching {
            val doc = FirestoreHelper().getUserProfile(friendId)
            bio = (doc?.get("bio") as? String).orEmpty()
            lastSeen = (doc?.get("lastSeen") as? Number)?.toLong() ?: 0L
            memberSince = (doc?.get("createdAt") as? com.google.firebase.Timestamp)?.toDate()?.time ?: 0L
        }

        runCatching {
            val vol = socialRepository.getUserVolume(friendId)
            volumeKg = vol.first
            workouts = vol.second
        }

        runCatching {
            val list = challengeRepo.currentChallenges()
            for (ch in list) {
                val entries = challengeRepo.leaderboard(ch.id, me)
                val mine = entries.firstOrNull { it.userId == me }
                val theirs = entries.firstOrNull { it.userId == friendId }
                if (mine != null && theirs != null) {
                    challengeTitle = MonthlyChallengeGenerator.localizedTitle(ch.slug, strings)
                    challengeId = ch.id
                    myEntry = mine
                    friendEntry = theirs
                    break
                }
            }
        }
        loading = false
    }

    // Chat live: snapshot listener → listă; mesajele primite se marchează citite.
    LaunchedEffect(friendId) {
        chatRepository.observe(me, friendId).collect { list ->
            messages = list
            chatRepository.markRead(me, friendId, list)
        }
    }

    // Auto-scroll la ultimul mesaj (index 0 e header-ul, mesajele încep de la 1).
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            runCatching { listState.animateScrollToItem(messages.size) }
        }
    }

    fun send() {
        val text = input.trim()
        if (text.isEmpty()) return
        input = ""
        scope.launch {
            runCatching { chatRepository.send(me, friendId, text) }
            // Notificare push pentru destinatar (ignoră eroarea dacă backendul nu e încă actualizat).
            runCatching {
                NetworkClient.api.chatNotify(mapOf("fromUserId" to me, "toUserId" to friendId, "text" to text))
            }
        }
    }

    fun loadChallengeOptions() {
        scope.launch {
            // Provocările lunii pot să nu fie încă generate local dacă ecranul de provocări nu a fost deschis.
            runCatching { challengeRepo.ensureCurrentMonth(me) }
            val list = runCatching { challengeRepo.currentChallenges() }.getOrNull().orEmpty()
            challengeOptions = list
            pickedChallengeId = challengeId?.takeIf { id -> list.any { it.id == id } } ?: list.firstOrNull()?.id
            showChallengePicker = true
        }
    }

    fun invite(target: MonthlyChallengeEntity?) {
        if (target == null) return
        scope.launch {
            val title = MonthlyChallengeGenerator.localizedTitle(target.slug, strings)
            if (title.isBlank()) return@launch
            val msg = strings.inviteChallengeMessage.replace("{challenge}", title)
            runCatching { chatRepository.send(me, friendId, msg) }
            runCatching {
                NetworkClient.api.chatNotify(mapOf("fromUserId" to me, "toUserId" to friendId, "text" to msg))
            }
            onOpenChallenge(target.id)
        }
    }

    // ── Alegere provocare: apare la tap pe „Provocă" ──
    if (showChallengePicker) {
        AlertDialog(
            onDismissRequest = { showChallengePicker = false },
            containerColor = p.sf,
            titleContentColor = p.tp,
            textContentColor = p.ts,
            shape = RoundedCornerShape(16.dp),
            title = {
                Text(strings.monthlyChallengesTitle, color = p.tp, fontWeight = FontWeight.SemiBold)
            },
            text = {
                if (challengeOptions.isEmpty()) {
                    Text(strings.noChallengeRanking, color = p.ts, fontSize = 13.sp)
                } else {
                    Column(
                        modifier = Modifier
                            .heightIn(max = 320.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        challengeOptions.forEach { ch ->
                            val selected = ch.id == pickedChallengeId
                            val rowShape = RoundedCornerShape(12.dp)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(rowShape)
                                    .background(if (selected) p.acs else p.cr)
                                    .border(1.dp, if (selected) p.ac else p.bd, rowShape)
                                    .clickable { pickedChallengeId = ch.id }
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = selected,
                                    onClick = { pickedChallengeId = ch.id },
                                    colors = RadioButtonDefaults.colors(
                                        selectedColor = p.ac,
                                        unselectedColor = p.tt
                                    )
                                )
                                Spacer(Modifier.width(4.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        MonthlyChallengeGenerator.localizedTitle(ch.slug, strings),
                                        color = p.tp,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        "${ch.targetValue} " +
                                            MonthlyChallengeGenerator.localizedUnit(ch.unit, strings),
                                        color = p.ts,
                                        fontSize = 11.sp,
                                        fontFamily = JetBrainsMono
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = pickedChallengeId != null,
                    onClick = {
                        val selected = challengeOptions.firstOrNull { it.id == pickedChallengeId }
                        showChallengePicker = false
                        invite(selected)
                    }
                ) {
                    Text(
                        strings.inviteToChallenge,
                        color = if (pickedChallengeId != null) p.ac else p.tt,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showChallengePicker = false }) {
                    Text(strings.cancel, color = p.ts)
                }
            }
        )
    }

    if (confirmRemove) {
        AlertDialog(
            onDismissRequest = { confirmRemove = false },
            containerColor = p.sf,
            title = { Text(strings.removeFriendConfirmTitle, color = p.tp, fontWeight = FontWeight.SemiBold) },
            text = { Text(strings.removeFriendConfirmText.replace("{name}", name), color = p.ts) },
            confirmButton = {
                TextButton(onClick = {
                    confirmRemove = false
                    scope.launch {
                        runCatching { socialRepository.unfollow(me, friendId) }
                        onBack()
                    }
                }) {
                    Text(strings.delete, color = Volcanico, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmRemove = false }) { Text(strings.cancel, color = p.ts) }
            }
        )
    }

    Scaffold(containerColor = Color.Transparent) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
        ) {
            InPageTopActions(
                onBack = onBack,
                onMenuClick = onMenuClick,
                horizontalPadding = 0.dp
            )

            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 8.dp)
            ) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        FriendHeader(
                            name = name.ifBlank { "#${userProfileManager.getShortId(friendId)}" },
                            photo = photo,
                            bio = bio,
                            memberSince = memberSince,
                            strings = strings,
                            p = p
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ActionPill(
                                icon = Icons.Default.ChatBubbleOutline,
                                label = strings.chatTitle,
                                p = p,
                                accent = true,
                                modifier = Modifier.weight(1f),
                                onClick = { scope.launch { runCatching { listState.animateScrollToItem(0) } } }
                            )
                            ActionPill(
                                icon = Icons.Default.EmojiEvents,
                                label = strings.inviteToChallenge,
                                p = p,
                                modifier = Modifier.weight(1f),
                                onClick = { loadChallengeOptions() }
                            )
                            ActionPill(
                                icon = Icons.Default.PersonRemove,
                                label = strings.removeFriend,
                                p = p,
                                modifier = Modifier.weight(1f),
                                onClick = { confirmRemove = true }
                            )
                        }

                        AppGlassCard(modifier = Modifier.fillMaxWidth(), p = p) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                FriendStatCell(
                                    value = String.format(
                                        Locale.ROOT, "%.0f",
                                        if (isLbs) volumeKg * 2.20462 else volumeKg
                                    ),
                                    unit = if (isLbs) strings.lbs else strings.kg,
                                    label = strings.totalVolume,
                                    p = p
                                )
                                FriendStatCell(
                                    value = workouts.toString(),
                                    unit = "",
                                    label = strings.workoutsLabel,
                                    p = p
                                )
                                FriendStatCell(
                                    value = if (lastSeen > 0L) shortDate(lastSeen) else "—",
                                    unit = "",
                                    label = strings.lastActivity,
                                    p = p
                                )
                            }
                        }

                        ChallengeRankingCard(
                            title = challengeTitle,
                            myEntry = myEntry,
                            friendEntry = friendEntry,
                            youLabel = strings.youLabel,
                            friendName = name,
                            emptyText = strings.noChallengeRanking,
                            sectionLabel = strings.monthlyChallengesTitle,
                            p = p
                        )

                        Text(
                            strings.chatTitle,
                            color = p.tp,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp,
                            modifier = Modifier.padding(start = 2.dp, top = 2.dp)
                        )
                    }
                }

                if (messages.isEmpty() && !loading) {
                    item {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 28.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                strings.chatEmpty,
                                color = p.tt,
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                items(messages, key = { it.id }) { msg ->
                    ChatBubble(msg = msg, isMine = msg.senderId == me, strings = strings, p = p)
                }

                item { Spacer(Modifier.height(6.dp)) }
            }

            ChatInputBar(
                value = input,
                onValueChange = { input = it },
                onSend = { send() },
                strings = strings,
                p = p
            )
        }
    }
}

@Composable
private fun FriendHeader(
    name: String,
    photo: String,
    bio: String,
    memberSince: Long,
    strings: Strings,
    p: AppPalette
) {
    AppGlassCard(modifier = Modifier.fillMaxWidth(), p = p, cornerRadius = 20.dp) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (photo.isNotBlank()) {
                AsyncImage(
                    model = photo,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    placeholder = painterResource(id = R.drawable.img_default_avatar),
                    error = painterResource(id = R.drawable.img_default_avatar),
                    fallback = painterResource(id = R.drawable.img_default_avatar),
                    modifier = Modifier
                        .size(84.dp)
                        .clip(CircleShape)
                )
            } else {
                Image(
                    painter = painterResource(id = R.drawable.img_default_avatar),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(84.dp).clip(CircleShape)
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                name,
                color = p.tp,
                fontWeight = FontWeight.Bold,
                fontSize = 19.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (bio.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    bio,
                    color = p.ts,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
            }
            if (memberSince > 0L) {
                Spacer(Modifier.height(6.dp))
                Text(
                    "${strings.memberSince} · ${shortDate(memberSince)}",
                    color = p.tt,
                    fontSize = 11.sp,
                    letterSpacing = 0.4.sp
                )
            }
        }
    }
}

@Composable
private fun ActionPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    p: AppPalette,
    modifier: Modifier = Modifier,
    accent: Boolean = false,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (accent) p.ac else p.cr)
            .border(1.dp, if (accent) Color.Transparent else p.bd, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 11.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = if (accent) Color.White else p.ts,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.height(4.dp))
        Text(
            label,
            color = if (accent) Color.White else p.tp,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun FriendStatCell(value: String, unit: String, label: String, p: AppPalette) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                value,
                color = p.tp,
                fontFamily = JetBrainsMono,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
            if (unit.isNotBlank()) {
                Spacer(Modifier.width(3.dp))
                Text(unit, color = p.ts, fontSize = 10.sp, modifier = Modifier.padding(bottom = 2.dp))
            }
        }
        Spacer(Modifier.height(2.dp))
        Text(label, color = p.ts, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun ChallengeRankingCard(
    title: String,
    myEntry: ChallengeLeaderboardEntry?,
    friendEntry: ChallengeLeaderboardEntry?,
    youLabel: String,
    friendName: String,
    emptyText: String,
    sectionLabel: String,
    p: AppPalette
) {
    AppGlassCard(modifier = Modifier.fillMaxWidth(), p = p) {
        AppSectionLabel(text = sectionLabel, p = p)
        if (myEntry == null || friendEntry == null) {
            Text(emptyText, color = p.ts, fontSize = 12.sp)
        } else {
            if (title.isNotBlank()) {
                Text(
                    title,
                    color = p.tp,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp
                )
                Spacer(Modifier.height(8.dp))
            }
            RankRow(
                label = youLabel,
                entry = myEntry,
                highlight = true,
                p = p
            )
            Spacer(Modifier.height(8.dp))
            RankRow(
                label = friendName.ifBlank { "#" },
                entry = friendEntry,
                highlight = false,
                p = p
            )
        }
    }
}

@Composable
private fun RankRow(label: String, entry: ChallengeLeaderboardEntry, highlight: Boolean, p: AppPalette) {
    Column(Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "#${entry.rank}",
                color = if (highlight) p.ac else p.tt,
                fontFamily = JetBrainsMono,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )
            Spacer(Modifier.width(8.dp))
            Text(
                label,
                color = if (highlight) p.tp else p.ts,
                fontWeight = if (highlight) FontWeight.SemiBold else FontWeight.Normal,
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Text(
                "${entry.totalValue}/${entry.targetValue}",
                color = p.tp,
                fontFamily = JetBrainsMono,
                fontSize = 12.sp
            )
            Spacer(Modifier.width(8.dp))
            Text(
                "${entry.percent.toInt()}%",
                color = if (highlight) p.ac else p.ts,
                fontFamily = JetBrainsMono,
                fontSize = 11.sp
            )
        }
        Spacer(Modifier.height(5.dp))
        LinearProgressIndicator(
            progress = { (entry.percent / 100f).coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = if (highlight) p.ac else p.tt,
            trackColor = p.bd
        )
    }
}

@Composable
private fun ChatBubble(msg: ChatMessage, isMine: Boolean, strings: Strings, p: AppPalette) {
    val shape = RoundedCornerShape(
        topStart = 16.dp,
        topEnd = 16.dp,
        bottomStart = if (isMine) 16.dp else 4.dp,
        bottomEnd = if (isMine) 4.dp else 16.dp
    )
    val bubbleColor = if (isMine) p.ac else p.cr
    val textColor = if (isMine) Color.White else p.tp
    val metaColor = if (isMine) Color.White.copy(alpha = 0.75f) else p.tt

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 280.dp)
                .clip(shape)
                .background(bubbleColor)
                .border(1.dp, if (isMine) Color.Transparent else p.bd, shape)
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Text(msg.text, color = textColor, fontSize = 14.sp)
            Spacer(Modifier.height(3.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(timeLabel(msg.timestamp), color = metaColor, fontSize = 10.sp)
                if (isMine && msg.read) {
                    Spacer(Modifier.width(5.dp))
                    Text(strings.readLabel, color = metaColor, fontSize = 10.sp)
                }
            }
        }
    }
}

/** Spațiul de respirație dintre bara de chat și navbar-ul flotant. */
private val ChatInputNavBarGap = 8.dp

@Composable
private fun ChatInputBar(
    value: String,
    onValueChange: (String) -> Unit,
    onSend: () -> Unit,
    strings: Strings,
    p: AppPalette
) {
    // Fereastra se redimensionează singură când apare tastatura (adjustResize), deci NU adăugăm
    // și imePadding — altfel bara urcă cu o înălțime de tastatură peste poziția corectă.
    // Navbar-ul flotant e desenat peste conținut, deci bara are nevoie de spațiu dedesubt.
    // Înălțimea pilulei crește cu fontScale-ul sistemului, așa că o luăm din aceeași sursă ca navbar-ul.
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp, bottom = glassBottomNavOccupiedHeight() + ChatInputNavBarGap),
        verticalAlignment = Alignment.CenterVertically
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.weight(1f),
            placeholder = { Text(strings.typeMessage, color = p.tt, fontSize = 14.sp) },
            maxLines = 4,
            shape = RoundedCornerShape(18.dp),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
            keyboardActions = KeyboardActions(onSend = { onSend() }),
            colors = OutlinedTextFieldDefaults.colors(
                // Fără contur roșu la focus (accentul rămâne doar pe cursor).
                focusedBorderColor = p.bd,
                unfocusedBorderColor = p.bd,
                cursorColor = p.ac,
                focusedContainerColor = p.cr,
                unfocusedContainerColor = p.cr,
                focusedTextColor = p.tp,
                unfocusedTextColor = p.tp
            )
        )
        Spacer(Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(if (value.isBlank()) p.bd else p.ac)
                .clickable(enabled = value.isNotBlank(), onClick = onSend),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.Send,
                contentDescription = strings.send,
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

private fun shortDate(millis: Long): String =
    SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(Date(millis))

private fun timeLabel(millis: Long): String =
    if (millis <= 0L) "" else SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(millis))
