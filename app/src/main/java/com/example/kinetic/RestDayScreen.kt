package com.example.kinetic

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kinetic.ui.components.AppGlassCard
import com.example.kinetic.ui.components.KineticAppBar
import com.example.kinetic.ui.components.InPageTopActions
import com.example.kinetic.ui.theme.AppPalette
import com.example.kinetic.ui.theme.appPalette
import com.example.kinetic.ui.theme.*
import com.example.kinetic.ui.theme.JetBrainsMono
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

data class RestActivity(
    val name: String,
    val icon: ImageVector,
    val duration: String,
    val description: String,
    val category: String,
    val targetedGroups: List<String> = emptyList(),
    val iconRes: Int? = null
)

/** Convert a local-time millis to the UTC-midnight millis expected by the DatePicker. */
private fun localToUtcMillis(local: Long): Long = local - TimeZone.getDefault().getOffset(local)

/** Convert the DatePicker's UTC-midnight millis back to local-time millis. */
private fun utcToLocalMillis(utc: Long): Long = utc + TimeZone.getDefault().getOffset(utc)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RestDayScreen(
    isDark: Boolean,
    strings: Strings,
    userId: String,
    recoveryMap: Map<String, Double>,
    onBack: () -> Unit,
    onMenuClick: () -> Unit = {}
) {
    val p = appPalette(isDark)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var restDays by remember { mutableStateOf<List<RestDayEntity>>(emptyList()) }
    var nextRestDay by remember { mutableStateOf<RestDayEntity?>(null) }
    var showScheduleDialog by remember { mutableStateOf(false) }
    var editingRestDay by remember { mutableStateOf<RestDayEntity?>(null) }
    var activeDeload by remember { mutableStateOf<DeloadWeekEntity?>(null) }
    var weeksSinceDeload by remember { mutableIntStateOf(0) }
    var deloadTrigger by remember { mutableStateOf<DeloadTrigger?>(null) }
    var deloadHistory by remember { mutableStateOf<List<DeloadWeekEntity>>(emptyList()) }
    var autoDeloadEnabled by remember { mutableStateOf(false) }
    var deloadIntervalWeeks by remember { mutableIntStateOf(4) }
    var showDeloadSetup by remember { mutableStateOf(false) }
    var deloadReductions by remember { mutableStateOf<List<DeloadExerciseReduction>>(emptyList()) }
    var showWhyDeload by remember { mutableStateOf(false) }
    var avgRecoveryPct by remember { mutableIntStateOf(100) }
    var tiredCount by remember { mutableIntStateOf(0) }
    var weeklyVolumes by remember { mutableStateOf<Pair<Double, Double>?>(null) }

    // Hub-ul Rest & Deload: HUB (prima pagină) + sub-ecrane
    var restView by remember { mutableStateOf(RestHubView.HUB) }

    // Options for the deload setup dialog
    var deloadDurationWeeks by remember { mutableIntStateOf(1) }
    var deloadFactorPct by remember { mutableIntStateOf(35) }

    val stretchingExercises = remember(strings) { listOf(
        RestActivity(strings.lightYoga, Icons.Default.SelfImprovement, "15 min", strings.yogaDescription, "yoga", listOf("Piept", "Spate", "Umeri", "Picioare")),
        RestActivity(strings.stretching, Icons.Default.Accessibility, "10-15 min", strings.stretchingDescription, "stretching", emptyList(), iconRes = R.drawable.ic_stretching),
        RestActivity(strings.lightWalk, Icons.Default.DirectionsWalk, "20-30 min", strings.lissDescription, "active", listOf("Picioare", "Fese", "Gambe")),
        RestActivity(strings.foamRolling, Icons.Default.Circle, "8 min", strings.foamRollingDescription, "foam", emptyList(), iconRes = R.drawable.ic_foam_rolling)
    ) }

    fun getMusclesNeedingRest(): List<Pair<String, Double>> {
        return recoveryMap.filter { it.value > 0.5 }
            .map { (key, value) -> key to value }
            .sortedByDescending { it.second }
    }

    fun getRecoveryColor(level: Double): Color {
        return when {
            level <= 0.2 -> RecoveryGreen
            level <= 0.5 -> RecoveryYellow
            level <= 0.7 -> RecoveryOrange
            else -> RecoveryRed
        }
    }


    LaunchedEffect(userId) {
        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            val db = AppDatabase.getDatabase(context)
            restDays = db.restDayDao().getAllForUser(userId)
            val today = System.currentTimeMillis()
            nextRestDay = db.restDayDao().getNextRestDay(userId, today)

            val prefs = PreferencesManager(context, UserProfileManager(context))
            autoDeloadEnabled = prefs.isAutoDeloadEnabled()
            deloadIntervalWeeks = prefs.getDeloadIntervalWeeks()

            val repo = AntrenamentRepository(db)
            activeDeload = repo.getActiveDeload(userId)
            // DB is the source of truth — reconcile the prefs cache used by the dashboard
            if (activeDeload != null) {
                prefs.setDeloadActive(true)
                prefs.setDeloadStartDate(activeDeload!!.startDate)
                prefs.setDeloadEndDate(activeDeload!!.endDate)
                prefs.setDeloadReason(activeDeload!!.reason)
                prefs.setLastDeloadTimestamp(activeDeload!!.startDate)
                weeklyVolumes = repo.getWeeklyVolumeComparison(userId)
            } else if (prefs.isDeloadActive()) {
                prefs.setDeloadActive(false)
                weeklyVolumes = null
            }
            weeksSinceDeload = repo.weeksSinceLastDeload(userId)
            deloadTrigger = repo.shouldTriggerDeload(userId, deloadIntervalWeeks)
            deloadHistory = repo.getDeloadHistory(userId)
            tiredCount = repo.getTiredMusclesCount(recoveryMap)
            avgRecoveryPct = repo.getAvgRecoveryPercent(recoveryMap)
        }
    }

    val handleRestBack: () -> Unit = {
        if (restView == RestHubView.HUB) onBack() else restView = RestHubView.HUB
    }
    BackHandler { handleRestBack() }

    if (showWhyDeload) {
        AlertDialog(
            onDismissRequest = { showWhyDeload = false },
            containerColor = p.card,
            titleContentColor = p.tp,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.FitnessCenter, contentDescription = null, tint = p.ac, modifier = Modifier.size(24.dp))
                    Spacer(Modifier.width(10.dp))
                    Text(strings.deloadWhyTitle, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column {
                    Text(
                        strings.deloadActiveThisWeek,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = p.ac
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        String.format(Locale.getDefault(), strings.deloadWhyBody, deloadIntervalWeeks),
                        fontSize = 14.sp,
                        color = p.tp,
                        lineHeight = 20.sp
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        strings.deloadPreviewSubtitle,
                        fontSize = 13.sp,
                        color = p.ts
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showWhyDeload = false }) {
                    Text(strings.confirm, color = p.ac)
                }
            }
        )
    }

    if (showDeloadSetup) {
        // Recompute the preview whenever the reduction factor changes
        LaunchedEffect(deloadFactorPct) {
            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                val db = AppDatabase.getDatabase(context)
                deloadReductions = AntrenamentRepository(db).getDeloadPreview(userId, reductionPercent = deloadFactorPct)
            }
        }
        AlertDialog(
            onDismissRequest = { showDeloadSetup = false },
            containerColor = p.card,
            titleContentColor = p.tp,
            title = { Text(strings.deloadPreview, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text(strings.deloadPreviewSubtitle, fontSize = 12.sp, color = p.ts)
                    Spacer(Modifier.height(10.dp))

                    // Duration selector
                    Text(strings.deloadDuration.uppercase(), fontSize = 12.sp, letterSpacing = 1.sp, color = p.ac, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(1 to strings.deload1Week, 2 to strings.deload2Weeks).forEach { (weeks, label) ->
                            FilterChip(
                                selected = deloadDurationWeeks == weeks,
                                onClick = { deloadDurationWeeks = weeks },
                                label = { Text(label, fontSize = 12.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = p.ac.copy(alpha = 0.15f),
                                    selectedLabelColor = p.ac
                                ),
                                shape = RoundedCornerShape(8.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))

                    // Reduction factor selector
                    Text(strings.deloadReduction.uppercase(), fontSize = 12.sp, letterSpacing = 1.sp, color = p.ac, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(30, 35, 40).forEach { pct ->
                            FilterChip(
                                selected = deloadFactorPct == pct,
                                onClick = { deloadFactorPct = pct },
                                label = { Text("-$pct%", fontSize = 12.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = p.ac.copy(alpha = 0.15f),
                                    selectedLabelColor = p.ac
                                ),
                                shape = RoundedCornerShape(8.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    HorizontalDivider(color = p.ts.copy(alpha = 0.1f))
                    Spacer(Modifier.height(8.dp))

                    if (deloadReductions.isEmpty()) {
                        Text(strings.noDataYet, color = p.ts, fontSize = 13.sp)
                    } else {
                        Text(
                            "${strings.mostTrained}: ${deloadReductions.size} ${strings.exercises}",
                            fontSize = 12.sp,
                            color = p.ts,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(Modifier.height(6.dp))
                        LazyColumn(modifier = Modifier.heightIn(max = 280.dp)) {
                            items(deloadReductions) { reduction ->
                                AppGlassCard(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                    p = p,
                                    cornerRadius = 10.dp,
                                    contentPadding = PaddingValues(12.dp)
                                ) {
                                    Column {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(reduction.exerciseName, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = p.tp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                            if (reduction.isCompound) {
                                                Surface(
                                                    shape = RoundedCornerShape(4.dp),
                                                    color = RecoveryOrange.copy(alpha = 0.15f)
                                                ) {
                                                    Text(strings.deloadCompound, fontSize = 12.sp, color = RecoveryOrange, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                                }
                                            }
                                        }
                                        Spacer(Modifier.height(6.dp))
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Column {
                                                Text(strings.deloadNormalValue, fontSize = 12.sp, color = p.ts)
                                                Text("${String.format(Locale.getDefault(), "%.1f", reduction.originalWeight)} kg x ${reduction.originalSets}", fontSize = 12.sp, color = p.ts, fontFamily = JetBrainsMono)
                                            }
                                            Icon(Icons.Default.ArrowForward, contentDescription = null, tint = p.ac, modifier = Modifier.size(16.dp).align(Alignment.CenterVertically))
                                            Column(horizontalAlignment = Alignment.End) {
                                                Text(strings.deloadNewValue, fontSize = 12.sp, color = RecoveryGreen)
                                                Text("${String.format(Locale.getDefault(), "%.1f", reduction.newWeight)} kg x ${reduction.newSets}", fontSize = 12.sp, color = RecoveryGreen, fontWeight = FontWeight.Bold, fontFamily = JetBrainsMono)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        scope.launch {
                            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                                val db = AppDatabase.getDatabase(context)
                                val repo = AntrenamentRepository(db)
                                val prefs = PreferencesManager(context, UserProfileManager(context))
                                val reason = repo.getDeloadReason(deloadTrigger)
                                // reductionFactor is the retained fraction (e.g. -30% -> 0.70)
                                val factor = 1.0 - deloadFactorPct / 100.0
                                repo.startDeload(userId, reason, factor, deloadDurationWeeks)
                                val now = System.currentTimeMillis()
                                prefs.apply {
                                    setDeloadActive(true)
                                    setDeloadStartDate(now)
                                    setDeloadEndDate(now + deloadDurationWeeks * 7L * 24 * 60 * 60 * 1000)
                                    setDeloadReason(reason)
                                    setLastDeloadTimestamp(now)
                                    setDeloadReductionFactor(factor.toFloat())
                                }
                                activeDeload = repo.getActiveDeload(userId)
                                deloadHistory = repo.getDeloadHistory(userId)
                                deloadTrigger = null
                                weeklyVolumes = repo.getWeeklyVolumeComparison(userId)
                            }
                        }
                        showDeloadSetup = false
                    },
                    modifier = Modifier.background(buttonBg(isDark), RoundedCornerShape(10.dp)),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, contentColor = buttonText(isDark)),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(strings.startDeload, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeloadSetup = false }) {
                    Text(strings.cancel, color = p.ac)
                }
            }
        )
    }

    if (showScheduleDialog) {
        val editing = editingRestDay
        var selectedType by remember { mutableStateOf(editing?.type ?: "rest") }
        var notes by remember { mutableStateOf(editing?.notes ?: "") }
        val initialDate = editing?.date ?: System.currentTimeMillis()
        val dateState = rememberDatePickerState(initialSelectedDateMillis = localToUtcMillis(initialDate))

        val dialogContainer = p.card
        val dialogText = p.tp

        BasicAlertDialog(
            onDismissRequest = { showScheduleDialog = false; editingRestDay = null },
            content = {
                Surface(
                    modifier = Modifier.widthIn(min = 340.dp),
                    shape = AlertDialogDefaults.shape,
                    color = dialogContainer,
                    tonalElevation = 0.dp
                ) {
                    Column(modifier = Modifier.padding(24.dp)) {
                        Text(
                            if (editing != null) strings.editRestDay else strings.tapToSchedule,
                            fontWeight = FontWeight.Bold,
                            color = dialogText
                        )
                        Spacer(Modifier.height(16.dp))
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            val types = remember(strings) { listOf("rest" to strings.recovery, "deload" to strings.deloadWeek, "stretching" to strings.stretching) }
                            types.forEach { (type, label) ->
                                FilterChip(
                                    selected = selectedType == type,
                                    onClick = { selectedType = type },
                                    label = { Text(label, fontSize = 12.sp, color = if (selectedType == type) p.ac else dialogText) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        containerColor = Color.Transparent,
                                        selectedContainerColor = p.ac.copy(alpha = 0.15f),
                                        labelColor = dialogText,
                                        selectedLabelColor = p.ac,
                                        disabledLabelColor = dialogText,
                                        disabledContainerColor = Color.Transparent
                                    ),
                                    shape = RoundedCornerShape(8.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = notes,
                            onValueChange = { notes = it },
                            placeholder = { Text(strings.notes, color = p.ts.copy(alpha = 0.5f)) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = p.ac,
                                unfocusedBorderColor = p.ts.copy(alpha = 0.3f),
                                cursorColor = p.ac,
                                focusedTextColor = dialogText,
                                unfocusedTextColor = dialogText
                            ),
                            shape = RoundedCornerShape(10.dp)
                        )
                        Spacer(Modifier.height(12.dp))
                        DatePicker(
                            state = dateState,
                            colors = DatePickerDefaults.colors(
                                containerColor = Color.Transparent,
                                titleContentColor = dialogText,
                                headlineContentColor = dialogText,
                                weekdayContentColor = p.ts,
                                subheadContentColor = p.ts,
                                yearContentColor = dialogText,
                                currentYearContentColor = p.ac,
                                selectedYearContainerColor = p.ac,
                                selectedYearContentColor = Color.White,
                                dayContentColor = dialogText,
                                disabledDayContentColor = p.ts.copy(alpha = 0.3f),
                                selectedDayContainerColor = p.ac,
                                selectedDayContentColor = Color.White,
                                todayContentColor = p.ac,
                                todayDateBorderColor = p.ac
                            )
                        )
                        Spacer(Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(onClick = { showScheduleDialog = false; editingRestDay = null }) {
                                Text(strings.cancel, color = p.ac)
                            }
                            Spacer(Modifier.width(8.dp))
                            TextButton(onClick = {
                                val utc = dateState.selectedDateMillis ?: localToUtcMillis(initialDate)
                                val date = utcToLocalMillis(utc)
                                scope.launch {
                                    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                                        val db = AppDatabase.getDatabase(context)
                                        val prefs = PreferencesManager(context, UserProfileManager(context))
                                        val syncRepo = SyncRepository(db, NetworkClient.api, prefs)
                                        if (editing != null) {
                                            val updated = editing.copy(
                                                date = date,
                                                type = selectedType,
                                                notes = notes.trim(),
                                                updatedAt = System.currentTimeMillis()
                                            )
                                            db.restDayDao().update(updated)
                                        } else {
                                            val restDay = RestDayEntity(
                                                userId = userId,
                                                date = date,
                                                type = selectedType,
                                                notes = notes.trim(),
                                                activities = stretchingExercises.filter { it.category == selectedType || selectedType == "rest" }
                                                    .joinToString(",") { it.name },
                                                updatedAt = System.currentTimeMillis()
                                            )
                                            syncRepo.saveRestDay(restDay)
                                        }
                                        restDays = db.restDayDao().getAllForUser(userId)
                                        nextRestDay = db.restDayDao().getNextRestDay(userId, System.currentTimeMillis())
                                    }
                                }
                                showScheduleDialog = false
                                editingRestDay = null
                            }) {
                                Text(if (editing != null) strings.save else strings.confirm, color = p.ac)
                            }
                        }
                    }
                }
            }
        )
    }

    Scaffold(
        containerColor = Color.Transparent
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            InPageTopActions(onBack = handleRestBack, onMenuClick = onMenuClick)
            Box(modifier = Modifier.fillMaxWidth().weight(1f)) {
        when (restView) {
            RestHubView.HUB -> RestHubContent(
                p = p,
                strings = strings,
                userId = userId,
                tiredCount = tiredCount,
                avgRecoveryPct = avgRecoveryPct,
                deloadActive = activeDeload != null,
                nextRestDay = nextRestDay?.date,
                modifier = Modifier.padding(paddingValues),
                onOpen = { restView = it }
            )
            RestHubView.BREATHE -> RestBreatheScreen(
                isDark = isDark,
                strings = strings,
                userId = userId,
                modifier = Modifier.padding(paddingValues)
            )
            RestHubView.YOGA -> RestSessionScreen(
                isDark = isDark,
                strings = strings,
                userId = userId,
                session = RestSessions.yoga(strings),
                onBack = { restView = RestHubView.HUB },
                modifier = Modifier.padding(paddingValues)
            )
            RestHubView.STRETCH -> RestSessionScreen(
                isDark = isDark,
                strings = strings,
                userId = userId,
                session = RestSessions.stretch(strings),
                onBack = { restView = RestHubView.HUB },
                modifier = Modifier.padding(paddingValues)
            )
            RestHubView.SLEEP -> RestSleepScreen(
                isDark = isDark,
                strings = strings,
                userId = userId,
                modifier = Modifier.padding(paddingValues)
            )
            RestHubView.PLAN -> LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = AppConstants.BOTTOM_NAV_PADDING),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(strings.restDaysSubtitle, color = p.ts, fontSize = 13.sp)
            }

            // ── Recovery Status card ────────────────────────────────
            item {
                val tiredMuscles = getMusclesNeedingRest()
                val isDeloadActive = activeDeload != null
                val shouldDeload = deloadTrigger != null && autoDeloadEnabled

                AppGlassCard(
                    modifier = Modifier.fillMaxWidth().animateContentSize(),
                    p = p,
                    cornerRadius = 18.dp,
                    contentPadding = PaddingValues(18.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(strings.recoveryInfo.uppercase(), fontSize = 12.sp, letterSpacing = 2.sp, color = p.ac, fontWeight = FontWeight.Bold)
                            if (isDeloadActive) {
                                Surface(shape = RoundedCornerShape(4.dp), color = RecoveryOrange.copy(alpha = 0.15f)) {
                                    Text(strings.deloadActive, fontSize = 12.sp, color = RecoveryOrange, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                                }
                            }
                        }
                        Spacer(Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .background(
                                        when {
                                            isDeloadActive -> RecoveryOrange.copy(alpha = 0.12f)
                                            shouldDeload -> RecoveryYellow.copy(alpha = 0.12f)
                                            tiredCount >= 5 -> RecoveryRed.copy(alpha = 0.12f)
                                            tiredCount >= 3 -> RecoveryOrange.copy(alpha = 0.12f)
                                            tiredCount >= 1 -> RecoveryYellow.copy(alpha = 0.12f)
                                            else -> RecoveryGreen.copy(alpha = 0.12f)
                                        }
                                    , RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    when {
                                        isDeloadActive -> Icons.Default.Warning
                                        shouldDeload -> Icons.Default.Info
                                        tiredCount >= 5 -> Icons.Default.Warning
                                        tiredCount >= 3 -> Icons.Default.Info
                                        tiredCount >= 1 -> Icons.Default.Lightbulb
                                        else -> Icons.Default.CheckCircle
                                    },
                                    contentDescription = null,
                                    tint = when {
                                        isDeloadActive -> RecoveryOrange
                                        shouldDeload -> RecoveryYellow
                                        tiredCount >= 5 -> RecoveryRed
                                        tiredCount >= 3 -> RecoveryOrange
                                        tiredCount >= 1 -> RecoveryYellow
                                        else -> RecoveryGreen
                                    },
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    when {
                                        isDeloadActive -> strings.deloadActive
                                        shouldDeload -> strings.timeForDeload
                                        tiredCount >= 5 -> "${strings.muscleNeedsRest} ($tiredCount ${strings.musclesTiredCount})"
                                        tiredCount >= 3 -> "${strings.activeRecovery} — $tiredCount ${strings.musclesTiredCount}"
                                        tiredCount >= 1 -> strings.activeRecovery
                                        else -> strings.allGood
                                    },
                                    fontSize = 13.sp,
                                    color = p.tp,
                                    fontWeight = FontWeight.Medium
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    when {
                                        isDeloadActive -> deloadDayLabel(strings, activeDeload!!)
                                        shouldDeload -> "${strings.timeForDeload} — ${strings.weeksSinceLastDeload}: $weeksSinceDeload"
                                        tiredCount >= 5 -> "${strings.muscleNeedsRest} — ${strings.weeksSinceLastDeload}: $weeksSinceDeload"
                                        tiredCount >= 3 -> "${strings.activeRecovery} — ${strings.weeksSinceLastDeload}: $weeksSinceDeload"
                                        else -> "${strings.allGood} — ${strings.avgRecovery}: $avgRecoveryPct%"
                                    },
                                    fontSize = 12.sp,
                                    color = p.ts
                                )
                            }
                        }

                        // Volume comparison while deload is active
                        if (isDeloadActive && weeklyVolumes != null) {
                            Spacer(Modifier.height(10.dp))
                            HorizontalDivider(color = p.ts.copy(alpha = 0.1f))
                            Spacer(Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                val (thisWeek, lastWeek) = weeklyVolumes!!
                                val dropPct = if (lastWeek > 0) {
                                    ((1.0 - thisWeek / lastWeek) * 100).toInt().coerceIn(0, 100)
                                } else 0
                                Column {
                                    Text(strings.volumeLabel.uppercase(), fontSize = 12.sp, letterSpacing = 1.sp, color = p.ts, fontWeight = FontWeight.SemiBold)
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        "${strings.thisWeek}: ${String.format(Locale.getDefault(), "%.0f", thisWeek)} kg  ·  ${strings.lastWeekLabel}: ${String.format(Locale.getDefault(), "%.0f", lastWeek)} kg",
                                        fontSize = 12.sp,
                                        color = p.tp
                                    )
                                }
                                if (lastWeek > 0) {
                                    Surface(shape = RoundedCornerShape(4.dp), color = RecoveryGreen.copy(alpha = 0.12f)) {
                                        Text(
                                            "-$dropPct%",
                                            fontSize = 12.sp,
                                            color = RecoveryGreen,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }

                        if (tiredMuscles.isNotEmpty()) {
                            Spacer(Modifier.height(12.dp))
                            Text(strings.muscleNeedsRest.uppercase(), fontSize = 12.sp, letterSpacing = 1.sp, color = p.ts, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.height(6.dp))
                            tiredMuscles.take(6).forEach { (muscle, level) ->
                                val recoveryPct = ((1.0 - level) * 100).toInt().coerceIn(0, 100)
                                val color = getRecoveryColor(level)
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        LanguageManager.translateMuscleGroup(muscle, strings),
                                        fontSize = 12.sp,
                                        color = p.tp,
                                        modifier = Modifier.width(90.dp)
                                    )
                                    Box(
                                        modifier = Modifier.weight(1f).height(6.dp).background(RecoveryTrack, RoundedCornerShape(3.dp))
                                    ) {
                                        Box(
                                            modifier = Modifier.fillMaxHeight().fillMaxWidth(fraction = level.toFloat().coerceIn(0f, 1f)).background(color, RoundedCornerShape(3.dp))
                                        )
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    Text("$recoveryPct%", fontSize = 12.sp, color = color, fontWeight = FontWeight.Bold, modifier = Modifier.width(36.dp), textAlign = TextAlign.End)
                                }
                            }
                        }
                    }
                }
            }

            // ── Deload Settings card ────────────────────────────────
            item {
                val isDeloadActive = activeDeload != null
                AppGlassCard(
                    modifier = Modifier.fillMaxWidth().animateContentSize(),
                    p = p,
                    cornerRadius = 18.dp,
                    contentPadding = PaddingValues(18.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(strings.deloadInfo.uppercase(), fontSize = 12.sp, letterSpacing = 2.sp, color = p.ac, fontWeight = FontWeight.Bold)
                            TextButton(onClick = { showWhyDeload = true }) {
                                Text("? ${strings.deloadWhyTitle}", fontSize = 12.sp, color = p.ac, fontWeight = FontWeight.Bold)
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(strings.autoDeloadEnabled, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = p.tp)
                                Text("${strings.deloadInterval}: $deloadIntervalWeeks ${strings.weeks}", fontSize = 12.sp, color = p.ts, fontFamily = JetBrainsMono)
                            }
                            Switch(
                                checked = autoDeloadEnabled,
                                onCheckedChange = { enabled ->
                                    autoDeloadEnabled = enabled
                                    scope.launch {
                                        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                                            PreferencesManager(context, UserProfileManager(context)).setAutoDeloadEnabled(enabled)
                                        }
                                    }
                                },
                                colors = SwitchDefaults.colors(checkedTrackColor = p.ac)
                            )
                        }

                        if (autoDeloadEnabled) {
                            Spacer(Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(3, 4, 5, 6).forEach { weeks ->
                                    FilterChip(
                                        selected = deloadIntervalWeeks == weeks,
                                        onClick = {
                                            deloadIntervalWeeks = weeks
                                            scope.launch {
                                                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                                                    PreferencesManager(context, UserProfileManager(context)).setDeloadIntervalWeeks(weeks)
                                                    val db = AppDatabase.getDatabase(context)
                                                    deloadTrigger = AntrenamentRepository(db).shouldTriggerDeload(userId, weeks)
                                                }
                                            }
                                        },
                                        label = { Text("${weeks}w", fontSize = 12.sp, fontFamily = JetBrainsMono) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = p.ac.copy(alpha = 0.15f),
                                            selectedLabelColor = p.ac
                                        ),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                }
                            }
                        }

                        if (autoDeloadEnabled && activeDeload == null && deloadIntervalWeeks > 0) {
                            Spacer(Modifier.height(12.dp))
                            val progress = (weeksSinceDeload.toFloat() / deloadIntervalWeeks.toFloat()).coerceIn(0f, 1f)
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        "$weeksSinceDeload / $deloadIntervalWeeks ${strings.weeks}",
                                        fontSize = 12.sp,
                                        color = p.ts,
                                        fontWeight = FontWeight.Medium,
                                        fontFamily = JetBrainsMono
                                    )
                                    Text(
                                        "${(progress * 100).toInt()}%",
                                        fontSize = 12.sp,
                                        color = if (progress >= 1f) RecoveryRed else p.ac,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = JetBrainsMono
                                    )
                                }
                                Spacer(Modifier.height(6.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .background(RecoveryTrack, RoundedCornerShape(3.dp))
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxHeight()
                                            .fillMaxWidth(fraction = progress)
                                            .background(if (progress >= 1f) RecoveryRed else p.ac, RoundedCornerShape(3.dp))
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(12.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (activeDeload == null) {
                                Button(
                                    onClick = {
                                        scope.launch {
                                            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                                                val db = AppDatabase.getDatabase(context)
                                                deloadReductions = AntrenamentRepository(db).getDeloadPreview(userId)
                                            }
                                            showDeloadSetup = true
                                        }
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .background(buttonBg(isDark), RoundedCornerShape(10.dp)),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, contentColor = buttonText(isDark)),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(strings.startDeload, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                            if (activeDeload != null) {
                                Button(
                                    onClick = {
                                        scope.launch {
                                            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {                                val db = AppDatabase.getDatabase(context)
                                val repo = AntrenamentRepository(db)
                                repo.endDeload(activeDeload!!.id)
                                activeDeload = null
                                weeklyVolumes = null
                                deloadHistory = repo.getDeloadHistory(userId)
                                weeksSinceDeload = repo.weeksSinceLastDeload(userId)
                                deloadTrigger = repo.shouldTriggerDeload(userId, deloadIntervalWeeks)
                                PreferencesManager(context, UserProfileManager(context)).apply {
                                    setDeloadActive(false)
                                    setDeloadStartDate(0L)
                                    setDeloadEndDate(0L)
                                    setDeloadReason("")
                                }
                                            }
                                        }
                                    },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = RecoveryGreen),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(strings.endDeload, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }
            }

            // Next Rest Day Card
            item {
                AppGlassCard(
                    modifier = Modifier.fillMaxWidth().clickable { editingRestDay = null; showScheduleDialog = true },
                    p = p,
                    cornerRadius = 18.dp,
                    contentPadding = PaddingValues(18.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(strings.nextRestDay.uppercase(), fontSize = 12.sp, letterSpacing = 2.sp, color = p.ac, fontWeight = FontWeight.Bold)
                            IconButton(onClick = { editingRestDay = null; showScheduleDialog = true }) {
                                Icon(Icons.Default.Add, contentDescription = strings.add, tint = p.ac)
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        if (nextRestDay != null) {
                            val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier.size(44.dp).background(p.ac.copy(alpha = 0.12f), RoundedCornerShape(12.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Event, contentDescription = null, tint = p.ac, modifier = Modifier.size(22.dp))
                                }
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(sdf.format(Date(nextRestDay!!.date)), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = p.tp)
                                    Text(nextRestDay!!.type.replaceFirstChar { it.uppercase() }, fontSize = 12.sp, color = p.ts)
                                }
                            }
                        } else {
                            AppGlassCard(
                                modifier = Modifier.fillMaxWidth().clickable { editingRestDay = null; showScheduleDialog = true },
                                p = p,
                                cornerRadius = 12.dp
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = null, tint = p.ac, modifier = Modifier.size(20.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(strings.tapToSchedule, color = p.ac, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                }
                            }
                        }
                    }
                }
            }

            // Deload History
            item {
                Spacer(Modifier.height(4.dp))
                Text(strings.deloadHistory.uppercase(), fontSize = 12.sp, letterSpacing = 2.sp, color = p.ac, fontWeight = FontWeight.Bold)
            }
            if (deloadHistory.isEmpty()) {
                item {
                    AppGlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        p = p,
                        cornerRadius = 14.dp
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Default.History, contentDescription = null, tint = p.ts.copy(alpha = 0.5f), modifier = Modifier.size(26.dp))
                            Spacer(Modifier.height(8.dp))
                            Text(strings.deloadNoHistory, fontSize = 12.sp, color = p.ts, textAlign = TextAlign.Center, lineHeight = 17.sp)
                        }
                    }
                }
            } else {
                items(deloadHistory.take(5)) { deload ->
                    val sdf = SimpleDateFormat("dd MMM", Locale.getDefault())
                    AppGlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        p = p,
                        cornerRadius = 14.dp
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier.size(36.dp).background(
                                    if (deload.completed) RecoveryGreen.copy(alpha = 0.12f) else RecoveryOrange.copy(alpha = 0.12f)
                                , RoundedCornerShape(10.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    if (deload.completed) Icons.Default.CheckCircle else Icons.Default.Pending,
                                    contentDescription = null,
                                    tint = if (deload.completed) RecoveryGreen else RecoveryOrange,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "${sdf.format(Date(deload.startDate))} - ${sdf.format(Date(deload.endDate))}",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = p.tp
                                )
                                Text(
                                    translateDeloadReason(deload.reason, strings),
                                    fontSize = 12.sp,
                                    color = p.ts,
                                    maxLines = 1
                                )
                            }
                            Text(
                                "${((1.0 - deload.reductionFactor) * 100).toInt()}%",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = RecoveryOrange
                            )
                        }
                    }
                }
            }

            // Upcoming Rest Days
            if (restDays.isNotEmpty()) {
                item {
                    Spacer(Modifier.height(4.dp))
                    Text(strings.recoverySchedule.uppercase(), fontSize = 12.sp, letterSpacing = 2.sp, color = p.ac, fontWeight = FontWeight.Bold)
                }
                items(restDays.take(10)) { restDay ->
                    var showDeleteConfirm by remember { mutableStateOf(false) }
                    val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                    val isCompleted = restDay.completed

                    AppGlassCard(
                        modifier = Modifier.fillMaxWidth().clickable { editingRestDay = restDay; showScheduleDialog = true },
                        p = p,
                        cornerRadius = 14.dp
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = isCompleted,
                                onCheckedChange = { checked ->
                                    scope.launch {
                                        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                                            val db = AppDatabase.getDatabase(context)
                                            if (checked) db.restDayDao().markCompleted(restDay.id)
                                            else db.restDayDao().markUncompleted(restDay.id)
                                            restDays = db.restDayDao().getAllForUser(userId)
                                            nextRestDay = db.restDayDao().getNextRestDay(userId, System.currentTimeMillis())
                                        }
                                    }
                                },
                                colors = CheckboxDefaults.colors(checkedColor = p.ac)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(sdf.format(Date(restDay.date)), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = if (isCompleted) p.ts else p.tp)
                                Text(restDay.type.replaceFirstChar { it.uppercase() }, fontSize = 12.sp, color = if (isCompleted) p.ts.copy(alpha = 0.6f) else p.ts)
                                if (restDay.notes.isNotBlank()) {
                                    Text(restDay.notes, fontSize = 12.sp, color = p.ts.copy(alpha = 0.7f))
                                }
                            }
                            IconButton(onClick = { editingRestDay = restDay; showScheduleDialog = true }) {
                                Icon(Icons.Default.Edit, contentDescription = strings.editRestDay, tint = p.ac.copy(alpha = 0.8f), modifier = Modifier.size(18.dp))
                            }
                            IconButton(onClick = { showDeleteConfirm = true }) {
                                Icon(Icons.Default.Delete, contentDescription = strings.delete, tint = RecoveryRed.copy(alpha = 0.7f), modifier = Modifier.size(18.dp))
                            }
                        }
                    }

                    if (showDeleteConfirm) {
                        AlertDialog(
                            onDismissRequest = { showDeleteConfirm = false },
        containerColor = Color.Transparent,
                            titleContentColor = p.tp,
                            title = { Text(strings.delete, fontWeight = FontWeight.Bold) },
                            confirmButton = {
                                Button(
                                    onClick = {
                                        scope.launch {
                                            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                                                val db = AppDatabase.getDatabase(context)
                                                db.restDayDao().deleteById(restDay.id)
                                                restDays = db.restDayDao().getAllForUser(userId)
                                                nextRestDay = db.restDayDao().getNextRestDay(userId, System.currentTimeMillis())
                                            }
                                        }
                                        showDeleteConfirm = false
                                    },
                                    modifier = Modifier.background(buttonBg(isDark), RoundedCornerShape(10.dp)),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, contentColor = buttonText(isDark)),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(strings.delete, color = buttonText(isDark))
                                }
                            },
                            dismissButton = {
                                TextButton(onClick = { showDeleteConfirm = false }) {
                                    Text(strings.cancel, color = p.ac)
                                }
                            }
                        )
                    }
                }
            }

            item { Spacer(Modifier.height(20.dp)) }
            }
            }
        }
    }
}
}

/** "Day X of Y" label for the active deload, capped to its total duration. */
private fun deloadDayLabel(strings: Strings, deload: DeloadWeekEntity): String {
    val totalDays = ((deload.endDate - deload.startDate) / (24L * 60 * 60 * 1000)).toInt().coerceAtLeast(1)
    val elapsed = System.currentTimeMillis() - deload.startDate
    val day = (elapsed / (24L * 60 * 60 * 1000)).toInt().coerceIn(0, totalDays - 1) + 1
    return String.format(Locale.getDefault(), strings.deloadDayOf, day, totalDays)
}
