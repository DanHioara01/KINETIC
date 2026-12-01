package com.example.kinetic

import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import com.example.kinetic.ui.components.pressable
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kinetic.shared.ExerciseSeed
import com.example.kinetic.shared.exerciseIdFor
import com.example.kinetic.shared.exerciseSeedList
import com.example.kinetic.ui.components.AppGlassCard
import com.example.kinetic.ui.components.InPageTopActions
import com.example.kinetic.ui.theme.AppPalette
import com.example.kinetic.ui.theme.appPalette
import com.example.kinetic.ui.theme.BarlowCondensed
import com.example.kinetic.ui.theme.EncodeSansSemiExpanded
import com.example.kinetic.ui.theme.Inter
import com.example.kinetic.ui.theme.JetBrainsMono
import com.example.kinetic.ui.theme.MediumTeal
import com.example.kinetic.ui.theme.TanGold
import com.example.kinetic.ui.theme.RecoveryOrange
import com.example.kinetic.ui.theme.RecoveryTrack
import coil.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale
import java.time.format.DateTimeFormatter
import java.util.Locale
import androidx.compose.foundation.Canvas
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import kotlinx.coroutines.delay
import com.example.kinetic.ui.theme.*

@Composable
fun TodayWorkoutScreen(
    todayWorkout: TodayWorkout?,
    strings: Strings,
    isDark: Boolean,
    isLbs: Boolean = false,
    onStartExercise: (String, String) -> Unit,
    onSaveExercise: (String, String) -> Unit,
    onBack: () -> Unit,
    onOpenSpotify: () -> Unit = {},
    recoveryMap: Map<String, Double> = emptyMap(),
    goalKey: String = "",
    exerciseSummaries: Map<String, ExerciseSummary> = emptyMap(),
    lastSessions: Map<String, LastExerciseSession> = emptyMap(),
    equipmentByName: Map<String, String> = emptyMap(),
    preferencesManager: PreferencesManager? = null,
    onSessionStop: (elapsedMs: Long, grupa: String, startMs: Long) -> Unit = { _, _, _ -> },
    isManualRestDay: Boolean = false
) {
    val p = appPalette(isDark)

    if (todayWorkout == null) {
        val appLang = LanguageManager.getLanguage()
        val todayDayName = java.time.LocalDate.now().format(
            DateTimeFormatter.ofPattern("EEEE", Locale(appLang))
        ).replaceFirstChar { it.uppercase() }

        RestDayContent(
            strings = strings,
            p = p,
            cycleLabel = "",
            dayName = todayDayName,
            onBack = onBack
        )
        return
    }

    val appLang = LanguageManager.getLanguage()
    val dayName = todayWorkout.date.format(
        DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale(appLang))
    )

    if (isManualRestDay || todayWorkout.dayType == GymDayType.REST) {
        val restDayName = todayWorkout.date.format(
            DateTimeFormatter.ofPattern("EEEE", Locale(appLang))
        ).replaceFirstChar { it.uppercase() }
        // Același „Next” ca pe dashboard: ziua, grupele și durata sesiunii următoare.
        val next = remember(todayWorkout) { nextSessionPreview(todayWorkout) }

        RestDayContent(
            strings = strings,
            p = p,
            cycleLabel = "${strings.dayLabel} ${todayWorkout.dayInCycle} ${strings.ofCycle} · $restDayName",
            dayName = "",
            nextSessionDate = next.date,
            nextMuscleGroups = next.muscleGroups,
            nextMinutes = next.minutes,
            onBack = onBack
        )
    } else {
        CycleWorkoutContent(
            todayWorkout = todayWorkout,
            dayName = dayName,
            strings = strings,
            isDark = isDark,
            isLbs = isLbs,
            p = p,
            onStartExercise = onStartExercise,
            onSaveExercise = onSaveExercise,
            onBack = onBack,
            onOpenSpotify = onOpenSpotify,
            recoveryMap = recoveryMap,
            goalKey = goalKey,
            exerciseSummaries = exerciseSummaries,
            lastSessions = lastSessions,
            equipmentByName = equipmentByName,
            preferencesManager = preferencesManager,
            onSessionStop = onSessionStop
        )
    }
}

