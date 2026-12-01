package com.example.kinetic

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.*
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.IntOffset
import com.example.kinetic.ui.theme.*
import com.example.kinetic.ui.theme.AppPalette
import com.example.kinetic.ui.theme.appPalette
import com.example.kinetic.ui.theme.JetBrainsMono
import com.example.kinetic.ui.components.AppGlassCard
import com.example.kinetic.ui.components.AppSectionLabel
import com.example.kinetic.ui.components.MicroLabel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.cos
import kotlin.math.sin

private val GoldPR = GoldStat

// ── Modele ──────────────────────────────────────────────────
private data class ChartData(
    val values: List<Double>,
    val labels: List<String>,
    val label: String,
    val unit: String,
    val delta: String,
    val hasData: Boolean = values.any { it > 0 }
)

private data class MuscleVolumeUi(
    val name: String,
    val kg: Int,
    val pct: Float,
    val color: Color,
    val iconRes: Int
)

private data class PersonalBestUi(
    val name: String,
    val weight: String,
    val reps: String,
    val date: String,
    val isNew: Boolean
)

// Lățimi fixe pentru coloanele tabelului de exerciții — antet și rânduri împart aceleași valori.
private val SetsColWidth = 40.dp
private val BestColWidth = 62.dp
private val VolumeColWidth = 68.dp

private data class WeeklyGoalUi(
    val name: String,
    val pct: Int,
    val current: String,
    val target: String,
    val color: Color
)

