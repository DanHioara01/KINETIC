package com.example.kinetic

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.*
import android.annotation.SuppressLint
import androidx.compose.material3.pulltorefresh.pullToRefresh
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import coil.compose.rememberAsyncImagePainter
import com.example.kinetic.ui.theme.EncodeSansSemiExpanded
import com.example.kinetic.ui.theme.RecoveryOrange
import com.example.kinetic.ui.theme.RecoveryYellow
import com.example.kinetic.ui.components.AppGlassCard
import com.example.kinetic.ui.components.GradientHeroCard
import com.example.kinetic.ui.components.KineticBarSegment
import com.example.kinetic.ui.components.KineticPrimaryButton
import com.example.kinetic.ui.components.MetricTile
import com.example.kinetic.ui.components.MicroLabel
import com.example.kinetic.ui.components.StackedMacroBar
import com.example.kinetic.ui.components.StatusChip
import com.example.kinetic.ui.components.pressable
import com.example.kinetic.ui.theme.AppPalette
import com.example.kinetic.ui.theme.TanGold
import com.example.kinetic.ui.theme.appPalette
import com.example.kinetic.ui.theme.DarkBackground
import com.example.kinetic.ui.theme.LightBackground
import com.example.kinetic.ui.theme.JetBrainsMono
import com.example.kinetic.ui.theme.buttonBg
import com.example.kinetic.ui.theme.buttonText
import kotlinx.coroutines.delay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.sin
import java.util.Random
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters
import java.util.Calendar
import java.util.Locale
import com.example.kinetic.ui.theme.*

data class DashboardUiState(
    val profileName: String,
    val weekWorkoutCount: Int,
    val weekVolume: Double,
    val weekWorkoutDurationMs: Long,
    val lastWeekWorkoutCount: Int,
    val lastWeekVolume: Double,
    val currentStreak: Int,
    val bestStreak: Int,
    val weeklyTopExercise: String?,
    val todayCardioDistance: Double,
    val todayCardioDuration: Long,
    val todayCardioCalories: Double,
    val todayActiveDurationMs: Long,
    val totalSteps: Int
)