@Composable
private fun RestDayContent(
    strings: Strings,
    p: AppPalette,
    cycleLabel: String = "",
    dayName: String = "",
    nextSessionDate: java.time.LocalDate? = null,
    nextMuscleGroups: List<String> = emptyList(),
    nextMinutes: Int = 0,
    onBack: () -> Unit
) {
    val appLang = LanguageManager.getLanguage()
    val nextFocusLabel = if (nextMuscleGroups.isEmpty()) {
        strings.recovery.ifBlank { "Recovery" }
    } else {
        WorkoutCycleGenerator.formatFocusGroups(nextMuscleGroups, strings)
    }
    val nextDayName = remember(appLang, nextSessionDate) {
        (nextSessionDate ?: java.time.LocalDate.now().plusDays(1))
            .format(DateTimeFormatter.ofPattern("EEEE", Locale(appLang)))
            .replaceFirstChar { it.uppercase() }
    }
    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = AppConstants.BOTTOM_NAV_PADDING),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            InPageTopActions(
                onBack = onBack,
                horizontalPadding = 0.dp
            )
        }
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (dayName.isNotEmpty()) {
                    Text(dayName, fontSize = 12.sp, color = p.ts, fontWeight = FontWeight.Medium)
                }
                if (cycleLabel.isNotEmpty()) {
                    Text(cycleLabel, fontSize = 12.sp, color = p.ts)
                }
            }
        }

        item {
            AppGlassCard(
                modifier = Modifier.fillMaxWidth(),
                p = p,
                cornerRadius = 24.dp,
                contentPadding = PaddingValues(32.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        Icons.Default.Bedtime,
                        contentDescription = null,
                        tint = p.ac,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(Modifier.height(20.dp))
                    Text(
                        strings.todayYouRest.uppercase(),
                        fontFamily = EncodeSansSemiExpanded,
                        fontSize = 28.sp,
                        color = p.tp,
                        letterSpacing = 2.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        strings.restDayMessage,
                        fontSize = 15.sp,
                        color = p.ts,
                        textAlign = TextAlign.Center,
                        lineHeight = 22.sp
                    )
                    Spacer(Modifier.height(24.dp))
                    AppGlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        p = p,
                        cornerRadius = 16.dp,
                        contentPadding = PaddingValues(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                Icons.Default.Lightbulb,
                                contentDescription = null,
                                tint = p.ac,
                                modifier = Modifier.size(24.dp)
                            )
                            Text(
                                strings.restDayTip,
                                fontSize = 13.sp,
                                color = p.ts,
                                lineHeight = 18.sp
                            )
                        }
                    }
                }
            }
        }

        // Aceeași informație ca pe cardul de repaus de pe dashboard.
        if (nextSessionDate != null) {
            item {
                AppGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    p = p,
                    cornerRadius = 20.dp,
                    contentPadding = PaddingValues(18.dp)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            strings.next.ifBlank { "Next" }.uppercase(),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.5.sp,
                            color = p.ts
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "$nextDayName · $nextFocusLabel",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = p.tp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (nextMinutes > 0) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "~$nextMinutes min",
                                fontFamily = JetBrainsMono,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = p.ac
                            )
                        }
                    }
                }
            }
        }
    }
}

// ---------- Helpers design Antrenamentul de Azi (v2) ----------
// marker-build-28

private fun goalLabelFor(goalKey: String, strings: Strings): String = when (goalKey) {
    "strength" -> strings.goalStrength
    "mass" -> strings.goalMass
    "weight_loss" -> strings.goalWeightLoss
    "maintenance" -> strings.goalMaintenance
    else -> goalKey.ifBlank { strings.goalMaintenance }
}

private fun formatKgShort(w: Double): String =
    if (w <= 0.0) "" else if (w == w.toLong().toDouble()) w.toLong().toString() else "%.1f".format(java.util.Locale.US, w)

private fun formatElapsed(ms: Long): String {
    val s = (ms / 1000).toInt().coerceAtLeast(0)
    val h = s / 3600
    return if (h > 0) "%d:%02d:%02d".format(h, (s % 3600) / 60, s % 60)
    else "%02d:%02d".format(s / 60, s % 60)
}

// Culoare consistenta per grupa musculara: folosita atat in segmentele
// distributiei de incarcare, cat si in legenda, deci barele coincid cu legendele.
// Potrivire case-insensitive: ExerciseRecommendation.group vine din catalog in
// romana cu majuscula ("Picioare", "Fese", ...), iar fara normalizare totul
// cadea pe else -> albastru.
private fun groupColor(group: String, p: AppPalette): Color = when (group.trim().lowercase()) {
    // Chei englezesti (onboarding, TodayWorkout.muscleGroups).
    "chest" -> p.ac
    "back" -> p.gn
    "shoulders" -> p.am
    "biceps" -> p.bl
    "triceps" -> p.pu
    "abs", "core" -> MuscleCore
    "legs", "quads", "thighs", "coapse" -> MuscleLegs
    "hamstrings" -> p.pu
    "glutes", "fesieri" -> p.rs
    "calves" -> MuscleCalves
    "forearms" -> MuscleForearms
    "arms", "brațe", "brate" -> MuscleArms
    // Nume de grupa din catalog (ExerciseRecommendation.group e in romana).
    "piept" -> p.ac
    "spate" -> p.gn
    "umeri" -> p.am
    "abdomen" -> MuscleCore
    "picioare" -> MuscleLegs
    "fese" -> p.rs
    "gambe" -> MuscleCalves
    "antebrate" -> MuscleForearms
    "gat & trapezi", "gat", "trapezi", "traps" -> p.am
    "cardio" -> MuscleArms
    else -> p.bl
}

// Seed-ul de exercitii (nume EN) pentru ghidul pas-cu-pas + grupe secundare.
// Potrivire dupa id canonic (slug + aliasuri), apoi dupa nume exact,
// apoi dupa familia de miscare (variantele cu banda/gantera ale aceluiasi tipar).
private fun seedForExercise(name: String): ExerciseSeed? {
    val id = exerciseIdFor(name)
    exerciseSeedList.firstOrNull { it.id == id }?.let { return it }
    exerciseSeedList.firstOrNull { it.name.equals(name.trim(), ignoreCase = true) }?.let { return it }
    val fallbackId = fallbackSeedId(name.lowercase().replace('-', ' ')) ?: return null
    return exerciseSeedList.firstOrNull { it.id == fallbackId }
}