// ── Screen ──────────────────────────────────────────────────
@Composable
fun StatsScreen(
    isDark: Boolean,
    isLbs: Boolean,
    strings: Strings,
    weeklyTopExercise: String?,
    weekVolume: Double = 0.0,
    weekWorkoutCount: Int = 0,
    weeklyTotalKg: Double,
    paddingValues: PaddingValues = PaddingValues(0.dp),
    userId: String,
    currentStreak: Int = 0,
    bestStreak: Int = 0,
    badgeCount: Int = 0,
    recentBadges: List<BadgeEntity> = emptyList(),
    allExerciseNames: List<String> = emptyList(),
    trainedDays: Int = 0
) {
    val context = LocalContext.current
    val palette = appPalette(isDark)
    val textPrimary = palette.tp
    val textSecondary = palette.ts
    val textTertiary = palette.tt
    val cardBg = palette.cr
    val cardBorder = palette.bd
    val accent = palette.ac
    val dividerBg = palette.bd

    var selectedPeriod by remember { mutableIntStateOf(0) }
    var chartData by remember { mutableStateOf<Map<Int, ChartData>>(emptyMap()) }
    var selectedExercise by remember { mutableStateOf<String?>(null) }
    var showExerciseDropdown by remember { mutableStateOf(false) }
    var historyExercise by remember { mutableStateOf<String?>(null) }

    var allWorkouts by remember { mutableStateOf<List<AntrenamentEntity>>(emptyList()) }
    var allExercisesList by remember { mutableStateOf<List<ExercitiuEntity>>(emptyList()) }
    // Crește după o ștergere din istoric: reîncarcă datele, ca tabelele și volumele
    // din spate să nu rămână umflate.
    var dataVersion by remember { mutableIntStateOf(0) }

    LaunchedEffect(userId, dataVersion) {
        withContext(Dispatchers.IO) {
            try {
                val db = AppDatabase.getDatabase(context)
                val workouts = db.antrenamentDao().getAllForUser(userId)
                val exList = mutableListOf<ExercitiuEntity>()
                for (w in workouts) {
                    exList.addAll(db.exercitiuDao().getForAntrenament(w.id))
                }
                allWorkouts = workouts
                allExercisesList = exList
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    val muscleData = remember(allWorkouts, allExercisesList) { computeMuscleGroupAnalytics(allWorkouts, allExercisesList) }
    // Seturile din perioada selectată (7D / 30D / ALL) — exercițiile și PBS respectă tab-urile din header.
    val periodExerciseSets = remember(allExercisesList, allWorkouts, selectedPeriod) {
        val days = when (selectedPeriod) { 0 -> 7; 1 -> 30; else -> 0 }
        if (days == 0) allExercisesList else {
            val cutoff = Calendar.getInstance().timeInMillis - days * 24L * 60 * 60 * 1000
            val recentIds = allWorkouts.filter { it.data >= cutoff }.mapTo(HashSet()) { it.id }
            allExercisesList.filter { it.antrenamentId in recentIds }
        }
    }
    val exerciseDetails = remember(periodExerciseSets, allWorkouts) { computeExerciseDetails(periodExerciseSets, allWorkouts) }
    val personalBests = remember(periodExerciseSets, allWorkouts) { computePersonalBests(periodExerciseSets, allWorkouts) }
    val totalMinutes = allWorkouts.sumOf { it.durationMs } / 60000.0
    val longestMinutes = allWorkouts.maxOfOrNull { it.durationMs }?.div(60000.0) ?: 0.0
    val avgMinutes = if (allWorkouts.isNotEmpty()) totalMinutes / allWorkouts.size else 0.0
    val activeDays30 = remember(allWorkouts) {
        val cutoff = Calendar.getInstance().timeInMillis - 30L * 24 * 60 * 60 * 1000
        allWorkouts.mapNotNull { w ->
            if (w.data >= cutoff) {
                val c = Calendar.getInstance().apply { timeInMillis = w.data }
                "${c.get(Calendar.YEAR)}-${c.get(Calendar.DAY_OF_YEAR)}"
            } else null
        }.toSet().size
    }

    LaunchedEffect(selectedExercise) {
        withContext(Dispatchers.IO) {
            try {
                val db = AppDatabase.getDatabase(context)
                val cal = Calendar.getInstance()
                val now = cal.timeInMillis
                val result = mutableMapOf<Int, ChartData>()
                for (periodIdx in 0..2) {
                    val days = when (periodIdx) { 0 -> 7; 1 -> 30; else -> 90 }
                    cal.timeInMillis = now
                    cal.add(Calendar.DAY_OF_YEAR, -days)
                    val startTime = cal.timeInMillis
                    val periodWorkouts = if (selectedExercise != null) {
                        db.exercitiuDao().getWorkoutsWithExercise(userId, selectedExercise!!, startTime, now)
                    } else {
                        db.antrenamentDao().getWorkoutsInPeriod(userId, startTime, now)
                    }
                    val workoutIds = periodWorkouts.map { it.id }
                    val setCountMap = if (workoutIds.isNotEmpty()) {
                        db.exercitiuDao().getSetCountsForWorkouts(workoutIds).associate { it.antrenamentId to it.cnt }
                    } else emptyMap()
                    val appLang = LanguageManager.getLanguage().ifEmpty { "en" }
                    val dateFmt = if (days <= 7) SimpleDateFormat("EEE", Locale(appLang))
                        else SimpleDateFormat("dd", Locale(appLang))
                    val volumeValues = mutableListOf<Double>()
                    val volumeLabels = mutableListOf<String>()

                    if (days <= 7) {
                        for (i in 0 until 7) {
                            val dayCal = Calendar.getInstance().apply {
                                timeInMillis = now
                                add(Calendar.DAY_OF_YEAR, -(6 - i))
                            }
                            val dayWorkouts = periodWorkouts.filter {
                                val wc = Calendar.getInstance().apply { timeInMillis = it.data }
                                wc.get(Calendar.DAY_OF_YEAR) == dayCal.get(Calendar.DAY_OF_YEAR) &&
                                        wc.get(Calendar.YEAR) == dayCal.get(Calendar.YEAR)
                            }
                            volumeValues.add(dayWorkouts.sumOf { it.totalWeight })
                            volumeLabels.add(dateFmt.format(dayCal.time).take(3))
                        }
                    } else if (days <= 30) {
                        val weeks = (days / 7) + 1
                        for (w in 0 until weeks) {
                            val weekStartCal = Calendar.getInstance().apply {
                                timeInMillis = now
                                add(Calendar.DAY_OF_YEAR, -((weeks - 1 - w) * 7))
                            }
                            val weekEndCal = Calendar.getInstance().apply {
                                timeInMillis = weekStartCal.timeInMillis
                                add(Calendar.DAY_OF_YEAR, 7)
                            }
                            val weekWorkouts = periodWorkouts.filter { it.data >= weekStartCal.timeInMillis && it.data < weekEndCal.timeInMillis }
                            volumeValues.add(weekWorkouts.sumOf { it.totalWeight })
                            volumeLabels.add("S${w + 1}")
                        }
                    } else {
                        val months = 3
                        for (m in 0 until months) {
                            val monthCal = Calendar.getInstance().apply {
                                timeInMillis = now
                                add(Calendar.MONTH, -(months - 1 - m))
                            }
                            val mStart = Calendar.getInstance().apply {
                                timeInMillis = monthCal.timeInMillis
                                set(Calendar.DAY_OF_MONTH, 1)
                                set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
                                set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
                            }
                            val mEnd = Calendar.getInstance().apply {
                                timeInMillis = mStart.timeInMillis
                                add(Calendar.MONTH, 1)
                            }
                            val monthWorkouts = periodWorkouts.filter { it.data >= mStart.timeInMillis && it.data < mEnd.timeInMillis }
                            volumeValues.add(monthWorkouts.sumOf { it.totalWeight })
                            val monthFmt = SimpleDateFormat("MMM", Locale(appLang))
                            volumeLabels.add(monthFmt.format(mStart.time).take(3))
                        }
                    }

                    fun computeDelta(values: List<Double>): String {
                        if (values.size < 2) return ""
                        val prev = values[values.size - 2]
                        val curr = values.last()
                        if (prev == 0.0 && curr == 0.0) return ""
                        if (prev == 0.0 && curr > 0.0) return strings.statsNew
                        val pct = ((curr - prev) / prev * 100).toInt()
                        return if (pct >= 0) "+$pct% ${strings.vsPrevious}" else "$pct% ${strings.vsPrevious}"
                    }

                    result[periodIdx] = ChartData(
                        volumeValues, volumeLabels, strings.volume, if (isLbs) "lbs" else "kg",
                        computeDelta(volumeValues)
                    )
                }
                chartData = result
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    val periods = listOf("7D", "30D", "ALL")

    // Radar from real muscle data (top 8)
    val radarGroups = muscleData.take(8)
    // Culori distincte per axă: fără ele nu se poate citi care nod e ce grupă.
    val radarColors = listOf(
        accent, palette.bl, palette.pu, palette.am, palette.rs, InfoCyan, InfoOrange, InfoTeal, InfoPink
    )

    // Weekly goals — unified with dashboard data
    val goals = listOf(
        WeeklyGoalUi(strings.workoutsLabel, ((weekWorkoutCount.toFloat() / 5f) * 100).toInt().coerceIn(0, 100), "$weekWorkoutCount ${strings.sessions}", "5", accent),
        WeeklyGoalUi(strings.volumeLabel, ((weekVolume / 5000.0) * 100).toInt().coerceIn(0, 100), "${formatKg(weekVolume)} kg", "5,000 kg", palette.tp),
        WeeklyGoalUi(strings.currentStreakLabel, ((currentStreak.toFloat() / maxOf(bestStreak, 7)) * 100).toInt().coerceIn(0, 100), "$currentStreak ${strings.days}", "${maxOf(bestStreak, 7)} ${strings.days}", palette.tp)
    )

    // Volume-by-muscle UI list from real data
    val muscleUi = muscleData.take(9).mapIndexed { idx, md ->
        MuscleVolumeUi(
            name = LanguageManager.translateMuscleGroup(md.group, strings),
            kg = md.volume.toInt(),
            pct = (md.percentage / 100.0).toFloat().coerceIn(0f, 1f),
            // 4. O singură nuanță, opacitate descrescătoare pe rang — nu o culoare per mușchi.
            color = textPrimary.copy(alpha = (1f - idx * 0.09f).coerceAtLeast(0.4f)),
            iconRes = muscleIconRes(md.group)
        )
    }

    // Personal bests UI
    val pbUi = personalBests.map { pb ->
        PersonalBestUi(
            name = pb.exerciseName,
            weight = if (isLbs) "%.1f".format(pb.maxWeight * 2.20462) else "%.0f".format(pb.maxWeight),
            reps = "${pb.reps}",
            date = SimpleDateFormat("dd MMM yyyy", Locale(LanguageManager.getLanguage().ifEmpty { "en" })).format(Date(pb.achievedAt)),
            isNew = pb.isNew
        )
    }

    StatsScreenContent(
        strings = strings,
        palette = palette,
        textPrimary = textPrimary,
        textSecondary = textSecondary,
        textTertiary = textTertiary,
        cardBg = cardBg,
        cardBorder = cardBorder,
        accent = accent,
        dividerBg = dividerBg,
        paddingValues = paddingValues,
        periods = periods,
        selectedPeriod = selectedPeriod,
        onPeriodSelect = { selectedPeriod = it },
        selectedExercise = selectedExercise,
        allExerciseNames = allExerciseNames,
        showExerciseDropdown = showExerciseDropdown,
        onToggleDropdown = { showExerciseDropdown = !showExerciseDropdown },
        onSelectExercise = { selectedExercise = it; showExerciseDropdown = false },
        isLbs = isLbs,
        trainedDays = trainedDays,
        longestMinutes = longestMinutes,
        avgMinutes = avgMinutes,
        activeDays30 = activeDays30,
        currentStreak = currentStreak,
        bestStreak = bestStreak,
        badgeCount = badgeCount,
        allWorkouts = allWorkouts,
        radarGroups = radarGroups,
        radarColors = radarColors,
        muscleUi = muscleUi,
        weeklyTopExercise = weeklyTopExercise,
        onOpenHistory = { historyExercise = it },
        pbUi = pbUi,
        goals = goals,
        exerciseDetails = exerciseDetails
    )

    historyExercise?.let { name ->
        ExerciseHistorySheet(
            exerciseName = name,
            userId = userId,
            isLbs = isLbs,
            isDark = isDark,
            strings = strings,
            onDismiss = { historyExercise = null },
            onDataChanged = { dataVersion++ }
        )
    }
}

@Composable
private fun StatsScreenContent(
    strings: Strings,
    palette: AppPalette,
    textPrimary: Color,
    textSecondary: Color,
    textTertiary: Color,
    cardBg: Color,
    cardBorder: Color,
    accent: Color,
    dividerBg: Color,
    paddingValues: PaddingValues,
    periods: List<String>,
    selectedPeriod: Int,
    onPeriodSelect: (Int) -> Unit,
    selectedExercise: String?,
    allExerciseNames: List<String>,
    showExerciseDropdown: Boolean,
    onToggleDropdown: () -> Unit,
    onSelectExercise: (String?) -> Unit,
    isLbs: Boolean,
    trainedDays: Int,
    longestMinutes: Double,
    avgMinutes: Double,
    activeDays30: Int,
    currentStreak: Int,
    bestStreak: Int,
    badgeCount: Int,
    allWorkouts: List<AntrenamentEntity> = emptyList(),
    radarGroups: List<MuscleGroupVolume>,
    radarColors: List<Color>,
    muscleUi: List<MuscleVolumeUi>,
    weeklyTopExercise: String?,
    weekVolume: Double = 0.0,
    weekWorkoutCount: Int = 0,
    onOpenHistory: (String) -> Unit,
    pbUi: List<PersonalBestUi>,
    goals: List<WeeklyGoalUi>,
    exerciseDetails: List<ExerciseDetail>
) {
    var visibleItems by remember { mutableIntStateOf(0) }
    var showAllExercises by remember { mutableStateOf(false) }
    // Secțiunile MOST TRAINED / EXERCISES / PBS se pot plia și desfășura la tap pe antet.
    var mostTrainedExpanded by remember { mutableStateOf(true) }
    var exercisesExpanded by remember { mutableStateOf(true) }
    var pbsExpanded by remember { mutableStateOf(true) }
    // La schimbarea perioadei, lista revine la top 5 (altfel ai rămâne expandat pe alt set de date).
    LaunchedEffect(selectedPeriod) { showAllExercises = false }
    LaunchedEffect(Unit) {
        // Fade-in rapid: toate secțiunile apar simultan (300ms), fără stagger
        visibleItems = 19
    }
    val exerciseMaxVolume = remember(exerciseDetails) { exerciseDetails.maxOfOrNull { it.totalVolume } ?: 0.0 }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            top = paddingValues.calculateTopPadding() + 16.dp,
            bottom = AppConstants.BOTTOM_NAV_PADDING + 24.dp
        )
    ) {
        // Header
        item {
            AnimatedVisibility(
                visible = visibleItems > 0,
                enter = slideInVertically(initialOffsetY = { it / 4 }) + fadeIn(tween(300))
            ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, bottom = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                  Column(modifier = Modifier.weight(1f)) {
                    // Titlu mai mic + la exact 2 cuvinte, câte unul pe rând
                    val statsWords = strings.stats.trim().split("\\s+".toRegex()).filter { it.isNotBlank() }
                    Text(
                        if (statsWords.size == 2) statsWords.joinToString("\n") else strings.stats,
                        fontFamily = EncodeSansSemiExpanded, fontWeight = FontWeight.W900, fontSize = 22.sp, letterSpacing = 1.sp, color = textPrimary,
                        maxLines = 2, overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        periodSubtitle(selectedPeriod, strings),
                        fontSize = 12.sp,
                        color = textSecondary,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                PeriodTabs(periods, selectedPeriod, onPeriodSelect, accent, cardBg, cardBorder, textTertiary)
            }
            }
        }

        // Exercise filter dropdown
        if (allExerciseNames.isNotEmpty()) {
            item {
                AnimatedVisibility(
                    visible = visibleItems > 1,
                    enter = slideInVertically(initialOffsetY = { it / 4 }) + fadeIn(tween(300))
                ) {
                Box(modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, bottom = 14.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, dividerBg, RoundedCornerShape(10.dp))
                            .clickable { onToggleDropdown() }
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = selectedExercise ?: strings.allExercises,
                            color = if (selectedExercise != null) textPrimary else textSecondary,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = textSecondary, modifier = Modifier.size(18.dp))
                    }
                    DropdownMenu(
                        expanded = showExerciseDropdown,
                        onDismissRequest = { onToggleDropdown() },
                        containerColor = SurfaceRaisedDark,
                        tonalElevation = 4.dp
                    ) {
                        DropdownMenuItem(
                            text = { Text(strings.allExercises, color = Color.White, fontSize = 13.sp) },
                            onClick = { onSelectExercise(null) }
                        )
                        allExerciseNames.forEach { name ->
                            DropdownMenuItem(
                                text = { Text(name, color = Color.White, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                onClick = { onSelectExercise(name) }
                            )
                        }
                    }
                }
                }
            }
        }

        // Hero timp & ritm (inlocuieste Total Volume)
        item {
            AnimatedVisibility(
                visible = visibleItems > 2,
                enter = slideInVertically(initialOffsetY = { it / 4 }) + fadeIn(tween(300))
            ) {
            Box(Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
                HeroTimeCard(
                    longestMinutes = longestMinutes,
                    avgMinutes = avgMinutes,
                    activeDays30 = activeDays30,
                    trainedDays = trainedDays,
                    strings = strings,
                    textPrimary = textPrimary,
                    textSecondary = textSecondary,
                    textTertiary = textTertiary,
                    cardBg = cardBg,
                    cardBorder = cardBorder,
                    p = palette
                )
            }
            Spacer(Modifier.height(32.dp))
            }
        }

        // Activity section title
        item {
            AnimatedVisibility(
                visible = visibleItems > 3,
                enter = slideInVertically(initialOffsetY = { it / 4 }) + fadeIn(tween(300))
            ) {
            Box(Modifier.fillMaxWidth().padding(horizontal = 20.dp)) { SectionTitle(strings.activity, textSecondary) }
            }
        }

        // Ring trio
        item {
            AnimatedVisibility(
                visible = visibleItems > 4,
                enter = slideInVertically(initialOffsetY = { it / 4 }) + fadeIn(tween(300))
            ) {
            Box(Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
                RingTrioRow(
                    currentStreak = currentStreak,
                    bestStreak = bestStreak,
                    badgeCount = badgeCount,
                    strings = strings,
                    textPrimary = textPrimary,
                    textSecondary = textSecondary,
                    accent = accent,
                    p = palette
                )
            }
            Spacer(Modifier.height(24.dp))
            }
        }

        // Heatmap
        item {
            AnimatedVisibility(
                visible = visibleItems > 5,
                enter = slideInVertically(initialOffsetY = { it / 4 }) + fadeIn(tween(300))
            ) {
            Box(Modifier.fillMaxWidth().padding(horizontal = 20.dp)) { SectionTitle(strings.thisMonth, textSecondary) }
            }
        }
        item {
            AnimatedVisibility(
                visible = visibleItems > 6,
                enter = slideInVertically(initialOffsetY = { it / 4 }) + fadeIn(tween(300))
            ) {
            Box(Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
                HeatmapCard(allWorkouts, strings, accent, textTertiary, textSecondary, palette)
            }
            Spacer(Modifier.height(24.dp))
            }
        }

        // Radar
        item {
            AnimatedVisibility(
                visible = visibleItems > 7 && radarGroups.isNotEmpty(),
                enter = slideInVertically(initialOffsetY = { it / 4 }) + fadeIn(tween(300))
            ) {
            Box(Modifier.fillMaxWidth().padding(horizontal = 20.dp)) { SectionTitle(strings.muscleGroups, textSecondary) }
            }
        }
        item {
            AnimatedVisibility(
                visible = visibleItems > 8 && radarGroups.isNotEmpty(),
                enter = slideInVertically(initialOffsetY = { it / 4 }) + fadeIn(tween(300))
            ) {
            Box(Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
                RadarCard(radarGroups, radarColors, textSecondary, strings, palette)
            }
            Spacer(Modifier.height(24.dp))
            }
        }

        // Volume bars
        item {
            AnimatedVisibility(
                visible = visibleItems > 9 && muscleUi.isNotEmpty(),
                enter = slideInVertically(initialOffsetY = { it / 4 }) + fadeIn(tween(300))
            ) {
            Box(Modifier.fillMaxWidth().padding(horizontal = 20.dp)) { SectionTitle(strings.volumeLabel, textSecondary) }
            }
        }
        item {
            AnimatedVisibility(
                visible = visibleItems > 10 && muscleUi.isNotEmpty(),
                enter = slideInVertically(initialOffsetY = { it / 4 }) + fadeIn(tween(300))
            ) {
            Box(Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
                VolumeByMuscleCard(muscleUi, textPrimary, palette)
            }
            Spacer(Modifier.height(24.dp))
            }
        }

        // Top exercise
        item {
            AnimatedVisibility(
                visible = visibleItems > 11,
                enter = slideInVertically(initialOffsetY = { it / 4 }) + fadeIn(tween(300))
            ) {
            Box(Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
                CollapsibleSectionTitle(strings.mostTrained, mostTrainedExpanded, { mostTrainedExpanded = !mostTrainedExpanded }, textSecondary)
            }
            }
        }
        if (mostTrainedExpanded) item {
            AnimatedVisibility(
                visible = visibleItems > 12,
                enter = slideInVertically(initialOffsetY = { it / 4 }) + fadeIn(tween(300))
            ) {
            Box(Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
                TopExerciseCard(weeklyTopExercise, onOpenHistory, strings, textPrimary, textSecondary, accent, palette)
            }
            Spacer(Modifier.height(24.dp))
            }
        }

        // Exercise Details — tabel: nume + bară de pondere, apoi SETS / MAX / VOL aliniate
        item {
            AnimatedVisibility(
                visible = visibleItems > 13,
                enter = slideInVertically(initialOffsetY = { it / 4 }) + fadeIn(tween(300))
            ) {
            Box(Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
                CollapsibleSectionTitle(strings.exercises, exercisesExpanded, { exercisesExpanded = !exercisesExpanded }, textSecondary)
            }
            }
        }
        if (exercisesExpanded) {
            if (exerciseDetails.isEmpty()) {
                item {
                    Box(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 4.dp)) {
                        Text(strings.noDataYet, fontSize = 12.sp, color = textTertiary)
                    }
                }
            } else {
                item {
                    ExerciseTableHeader(strings, if (isLbs) "LBS" else "KG", textTertiary)
                }
                // Primele 3 exerciții; restul apar doar după expand.
                val collapsedCount = 3
                val shownDetails = if (showAllExercises) exerciseDetails else exerciseDetails.take(collapsedCount)
                items(shownDetails) { detail ->
                    ExerciseTableRow(
                        detail = detail,
                        maxVolume = exerciseMaxVolume,
                        isLbs = isLbs,
                        textPrimary = textPrimary,
                        textSecondary = textSecondary,
                        textTertiary = textTertiary,
                        accent = accent,
                        onClick = { onOpenHistory(detail.name) },
                        p = palette
                    )
                }
                if (exerciseDetails.size > collapsedCount) {
                    item {
                        ExerciseExpandRow(
                            expanded = showAllExercises,
                            remaining = exerciseDetails.size - collapsedCount,
                            strings = strings,
                            textSecondary = textSecondary,
                            onToggle = { showAllExercises = !showAllExercises }
                        )
                    }
                }
            }
        }

        // PBs
        item {
            AnimatedVisibility(
                visible = visibleItems > 15,
                enter = slideInVertically(initialOffsetY = { it / 4 }) + fadeIn(tween(300))
            ) {
            Box(Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
                CollapsibleSectionTitle(strings.pbsTab, pbsExpanded, { pbsExpanded = !pbsExpanded }, textSecondary)
            }
            }
        }
        if (pbsExpanded) item {
            AnimatedVisibility(
                visible = visibleItems > 16,
                enter = slideInVertically(initialOffsetY = { it / 4 }) + fadeIn(tween(300))
            ) {
            Box(Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
                if (pbUi.isEmpty()) {
                    Text(strings.noDataYet, fontSize = 12.sp, color = textTertiary)
                } else {
                    PersonalBestsCard(pbUi, isLbs, textPrimary, textSecondary, textTertiary, palette)
                }
            }
            Spacer(Modifier.height(24.dp))
            }
        }

        // Goals
        item {
            AnimatedVisibility(
                visible = visibleItems > 17,
                enter = slideInVertically(initialOffsetY = { it / 4 }) + fadeIn(tween(300))
            ) {
            Box(Modifier.fillMaxWidth().padding(horizontal = 20.dp)) { SectionTitle(strings.weeklyTab, textSecondary) }
            }
        }
        item {
            AnimatedVisibility(
                visible = visibleItems > 18,
                enter = slideInVertically(initialOffsetY = { it / 4 }) + fadeIn(tween(300))
            ) {
            Box(Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
                WeeklyGoalsCard(goals, textPrimary, textSecondary, palette)
            }
            Spacer(Modifier.height(24.dp))
            }
        }
    }
}

private fun periodSubtitle(period: Int, strings: Strings): String = when (period) {
    0 -> "7 ${strings.days}"
    1 -> "30 ${strings.days}"
    else -> strings.thisMonth
}

// ── Period Tabs ─────────────────────────────────────────────
@Composable
private fun PeriodTabs(
    periods: List<String>,
    selected: Int,
    onSelect: (Int) -> Unit,
    accent: Color,
    cardBg: Color,
    cardBorder: Color,
    textTertiary: Color
) {
    BoxWithConstraints(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(cardBg)
            .border(1.dp, cardBorder, RoundedCornerShape(12.dp))
            .padding(3.dp)
    ) {
        val slot = maxWidth / periods.size
        val xOffset by animateDpAsState(
            targetValue = slot * selected,
            animationSpec = spring(dampingRatio = 0.85f, stiffness = 320f),
            label = "periodTab"
        )
        Box(modifier = Modifier.fillMaxWidth()) {
            // Anchor cu size definit (= Row) pentru pastilă.
            Box(modifier = Modifier.matchParentSize()) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .offset { IntOffset(xOffset.roundToPx(), 0) }
                        .width(slot)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.Transparent, RoundedCornerShape(10.dp))
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                periods.forEachIndexed { i, label ->
                    val sel = i == selected
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onSelect(i) }
                            .padding(horizontal = 10.dp, vertical = 7.dp)
                    ) {
                        Text(
                            label.uppercase(),
                            fontFamily = JetBrainsMono,
                            fontSize = 12.sp,
                            fontWeight = if (sel) FontWeight.SemiBold else FontWeight.Medium,
                            letterSpacing = 1.2.sp,
                            color = if (sel) accent else textTertiary
                        )
                    }
                }
            }
        }
    }
}