@SuppressLint("UnusedContentLambdaTargetStateParameter")
@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun DashboardScreen(
    state: DashboardUiState,
    todayWorkout: TodayWorkout?,
    strings: Strings,
    isDark: Boolean,
    isLbs: Boolean,
    onboardingProfile: UserOnboardingProfile,
    profilePhotoUri: String = "",
    profilePhotoVersion: Int = 0,
    bottomPadding: PaddingValues,
    innerPadding: PaddingValues,
    onStartWorkout: () -> Unit,
    onSetStepGoal: (Int) -> Unit,
    stepGoal: Int = 7000,
    isRefreshing: Boolean = false,
    onRefresh: () -> Unit = {},
    deloadDue: Boolean = false,
    onOpenDeload: () -> Unit = {},
    todayCalories: Double = 0.0,
    todayProtein: Double = 0.0,
    todayCarbs: Double = 0.0,
    todayFat: Double = 0.0,
    calorieTarget: Int = 0,
    onOpenFoodJournal: () -> Unit = {},
    dashboardUserId: String = "",
    initialMood: Int = 2,
    onMoodSelected: (Int) -> Unit = {},
    onMonthlyChallengeClick: (String) -> Unit = {},
    onOpenMonthlyChallenges: () -> Unit = {},
    isManualRestDay: Boolean = false
) {
    val p = appPalette(isDark)


    // ── Datele săptămânii pentru cardurile de la final (streak + istoric) ──
    val weekCtx = LocalContext.current
    var weekStats by remember(dashboardUserId) { mutableStateOf(WeekStats()) }
    LaunchedEffect(dashboardUserId, isRefreshing) {
        weekStats = withContext(Dispatchers.IO) {
            try {
                val db = AppDatabase.getDatabase(weekCtx)
                val cal = Calendar.getInstance()
                val dow = cal.get(Calendar.DAY_OF_WEEK) // 1 = duminică
                cal.add(Calendar.DAY_OF_YEAR, -(if (dow == 1) 6 else dow - 2))
                cal.set(Calendar.HOUR_OF_DAY, 0)
                cal.set(Calendar.MINUTE, 0)
                cal.set(Calendar.SECOND, 0)
                cal.set(Calendar.MILLISECOND, 0)
                val weekStart = cal.timeInMillis
                val workouts = db.antrenamentDao()
                    .getWorkoutsInPeriod(dashboardUserId, weekStart, weekStart + 7L * 86_400_000L)
                val ids = workouts.map { it.id }
                val setCounts = if (ids.isNotEmpty()) {
                    db.exercitiuDao().getSetCountsForWorkouts(ids).associate { it.antrenamentId to it.cnt }
                } else {
                    emptyMap<Long, Int>()
                }
                val volumes = MutableList(7) { 0.0 }
                val setsPerDay = MutableList(7) { 0 }
                val trainedDayIndices = mutableSetOf<Int>()
                workouts.forEach { w ->
                    val wc = Calendar.getInstance().apply { timeInMillis = w.data }
                    val idx = (wc.get(Calendar.DAY_OF_WEEK) + 5) % 7 // luni = 0
                    if (idx in 0..6) {
                        volumes[idx] += w.totalWeight
                        setsPerDay[idx] += setCounts[w.id] ?: 0
                        // Orice sesiune (forță, bodyweight, cardio) marchează ziua ca antrenată.
                        trainedDayIndices += idx
                    }
                }
                WeekStats(
                    dayVolumes = volumes,
                    daySets = setsPerDay,
                    totalSets = setsPerDay.sum(),
                    trainedDays = trainedDayIndices
                )
            } catch (e: Exception) {
                android.util.Log.w("Dashboard", "week stats failed", e)
                WeekStats()
            }
        }
    }

    // Mood: 1 = obosit, 2 = normal, 3 = energic
    var selectedMood by remember { mutableIntStateOf(initialMood) }
    val generatedTips = remember(onboardingProfile, selectedMood) {
        FitnessAssistant.generateTips(onboardingProfile, selectedMood)
    }

    val dayOfYear = remember { Calendar.getInstance().get(Calendar.DAY_OF_YEAR) }
    var activeTipIndex by remember(generatedTips) {
        mutableIntStateOf(if (generatedTips.isNotEmpty()) dayOfYear % generatedTips.size else 0)
    }

    val greeting = remember {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        when {
            hour < 12 -> strings.goodMorning
            hour < 18 -> strings.goodAfternoon
            else -> strings.goodEvening
        }
    }

    val pullToRefreshState = rememberPullToRefreshState()

    Box(modifier = Modifier.fillMaxSize().background(Color.Transparent)) {        Box(
            modifier = Modifier
                .padding(innerPadding)
                .pullToRefresh(
                    isRefreshing = isRefreshing,
                    state = pullToRefreshState,
                    onRefresh = onRefresh
                )
        ) {
            LazyColumn(
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 4.dp,
                    bottom = AppConstants.BOTTOM_NAV_PADDING
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // ── Header ────────────────────────────────────────────────
                item {
                        Column {
                            HeaderSection(
                                name = state.profileName,
                                greeting = greeting,
                                readyText = strings.readyForTraining,
                                accent = p.ac,
                                textPrimary = p.tp,
                                textSecondary = p.ts,
                                isDark = isDark,
                                profilePhotoUri = profilePhotoUri,
                                profilePhotoVersion = profilePhotoVersion
                            )
                            Spacer(Modifier.height(12.dp))
                            SyncStatusPill(
                                strings = strings,
                                isDark = isDark,
                                modifier = Modifier.padding(start = 2.dp)
                            )
                            Spacer(Modifier.height(8.dp))
                            WeekStrip(
                                accent = com.example.kinetic.ui.theme.Ember,
                                textPrimary = p.tp,
                                textSecondary = p.ts,
                                cardBg = p.cr,
                                isDark = isDark
                            )
                        }
                }

                // ── Today's workout (hero card) or rest day ─────────────
                item {
                        // O zi de repaus marcată manual arată tot cardul de repaus,
                        // nu antrenamentul programat pentru azi.
                        val cardWorkout = todayWorkout?.let { workout ->
                            if (isManualRestDay && workout.dayType == GymDayType.TRAINING) {
                                workout.copy(dayType = GymDayType.REST, exercises = emptyList())
                            } else {
                                workout
                            }
                        }
                        val workoutExercises = cardWorkout?.exercises ?: emptyList()

                        if (cardWorkout != null && cardWorkout.dayType == GymDayType.REST) {
                            RestDayCard(
                                todayWorkout = cardWorkout,
                                strings = strings,
                                p = p,
                                isDark = isDark
                            )
                        } else if (workoutExercises.isNotEmpty()) {
                            WorkoutHeroCard(
                                todayWorkout = todayWorkout,
                                onboardingProfile = onboardingProfile,
                                strings = strings,
                                accent = p.ac,
                                textPrimary = p.tp,
                                textSecondary = p.ts,
                                cardBg = p.cr,
                                isDark = isDark,
                                onStartWorkout = onStartWorkout
                            )
                        }
                }


                // ── Deload due banner ─────────────────────────────────────
                if (deloadDue) {
                    item {
                            DeloadDueBanner(
                                strings = strings,
                                p = p,
                                onClick = onOpenDeload
                            )
                    }
                }

                // ── Activity rings (existing card with step goal dialog) ─
                item {
                        DailyActivityCard(
                        strings = strings,
                        isDark = isDark,
                        cardBg = p.cr,
                        textPrimary = p.tp,
                        textSecondary = p.ts,
                        accent = p.ac,
                        iconBg = p.acs,
                        todayDistanceKm = state.todayCardioDistance,
                        todayDurationMs = state.todayActiveDurationMs,
                        todayCalories = state.todayCardioCalories,
                        stepsEstimate = state.totalSteps,
                        stepGoal = stepGoal,
                        onSetStepGoal = { goal -> onSetStepGoal(goal) }
                        )
                }

                // ── Today's fuel (food journal summary) ─────────────────
                if (calorieTarget > 0) {
                    item {
                            TodayFuelCard(
                                strings = strings,
                                p = p,
                                eatenKcal = todayCalories,
                                targetKcal = calorieTarget,
                                protein = todayProtein,
                                carbs = todayCarbs,
                                fat = todayFat,
                                onOpen = onOpenFoodJournal
                            )
                    }
                }

                // ── Mood selector (4 stări) ──────────────────────────────
                item {
                        MoodSelector(
                            selected = selectedMood,
                            onMoodSelected = { mood ->
                                selectedMood = mood
                                // Starea ajunge în prefs și remodelează antrenamentul de azi.
                                onMoodSelected(mood)
                            },
                            strings = strings,
                            accent = p.ac,
                            textPrimary = p.tp,
                            textSecondary = p.ts,
                            cardBg = p.cr,
                        isDark = isDark
                        )
                }

                // ── Tips card (mood + objective based) ───────────────────
                item {
                    if (generatedTips.isNotEmpty()) {
                        val currentTip = generatedTips.getOrNull(activeTipIndex)
                        if (currentTip != null) {
                            val (tipLabel, tipIcon) = when (currentTip.category) {
                                "performanta" -> Pair(strings.performLabel, androidx.compose.ui.graphics.vector.rememberVectorPainter(Icons.Default.TrendingUp))
                                "sfat_obiectiv" -> Pair(strings.goalLabel, androidx.compose.ui.graphics.vector.rememberVectorPainter(Icons.Default.EmojiEvents))
                                "sfat_tehnic" -> Pair(strings.technicalTip, androidx.compose.ui.graphics.vector.rememberVectorPainter(Icons.Default.Lightbulb))
                                "nutritie" -> Pair(strings.nutritionLabel, androidx.compose.ui.graphics.vector.rememberVectorPainter(Icons.Default.Restaurant))
                                "energie" -> Pair(strings.energizeLabel, androidx.compose.ui.graphics.vector.rememberVectorPainter(Icons.Default.Battery1Bar))
                                "recuperare" -> Pair(strings.recovery, androidx.compose.ui.graphics.vector.rememberVectorPainter(Icons.Default.Accessibility))
                                "motivatie" -> Pair(strings.motivationLabel, androidx.compose.ui.graphics.vector.rememberVectorPainter(Icons.Default.EmojiEvents))
                                "forteaza_te" -> Pair(strings.pushItLabel, androidx.compose.ui.graphics.vector.rememberVectorPainter(Icons.Default.BatteryFull))
                                else -> Pair(strings.performLabel, androidx.compose.ui.graphics.vector.rememberVectorPainter(Icons.Default.TrendingUp))
                            }

                            // Accent bar color per mood (1 tired, 2 normal, 3 energic)
                            // Monocrom + un accent: starea nu se mai codifică în trei nuanțe.
                            val accentBarColor = when (selectedMood) {
                                1 -> p.am
                                2 -> p.tp
                                else -> p.ac
                            }

                            // Badge-ul de categorie e o etichetă, nu o serie de date:
                            // un singur accent, diferența o face textul.
                            val categoryBadgeColor = p.ac

                            LaunchedEffect(activeTipIndex) {
                                delay(10000)
                                activeTipIndex = (activeTipIndex + 1) % generatedTips.size
                            }

                            AnimatedContent(
                                targetState = selectedMood,
                                transitionSpec = {
                                    slideInVertically(animationSpec = tween(400)) { it / 4 } + fadeIn(tween(300)) togetherWith
                                        slideOutVertically(animationSpec = tween(300)) { -it / 4 } + fadeOut(tween(200))
                                },
                                label = "moodTipEntrance"
                            ) { _ ->
                                AppGlassCard(
                                    modifier = Modifier
                                        .pressable {
                                            activeTipIndex = (activeTipIndex + 1) % generatedTips.size
                                        },
                                    p = p,
                                    cornerRadius = 24.dp,
                                    contentPadding = PaddingValues(0.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.height(IntrinsicSize.Min)
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .weight(1f)
                                                .padding(horizontal = 16.dp, vertical = 14.dp)
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = categoryBadgeColor.copy(alpha = 0.12f)
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    // Fără iconiță la Motivation + Push it (doar text).
                                                    val hideBadgeIcon = tipLabel == strings.motivationLabel || tipLabel == strings.pushItLabel
                                                    if (!hideBadgeIcon) {
                                                        Icon(
                                                            tipIcon,
                                                            contentDescription = null,
                                                            tint = if (tipLabel == strings.goalLabel) Color.Unspecified else categoryBadgeColor,
                                                            modifier = Modifier.size(if (tipLabel == strings.goalLabel) 16.dp else 14.dp)
                                                        )
                                                    }
                                                    Text(
                                                        tipLabel,
                                                        fontSize = 12.sp,
                                                        color = categoryBadgeColor,
                                                        fontWeight = FontWeight.SemiBold
                                                    )
                                                }
                                            }

                                            Spacer(Modifier.height(10.dp))

                                            AnimatedContent(
                                                targetState = TipsTranslator.translateTip(currentTip.text, LanguageManager.getLanguage()),
                                                transitionSpec = { fadeIn(tween(400)) togetherWith fadeOut(tween(200)) },
                                                label = "tipTransition"
                                            ) { tipText ->
                                                Text(
                                                    tipText,
                                                    fontSize = 13.sp,
                                                    color = p.ts,
                                                    lineHeight = 19.sp
                                                )
                                            }

                                            Spacer(Modifier.height(12.dp))

                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.Center
                                            ) {
                                                repeat(generatedTips.size) { i ->
                                                    Box(
                                                        modifier = Modifier
                                                            .size(if (i == activeTipIndex) 8.dp else 6.dp)
                                                            .background(
                                                                if (i == activeTipIndex) accentBarColor else p.ts.copy(alpha = 0.2f),
                                                                CircleShape
                                                            )
                                                    )
                                                    if (i < generatedTips.size - 1) {
                                                        Spacer(Modifier.width(6.dp))
                                                    }
                                                }
                                            }
                                        }
                                        Box(
                                            modifier = Modifier
                                                .width(3.dp)
                                                .fillMaxHeight()
                                                .background(accentBarColor)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // ── Weekly challenge ─────────────────────────────────────
                item(key = "monthly_challenges") {
                    MonthlyChallengeHomePager(
                        userId = dashboardUserId,
                        isDark = isDark,
                        strings = strings,
                        onChallengeClick = onMonthlyChallengeClick,
                        onOpenAll = onOpenMonthlyChallenges
                    )
                }

                // ── Streak + istoric săptămânal (la finalul paginii) ────
                item {
                    CurrentStreakCard(
                        currentStreak = state.currentStreak,
                        bestStreak = state.bestStreak,
                        trainedDays = weekStats.trainedDays,
                        strings = strings,
                        p = p,
                        isDark = isDark
                    )
                }
                item {
                    WeeklyHistoryCard(
                        weekVolume = state.weekVolume,
                        lastWeekVolume = state.lastWeekVolume,
                        weekWorkoutCount = state.weekWorkoutCount,
                        targetWorkouts = onboardingProfile.sessionsPerWeek,
                        weekDurationMs = state.weekWorkoutDurationMs,
                        sets = weekStats.totalSets,
                        dayVolumes = weekStats.dayVolumes,
                        isLbs = isLbs,
                        strings = strings,
                        p = p,
                        isDark = isDark
                    )
                }

            }
        }
    }
}

// ── WEEK STATS (streak + istoric) ──────────────────────────────────

private class WeekStats(
    val dayVolumes: List<Double> = List(7) { 0.0 },
    val daySets: List<Int> = List(7) { 0 },
    val totalSets: Int = 0,
    val trainedDays: Set<Int> = emptySet()
)

/** Fundalul comun al cardurilor de la finalul feed-ului: gradient închis + halou roșu. */
@Composable
private fun WeekCard(
    isDark: Boolean,
    accent: Color,
    shape: androidx.compose.ui.graphics.Shape,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                if (isDark) {
                    Brush.linearGradient(listOf(Color(0xFF121212), Color(0xFF1C1C1C)))
                } else {
                    Brush.linearGradient(listOf(Color(0xFFFFFFFF), Color(0xFFF2F2F2)))
                }
            )
            .border(1.dp, if (isDark) BorderFaintDark else BorderFaintLight, shape)
    ) {
        Column(modifier = Modifier.padding(14.dp), content = content)
    }
}

@Composable
private fun CurrentStreakCard(
    currentStreak: Int,
    bestStreak: Int,
    trainedDays: Set<Int>,
    strings: Strings,
    p: AppPalette,
    isDark: Boolean
) {
    val accent = p.ac
    val appLang = LanguageManager.getLanguage()
    val today = LocalDate.now()
    val monday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    val days = (0..6).map { monday.plusDays(it.toLong()) }
    val dayFmt = DateTimeFormatter.ofPattern("EEEEE", Locale(appLang))
    val todayIdx = today.dayOfWeek.value - 1
    val goalDays = 14
    val progress = (currentStreak.toFloat() / goalDays).coerceIn(0.03f, 1f)

    WeekCard(isDark, accent, RoundedCornerShape(22.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                strings.streakLabel.uppercase(),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp,
                color = accent,
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(p.tp.copy(alpha = 0.06f))
                    .border(1.dp, p.tp.copy(alpha = 0.12f), RoundedCornerShape(50))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    "${strings.bestStreak}: $bestStreak",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = p.ts
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                "$currentStreak",
                fontSize = 62.sp,
                lineHeight = 62.sp,
                fontWeight = FontWeight.Black,
                color = p.tp
            )
            Spacer(Modifier.width(8.dp))
            Text(
                strings.days,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = accent,
                modifier = Modifier.padding(bottom = 9.dp)
            )
        }
        Spacer(Modifier.height(2.dp))
        Text(
            strings.currentStreakLabel,
            fontSize = 13.sp,
            color = p.ts
        )
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            days.forEachIndexed { index, day ->
                val active = index in trainedDays
                val isToday = index == todayIdx
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(if (active) accent else Color.Transparent)
                            .border(
                                width = if (isToday) 1.5.dp else 1.dp,
                                color = when {
                                    active -> accent
                                    isToday -> accent
                                    else -> p.ts.copy(alpha = 0.25f)
                                },
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "${day.dayOfMonth}",
                            fontSize = 13.sp,
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.Bold,
                            color = when {
                                active -> Color.White
                                isToday -> accent
                                else -> p.ts.copy(alpha = 0.65f)
                            }
                        )
                    }
                    Spacer(Modifier.height(5.dp))
                    Text(
                        day.format(dayFmt).uppercase(),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isToday) accent else p.ts.copy(alpha = 0.6f)
                    )
                }
            }
        }
        Spacer(Modifier.height(18.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                strings.goal.uppercase(),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp,
                color = p.ts,
                modifier = Modifier.weight(1f)
            )
            Text(
                "$currentStreak / $goalDays ${strings.days}",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = p.tp
            )
        }
        Spacer(Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(50))
                .background(p.ts.copy(alpha = 0.16f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(50))
                    .background(
                        Brush.horizontalGradient(listOf(accent.copy(alpha = 0.65f), accent))
                    )
            )
        }
    }
}

