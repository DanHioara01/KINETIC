package com.example.kinetic

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kinetic.shared.MonthlyChallengeDayLogEntity
import com.example.kinetic.shared.MonthlyChallengeEntity
import com.example.kinetic.shared.MonthlyChallengeMemberEntity
import com.example.kinetic.shared.MonthlyChallengeProgressEntity
import com.example.kinetic.ui.components.InPageTopActions
import com.example.kinetic.ui.theme.JetBrainsMono
import com.example.kinetic.ui.theme.appPalette
import kotlinx.coroutines.launch
import java.util.Calendar

@Composable
fun MonthlyChallengesScreen(
    userId: String,
    isDark: Boolean,
    strings: Strings,
    onBack: () -> Unit,
    onMenuClick: () -> Unit = {},
    onChallengeClick: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val p = appPalette(isDark)
    val repo = remember { MonthlyChallengeRepository(AppDatabase.getDatabase(context)) }
    val displayName = remember { UserProfileManager(context).getOwnDisplayName() }
    val ownPhoto = remember { UserProfileManager(context).getOwnProfile()?.photoUri.orEmpty() }

    var challenges by remember { mutableStateOf<List<MonthlyChallengeEntity>>(emptyList()) }
    var progressMap by remember { mutableStateOf<Map<String, MonthlyChallengeProgressEntity>>(emptyMap()) }
    var membersMap by remember { mutableStateOf<Map<String, List<MonthlyChallengeMemberEntity>>>(emptyMap()) }
    var loading by remember { mutableStateOf(true) }
    var splitFor by remember { mutableStateOf<String?>(null) }

    suspend fun refresh() {
        val list = repo.currentChallenges()
        challenges = list
        progressMap = repo.allProgress(userId).associateBy { it.challengeId }
        membersMap = list.associate { it.id to repo.members(it.id) }
    }

    LaunchedEffect(userId) {
        repo.ensureCurrentMonth(userId, displayName)
        refresh()
        loading = false
    }

    fun join(challenge: MonthlyChallengeEntity, split: String = "") {
        scope.launch {
            repo.join(userId, challenge.id, split, displayName, ownPhoto)
            refresh()
        }
    }

    BackHandler { onBack() }

    Scaffold(containerColor = Color.Transparent) { pv ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(pv)
                .verticalScroll(rememberScrollState())
        ) {
            InPageTopActions(onBack = onBack, onMenuClick = onMenuClick)
            Spacer(Modifier.height(8.dp))
            Text(
                strings.monthlyChallengesTitle,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = p.tp,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(Modifier.height(4.dp))
            Text(
                strings.monthlyChallengesSubtitle,
                fontSize = 12.sp,
                color = p.ts,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(Modifier.height(14.dp))

            if (loading) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = p.ac)
                }
            } else {
                challenges.forEach { ch ->
                    ChallengePosterCard(
                        challenge = ch,
                        progress = progressMap[ch.id],
                        members = membersMap[ch.id].orEmpty(),
                        strings = strings,
                        isDark = isDark,
                        onClick = { onChallengeClick(ch.id) },
                        onJoin = {
                            if (ch.type == "strength" && progressMap[ch.id] == null) {
                                splitFor = ch.id
                            } else {
                                join(ch)
                            }
                        }
                    )
                    Spacer(Modifier.height(16.dp))
                }
            }
            Spacer(Modifier.height(96.dp))
        }
    }

    // Alegerea split-ului la înscrierea în provocarea de forță.
    val splitChallenge = challenges.firstOrNull { it.id == splitFor }
    if (splitChallenge != null) {
        AlertDialog(
            onDismissRequest = { splitFor = null },
            containerColor = p.card,
            title = { Text(strings.chooseSplit, color = p.tp, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        "push" to strings.challengeExPushup,
                        "pull" to strings.challengeExPullup,
                        "legs" to strings.challengeExSquat
                    ).forEach { (key, label) ->
                        Button(
                            onClick = {
                                join(splitChallenge, key)
                                splitFor = null
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = p.ac),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(label, color = Color.White)
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { splitFor = null }) { Text(strings.cancel, color = p.ts) }
            }
        )
    }
}