// ── Section Title ───────────────────────────────────────────
@Composable
private fun SectionTitle(text: String, textSecondary: Color) {
    // 16 + 20. Antet de tabel: aer deasupra, hairline dedesubt — secțiunea se
    // desparte clar de conținutul de deasupra, iar eticheta se vede.
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 28.dp, bottom = 12.dp)
            .drawBehind {
                val hair = 1.dp.toPx()
                drawRect(
                    color = textSecondary.copy(alpha = 0.18f),
                    topLeft = Offset(0f, size.height - hair),
                    size = Size(size.width, hair)
                )
            }
    ) {
        Text(
            text.uppercase(),
            fontFamily = JetBrainsMono,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.2.sp,
            color = textSecondary.copy(alpha = 1f)
        )
    }
}

/** Antet de secțiune pliabil: tap pe titlu ascunde/arată conținutul, cu săgeată ca indicator. */
@Composable
private fun CollapsibleSectionTitle(
    text: String,
    expanded: Boolean,
    onToggle: () -> Unit,
    textSecondary: Color
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(6.dp))
            .clickable(onClick = onToggle)
            .padding(top = 28.dp, bottom = 12.dp)
            .drawBehind {
                val hair = 1.dp.toPx()
                drawRect(
                    color = textSecondary.copy(alpha = 0.18f),
                    topLeft = Offset(0f, size.height - hair),
                    size = Size(size.width, hair)
                )
            }
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text.uppercase(),
                fontFamily = JetBrainsMono,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.2.sp,
                color = textSecondary.copy(alpha = 1f)
            )
            Spacer(Modifier.weight(1f))
            Icon(
                if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                contentDescription = null,
                tint = textSecondary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

// ── Hero Time Card (timp & ritm: cea mai lunga sedinta + medii) ──
@Composable
private fun HeroTimeCard(
    longestMinutes: Double,
    avgMinutes: Double,
    activeDays30: Int,
    trainedDays: Int,
    strings: Strings,
    textPrimary: Color,
    textSecondary: Color,
    textTertiary: Color,
    cardBg: Color,
    cardBorder: Color,
    p: AppPalette
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        border = BorderStroke(1.dp, cardBorder)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            MicroLabel(strings.duration.uppercase(), color = p.ts)
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    "${longestMinutes.toInt()}",
                    fontFamily = JetBrainsMono,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 56.sp,
                    letterSpacing = (-3).sp,
                    color = textPrimary
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    strings.minShort,
                    fontSize = 14.sp,
                    color = textSecondary,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }
            Text(
                strings.longestSession,
                fontSize = 12.sp,
                color = textSecondary
            )
            Spacer(Modifier.height(16.dp))
            // 20. Trei valori pe un singur rând, despărțite prin hairline — nu trei cutii în card.
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                verticalAlignment = Alignment.Top
            ) {
                StatCell(Modifier.weight(1f), strings.average, String.format(java.util.Locale.ROOT, "%.0f", avgMinutes), textPrimary, textTertiary)
                Box(Modifier.width(1.dp).height(30.dp).background(p.bd))
                StatCell(Modifier.weight(1f), strings.activeDays, "$activeDays30", textPrimary, textTertiary)
                Box(Modifier.width(1.dp).height(30.dp).background(p.bd))
                StatCell(Modifier.weight(1f), strings.days, "$trainedDays", textPrimary, textTertiary)
            }
        }
    }
}