@Composable
private fun WeeklyHistoryCard(
    weekVolume: Double,
    lastWeekVolume: Double,
    weekWorkoutCount: Int,
    targetWorkouts: Int,
    weekDurationMs: Long,
    sets: Int,
    dayVolumes: List<Double>,
    isLbs: Boolean,
    strings: Strings,
    p: AppPalette,
    isDark: Boolean
) {
    val accent = p.ac
    val appLang = LanguageManager.getLanguage()
    val today = LocalDate.now()
    val monday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    val sunday = monday.plusDays(6)
    val dayFmt = DateTimeFormatter.ofPattern("EEEEE", Locale(appLang))
    val rangeFmt = DateTimeFormatter.ofPattern("d MMM", Locale(appLang))

    val factor = if (isLbs) 2.20462 else 1.0
    val unit = if (isLbs) "lb" else "kg"
    val shownVolume = weekVolume * factor
    val deltaPct = if (lastWeekVolume > 1.0 && weekVolume > 0.0) {
        ((weekVolume - lastWeekVolume) / lastWeekVolume * 100).toInt()
    } else {
        null
    }
    val totalMinutes = (weekDurationMs / 60000L).toInt()
    val hours = totalMinutes / 60
    val minutes = totalMinutes % 60
    val maxVolume = dayVolumes.maxOrNull() ?: 0.0
    val weekLabels = (0..6).map { monday.plusDays(it.toLong()) }
    val todayIdx = today.dayOfWeek.value - 1

    fun shortVolume(v: Double): String = when {
        v <= 0.0 -> "0"
        v >= 1000.0 -> String.format(Locale.ROOT, "%.1fk", v / 1000.0)
        else -> String.format(Locale.ROOT, "%.0f", v)
    }

    WeekCard(isDark, accent, RoundedCornerShape(22.dp)) {
        Row(verticalAlignment = Alignment.Top) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    strings.weeklyHistory.uppercase(),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp,
                    color = accent
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    strings.thisWeek,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Black,
                    color = p.tp
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(p.tp.copy(alpha = 0.06f))
                    .border(1.dp, p.tp.copy(alpha = 0.12f), RoundedCornerShape(50))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    "${monday.format(rangeFmt)} – ${sunday.format(rangeFmt)}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = p.ts
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        Text(
            strings.volume.uppercase(),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.5.sp,
            color = p.ts.copy(alpha = 0.8f)
        )
        Spacer(Modifier.height(2.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                String.format(Locale.ROOT, "%,.0f", shownVolume),
                fontSize = 40.sp,
                lineHeight = 44.sp,
                fontWeight = FontWeight.Black,
                color = p.tp
            )
            Spacer(Modifier.width(6.dp))
            Text(
                unit,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = accent,
                modifier = Modifier.padding(bottom = 6.dp)
            )
        }
        if (deltaPct != null) {
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(accent.copy(alpha = 0.12f))
                    .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(50))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    if (deltaPct >= 0) Icons.Default.TrendingUp else Icons.Default.TrendingDown,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    if (deltaPct >= 0) "+$deltaPct%" else "$deltaPct%",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = accent
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(accent.copy(alpha = 0.16f))
        )
        Spacer(Modifier.height(14.dp))
        Row(verticalAlignment = Alignment.Top) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    strings.workouts.uppercase(),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp,
                    color = p.ts.copy(alpha = 0.8f)
                )
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        "$weekWorkoutCount",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Black,
                        color = p.tp
                    )
                    Text(
                        "/${if (targetWorkouts > 0) targetWorkouts else 6}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = p.ts,
                        modifier = Modifier.padding(bottom = 2.dp)
                    )
                }
            }
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(40.dp)
                    .background(p.tp.copy(alpha = 0.12f))
            )
            Column(modifier = Modifier.weight(1f).padding(start = 12.dp)) {
                Text(
                    strings.duration.uppercase(),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp,
                    color = p.ts.copy(alpha = 0.8f)
                )
                Spacer(Modifier.height(4.dp))
                if (hours > 0) {
                    Text("${hours}h", fontSize = 22.sp, fontWeight = FontWeight.Black, color = p.tp)
                    Text("${minutes}m", fontSize = 18.sp, fontWeight = FontWeight.Black, color = p.tp)
                } else {
                    Text("${minutes}m", fontSize = 22.sp, fontWeight = FontWeight.Black, color = p.tp)
                }
            }
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(40.dp)
                    .background(p.tp.copy(alpha = 0.12f))
            )
            Column(modifier = Modifier.weight(1f).padding(start = 12.dp)) {
                Text(
                    strings.sets.uppercase(),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp,
                    color = p.ts.copy(alpha = 0.8f)
                )
                Spacer(Modifier.height(4.dp))
                Text("$sets", fontSize = 22.sp, fontWeight = FontWeight.Black, color = p.tp)
            }
        }
        Spacer(Modifier.height(14.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(p.tp.copy(alpha = 0.08f))
        )
        Spacer(Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            dayVolumes.forEachIndexed { index, value ->
                val fraction = if (maxVolume > 0) (value / maxVolume).toFloat() else 0f
                val barHeight = if (value > 0) (74f * fraction).coerceAtLeast(10f) else 5f
                val isToday = index == todayIdx
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        shortVolume(value),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isToday) accent else p.ts.copy(alpha = 0.85f)
                    )
                    Spacer(Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .width(18.dp)
                            .height(barHeight.dp)
                            .clip(RoundedCornerShape(50))
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        accent.copy(alpha = if (value > 0) 0.85f else 0.18f),
                                        accent.copy(alpha = if (value > 0) 1f else 0.18f)
                                    )
                                )
                            )
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        weekLabels[index].format(dayFmt).uppercase(),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isToday) accent else p.ts.copy(alpha = 0.6f)
                    )
                }
            }
        }
    }
}