// Variantele de exercitii fara seed propriu mostenesc ghidul familiei
// (acelasi tipar de miscare). Ordinea conteaza: specific inainte de generic.
private fun fallbackSeedId(lower: String): String? {
    if ("pull apart" in lower) return "band_pull_apart"
    if ("face pull" in lower) return "face_pull"
    if ("chin" in lower) return "chin_up"
    if ("pull-up" in lower || "pull up" in lower || "pullup" in lower) return "pull_up"
    if ("bench dip" in lower) return "bench_dip"
    if ("dip" in lower) return "chest_dip"
    if ("scapular" in lower || "scapula" in lower) return "scapular_pull_up"
    if ("dead hang" in lower || "active hang" in lower) return "dead_hang"
    if ("farmer" in lower || "suitcase" in lower || "carry" in lower) return "farmer_s_walk"
    if ("shrug" in lower) return "barbell_shrug"
    if ("upright row" in lower) return "cable_upright_row"
    if ("bent-over row" in lower || "bent over row" in lower || "barbell row" in lower
        || "dumbbell row" in lower || "one-arm row" in lower || "one arm row" in lower
        || "cable row" in lower || "seated row" in lower || "pendlay" in lower
    ) return "barbell_row"
    if ("romanian" in lower || "rdl" in lower) return "dumbbell_romanian_deadlift"
    if ("deadlift" in lower) return "deadlift"
    if ("hyperext" in lower || "back extension" in lower || "superman" in lower) return "back_extension"
    if ("good morning" in lower) return "dumbbell_romanian_deadlift"
    if ("overhead press" in lower || "shoulder press" in lower || "military press" in lower) return "overhead_press"
    if ("pike" in lower) return "pike_push_up"
    if ("lateral raise" in lower || "side raise" in lower) return "lateral_raise"
    if ("pushdown" in lower || "pressdown" in lower) return "triceps_pushdown"
    if ("french press" in lower || "skullcrusher" in lower || "skull crusher" in lower
        || "overhead triceps" in lower || "overhead extension" in lower
        || "triceps extension" in lower
    ) return "overhead_triceps_extension"
    if ("wrist" in lower) return "wrist_curl"
    if ("hammer curl" in lower || "preacher" in lower || "concentration curl" in lower
        || "spider curl" in lower || "biceps curl" in lower || "barbell curl" in lower
        || "ez-bar curl" in lower || "ez bar curl" in lower || "cable curl" in lower
        || "drag curl" in lower
    ) return "dumbbell_curl"
    if ("curl" in lower && ("dumbbell" in lower || "barbell" in lower || "cable" in lower || "incline" in lower)) return "dumbbell_curl"
    if ("leg curl" in lower || "hamstring curl" in lower || "lying curl" in lower
        || "prone curl" in lower || "seated curl" in lower
    ) return "lying_leg_curl"
    if ("leg extension" in lower || "quad extension" in lower) return "leg_extension"
    if ("calf raise" in lower || "calf press" in lower) return "bodyweight_calf_raise"
    if ("split squat" in lower || "bulgarian" in lower) return "dumbbell_lunge"
    if ("lunge" in lower) return "dumbbell_lunge"
    if ("squat" in lower) return "bodyweight_squat"
    if ("hip thrust" in lower) return "barbell_hip_thrust"
    if ("bridge" in lower) return "glute_bridge"
    if ("lateral walk" in lower || "monster walk" in lower) return "banded_lateral_walk"
    if ("side bend" in lower) return "dumbbell_side_bend"
    if ("woodchop" in lower || "wood chop" in lower) return "cable_woodchop"
    if ("fly" in lower || "flye" in lower || "pec deck" in lower || "crossover" in lower || "cross over" in lower) return "dumbbell_fly"
    if ("floor press" in lower) return null
    if ("bench press" in lower || "chest press" in lower || "incline press" in lower) return "barbell_bench_press"
    if ("push-up" in lower || "pushup" in lower || "push up" in lower) return "push_up"
    if ("plank" in lower && "side" !in lower) return "plank"
    if ("crunch" in lower || "sit-up" in lower || "sit up" in lower || "situp" in lower) return "crunch"
    if ("nordic" in lower) return "nordic_curl"
    return null
}

// Grupele secundare din seed (chei EN) -> denumiri localizate din Strings.
private fun secondaryMuscleLabel(key: String, strings: Strings): String = when (key.trim().lowercase()) {
    "chest" -> strings.chest
    "back" -> strings.backMuscle
    "shoulders" -> strings.shoulders
    "biceps" -> strings.biceps
    "triceps" -> strings.triceps
    "forearms" -> strings.forearms
    "abs", "core" -> strings.core
    "quads", "hamstrings", "legs", "thighs" -> strings.thighs
    "glutes" -> strings.glutes
    "calves" -> strings.calves
    "traps", "neck & traps" -> strings.neckAndTraps
    else -> key
}

// Dificultate derivata din pauza prescrisa: 30s -> 1 (usor), 60s -> 2 (normal),
// 90s+ -> 3 (greu). Stretching-ul primeste mereu nivelul 1.
private fun difficultyLevel(isStretch: Boolean, restSec: Int): Int =
    if (isStretch || restSec < 60) 1 else if (restSec < 90) 2 else 3

private fun difficultyColor(level: Int, p: AppPalette): Color = when (level) {
    1 -> p.gn
    2 -> p.am
    else -> p.ac
}

// Bare de dificultate: exact N bare (1 usor / 2 normal / 3 greu), colorate per nivel.
@Composable
private fun DifficultyBars(level: Int, color: Color, big: Boolean = false) {
    // `big` = varianta din PDF-ul cardului de exercițiu (bare late, rotunjite).
    val heights = if (big) listOf(9.dp, 14.dp, 19.dp) else listOf(8.dp, 12.dp, 18.dp)
    val barWidth = if (big) 6.dp else 4.dp
    Row(
        modifier = Modifier.height(if (big) 19.dp else 18.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        heights.take(level.coerceIn(1, 3)).forEach { h ->
            Box(modifier = Modifier.width(barWidth).height(h).clip(RoundedCornerShape(3.dp)).background(color))
        }
    }
}

// ── Cardul de exercițiu (PDF „Kinetic Exercise Card”) ────────────────────────────
// Roșul vine dintr-un singur loc: varianta dark e accentul Kinetic, varianta light
// e #D91A34 din PDF. Panoul ilustrației e alb în AMBELE teme: fix culoarea
// fundalului GIF-ului, ca doar figura animată să se vadă, fără dreptunghi colorat.

private val CardAccentDark = Ember
private val CardAccentLight = AccentDeepRed
private fun cardAccent(isDark: Boolean) = if (isDark) CardAccentDark else CardAccentLight

// Fundalul cardului de exercițiu în light mode: gri deschis. Pe cardul alb, GIF-ul
// (fundal alb) se pierdea și totul arăta ca un singur câmp alb; griul face ca
// panoul alb al GIF-ului să se citească drept un „slot" de imagine, iar cardul nu
// se mai confundă cu fundalul paginii. În dark mode cardul rămâne cel al temei.
private val ExerciseCardLightGray = Color(0xFFEDEDED)

@Composable
private fun MiniChip(text: String, color: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.13f))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = color, maxLines = 1)
    }
}