// ── Exercise Table ──────────────────────────────────────────
// Un rând = o linie de tabel: numele și o bară de pondere în stânga, cifrele
// aliniate în coloane fixe în dreapta. Unitatea apare doar în antet.
@Composable
private fun ExerciseTableHeader(strings: Strings, unit: String, textTertiary: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Spacer(Modifier.weight(1f))
        NumCell(strings.sets.uppercase(), SetsColWidth, textTertiary, 8.sp, letterSpacing = 1.sp)
        NumCell("${strings.statsMax.uppercase()} · $unit", BestColWidth, textTertiary, 8.sp, letterSpacing = 0.8.sp)
        NumCell("${strings.statsVol.uppercase()} · $unit", VolumeColWidth, textTertiary, 8.sp, letterSpacing = 0.8.sp)
    }
}

@Composable
private fun NumCell(
    text: String,
    width: Dp,
    color: Color,
    fontSize: TextUnit,
    fontWeight: FontWeight = FontWeight.Normal,
    letterSpacing: TextUnit = 0.sp
) {
    Text(
        text = text,
        modifier = Modifier.width(width),
        fontFamily = JetBrainsMono,
        fontSize = fontSize,
        fontWeight = fontWeight,
        letterSpacing = letterSpacing,
        color = color,
        textAlign = TextAlign.End,
        maxLines = 1
    )
}