// ── HEADER ─────────────────────────────────────────────────────────

// Typing loop pe greeting: tasteaza fraza, pauza, sterge, urmatoarea fraza.
// Alterneaza greeting-ul zilei cu invitatia la antrenament, la nesfarsit.
@Composable
private fun TypingGreeting(
    greeting: String,
    readyText: String
) {
    val phrases = remember(greeting, readyText) {
        listOf(greeting.uppercase(), readyText.uppercase()).filter { it.isNotBlank() }
    }
    var text by remember { mutableStateOf("") }
    LaunchedEffect(phrases) {
        if (phrases.isEmpty()) return@LaunchedEffect
        var idx = 0
        while (true) {
            val phrase = phrases[idx % phrases.size]
            for (i in 1..phrase.length) {
                text = phrase.take(i)
                delay(70)
            }
            delay(1400)
            for (i in phrase.length - 1 downTo 0) {
                text = phrase.take(i)
                delay(35)
            }
            delay(300)
            idx++
        }
    }
    MicroLabel(text, color = com.example.kinetic.ui.theme.Ember, fontSize = 12.sp)
}

@Composable
private fun HeaderSection(
    name: String,
    greeting: String,
    readyText: String,
    accent: Color,
    textPrimary: Color,
    textSecondary: Color,
    isDark: Boolean,
    profilePhotoUri: String = "",
    profilePhotoVersion: Int = 0
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            TypingGreeting(greeting = greeting, readyText = readyText)
            Spacer(Modifier.height(2.dp))
            // Nume lung: mai mic + la exact 2 cuvinte, câte unul pe rând
            val words = name.trim().split("\\s+".toRegex()).filter { it.isNotBlank() }
            val displayName = if (words.size == 2) {
                words.joinToString("\n").uppercase()
            } else {
                name.uppercase()
            }
            Text(
                text = displayName,
                fontFamily = EncodeSansSemiExpanded,
                fontWeight = FontWeight.Medium,
                fontSize = 26.sp,
                color = textPrimary,
                letterSpacing = (-0.52).sp,
                lineHeight = 29.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

// ── WEEK STRIP ─────────────────────────────────────────────────────

@Composable
private fun WeekStrip(
    accent: Color,
    textPrimary: Color,
    textSecondary: Color,
    cardBg: Color,
    isDark: Boolean
) {
    val today = LocalDate.now()
    val monday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    val appLang = LanguageManager.getLanguage()
    val dayFmt = DateTimeFormatter.ofPattern("EEE", Locale(appLang))
    val days = (0..6).map { monday.plusDays(it.toLong()) }
    val labels = days.map { it.format(dayFmt).replaceFirstChar { c -> c.uppercaseChar() } }
    val nums = days.map { it.dayOfMonth }
    val todayIndex = today.dayOfWeek.value - 1 // Mon=0
    val completedIndices = (0 until todayIndex).toSet()
    val borderColor = if (isDark) BorderFaintDark else BorderFaintLight

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(0.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        border = BorderStroke(1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            days.forEachIndexed { index, _ ->
                val isToday = index == todayIndex
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isToday) accent.copy(alpha = 0.16f) else Color.Transparent)
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = labels[index],
                        fontSize = 12.sp,
                        letterSpacing = 0.5.sp,
                        color = if (isToday) accent else textSecondary.copy(alpha = 0.7f)
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = nums[index].toString(),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = JetBrainsMono,
                        color = if (isToday) accent else textPrimary.copy(alpha = 0.8f)
                    )
                    if (index in completedIndices) {
                        Spacer(Modifier.height(3.dp))
                        Box(modifier = Modifier.size(4.dp).clip(CircleShape).background(LiveGreen))
                    }
                }
            }
        }
    }
}