@Composable
private fun BlockHeader(n: Int, title: String, sub: String, accent: Color, textPrimary: Color) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            "BLOC %02d".format(n),
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = accent,
            letterSpacing = 1.5.sp
        )
        Spacer(Modifier.width(8.dp))
        Text(
            title,
            fontFamily = EncodeSansSemiExpanded,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = accent,
            modifier = Modifier.weight(1f)
        )
        Text(sub, fontSize = 12.sp, color = textPrimary.copy(alpha = 0.55f))
    }
}

@Composable
private fun MetricTile(label: String, value: String, p: AppPalette, modifier: Modifier = Modifier) {
    AppGlassCard(
        modifier = modifier,
        p = p,
        cornerRadius = 14.dp,
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                label,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp,
                color = p.ts,
                maxLines = 1
            )
            Spacer(Modifier.height(4.dp))
            Text(
                value,
                fontFamily = JetBrainsMono,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = p.ac,
                maxLines = 1
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CycleWorkoutContent(
    todayWorkout: TodayWorkout,
    dayName: String,
    strings: Strings,
    isDark: Boolean,
    isLbs: Boolean = false,
    p: AppPalette,
    onStartExercise: (String, String) -> Unit,
    onSaveExercise: (String, String) -> Unit,
    onBack: () -> Unit,
    onOpenSpotify: () -> Unit = {},
    recoveryMap: Map<String, Double> = emptyMap(),
    goalKey: String = "",
    exerciseSummaries: Map<String, ExerciseSummary> = emptyMap(),
    lastSessions: Map<String, LastExerciseSession> = emptyMap(),
    equipmentByName: Map<String, String> = emptyMap(),
    preferencesManager: PreferencesManager? = null,
    onSessionStop: (elapsedMs: Long, grupa: String, startMs: Long) -> Unit = { _, _, _ -> }
) {
    val regularExercises = remember(todayWorkout) {
        todayWorkout.exercises.filter { !it.isStretch }
    }
    val warmupStretch = remember(todayWorkout) {
        todayWorkout.exercises.firstOrNull { it.isStretch && it.note.contains("Warm-up", ignoreCase = true) }
    }
    val cooldownStretch = remember(todayWorkout) {
        todayWorkout.exercises.firstOrNull { it.isStretch && it.note.contains("Cool-down", ignoreCase = true) }
    }
    val groupedByGroup = remember(regularExercises) {
        regularExercises.groupBy { it.group }
    }
    val totalSets = regularExercises.sumOf { it.sets }
    val estMinutes = remember(todayWorkout) { estimateWorkoutMinutes(todayWorkout.exercises) }
    val groupNames = remember(groupedByGroup) { groupedByGroup.keys.toList() }
    val groupBlockBase = if (warmupStretch != null) 2 else 1
    val cooldownBlockNo = groupBlockBase + groupNames.size
    fun exSubtitle(ex: ExerciseRecommendation): String {
        val equip = equipmentByName[ex.name].orEmpty()
        return listOfNotNull(
            equip.takeIf { it.isNotBlank() }?.uppercase(),
            WorkoutCycleGenerator.formatGroupName(ex.group, strings).uppercase()
        ).joinToString(" • ")
    }
    val avgFatigue = remember(recoveryMap) {
        if (recoveryMap.isEmpty()) 0.0 else recoveryMap.values.average()
    }
    val isReady = avgFatigue <= 0.5
    val recPct = remember(avgFatigue, recoveryMap) {
        if (recoveryMap.isEmpty()) 100 else ((1.0 - avgFatigue) * 100).toInt().coerceIn(0, 100)
    }
    // Sesiune persistenta pe zi (cronometru + seturi bifate rezista la restart).
    val dateKey = remember(todayWorkout) { todayWorkout.date.toString() }
    var completed by remember(dateKey) { mutableStateOf(preferencesManager?.getCompletedSets() ?: emptySet()) }
    var sessionStart by remember(dateKey) { mutableStateOf(preferencesManager?.getSessionStartMs() ?: 0L) }
    var nowTick by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(sessionStart) {
        if (sessionStart > 0L) {
            while (true) {
                delay(1000)
                nowTick = System.currentTimeMillis()
            }
        }
    }
    fun setKey(exName: String, idx: Int) = "$exName#$idx"
    val doneCount = regularExercises.count { ex ->
        (0 until ex.sets).all { i -> setKey(ex.name, i) in completed }
    }
    // Grupele de azi -> culoare per grupa, pentru figura „țintele zilei".
    val targetHighlights = remember(todayWorkout, p) {
        todayWorkout.muscleGroups
            .filter { it.isNotBlank() }
            .associateWith { groupColor(it, p) }
    }

    // ── Starea de azi („How do you feel”) — ce a schimbat în antrenament ──
    // Banner-ul oglindește banner-ul de deload: schimbarea planului trebuie să fie vizibilă.
    val moodBanner: Triple<String, String, Color>? = when {
        todayWorkout.isDeloadActive -> null // deload-ul are deja banner-ul lui
        todayWorkout.energyMood == PreferencesManager.MOOD_TIRED ->
            Triple(strings.moodTiredTitle, strings.moodTiredBody, RecoveryOrange)
        todayWorkout.energyMood == PreferencesManager.MOOD_ENERGIC ->
            Triple(strings.moodEnergicTitle, strings.moodEnergicBody, p.ac)
        else -> null
    }
    val moodBannerIcon = if (todayWorkout.energyMood == PreferencesManager.MOOD_TIRED)
        Icons.Default.Battery1Bar else Icons.Default.Bolt

    // Ținta de PR: primul exercițiu al zilei care are istoric; dacă niciunul nu are,
    // exercițiul principal primește o țintă pe repetări (vezi pickPrTarget).
    val prTarget = remember(regularExercises, exerciseSummaries, todayWorkout.energyMood, isLbs) {
        if (todayWorkout.energyMood == PreferencesManager.MOOD_ENERGIC) {
            pickPrTarget(regularExercises, exerciseSummaries, isLbs)
        } else {
            null
        }
    }



    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = AppConstants.BOTTOM_NAV_PADDING),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            InPageTopActions(
                onBack = onBack,
                horizontalPadding = 0.dp
            )
        }
        // Start / stop sesiune: primul lucru sub bara de navigare.
        item {
            val progress = if (regularExercises.isEmpty()) 0f else (doneCount.toFloat() / regularExercises.size).coerceIn(0f, 1f)
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "$doneCount/${regularExercises.size} ${strings.executedLabel}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = p.ts
                    )
                    if (sessionStart > 0L) {
                        Text(
                            formatElapsed(nowTick - sessionStart),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = JetBrainsMono,
                            color = p.ac
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(RecoveryTrack)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(6.dp))
                            .background(p.ac)
                    )
                }
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(if (isReady) RecoveryGreen else RecoveryOrange)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                if (isReady) strings.readyState else strings.tiredState,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = p.tp
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "${strings.recovery} $recPct%",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = JetBrainsMono,
                            color = p.ts
                        )
                    }
                    Button(
                        onClick = {
                            if (sessionStart > 0L) {
                                val startMs = sessionStart
                                val elapsed = System.currentTimeMillis() - startMs
                                preferencesManager?.clearSessionStart()
                                sessionStart = 0L
                                if (elapsed >= 60_000L) {
                                    val capped = minOf(elapsed, 43_200_000L)
                                    val grupa = todayWorkout.muscleGroups.joinToString(" • ") {
                                        WorkoutCycleGenerator.formatGroupName(it, strings)
                                    }
                                    onSessionStop(capped, grupa, startMs)
                                }
                            } else {
                                val now = System.currentTimeMillis()
                                preferencesManager?.setSessionStartMs(now)
                                sessionStart = now
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = p.ac, contentColor = Color.White),
                        shape = RoundedCornerShape(50),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp)
                    ) {
                        if (sessionStart > 0L) {
                            Text(
                                formatElapsed(nowTick - sessionStart),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = JetBrainsMono
                            )
                        } else {
                            Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                strings.startSession.uppercase(Locale.ROOT),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp
                            )
                        }
                    }
                }
            }
        }
        if (todayWorkout.isDeloadActive) {
            item {
                AppGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    p = p,
                    cornerRadius = 16.dp,
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = RecoveryOrange, modifier = Modifier.size(24.dp))
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                strings.deloadActiveThisWeek,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = RecoveryOrange
                            )
                            Text(
                                strings.deloadPreviewSubtitle,
                                fontSize = 12.sp,
                                color = p.ts
                            )
                        }
                    }
                }
            }
        }

        moodBanner?.let { (title, body, tint) ->
            item {
                AppGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    p = p,
                    cornerRadius = 16.dp,
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            moodBannerIcon,
                            contentDescription = null,
                            tint = tint,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                title,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = tint
                            )
                            Text(
                                body,
                                fontSize = 12.sp,
                                color = p.ts
                            )
                        }
                    }
                }
            }
        }

        // Țintele de azi: figura de recuperare cu grupele musculare evidențiate.
        if (targetHighlights.isNotEmpty()) {
            item {
                AppGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    p = p,
                    cornerRadius = 24.dp,
                    contentPadding = PaddingValues(20.dp)
                ) {
                    Column {
                        Text(
                            strings.todaysTargets.uppercase(Locale.ROOT),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                            color = p.ac
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            todayWorkout.muscleGroups.joinToString(" • ") {
                                WorkoutCycleGenerator.formatGroupName(it, strings)
                            },
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = p.tp
                        )
                        Spacer(Modifier.height(12.dp))
                        Box(
                            modifier = Modifier.fillMaxWidth().height(240.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            BodyAnatomyTargets(
                                highlights = targetHighlights,
                                modifier = Modifier.fillMaxSize(),
                                contentDescription = strings.todaysTargets,
                                isDark = isDark
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            todayWorkout.muscleGroups.forEach { g ->
                                MiniChip(
                                    WorkoutCycleGenerator.formatGroupName(g, strings),
                                    groupColor(g, p)
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MetricTile(strings.exercises.uppercase(Locale.ROOT), regularExercises.size.toString(), p, Modifier.weight(1f))
                MetricTile(strings.sets.uppercase(Locale.ROOT), totalSets.toString(), p, Modifier.weight(1f))
                MetricTile(strings.durationLabel.uppercase(Locale.ROOT), "~${estMinutes}m", p, Modifier.weight(1f))
            }
        }

        item {
            MusicServiceCards(onOpenSpotify = onOpenSpotify)
        }

        if (warmupStretch != null) {
            item {
                BlockHeader(
                    n = groupBlockBase,
                    title = strings.warmupDynamic,
                    sub = "1 ${strings.exercises}",
                    accent = p.ac,
                    textPrimary = p.tp
                )
            }
            item {
                StretchBlockCard(
                    ex = warmupStretch,
                    rightValue = "60s",
                    strings = strings,
                    p = p,
                    isDark = isDark,
                    onStartExercise = onStartExercise
                )
            }
        }

        for ((groupIndex, group) in groupNames.withIndex()) {
            val exercises = groupedByGroup[group] ?: continue
            if (exercises.isEmpty()) continue

            item {
                BlockHeader(
                    n = groupBlockBase + groupIndex,
                    title = WorkoutCycleGenerator.formatGroupName(group, strings),
                    sub = "${exercises.size} ${strings.exercises}",
                    accent = p.ac,
                    textPrimary = p.tp
                )
            }

            for (ex in exercises) {
                item {
                    WorkoutExerciseCard(
                        ex = ex,
                        restSec = restSecForExercise(ex.name, false),
                        strings = strings,
                        p = p,
                        isDark = isDark,
                        prTarget = prTarget?.takeIf { it.exerciseName == ex.name }?.text,
                        lastTime = lastSessions[ex.name]?.let { lastTimeText(it.weightKg, it.reps, isLbs) },
                        onStartExercise = onStartExercise
                    )
                }
                if (ex.sets > 0) {
                    item {
                        ExerciseSetPillsRow(
                            ex = ex,
                            completed = completed,
                            setKey = { idx -> setKey(ex.name, idx) },
                            onToggleSet = { idx ->
                                val key = setKey(ex.name, idx)
                                if (preferencesManager != null) {
                                    preferencesManager.toggleCompletedSet(key)
                                    completed = preferencesManager.getCompletedSets()
                                } else {
                                    completed = if (key in completed) completed - key else completed + key
                                }
                            },
                            p = p
                        )
                    }
                }
            }
        }

        if (cooldownStretch != null) {
            item {
                BlockHeader(
                    n = cooldownBlockNo,
                    title = strings.cooldownStretch,
                    sub = "1 ${strings.exercises}",
                    accent = p.ac,
                    textPrimary = p.tp
                )
            }
            item {
                StretchBlockCard(
                    ex = cooldownStretch,
                    rightValue = "60s",
                    strings = strings,
                    p = p,
                    isDark = isDark,
                    onStartExercise = onStartExercise
                )
            }
        }

        item {
            AppGlassCard(
                modifier = Modifier.fillMaxWidth(),
                p = p,
                cornerRadius = 20.dp,
                contentPadding = PaddingValues(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(p.ac.copy(alpha = 0.13f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.WaterDrop, contentDescription = null, tint = p.ac, modifier = Modifier.size(20.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(strings.postTitle, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = p.tp)
                        Text(strings.postBody, fontSize = 12.sp, color = p.ts)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "${strings.waterAmount} • ${strings.proteinAmount}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = p.ac
                        )
                    }
                }
            }
        }

    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WorkoutExerciseCard(
    ex: ExerciseRecommendation,
    restSec: Int,
    strings: Strings,
    p: AppPalette,
    isDark: Boolean,
    prTarget: String? = null,
    lastTime: String? = null,
    onStartExercise: (String, String) -> Unit
) {
    // Cardul redesenat după PDF-ul „Kinetic Exercise Card”: eticheta grupei deasupra
    // titlului, titlu condensat în majuscule, „N Sets” pe pastilă + dificultatea la
    // bază, iar demo-ul GIF în panoul deschis din dreapta.
    var expanded by remember(ex.name) { mutableStateOf(false) }
    val seed = remember(ex.name) { seedForExercise(ex.name) }
    val lang = LanguageManager.getLanguage().ifEmpty { "en" }
    val groupLabel = WorkoutCycleGenerator.formatGroupName(ex.group, strings).uppercase()
    val accent = cardAccent(isDark)
    val diffLevel = difficultyLevel(false, restSec)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(if (isDark) p.card else ExerciseCardLightGray)
            .border(1.dp, p.bd, RoundedCornerShape(8.dp))
            .pressable { expanded = !expanded }
            .padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    groupLabel,
                    fontFamily = BarlowCondensed,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp,
                    letterSpacing = 1.6.sp,
                    color = accent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    ex.name.uppercase(),
                    fontFamily = BarlowCondensed,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 25.sp,
                    lineHeight = 27.sp,
                    color = p.tp,
                     maxLines = 1,
                     overflow = TextOverflow.Clip,
                     modifier = Modifier
                         .basicMarquee(iterations = Int.MAX_VALUE, initialDelayMillis = 0, repeatDelayMillis = 500, velocity = 15.dp)
                         .pressable { onStartExercise(ex.group, ex.name) }
                )
                // Ce ai făcut ultima dată pe exercițiul ăsta — fără să deschizi istoricul.
                if (!lastTime.isNullOrBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.History,
                            contentDescription = null,
                            tint = p.ts,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            lastTime,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = JetBrainsMono,
                            color = p.ts,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                if (prTarget != null) {
                    Spacer(Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(accent)
                                .padding(horizontal = 5.dp, vertical = 2.dp)
                        ) {
                            Text(
                                strings.prTargetLabel,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = Inter,
                                color = Color.White
                            )
                        }
                        Spacer(Modifier.width(6.dp))
                        Text(
                            prTarget,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = JetBrainsMono,
                            color = p.tp
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
                // Baza: „N Sets” alb pe roșu (contrast peste 4.5:1) + barele de dificultate.
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(accent)
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text(
                            "${ex.sets} ${strings.sets}",
                            fontFamily = Inter,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = Color.White,
                            maxLines = 1
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    DifficultyBars(level = diffLevel, color = accent, big = true)
                }
            }
            Spacer(Modifier.width(14.dp))
            ExerciseCardArt(exerciseName = ex.name)
        }
        if (expanded) {
            // Ghid pas-cu-pas + pauza (ghidul doar cand exista seed).
            if (seed != null && seed.instructions.isNotEmpty()) {
                Spacer(Modifier.height(4.dp))
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    seed.instructions.forEachIndexed { sIdx, stepEn ->
                        val stepText = ExerciseInstructionTranslations.translate(seed.id, sIdx, lang, stepEn)
                        Row(verticalAlignment = Alignment.Top) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(accent)
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    "%02d".format(sIdx + 1),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    fontFamily = JetBrainsMono,
                                    color = Color.White
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Text(
                                stepText,
                                fontSize = 13.sp,
                                color = p.ts,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(p.ts))
                Spacer(Modifier.width(8.dp))
                Text(
                    "${strings.restLabel}: ${restSec}s",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = p.ts
                )
            }
        }
    }
}

/**
 * Panoul ilustrației din cardul de exercițiu: DOAR demo-ul GIF (catalogul
 * ExerciseGifs, potrivire fuzzy pe nume), pe un panou alb exact ca fundalul GIF-ului,
 * în AMBELE teme — așa rămâne vizibilă doar figura animată (inclusiv mușchii
 * marcați cu roșu), fără un dreptunghi colorat în plus pe lângă card.
 * Pozele locale au fost scoase de aici la cerere. GIF-ul stă în cache-ul de disc al
 * Coil: o singură descărcare, apoi se animează doar cât timp cardul e vizibil.
 */
@Composable
private fun ExerciseCardArt(exerciseName: String) {
    val gifUrl = remember(exerciseName) { ExerciseGifs.getGif(exerciseName) }

    Box(
        modifier = Modifier
            .width(112.dp)
            .height(156.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color.White),
        contentAlignment = Alignment.Center
    ) {
        if (gifUrl != null) {
            AsyncImage(
                model = gifUrl,
                contentDescription = exerciseName,
                modifier = Modifier.fillMaxSize().padding(8.dp),
                contentScale = ContentScale.Fit
            )
        } else {
            Icon(
                Icons.Default.FitnessCenter,
                contentDescription = null,
                tint = IconGrayWarm,
                modifier = Modifier.size(26.dp)
            )
        }
    }
}

// Pastilele seriilor S1..Sn, randate IN AFARA cardului (mereu vizibile),
// cu bifare persistata pe ziua curenta.
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ExerciseSetPillsRow(
    ex: ExerciseRecommendation,
    completed: Set<String>,
    setKey: (Int) -> String,
    onToggleSet: (Int) -> Unit,
    p: AppPalette
) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        for (i in 0 until ex.sets) {
            val done = setKey(i) in completed
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (done) p.ac.copy(alpha = 0.18f) else Color.Transparent)
                    .border(
                        1.dp,
                        if (done) p.ac else p.ts.copy(alpha = 0.3f),
                        RoundedCornerShape(10.dp)
                    )
                            .pressable { onToggleSet(i) }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "S${i + 1}: ${ex.reps} rep",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (done) p.ac else p.ts
                )
                Spacer(Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(if (done) p.ac else Color.Transparent)
                        .border(1.dp, p.ac, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (done) {
                        Icon(
                            Icons.Default.Check,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(11.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StretchBlockCard(
    ex: ExerciseRecommendation,
    rightValue: String,
    strings: Strings,
    p: AppPalette,
    isDark: Boolean,
    onStartExercise: (String, String) -> Unit
) {
    // Card acordeon pentru incalzire/cool-down: acelasi design ca la exercitii,
    // iar in dropdown doar durata + grupa (stretching-ul n-are serii/seed).
    var expanded by remember(ex.name) { mutableStateOf(false) }
    val groupLabel = WorkoutCycleGenerator.formatGroupName(ex.group, strings)
    val gColor = groupColor(ex.group, p)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(if (isDark) p.card else ExerciseCardLightGray)
            .border(1.dp, p.bd, RoundedCornerShape(8.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .pressable { expanded = !expanded }
                .padding(20.dp),
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    groupLabel.uppercase(),
                    fontFamily = BarlowCondensed,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp,
                    letterSpacing = 1.6.sp,
                    color = cardAccent(isDark),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    ex.name.uppercase(),
                    fontFamily = BarlowCondensed,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 23.sp,
                    lineHeight = 25.sp,
                    color = p.tp,
                     maxLines = 1,
                     overflow = TextOverflow.Clip,
                     modifier = Modifier
                         .basicMarquee(iterations = Int.MAX_VALUE, initialDelayMillis = 0, repeatDelayMillis = 500, velocity = 15.dp)
                         .pressable { onStartExercise(ex.group, ex.name) }
                )
                Spacer(Modifier.height(16.dp))
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(cardAccent(isDark))
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        rightValue,
                        fontFamily = Inter,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = Color.White,
                        maxLines = 1
                    )
                }
            }
            Spacer(Modifier.width(14.dp))
            ExerciseCardArt(exerciseName = ex.name)
        }
        if (expanded) {
            Spacer(Modifier.height(4.dp))
            Column(
                modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Timer,
                        contentDescription = null,
                        tint = p.gn,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        rightValue,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = JetBrainsMono,
                        color = p.tp
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(gColor))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        groupLabel,
                        fontSize = 13.sp,
                        color = p.ts,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * Scurtaturile muzicale de pe pagina Today's Workout: Apple Music si Spotify.
 * Cardul deschide aplicatia daca e instalata pe telefon, altfel pagina ei din magazin.
 */
@Composable
private fun MusicServiceCards(onOpenSpotify: () -> Unit) {
    val context = LocalContext.current
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        MusicServiceCard(
            label = "LISTEN ON",
            aurora = AppleAurora,
            phaseOffset = 0f,
            onClick = { openAppleMusic(context) }
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_apple),
                contentDescription = "Apple Music",
                tint = Color.White,
                modifier = Modifier.size(25.dp)
            )
            Spacer(Modifier.width(10.dp))
            Text(
                "MUSIC",
                color = Color.White,
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp,
                maxLines = 1
            )
        }
        MusicServiceCard(
            label = "LISTEN ON",
            aurora = SpotifyAurora,
            phaseOffset = 1.5f,
            onClick = onOpenSpotify
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_spotify),
                contentDescription = "Spotify",
                tint = SpotifyGreen,
                modifier = Modifier.size(28.dp)
            )
            Spacer(Modifier.width(10.dp))
            Text(
                "Spotify",
                color = SpotifyGreen,
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.5).sp,
                maxLines = 1
            )
        }
    }
}

/** Cele trei straturi de lumina ale unui card: baza, lumina principala, accentul. */
private data class AuroraPalette(val base: Color, val primary: Color, val accent: Color)

private val AppleAurora = AuroraPalette(
    base = Color(0xFF3B0711),
    primary = AppleMusicRed,
    accent = Color(0xFFFF7A1A)
)

private val SpotifyAurora = AuroraPalette(
    base = Color(0xFF062A1C),
    primary = SpotifyGreen,
    accent = Color(0xFF19E3C2)
)

/**
 * Pozitiile celor trei pete de lumina in cele trei cadre ale buclei
 * (fractiuni din card). Ordinea pe fiecare cadru: baza, lumina principala, accent.
 */
private val auroraKeyframes = listOf(
    listOf(Offset(0.15f, 0.90f), Offset(0.70f, 0.95f), Offset(0.90f, 0.15f)),
    listOf(Offset(0.75f, 0.50f), Offset(0.20f, 0.15f), Offset(0.50f, 0.95f)),
    listOf(Offset(0.25f, 0.10f), Offset(0.95f, 0.50f), Offset(0.10f, 0.85f))
)

/**
 * Aurora din spatele continutului: trei pete difuze care plutesc 3s per cadru,
 * ~9s per ciclu, cu ease in-out si revenire la primul cadru.
 * Desenul sta intr-un Canvas, deci se invalideaza doar faza de desenare,
 * iar textul, linia, logo-ul si conturul raman fixe.
 */
@Composable
private fun AuroraLights(aurora: AuroraPalette, phaseOffset: Float = 0f) {
    val transition = rememberInfiniteTransition(label = "aurora")
    val progress = transition.animateFloat(
        initialValue = 0f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "auroraProgress"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        // Decalaj de faza: cele doua carduri nu se misca sincron (unul porneste
        // din dreapta, celalalt din stanga).
        val phased = (progress.value + phaseOffset) % 3f
        val frame = phased.coerceIn(0f, 2.999f)
        val index = frame.toInt()
        val local = frame - index
        // ease in-out pe fiecare tranzitie (echivalentul lui Smart Animate)
        val eased = local * local * (3f - 2f * local)
        val from = auroraKeyframes[index]
        val to = auroraKeyframes[(index + 1) % auroraKeyframes.size]
        val layers = listOf(
            aurora.base to 0.90f,
            aurora.primary to 0.55f,
            aurora.accent to 0.40f
        )
        val radius = maxOf(size.width, size.height) * 0.42f
        layers.forEachIndexed { i, (color, alpha) ->
            val center = lerp(from[i], to[i], eased)
            val cx = center.x * size.width
            val cy = center.y * size.height
            drawCircle(
                brush = Brush.radialGradient(
                    colorStops = arrayOf(
                        0f to color.copy(alpha = alpha),
                        0.45f to color.copy(alpha = alpha * 0.45f),
                        1f to color.copy(alpha = 0f)
                    ),
                    center = Offset(cx, cy),
                    radius = radius
                ),
                radius = radius,
                center = Offset(cx, cy)
            )
        }
    }
}

/** Pill intunecat cu aurora in spate; doar lumina se misca, restul sta pe loc. */
@Composable
private fun MusicServiceCard(
    label: String,
    aurora: AuroraPalette,
    phaseOffset: Float = 0f,
    onClick: () -> Unit,
    logo: @Composable RowScope.() -> Unit
) {
    val haptics = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val cardScale by animateFloatAsState(
        targetValue = if (isPressed) 0.98f else 1f,
        animationSpec = tween(110),
        label = "musicCardScale"
    )
    val shape = RoundedCornerShape(34.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(68.dp)
            .scale(cardScale)
            .clip(shape)
            .background(aurora.base)
            .border(
                width = 1.dp,
                brush = Brush.horizontalGradient(
                    listOf(
                        aurora.primary.copy(alpha = 0.28f),
                        aurora.primary.copy(alpha = 0.85f),
                        aurora.primary.copy(alpha = 0.28f)
                    )
                ),
                shape = shape
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null
            ) {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                onClick()
            }
    ) {
        AuroraLights(aurora, phaseOffset)

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 22.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                color = Color.White.copy(alpha = 0.92f),
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 2.sp,
                maxLines = 1
            )
            Spacer(Modifier.width(14.dp))
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(26.dp)
                    .background(Color.White.copy(alpha = 0.22f))
            )
            Spacer(Modifier.width(14.dp))
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
                content = logo
            )
        }
    }
}