@Composable
private fun ExerciseTableRow(
    detail: ExerciseDetail,
    maxVolume: Double,
    isLbs: Boolean,
    textPrimary: Color,
    textSecondary: Color,
    textTertiary: Color,
    accent: Color,
    onClick: () -> Unit,
    p: AppPalette
) {
    val factor = if (isLbs) 2.20462 else 1.0
    val volume = detail.totalVolume * factor
    val best = detail.maxWeight * factor
    val share = if (maxVolume > 0.0) (detail.totalVolume / maxVolume).toFloat().coerceIn(0f, 1f) else 0f
    val animatedShare by animateFloatAsState(
        share,
        tween(700, easing = EaseOutCubic),
        label = "exShare_${detail.name}"
    )

    // Box exterior: clickable-ul acoperă tot rândul (inclusiv padding-ul vertical),
    // dar ripple-ul rămâne în interiorul gutter-ului de 20dp al tabelului.
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    val hair = 1.dp.toPx()
                    drawRect(
                        color = p.bd,
                        topLeft = Offset(0f, size.height - hair),
                        size = Size(size.width, hair)
                    )
                }
                .padding(vertical = 10.dp)
        ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = detail.name,
                        color = textPrimary,
                        fontSize = 14.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (detail.weightSeries.size >= 2) {
                        Spacer(Modifier.width(8.dp))
                        // Trend pe ultimele ședințe: linie normalizată, fără axe și fără cifre.
                        ExerciseSparkline(
                            values = detail.weightSeries,
                            color = accent.copy(alpha = 0.9f),
                            modifier = Modifier.width(44.dp).height(14.dp)
                        )
                    }
                }
                Spacer(Modifier.height(5.dp))
                // Cât din volumul exercițiului dominant reprezintă rândul ăsta.
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(2.dp)
                        .clip(RoundedCornerShape(1.dp))
                        .background(p.overlay(0.12f))
                ) {
                    Box(
                        Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(animatedShare)
                            .background(accent.copy(alpha = 0.55f))
                    )
                }
            }
            NumCell("${detail.setsCount}", SetsColWidth, textTertiary, 11.sp)
            NumCell(formatInt(best), BestColWidth, textSecondary, 12.sp)
            NumCell(formatInt(volume), VolumeColWidth, textPrimary, 13.sp, FontWeight.Medium)
        }
        }
    }
}

@Composable
private fun ExerciseSparkline(
    values: List<Double>,
    color: Color,
    modifier: Modifier = Modifier
) {
    val minValue = values.minOrNull() ?: 0.0
    val maxValue = values.maxOrNull() ?: 0.0
    val range = maxValue - minValue
    Canvas(modifier) {
        val stepX = size.width / (values.size - 1).coerceAtLeast(1)
        val pad = 2.dp.toPx()
        val usableHeight = (size.height - pad * 2).coerceAtLeast(1f)
        // Serie constantă → linie la mijloc, nu lipită de marginea de jos.
        fun yOf(v: Double): Float = if (range <= 0.0) {
            size.height / 2f
        } else {
            pad + usableHeight * (1f - ((v - minValue) / range).toFloat())
        }
        val path = Path()
        values.forEachIndexed { i, v ->
            val x = stepX * i
            val y = yOf(v)
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = 1.2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        drawCircle(
            color = color,
            radius = 1.8.dp.toPx(),
            center = Offset(stepX * (values.size - 1), yOf(values.last()))
        )
    }
}

@Composable
private fun ExerciseExpandRow(
    expanded: Boolean,
    remaining: Int,
    strings: Strings,
    textSecondary: Color,
    onToggle: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggle() }
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (!expanded) {
            Text(
                "+$remaining ${strings.exercises}",
                fontFamily = JetBrainsMono,
                fontSize = 12.sp,
                letterSpacing = 1.sp,
                color = textSecondary
            )
            Spacer(Modifier.width(6.dp))
        }
        Icon(
            if (expanded) Icons.Default.ArrowDropUp else Icons.Default.ArrowDropDown,
            contentDescription = null,
            tint = textSecondary,
            modifier = Modifier.size(18.dp)
        )
    }
}

// ── Ring Trio ───────────────────────────────────────────────
@Composable
private fun RingTrioRow(
    currentStreak: Int,
    bestStreak: Int,
    badgeCount: Int,
    strings: Strings,
    textPrimary: Color,
    textSecondary: Color,
    accent: Color,
    p: AppPalette
) {
    // 20. Trei rânduri, nu trei carduri: aceeași informație, fără cutii în interiorul secțiunii.
    Column(Modifier.fillMaxWidth()) {
        RingRow(
            label = strings.currentStreakLabel,
            value = "$currentStreak",
            pct = (currentStreak.toFloat() / (bestStreak + 3).coerceAtLeast(1)).coerceIn(0f, 1f),
            barColor = accent,
            textPrimary = textPrimary,
            textSecondary = textSecondary,
            p = p
        )
        RingRow(
            label = strings.bestStreakLabel,
            value = "$bestStreak",
            pct = if (bestStreak > 0) (bestStreak.toFloat() / (bestStreak + 3).coerceAtLeast(1)).coerceIn(0f, 1f) else 0f,
            barColor = textSecondary,
            textPrimary = textPrimary,
            textSecondary = textSecondary,
            p = p
        )
        RingRow(
            label = strings.badges,
            value = "$badgeCount",
            pct = (badgeCount / 10f).coerceIn(0f, 1f),
            barColor = textSecondary.copy(alpha = 0.5f),
            textPrimary = textPrimary,
            textSecondary = textSecondary,
            p = p,
            last = true
        )
    }
}

@Composable
private fun StatCell(
    modifier: Modifier,
    label: String,
    value: String,
    valueColor: Color,
    labelColor: Color
) {
    Column(modifier.padding(horizontal = 12.dp)) {
        Text(
            value,
            fontFamily = JetBrainsMono,
            fontWeight = FontWeight.Medium,
            fontSize = 15.sp,
            color = valueColor
        )
        Spacer(Modifier.height(6.dp))
        Text(
            label.uppercase(),
            fontSize = 12.sp,
            letterSpacing = 1.2.sp,
            color = labelColor,
            maxLines = 1
        )
    }
}

@Composable
private fun RingRow(
    label: String,
    value: String,
    pct: Float,
    barColor: Color,
    textPrimary: Color,
    textSecondary: Color,
    p: AppPalette,
    last: Boolean = false
) {
    val animated by animateFloatAsState(
        pct.coerceIn(0f, 1f),
        tween(600, easing = EaseOutCubic),
        label = "row_$label"
    )
    Column(Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 14.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, fontSize = 15.sp, color = textSecondary, modifier = Modifier.weight(1f))
            Text(
                value,
                fontFamily = JetBrainsMono,
                fontWeight = FontWeight.Medium,
                fontSize = 15.sp,
                color = textPrimary
            )
        }
        Box(modifier = Modifier.fillMaxWidth().height(2.dp).background(p.overlay(0.18f))) {
            Box(Modifier.fillMaxWidth(animated).fillMaxHeight().background(barColor))
        }
        Spacer(Modifier.height(14.dp))
        if (!last) {
            Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(p.bd))
        }
    }
}