// ── STREAK CARD ────────────────────────────────────────────────────

@Composable
private fun StreakCard(
    streak: Int,
    bestStreak: Int,
    accent: Color,
    textPrimary: Color,
    textSecondary: Color,
    cardBg: Color,
    isDark: Boolean,
    strings: Strings
) {
    val infiniteTransition = rememberInfiniteTransition(label = "flame")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )
    val borderColor = if (isDark) AccentBorderSoft else accent.copy(alpha = 0.12f)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = accent.copy(alpha = 0.08f)),
        border = BorderStroke(1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .graphicsLayer { scaleX = pulse; scaleY = pulse }
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.LocalFireDepartment,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(19.dp)
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = strings.streakLabel,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    color = textPrimary
                )
                Text(
                    text = "${strings.bestStreak}: $bestStreak ${strings.days}",
                    fontSize = 12.sp,
                    fontFamily = JetBrainsMono,
                    color = textSecondary
                )
            }
            Text(
                text = "$streak",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 30.sp,
                fontFamily = JetBrainsMono,
                color = accent
            )
        }
    }
}

// ── MOOD SELECTOR (3 stări) ────────────────────────────────────────

@Composable
private fun MoodSelector(
    selected: Int,
    onMoodSelected: (Int) -> Unit,
    strings: Strings,
    accent: Color,
    textPrimary: Color,
    textSecondary: Color,
    cardBg: Color,
    isDark: Boolean
) {
    val moods = listOf(
        Triple(1, R.drawable.ic_mood_tired, strings.tiredLabel),     // Obosit
        Triple(2, R.drawable.ic_mood_normal, strings.normalLabel),   // Normal
        Triple(3, R.drawable.ic_mood_energic, strings.energeticLabel) // Energic
    )
    val borderColor = if (isDark) BorderFaintDark else BorderFaintLight
    // Selecția folosește accentul aplicației — verdele separat ieșea din paletă.
    val selectedColor = accent

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = strings.howDoYouFeel.uppercase(),
                fontSize = 12.sp,
                letterSpacing = 2.sp,
                color = textSecondary,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                moods.forEach { (mood, iconRes, label) ->
                    val isActive = mood == selected
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isActive) selectedColor.copy(alpha = 0.12f) else Color.Transparent)
                            .border(
                                1.dp,
                                if (isActive) selectedColor.copy(alpha = 0.35f) else borderColor,
                                RoundedCornerShape(10.dp)
                            )
                            .pressable { onMoodSelected(mood) }
                            .padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Image(
                            painter = painterResource(iconRes),
                            contentDescription = null,
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = label,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            fontWeight = FontWeight.Medium,
                            color = if (isActive) selectedColor else textSecondary
                        )
                    }
                }
            }
        }
    }
}