@Composable
fun MonthlyChallengeDetailScreen(
    challengeId: String,
    userId: String,
    isDark: Boolean,
    strings: Strings,
    onBack: () -> Unit,
    onMenuClick: () -> Unit = {},
    onOpenLeaderboard: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val p = appPalette(isDark)
    val repo = remember { MonthlyChallengeRepository(AppDatabase.getDatabase(context)) }
    val displayName = remember { UserProfileManager(context).getOwnDisplayName() }
    val ownPhoto = remember { UserProfileManager(context).getOwnProfile()?.photoUri.orEmpty() }

    var challenge by remember { mutableStateOf<MonthlyChallengeEntity?>(null) }
    var progress by remember { mutableStateOf<MonthlyChallengeProgressEntity?>(null) }
    var dayLogs by remember { mutableStateOf<List<MonthlyChallengeDayLogEntity>>(emptyList()) }
    var members by remember { mutableStateOf<List<MonthlyChallengeMemberEntity>>(emptyList()) }
    var showManual by remember { mutableStateOf(false) }
    var showCamera by remember { mutableStateOf(false) }
    var manualValue by remember { mutableStateOf("") }
    var showChoice by remember { mutableStateOf(false) }

    suspend fun refresh() {
        challenge = repo.challengeById(challengeId)
        progress = repo.progressFor(userId, challengeId)
        dayLogs = repo.dayLogs(userId, challengeId)
        members = repo.members(challengeId)
    }

    LaunchedEffect(challengeId, userId) {
        repo.ensureCurrentMonth(userId, displayName)
        refresh()
    }

    BackHandler { onBack() }

    val ch = challenge
    if (ch == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = p.ac)
        }
        return
    }

    val isStrength = ch.type == "strength"
    val isSquats = ch.type == "squats"
    val isCardio = ch.type == "cardio"
    val canUseCamera = isStrength || isSquats
    val joined = progress != null
    val chosenSplit = progress?.chosenSplit ?: ""
    val total = progress?.totalValue ?: 0
    val frac = if (ch.targetValue > 0) (total.toFloat() / ch.targetValue).coerceIn(0f, 1f) else 0f
    val unit = MonthlyChallengeGenerator.localizedUnit(ch.unit, strings)

    if (showCamera && canUseCamera) {
        val exerciseId = when {
            isSquats -> "bodyweight_squat"
            chosenSplit == "pull" -> "pull_up"
            chosenSplit == "legs" -> "bodyweight_squat"
            else -> "push_up"
        }
        val label = when {
            isSquats -> strings.challengeExSquat
            chosenSplit == "pull" -> strings.challengeExPullup
            chosenSplit == "legs" -> strings.challengeExSquat
            else -> strings.challengeExPushup
        }
        PoseCounterModal(
            exerciseId = exerciseId,
            exerciseLabel = label,
            unitLabel = strings.challengeRepsWord,
            strings = strings,
            accent = p.ac,
            textPrimary = p.tp,
            textSecondary = p.ts,
            cardBg = p.card,
            onSave = { reps ->
                scope.launch {
                    repo.logValue(userId, challengeId, reps, true)
                    refresh()
                }
                showCamera = false
            },
            onClose = { showCamera = false }
        )
    }

    Scaffold(containerColor = Color.Transparent) { pv ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(pv)
                .verticalScroll(rememberScrollState())
        ) {
            InPageTopActions(onBack = onBack, onMenuClick = onMenuClick)
            Spacer(Modifier.height(8.dp))

            // Header cinematic
            CinematicHero(
                imageRes = MonthlyChallengeGenerator.imageRes(ch.slug),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(18.dp))
            ) {
                Column(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(14.dp)
                ) {
                    Text(
                        strings.challengeLabel,
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 4.sp
                    )
                    Spacer(Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .width(26.dp)
                            .height(2.dp)
                            .background(p.ac)
                    )
                }
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(14.dp)
                ) {
                    Text(
                        MonthlyChallengeGenerator.localizedTitle(ch.slug, strings),
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Black
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        MonthlyChallengeGenerator.localizedDesc(ch.slug, strings),
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        maxLines = 3
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            // Progres
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "$total / ${ch.targetValue} $unit",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = p.tp,
                        fontFamily = JetBrainsMono
                    )
                    Spacer(Modifier.weight(1f))
                    if (progress?.isVerified == true) {
                        Text(
                            "✓ ${strings.verifiedAI}",
                            fontSize = 11.sp,
                            color = Color(0xFF1DB954),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { frac },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = p.ac,
                    trackColor = p.ts.copy(alpha = 0.15f)
                )
            }

            Spacer(Modifier.height(10.dp))
            OutlinedButton(
                onClick = onOpenLeaderboard,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(44.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                androidx.compose.material3.Icon(
                    Icons.Default.EmojiEvents,
                    contentDescription = null,
                    tint = p.ac
                )
                Spacer(Modifier.width(8.dp))
                Text(strings.viewLeaderboard, color = p.tp, fontWeight = FontWeight.SemiBold)
            }

            Spacer(Modifier.height(16.dp))

            // Acțiuni
            if (!joined) {
                Button(
                    onClick = {
                        if (isStrength) showChoice = true
                        else scope.launch {
                            repo.join(userId, ch.id, "", displayName, ownPhoto)
                            refresh()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = p.ac),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(strings.challengeJoin, color = Color.White, fontWeight = FontWeight.Bold)
                }
            } else {
                if (canUseCamera) {
                    if (isStrength && chosenSplit.isBlank()) {
                        Button(
                            onClick = { showChoice = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .height(48.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = p.ac),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(strings.chooseSplit, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Button(
                            onClick = { showCamera = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .height(48.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1DB954)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Videocam, contentDescription = null, tint = Color.White)
                            Spacer(Modifier.width(8.dp))
                            Text(strings.startCamera, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = { showManual = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(strings.addManual, color = p.ts, fontSize = 12.sp)
                        }
                    }
                } else if (isCardio) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                scope.launch {
                                    val value = TodaySteps.resolve(context).steps
                                    repo.syncDayValue(userId, ch.id, value, false)
                                    refresh()
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = p.ac),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                strings.syncSteps,
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        OutlinedButton(
                            onClick = { showManual = true },
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(strings.addManual, color = p.ts, fontSize = 12.sp)
                        }
                    }
                } else {
                    OutlinedButton(
                        onClick = { showManual = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .height(44.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(strings.addManual, color = p.ts, fontSize = 12.sp)
                    }
                }
            }

            Spacer(Modifier.height(18.dp))

            // Program
            Text(
                strings.challengeProgram,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = p.tp,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(Modifier.height(8.dp))
            MonthlyChallengeGenerator.programFor(ch.slug, strings).forEachIndexed { i, item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        "0${i + 1}",
                        color = p.ac,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = JetBrainsMono,
                        modifier = Modifier.width(30.dp)
                    )
                    Column {
                        Text(item.title, color = p.tp, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(2.dp))
                        Text(item.desc, color = p.ts, fontSize = 12.sp, lineHeight = 16.sp)
                    }
                }
            }

            Spacer(Modifier.height(18.dp))

            // Calendar 30 zile
            Text(
                strings.challengeCalendar,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = p.tp,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(Modifier.height(8.dp))
            CalendarGrid(dayLogs = dayLogs, isDark = isDark)

            Spacer(Modifier.height(96.dp))
        }
    }

    // Alegerea split-ului
    if (showChoice) {
        AlertDialog(
            onDismissRequest = { showChoice = false },
            containerColor = p.card,
            title = { Text(strings.chooseSplit, color = p.tp, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        "push" to strings.challengeExPushup,
                        "pull" to strings.challengeExPullup,
                        "legs" to strings.challengeExSquat
                    ).forEach { (key, label) ->
                        Button(
                            onClick = {
                                scope.launch {
                                    repo.join(userId, ch.id, key, displayName, ownPhoto)
                                    refresh()
                                }
                                showChoice = false
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = p.ac),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(label, color = Color.White)
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showChoice = false }) { Text(strings.cancel, color = p.ts) }
            }
        )
    }

    // Adaugă manual
    if (showManual) {
        AlertDialog(
            onDismissRequest = { showManual = false },
            containerColor = p.card,
            title = { Text(strings.addManual, color = p.tp, fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = manualValue,
                    onValueChange = { manualValue = it.filter { c -> c.isDigit() } },
                    label = { Text(unit, color = p.ts) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = p.ac,
                        unfocusedBorderColor = p.ts.copy(alpha = 0.3f),
                        cursorColor = p.ac,
                        focusedTextColor = p.tp,
                        unfocusedTextColor = p.tp
                    )
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val v = manualValue.toIntOrNull() ?: 0
                        if (v > 0) {
                            scope.launch {
                                repo.logValue(userId, ch.id, v, false)
                                refresh()
                            }
                        }
                        manualValue = ""
                        showManual = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = p.ac)
                ) { Text(strings.save, color = Color.White) }
            },
            dismissButton = {
                TextButton(onClick = { showManual = false }) { Text(strings.cancel, color = p.ts) }
            }
        )
    }
}

@Composable
private fun CalendarGrid(dayLogs: List<MonthlyChallengeDayLogEntity>, isDark: Boolean) {
    val p = appPalette(isDark)
    val today = Calendar.getInstance().get(Calendar.DAY_OF_MONTH)
    val logMap = dayLogs.associateBy { it.dayIndex }
    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        for (week in 0 until 5) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                for (d in 1..7) {
                    val day = week * 7 + d
                    if (day > 31) {
                        Spacer(Modifier.weight(1f).aspectRatio(1f))
                    } else {
                        val log = logMap[day]
                        val color = when {
                            (log?.value ?: 0) > 0 -> Color(0xFF1DB954)
                            day < today -> Color(0xFFE53935).copy(alpha = 0.6f)
                            day == today -> p.ac.copy(alpha = 0.4f)
                            else -> p.ts.copy(alpha = 0.12f)
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(6.dp))
                                .background(color),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "$day",
                                fontSize = 9.sp,
                                color = if ((log?.value ?: 0) > 0) Color.White else p.tp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
        }
    }
}