// ── Heatmap anual (stil GitHub) ───────────────────────────
@Composable
private fun HeatmapCard(
    allWorkouts: List<AntrenamentEntity>,
    strings: Strings,
    accent: Color,
    textTertiary: Color,
    textSecondary: Color,
    p: AppPalette
) {
    val colors = listOf(
        p.overlay(0.025f),
        accent.copy(alpha = 0.08f),
        accent.copy(alpha = 0.2f),
        accent.copy(alpha = 0.38f),
        accent.copy(alpha = 0.6f),
        accent
    )
    val currentYear = Calendar.getInstance().get(Calendar.YEAR)
    var year by remember { mutableIntStateOf(currentYear) }
    val weeks = remember(allWorkouts, year) { buildYearHeatmap(allWorkouts, year) }
    val appLang = LanguageManager.getLanguage().ifEmpty { "en" }
    val dayLetters = remember(appLang) {
        val dayFmt = SimpleDateFormat("EEEEE", Locale(appLang)) // prima literă a zilei, în limba din app
        val cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
        (0 until 7).map { i ->
            val c = (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, i) }
            dayFmt.format(c.time).take(1)
        }
    }
    val workoutsThisYear = weeks.sumOf { week -> week.count { it.count > 0 } }
    AppGlassCard(p = p, cornerRadius = 18.dp) {
        Column(modifier = Modifier.padding(16.dp)) {
            // ── Navigare an: ‹ 2026 › + total anual ──
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(p.overlay(0.05f))
                            .clickable(enabled = year > 2000) { year-- },
                        contentAlignment = Alignment.Center
                    ) { Text("‹", fontSize = 12.sp, fontFamily = JetBrainsMono, color = textSecondary) }
                    Text(
                        "$year",
                        fontFamily = JetBrainsMono,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = accent
                    )
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(p.overlay(0.05f))
                            .clickable(enabled = year < currentYear) { year++ },
                        contentAlignment = Alignment.Center
                    ) { Text("›", fontSize = 12.sp, fontFamily = JetBrainsMono, color = textSecondary) }
                }
                Text(
                    "$workoutsThisYear ${strings.workoutsLabel}",
                    fontFamily = JetBrainsMono,
                    fontSize = 12.sp,
                    color = textTertiary
                )
            }
            Spacer(Modifier.height(10.dp))

            // ── Grid GitHub: rânduri = Lun..Dum, coloane = săptămâni, orizontal scrollabil ──
            Row {
                Column(
                    modifier = Modifier.padding(top = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    dayLetters.forEach { day ->
                        Box(Modifier.height(13.dp), contentAlignment = Alignment.Center) {
                            Text(day, fontSize = 6.5.sp, fontFamily = JetBrainsMono, color = textTertiary)
                        }
                    }
                }
                Spacer(Modifier.width(4.dp))
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    weeks.forEach { week ->
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            // Etichetă de lună în săptămâna care conține 1-ul lunii
                            Box(Modifier.height(14.dp), contentAlignment = Alignment.TopStart) {
                                week.firstOrNull()?.monthLabel?.let {
                                    Text(it, fontSize = 6.5.sp, fontFamily = JetBrainsMono, color = textTertiary, maxLines = 1)
                                }
                            }
                            week.forEach { cell ->
                                val ci = when {
                                    cell.count <= 0 -> 0
                                    else -> minOf((cell.count / 1.1).toInt() + 1, 5)
                                }
                                Box(
                                    modifier = Modifier
                                        .size(13.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(if (cell.count < 0) Color.Transparent else colors[ci])
                                )
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    "${weeks.sumOf { w -> w.count { it.count > 0 } }} ${strings.activeDays.uppercase()}",
                    fontSize = 12.sp,
                    color = textTertiary,
                    fontFamily = JetBrainsMono
                )
                Row(horizontalArrangement = Arrangement.spacedBy(3.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(strings.lowLabel, fontSize = 12.sp, color = textTertiary)
                    Box(Modifier.size(8.dp).clip(RoundedCornerShape(2.dp)).background(colors[0]))
                    Box(Modifier.size(8.dp).clip(RoundedCornerShape(2.dp)).background(colors[2]))
                    Box(Modifier.size(8.dp).clip(RoundedCornerShape(2.dp)).background(colors[3]))
                    Box(Modifier.size(8.dp).clip(RoundedCornerShape(2.dp)).background(colors[5]))
                    Text(strings.highLabel, fontSize = 12.sp, color = textTertiary)
                }
            }
        }
    }
}

// ── Radar Chart ─────────────────────────────────────────────
// Arată ce grupă musculară a fost cel mai mult lucrată, pe baza
// volumului real logat (greutate × repetări), scalat față de grupa dominantă.
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RadarCard(
    groups: List<MuscleGroupVolume>,
    colors: List<Color>,
    textSecondary: Color,
    strings: Strings,
    p: AppPalette
) {
    if (groups.isEmpty()) return
    val maxVolume = groups.maxOfOrNull { it.volume }?.takeIf { it > 0 } ?: return
    // Volumul fiecărei grupe raportat la grupa dominantă (0..1)
    val axes = groups.map { LanguageManager.translateMuscleGroup(it.group, strings) }
    val values = groups.map { (it.volume / maxVolume).toFloat().coerceIn(0f, 1f) }
    AppGlassCard(
        modifier = Modifier.fillMaxWidth(),
        p = p,
        cornerRadius = 18.dp
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            BoxWithConstraints(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                // Radarul folosește toată lățimea cardului (limită rezonabilă pe tablete)
                val radarSize = minOf(maxWidth, 280.dp)
                Box(
                    modifier = Modifier.size(radarSize).aspectRatio(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(Modifier.fillMaxSize()) {
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val r = minOf(size.width, size.height) * 0.36f
                        val n = axes.size
                        for (i in 1..4) {
                            val ri = r * i / 4
                            val path = Path()
                            for (j in 0 until n) {
                                val a = (2 * Math.PI * j / n - Math.PI / 2).toFloat()
                                val x = cx + ri * cos(a); val y = cy + ri * sin(a)
                                if (j == 0) path.moveTo(x, y) else path.lineTo(x, y)
                            }
                            path.close()
                            drawPath(path, p.overlay(0.04f), style = Stroke(1.dp.toPx()))
                        }
                        for (j in 0 until n) {
                            val a = (2 * Math.PI * j / n - Math.PI / 2).toFloat()
                            drawLine(
                                p.overlay(0.06f),
                                Offset(cx, cy),
                                Offset(cx + r * cos(a), cy + r * sin(a)),
                                strokeWidth = 1.dp.toPx()
                            )
                        }
                        // Poligonul datelor — cu cât grupa a fost mai antrenată, cu atât mai aproape de inelul exterior
                        val dataPath = Path()
                        values.forEachIndexed { j, v ->
                            val a = (2 * Math.PI * j / n - Math.PI / 2).toFloat()
                            val x = (cx + r * v * cos(a)).toFloat(); val y = (cy + r * v * sin(a)).toFloat()
                            if (j == 0) dataPath.moveTo(x, y) else dataPath.lineTo(x, y)
                        }
                        dataPath.close()
                        drawPath(dataPath, p.overlay(0.1f), style = Stroke(1.5.dp.toPx()))
                        values.forEachIndexed { j, v ->
                            val a = (2 * Math.PI * j / n - Math.PI / 2).toFloat()
                            drawCircle(
                                colors[j % colors.size],
                                3.dp.toPx(),
                                Offset((cx + r * v * cos(a)).toFloat(), (cy + r * v * sin(a)).toFloat())
                            )
                        }
                    }
                }
            }
            FlowRow(
                modifier = Modifier.padding(top = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                groups.forEachIndexed { i, g ->
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Box(Modifier.size(8.dp).clip(RoundedCornerShape(3.dp)).background(colors[i % colors.size]))
                        // Doar eticheta: cifrele trăiesc în secțiunea VOLUME, nu aici.
                        Text(axes[i], fontSize = 12.sp, color = textSecondary)
                    }
                }
            }
        }
    }
}

// ── Volume by Muscle ────────────────────────────────────────
@Composable
private fun VolumeByMuscleCard(
    muscles: List<MuscleVolumeUi>,
    textPrimary: Color,
    p: AppPalette
) {
    if (muscles.isEmpty()) return
    AppGlassCard(p = p, cornerRadius = 18.dp) {
        Column(modifier = Modifier.padding(16.dp)) {
            muscles.forEachIndexed { index, m ->
                val animatedPct by animateFloatAsState(m.pct.coerceIn(0f, 1f), tween(1400, easing = EaseOutCubic), label = m.name)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(
                        modifier = Modifier.size(34.dp).clip(RoundedCornerShape(9.dp)).background(m.color.copy(alpha = 0.07f)),
                        contentAlignment = Alignment.Center
                    ) {
                        androidx.compose.foundation.Image(
                            painter = androidx.compose.ui.res.painterResource(m.iconRes),
                            contentDescription = null,
                            colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(m.color),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(m.name, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = textPrimary)
                            Text("${m.kg} kg", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = m.color, fontFamily = JetBrainsMono)
                        }
                        Spacer(Modifier.height(5.dp))
                        Box(
                            Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp))
                                .background(p.overlay(0.04f))
                        ) {
                            Box(
                                Modifier.fillMaxHeight().fillMaxWidth(animatedPct).clip(RoundedCornerShape(4.dp))
                                    .background(m.color)
                            )
                        }
                        Spacer(Modifier.height(3.dp))
                        Text(
                            "${(m.pct * 100).toInt()}%",
                            fontSize = 12.sp,
                            letterSpacing = 0.5.sp,
                            color = m.color.copy(alpha = 0.6f),
                            fontFamily = JetBrainsMono
                        )
                    }
                }
                if (index != muscles.lastIndex) Spacer(Modifier.height(12.dp))
            }
        }
    }
}