// ── WORKOUT HERO CARD ──────────────────────────────────────────────

@Composable
private fun WorkoutHeroCard(
    todayWorkout: TodayWorkout?,
    onboardingProfile: UserOnboardingProfile,
    strings: Strings,
    accent: Color,
    textPrimary: Color,
    textSecondary: Color,
    cardBg: Color,
    isDark: Boolean,
    onStartWorkout: () -> Unit
) {
    val workoutExercises = todayWorkout?.exercises ?: emptyList()
    val estimatedMinutes = estimateWorkoutMinutes(workoutExercises)

    // Ce a setat utilizatorul la onboarding decide titlul, imaginea și gradientul.
    val goal = onboardingProfile.goal
    val goalTitle = when (goal) {
        "strength" -> strings.goalStrength.uppercase()
        "mass" -> strings.goalMass.uppercase()
        "weight_loss" -> "CARDIO"
        "maintenance" -> strings.goalMaintenance.uppercase()
        else -> strings.todaysWorkout.uppercase()
    }
    val heroImage = when (goal) {
        "strength" -> R.drawable.hero_strength
        "mass" -> R.drawable.hero_mass
        "weight_loss" -> R.drawable.hero_cardio
        else -> R.drawable.hero_maintenance
    }
    val gradient = when (goal) {
        "strength" -> listOf(Color(0xFF2A0F22), Color(0xFF6E3318), Color(0xFFC7611F))
        "mass" -> listOf(Color(0xFF04162E), Color(0xFF0F4A63), Color(0xFF1E8C8C))
        "weight_loss" -> listOf(Color(0xFF24081C), Color(0xFF7E1D40), Color(0xFFC2456B))
        else -> listOf(Color(0xFF0B1F14), Color(0xFF2F5B26), Color(0xFF7A8C34))
    }

    // Eticheta de sus sunt grupele exercițiilor chiar afișate, deci cardul nu poate
    // spune „UPPER BODY” într-o zi de picioare sau de spate.
    val focusGroups = remember(todayWorkout, strings) {
        workoutFocusGroups(workoutExercises, todayWorkout?.muscleGroups ?: emptyList())
    }
    val splitLabel = if (focusGroups.isEmpty()) {
        strings.todaysWorkout.uppercase()
    } else {
        WorkoutCycleGenerator.formatFocusGroups(focusGroups, strings).uppercase()
    }

    val enter = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        enter.animateTo(1f, tween(durationMillis = 150, easing = EaseOutCubic))
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1160f / 700f)
            .clip(RoundedCornerShape(24.dp))
            .background(Brush.linearGradient(gradient))
            .graphicsLayer {
                val e = enter.value
                alpha = e
                scaleX = 0.96f + 0.04f * e
                scaleY = 0.96f + 0.04f * e
                translationY = (1f - e) * 24.dp.toPx()
            }
    ) {
        BoxWithConstraints(modifier = Modifier.matchParentSize()) {
            Image(
                painter = painterResource(id = heroImage),
                contentDescription = goalTitle,
                contentScale = ContentScale.Fit,
                alignment = Alignment.BottomCenter,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .fillMaxHeight()
                    .width(maxWidth * 0.46f)
            )

            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(0.60f)
                    .padding(start = 18.dp, top = 18.dp, bottom = 16.dp, end = 8.dp)
            ) {
                var badgeTextSize by remember(splitLabel) { mutableStateOf(10.sp) }
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(percent = 50))
                        .background(Color.Black)
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Filled.FitnessCenter,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(Modifier.width(7.dp))
                    Text(
                        splitLabel,
                        color = Color.White,
                        fontSize = badgeTextSize,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                        fontFamily = EncodeSansSemiExpanded,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                        onTextLayout = { result ->
                            if (result.hasVisualOverflow && badgeTextSize > 7.sp) {
                                badgeTextSize = (badgeTextSize.value - 0.5f).sp
                            }
                        }
                    )
                }

                Spacer(Modifier.height(10.dp))

                if (todayWorkout?.isDeloadActive == true) {
                    Text(
                        strings.deloadActiveThisWeek,
                        color = RecoveryOrange,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(4.dp))
                }

                // Titlul stă pe un singur rând: mărimea scade treptat până încape,
                // deci „MUSCLE MASS” (sau traducerea lui) nu se mai rupe pe două
                // linii, indiferent de limbă sau lățimea ecranului.
                var titleSize by remember(goalTitle) { mutableStateOf(32.sp) }
                Text(
                    goalTitle,
                    fontFamily = EncodeSansSemiExpanded,
                    fontWeight = FontWeight.Bold,
                    fontSize = titleSize,
                    lineHeight = titleSize,
                    letterSpacing = (-0.5).sp,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    softWrap = false,
                    onTextLayout = { result ->
                        if (result.hasVisualOverflow && titleSize > 18.sp) {
                            titleSize = (titleSize.value - 2).sp
                        }
                    }
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "~$estimatedMinutes min",
                    fontFamily = JetBrainsMono,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp,
                    color = Color.White.copy(alpha = 0.9f)
                )

                Spacer(Modifier.weight(1f))

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(percent = 50))
                        .background(Color.Black)
                        .pressable { onStartWorkout() }
                        .padding(start = 18.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        strings.startWorkout.uppercase(),
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp
                    )
                    Spacer(Modifier.width(10.dp))
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(Color.White),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Filled.PlayArrow,
                            contentDescription = null,
                            tint = Color.Black,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StaggeredIn(delayMs: Long, content: @Composable () -> Unit) {
    val p = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(delayMs)
        p.animateTo(1f, spring(dampingRatio = 0.85f, stiffness = 320f))
    }
    Box(
        Modifier.graphicsLayer {
            val e = p.value
            alpha = e
            translationY = (1f - e) * 12.dp.toPx()
        }
    ) { content() }
}