// ── Top Exercise ────────────────────────────────────────────
@Composable
private fun TopExerciseCard(
    exercise: String?,
    onHistory: (String) -> Unit,
    strings: Strings,
    textPrimary: Color,
    textSecondary: Color,
    accent: Color,
    p: AppPalette
) {
    AppGlassCard(p = p, cornerRadius = 10.dp) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(44.dp).clip(RoundedCornerShape(10.dp)).background(p.cr),
                contentAlignment = Alignment.Center
            ) { Icon(androidx.compose.ui.res.painterResource(R.drawable.stat_star_laurel), null, tint = textSecondary, modifier = Modifier.size(22.dp)) }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(exercise ?: "--", fontWeight = FontWeight.Medium, fontSize = 16.sp, color = textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (exercise != null) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        strings.exerciseHistory,
                        fontSize = 12.sp,
                        color = accent,
                        modifier = Modifier.clickable { onHistory(exercise) }
                    )
                }
            }
            Box(Modifier.clip(RoundedCornerShape(4.dp)).background(p.cr).padding(horizontal = 8.dp, vertical = 4.dp)) {
                Text(strings.top, fontSize = 12.sp, fontWeight = FontWeight.Medium, letterSpacing = 1.sp, color = textSecondary)
            }
        }
    }
}

// ── Personal Bests ──────────────────────────────────────────
@Composable
private fun PersonalBestsCard(
    pbs: List<PersonalBestUi>,
    isLbs: Boolean,
    textPrimary: Color,
    textSecondary: Color,
    textTertiary: Color,
    p: AppPalette
) {
    if (pbs.isEmpty()) return
    val unit = if (isLbs) "lbs" else "kg"
    // 5 + 20. Tabel, nu carduri în card: hairline între rânduri. Marcajul auriu
    // apare doar pe recordurile din ultima lună — restul rândurilor rămân neutre.
    Column(modifier = Modifier.fillMaxWidth()) {
        pbs.take(5).forEach { pb ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .drawBehind {
                        val hair = 1.dp.toPx()
                        drawRect(
                            color = p.bd,
                            topLeft = Offset(0f, size.height - hair),
                            size = Size(size.width, hair)
                        )
                        if (pb.isNew) {
                            drawRect(
                                color = GoldPR,
                                topLeft = Offset(0f, size.height * 0.24f),
                                size = Size(2.dp.toPx(), size.height * 0.52f)
                            )
                        }
                    }
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = if (pb.isNew) 10.dp else 0.dp)
                ) {
                    Text(pb.name, fontSize = 15.sp, fontWeight = FontWeight.Normal, color = textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "${pb.weight} $unit × ${pb.reps}",
                        fontSize = 13.sp,
                        color = if (pb.isNew) GoldPR else textSecondary,
                        fontFamily = JetBrainsMono
                    )
                }
                Text(
                    pb.date,
                    fontSize = 12.sp,
                    color = textTertiary,
                    fontFamily = JetBrainsMono
                )
            }
        }
    }
}

// ── Weekly Goals ────────────────────────────────────────────
@Composable
private fun WeeklyGoalsCard(
    goals: List<WeeklyGoalUi>,
    textPrimary: Color,
    textSecondary: Color,
    p: AppPalette
) {
    // 20. Fără card în jur: obiectivele stau direct pe fundal, ca rândurile din ACTIVITY.
    Column(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.fillMaxWidth()) {
            goals.forEach { g ->
                val animatedPct by animateFloatAsState((g.pct / 100f).coerceIn(0f, 1f), tween(1400, easing = EaseOutCubic), label = g.name)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(g.name, fontSize = 15.sp, fontWeight = FontWeight.Normal, color = textSecondary)
                    Text("${g.pct}%", fontWeight = FontWeight.Medium, fontSize = 15.sp, color = textPrimary, fontFamily = JetBrainsMono)
                }
                Spacer(Modifier.height(7.dp))
                Box(Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)).background(p.overlay(0.04f))) {
                    Box(Modifier.fillMaxHeight().fillMaxWidth(animatedPct).clip(RoundedCornerShape(5.dp)).background(g.color))
                }
                Row(Modifier.fillMaxWidth().padding(top = 5.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(g.current, fontFamily = JetBrainsMono, fontSize = 12.sp, color = textSecondary)
                    Text(g.target, fontFamily = JetBrainsMono, fontSize = 12.sp, color = textSecondary)
                }
                if (g != goals.last()) Spacer(Modifier.height(16.dp))
            }
        }
    }
}

// ── Exercise History Sheet ──────────────────────────────────
private data class HistorySession(val date: Long, val sets: List<ExercitiuEntity>)

/** O sesiune din istoricul unui exercițiu, deschisă din rândul din EXERCISES. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExerciseHistorySheet(
    exerciseName: String,
    userId: String,
    isLbs: Boolean,
    isDark: Boolean,
    strings: Strings,
    onDismiss: () -> Unit,
    onDataChanged: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val palette = appPalette(isDark)
    val unit = if (isLbs) "lbs" else "kg"
    val factor = if (isLbs) 2.20462 else 1.0
    var sessions by remember(exerciseName) { mutableStateOf<List<HistorySession>?>(null) }
    // Ștergerea unei sesiuni din istoric: confirmare, apoi scoaterea seturilor din DB.
    var pendingDelete by remember { mutableStateOf<HistorySession?>(null) }
    var reloadKey by remember { mutableIntStateOf(0) }

    LaunchedEffect(exerciseName, userId, reloadKey) {
        sessions = withContext(Dispatchers.IO) {
            try {
                val rows = AppDatabase.getDatabase(context)
                    .exercitiuDao()
                    .getHistoryWithDates(userId, exerciseName, "")
                rows.groupBy { it.exercise.antrenamentId }
                    .map { (_, group) ->
                        HistorySession(group.first().antrenamentData, group.map { it.exercise })
                    }
                    .sortedByDescending { it.date }
                    .take(20)
            } catch (e: Exception) {
                e.printStackTrace()
                emptyList()
            }
        }
    }

    val dateFmt = remember {
        SimpleDateFormat("dd MMM yyyy", Locale(LanguageManager.getLanguage().ifEmpty { "en" }))
    }

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = palette.bg) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Text(
                exerciseName,
                fontFamily = EncodeSansSemiExpanded,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = palette.tp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            val list = sessions
            if (list != null) {
                Spacer(Modifier.height(4.dp))
                Text(
                    "${list.size} ${strings.sessions}",
                    fontFamily = JetBrainsMono,
                    fontSize = 12.sp,
                    letterSpacing = 1.sp,
                    color = palette.tt
                )
            }
            Spacer(Modifier.height(14.dp))
            when {
                list == null -> Unit
                list.isEmpty() -> Text(strings.noDataYet, fontSize = 12.sp, color = palette.tt)
                else -> LazyColumn(modifier = Modifier.heightIn(max = 420.dp)) {
                    items(list) { session ->
                        val best = session.sets.maxByOrNull { it.greutateKg }
                        val volume = session.sets.sumOf { it.greutateKg * it.repetari } * factor
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .drawBehind {
                                    val hair = 1.dp.toPx()
                                    drawRect(
                                        color = palette.bd,
                                        topLeft = Offset(0f, size.height - hair),
                                        size = Size(size.width, hair)
                                    )
                                }
                                .padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    dateFmt.format(Date(session.date)),
                                    fontFamily = JetBrainsMono,
                                    fontSize = 12.sp,
                                    color = palette.tp
                                )
                                Spacer(Modifier.height(3.dp))
                                Text(
                                    "${session.sets.size} ${strings.sets}",
                                    fontSize = 12.sp,
                                    color = palette.tt
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    "${String.format(Locale.ROOT, "%.0f", (best?.greutateKg ?: 0.0) * factor)} $unit × ${best?.repetari ?: 0}",
                                    fontFamily = JetBrainsMono,
                                    fontSize = 13.sp,
                                    color = palette.tp
                                )
                                Spacer(Modifier.height(3.dp))
                                Text(
                                    "${String.format(Locale.ROOT, "%.0f", volume)} $unit ${strings.volumeLabel.lowercase()}",
                                    fontSize = 12.sp,
                                    color = palette.tt
                                )
                            }
                            IconButton(onClick = { pendingDelete = session }) {
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = strings.delete,
                                    tint = palette.rs,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    pendingDelete?.let { session ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            containerColor = palette.card,
            titleContentColor = palette.tp,
            title = { Text("Delete this workout?", fontFamily = EncodeSansSemiExpanded, fontSize = 18.sp) },
            text = {
                Text(
                    "${dateFmt.format(Date(session.date))} · ${session.sets.size} ${strings.sets} — ${exerciseName}",
                    color = palette.ts,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        pendingDelete = null
                        scope.launch {
                            withContext(Dispatchers.IO) {
                                try {
                                    val db = AppDatabase.getDatabase(context)
                                    // Reface și totalWeight-ul sesiunii + PR-ul, nu doar șterge rândurile.
                                    AntrenamentRepository(db).deleteHistorySession(userId, exerciseName, session.sets)
                                } catch (e: Exception) {
                                    e.printStackTrace()
                                }
                            }
                            reloadKey++
                            onDataChanged()
                        }
                    }
                ) {
                    Text(strings.delete, color = palette.rs, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text("Cancel", color = palette.ts)
                }
            }
        )
    }
}

// ===HELPERS===

// Iconițe din onboarding pentru fiecare grupă musculară (PNG monocrom, tinted cu culoarea grupei)
private fun muscleIconRes(group: String): Int = when (group) {
    "Piept" -> R.drawable.onboarding_chest
    "Spate" -> R.drawable.onboarding_back
    "Umeri" -> R.drawable.onboarding_shoulders
    "Triceps", "Biceps", "Antebrat", "Antebrate" -> R.drawable.onboarding_arms
    "Abdomen" -> R.drawable.onboarding_core
    "Fese", "Fesieri" -> R.drawable.onboarding_glutes
    "Gambe" -> R.drawable.onboarding_legs
    "Picioare" -> R.drawable.onboarding_legs
    "Cardio" -> R.drawable.onboarding_cardio
    "Gat & Trapezi" -> R.drawable.onboarding_back
    else -> R.drawable.onboarding_strength
}

// ── Heatmap anual (stil GitHub) ──────────────────────────
/** O celulă din grid-ul anual: număr de antrenamente + opțional eticheta lunii pe coloană. */
internal data class YearHeatmapCell(val count: Int, val monthLabel: String? = null)

/**
 * Grid GitHub: 7 rânduri (Lun..Dum, luni-first) × coloane de săptămâni, pentru [year].
 * Prima coloană e săptămâna care conține 1 ianuarie (poate include zile din anul precedent);
 * ultima coloană acoperă până la 31 decembrie. Etichete de lună pe coloana primei zile 1..28 a lunii.
 * Pur Kotlin + java.util.Calendar — testabil unitar prin jvmTest.
 */
internal fun buildYearHeatmap(workouts: List<AntrenamentEntity>, year: Int, today: Calendar = Calendar.getInstance()): List<List<YearHeatmapCell>> {
    // Contor pe zi (dayOfYear + year) pentru anul cerut, doar din antrenamentele din acel an
    val counts = HashMap<Long, Int>()
    workouts.forEach { w ->
        val wc = Calendar.getInstance().apply { timeInMillis = w.data }
        if (wc.get(Calendar.YEAR) == year) {
            val key = wc.get(Calendar.YEAR).toLong() * 1000 + wc.get(Calendar.DAY_OF_YEAR)
            counts[key] = (counts[key] ?: 0) + 1
        }
    }
    fun countOn(day: Calendar): Int {
        val key = day.get(Calendar.YEAR).toLong() * 1000 + day.get(Calendar.DAY_OF_YEAR)
        return (counts[key] ?: 0).coerceIn(0, 5)
    }

    val appLang = LanguageManager.getLanguage().ifEmpty { "en" }
    val monthFmt = SimpleDateFormat("MMM", Locale(appLang))
    val todayKey = today.get(Calendar.YEAR).toLong() * 1000 + today.get(Calendar.DAY_OF_YEAR)

    // Colonița de start: prima zi (luni) a săptămânii care conține 1 ian [year]
    val start = (Calendar.getInstance().apply {
        clear()
        set(year, Calendar.JANUARY, 1)
    }).apply {
        // du-te înapoi la LUNI (FIRST_DAY_OF_WEEK e duminică implicit în multe locale)
        val dow = get(Calendar.DAY_OF_WEEK)
        val back = ((dow - Calendar.MONDAY) + 7) % 7
        add(Calendar.DAY_OF_YEAR, -back)
    }

    val weeks = mutableListOf<List<YearHeatmapCell>>()
    val cursor = (start.clone() as Calendar)
    val dec31 = (Calendar.getInstance().apply {
        clear()
        set(year, Calendar.DECEMBER, 31)
    })
    while (!cursor.after(dec31)) {
        val week = ArrayList<YearHeatmapCell>(7)
        for (d in 0 until 7) {
            val inYear = cursor.get(Calendar.YEAR) == year
            val future = (cursor.get(Calendar.YEAR).toLong() * 1000 + cursor.get(Calendar.DAY_OF_YEAR)) > todayKey
            val label = if (inYear && cursor.get(Calendar.DAY_OF_MONTH) == 1 && cursor.get(Calendar.DAY_OF_MONTH) <= 28) monthFmt.format(cursor.time) else null
            week.add(
                YearHeatmapCell(
                    count = if (inYear && !future) countOn(cursor) else -1,
                    monthLabel = label
                )
            )
            cursor.add(Calendar.DAY_OF_YEAR, 1)
            if (cursor.get(Calendar.YEAR) > year) break
        }
        weeks.add(week)
    }
    return weeks
}

private fun formatKg(value: Double): String {
    return if (value >= 1000) "%.1fK".format(value / 1000) else "%.0f".format(value)
}

// Numere fără zecimale, cu separator de mii (1,240) — coloanele rămân aliniate.
private fun formatInt(value: Double): String =
    String.format(Locale.ROOT, "%,d", value.toInt())