@Composable
private fun WorkoutMeta(icon: ImageVector, value: String, textColor: Color = com.example.kinetic.ui.theme.Cream) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(12.dp), tint = com.example.kinetic.ui.theme.TanGoldDial)
        Spacer(Modifier.width(6.dp))
        Text(
            value,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = JetBrainsMono,
            color = textColor
        )
    }
}

@Composable
private fun StartWorkoutButton(label: String, accent: Color, isDark: Boolean, onClick: () -> Unit) {
    // Animația shine (măturare luminoasă) — păstrată, fundalul rămâne solid.
    val infiniteTransition = rememberInfiniteTransition(label = "shine")
    val shineOffset by infiniteTransition.animateFloat(
        initialValue = -1f,
        targetValue = 2f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shine"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(accent)
            .pressable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val shineX = shineOffset * size.width
            drawRect(
                brush = Brush.horizontalGradient(
                    listOf(
                        Color.Transparent,
                        Color.White.copy(alpha = 0.18f),
                        Color.Transparent
                    ),
                    startX = shineX - size.width * 0.3f,
                    endX = shineX + size.width * 0.3f
                ),
                size = size
            )
        }
        Text(
            text = label,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            letterSpacing = 1.sp,
            color = Color.White
        )
    }
}

// ── REST DAY CARD ──────────────────────────────────────────────────

@Composable
private fun RestDayCard(
    todayWorkout: TodayWorkout,
    strings: Strings,
    p: AppPalette,
    isDark: Boolean
) {
    val appLang = LanguageManager.getLanguage()
    val accent = p.ac
    val cardShape = RoundedCornerShape(26.dp)

    // Următoarea sesiune vine din același generator ca „Today's workout”,
    // deci ziua, grupele și durata sunt exact ce vei face atunci.
    val next = remember(todayWorkout) { nextSessionPreview(todayWorkout) }
    val nextDayName = remember(appLang, next.date) {
        (next.date ?: LocalDate.now().plusDays(1))
            .format(DateTimeFormatter.ofPattern("EEEE", Locale(appLang)))
            .replaceFirstChar { it.uppercase() }
    }
    val nextFocusLabel = if (next.muscleGroups.isEmpty()) {
        strings.recovery.ifBlank { "Recovery" }
    } else {
        WorkoutCycleGenerator.formatFocusGroups(next.muscleGroups, strings)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(
                if (isDark) {
                    Brush.linearGradient(listOf(Color(0xFF121212), Color(0xFF1C1C1C)))
                } else {
                    Brush.linearGradient(listOf(Color(0xFFFFFFFF), Color(0xFFF2F2F2)))
                }
            )
            .border(1.dp, accent.copy(alpha = if (isDark) 0.22f else 0.16f), cardShape)
    ) {
        // Halou roșu discret în colțul de sus — lumina din referință, în accentul aplicației.
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            accent.copy(alpha = if (isDark) 0.16f else 0.10f),
                            Color.Transparent
                        ),
                        center = Offset.Unspecified,
                        radius = 360f
                    )
                )
        )
        Column(modifier = Modifier.padding(18.dp)) {
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = if (isDark) 0.10f else 0.08f))
                    .border(1.dp, accent.copy(alpha = 0.35f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.NightsStay,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(Modifier.height(16.dp))
            Text(
                strings.recovery.ifBlank { "Recovery" }.uppercase(),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp,
                color = accent
            )
            Spacer(Modifier.height(6.dp))
            Text(
                strings.todayYouRest,
                fontSize = 26.sp,
                lineHeight = 30.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = (-0.5).sp,
                color = p.tp
            )
            Spacer(Modifier.height(8.dp))
            Text(
                strings.restDayMessage,
                fontSize = 13.sp,
                lineHeight = 19.sp,
                color = p.ts
            )
            Spacer(Modifier.height(16.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(accent.copy(alpha = 0.18f))
            )
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        strings.next.ifBlank { "Next" }.uppercase(),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp,
                        color = p.ts
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "$nextDayName · $nextFocusLabel",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = p.tp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (next.minutes > 0) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "~${next.minutes} min",
                            fontFamily = JetBrainsMono,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = p.ts
                        )
                    }
                }

            }
        }
    }
}

// ── DELOAD DUE BANNER ──────────────────────────────────────────────

@Composable
private fun DeloadDueBanner(
    strings: Strings,
    p: AppPalette,
    onClick: () -> Unit
) {
    val accent = RecoveryYellow // same theme color RestDayScreen uses for the "time for deload" state
    AppGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .pressable(onClick = onClick),
        p = p,
        cornerRadius = 14.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .background(accent.copy(alpha = 0.15f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Warning,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    strings.timeForDeload,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = p.tp
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    strings.deloadDueBanner,
                    fontSize = 12.sp,
                    color = p.ts,
                    lineHeight = 15.sp
                )
            }
            Icon(
                Icons.Default.ChevronRight,
                contentDescription = null,
                tint = p.ts,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

// ── TODAY'S FUEL (rezumat Food Journal pe pagina acasă) ─────────────
// Arată caloriile rămase din ținta zilnică + macrourile mâncate azi.
// Tap → deschide Food Journal. Ascuns cand nu exista tinta (profil incomplet).
@Composable
private fun TodayFuelCard(
    strings: Strings,
    p: AppPalette,
    eatenKcal: Double,
    targetKcal: Int,
    protein: Double,
    carbs: Double,
    fat: Double,
    onOpen: () -> Unit
) {
    val remaining = (targetKcal - eatenKcal).coerceAtLeast(0.0)
    val hasEntries = eatenKcal > 0
    AppGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .pressable { onOpen() },
        p = p,
        cornerRadius = 10.dp,
        contentPadding = PaddingValues(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                MicroLabel(
                    strings.todaysMacros.ifBlank { "Today's Macros" },
                    color = p.ts,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = p.ts,
                    modifier = Modifier.size(18.dp)
                )
            }
            Row(verticalAlignment = Alignment.Bottom) {
                AnimatedContent(
                    targetState = remaining.toInt(),
                    transitionSpec = {
                        (fadeIn(animationSpec = tween(300)) + slideInVertically { it / 3 }) togetherWith
                            (fadeOut(animationSpec = tween(200)) + slideOutVertically { -it / 3 })
                    },
                    label = "fuelKcal"
                ) { kcalNow ->
                    Text(
                        "$kcalNow",
                        fontFamily = EncodeSansSemiExpanded,
                        fontWeight = FontWeight.Medium,
                        fontSize = 40.sp,
                        letterSpacing = (-0.8).sp,
                        color = p.tp
                    )
                }
                Spacer(Modifier.width(8.dp))
                Column(modifier = Modifier.padding(bottom = 6.dp)) {
                    Text(
                        strings.kcal.ifBlank { "kcal" },
                        color = p.tp,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        fontFamily = JetBrainsMono
                    )
                    Text(
                        "${eatenKcal.toInt()} / $targetKcal • ${strings.remaining}",
                        color = p.ts,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            if (hasEntries) {
                val pk = (protein * 4).toFloat()
                val ck = (carbs * 4).toFloat()
                val fk = (fat * 9).toFloat()
                StackedMacroBar(
                    segments = listOf(
                        KineticBarSegment(pk, p.ac),
                        KineticBarSegment(ck, TanGold),
                        KineticBarSegment(fk, FatMacro)
                    ),
                    height = 10
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    FuelMacroDot(p.ac, "${protein.toInt()}g ${strings.proteinLabel}", p)
                    FuelMacroDot(TanGold, "${carbs.toInt()}g ${strings.carbsLabel}", p)
                    FuelMacroDot(FatMacro, "${fat.toInt()}g ${strings.fatLabel}", p)
                }
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = null,
                        tint = p.ac,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        strings.addToJournal.ifBlank { "Add" },
                        color = p.ac,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun FuelMacroDot(color: Color, text: String, p: AppPalette) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(Modifier.width(5.dp))
        Text(
            text,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = p.ts
        )
    }
}
