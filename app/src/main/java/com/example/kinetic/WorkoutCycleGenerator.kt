package com.example.kinetic

import java.time.LocalDate
import java.time.temporal.ChronoUnit

enum class GymDayType {
    TRAINING,
    REST
}

data class CycleDay(
    val dayNumber: Int,
    val dayType: GymDayType,
    val muscleGroups: List<String>
)

data class TodayWorkout(
    val date: LocalDate,
    val dayInCycle: Int,
    val dayType: GymDayType,
    val muscleGroups: List<String>,
    val exercises: List<ExerciseRecommendation>,
    val isDeloadActive: Boolean = false,
    /** Starea de azi („How do you feel”) care a modelat antrenamentul: 1 obosit, 2 normal, 3 energic. */
    val energyMood: Int = PreferencesManager.MOOD_NORMAL,
    /** Data primei sesiuni de după azi (null dacă nu mai există zi de antrenament). */
    val nextSessionDate: LocalDate? = null,
    /** Grupele următoarei sesiuni — același plan care se va genera în ziua respectivă. */
    val nextMuscleGroups: List<String> = emptyList(),
    /** Exercițiile următoarei sesiuni, ca cardul de repaus să arate exact ce urmează. */
    val nextExercises: List<ExerciseRecommendation> = emptyList()
)

// ---------- Estimare de durată ----------
// O singură formulă pentru toate suprafețele care afișează „~X min":
// serii × (40s muncă + pauza exercițiului) + 60s pe stretching. Durata depinde
// astfel de volum (deci și de starea zilei), nu de numărul de exerciții.

/** Pauza dintre serii: 90s la compuse, 60s la izolate, 30s la stretching. */
internal fun restSecForExercise(name: String, isStretch: Boolean): Int =
    if (isStretch) 30 else if (isCompoundExerciseName(name)) 90 else 60

private fun isCompoundExerciseName(name: String): Boolean {
    val lower = name.lowercase()
    return listOf(
        "bench press", "incline press", "decline press", "chest press",
        "overhead press", "shoulder press", "military press",
        "squat", "leg press", "deadlift",
        "row", "pull-up", "pull up", "chin-up", "chin up", "lat pulldown",
        "dip", "lunge", "split squat", "hip thrust", "glute bridge",
        "clean", "snatch", "jerk", "press"
    ).any { lower.contains(it) }
}

/** Minutele estimate pentru o listă de exerciții (inclusiv warm-up / cool-down). */
fun estimateWorkoutMinutes(exercises: List<ExerciseRecommendation>): Int {
    if (exercises.isEmpty()) return 0
    val workingSecs = exercises.filter { !it.isStretch }
        .sumOf { it.sets * (40 + restSecForExercise(it.name, false)) }
    val stretchSecs = exercises.count { it.isStretch } * 60
    return ((workingSecs + stretchSecs) / 60).coerceAtLeast(5)
}

// ---------- Grupele afișate pe carduri ----------
// Eticheta de sus a cardului „Today's workout" se ia din exercițiile generate,
// nu dintr-o presupunere: ce scrie pe card e exact ce urmează să ridici.

private val muscleGroupDisplayOrder = listOf(
    "chest", "shoulders", "triceps",
    "back", "biceps", "forearms",
    "legs", "glutes", "calves",
    "abs", "traps", "cardio"
)

/** „Piept", „Chest", „Picioare", „chest" → cheia internă de grupă. */
internal fun focusGroupKey(raw: String): String? = when (raw.trim().lowercase()) {
    "chest", "piept" -> "chest"
    "back", "spate" -> "back"
    "shoulders", "umeri" -> "shoulders"
    "biceps" -> "biceps"
    "triceps" -> "triceps"
    "forearms", "antebrate" -> "forearms"
    "legs", "thighs", "picioare", "quads", "hamstrings" -> "legs"
    "glutes", "fese" -> "glutes"
    "calves", "gambe" -> "calves"
    "abs", "core", "abdomen" -> "abs"
    "traps", "gat & trapezi", "neck & traps" -> "traps"
    "cardio" -> "cardio"
    else -> null
}

/**
 * Grupele reale ale ședinței, în ordinea push / pull / legs, fără duplicate.
 * Se uită la exercițiile de lucru; dacă ziua are doar stretching, cade pe exerciții,
 * apoi pe grupele planificate.
 */
fun workoutFocusGroups(
    exercises: List<ExerciseRecommendation>,
    plannedGroups: List<String> = emptyList()
): List<String> {
    val working = exercises.filter { !it.isStretch }.mapNotNull { focusGroupKey(it.group) }
    val fromExercises = working.ifEmpty { exercises.mapNotNull { focusGroupKey(it.group) } }
    val source = fromExercises.ifEmpty { plannedGroups.mapNotNull { focusGroupKey(it) } }
    return source.distinct().sortedBy { group ->
        muscleGroupDisplayOrder.indexOf(group).let { if (it < 0) muscleGroupDisplayOrder.size else it }
    }
}

/** Ce arată suprafața „Next”: ziua, grupele reale și durata estimată a următoarei sesiuni. */
data class NextSessionPreview(
    val date: LocalDate?,
    val muscleGroups: List<String>,
    val minutes: Int
)

fun nextSessionPreview(workout: TodayWorkout): NextSessionPreview = NextSessionPreview(
    date = workout.nextSessionDate,
    muscleGroups = workoutFocusGroups(workout.nextExercises, workout.nextMuscleGroups),
    minutes = estimateWorkoutMinutes(workout.nextExercises)
)

// ---------- Ținta de PR a zilei ----------

/** Pe ce exercițiu se pune ținta de PR și ce valoare trebuie bătută. */
data class PrTarget(val exerciseName: String, val text: String)

/**
 * Alege exercițiul pentru ținta de PR, în ordinea priorităților:
 *  1. primul exercițiu al zilei care are serii înregistrate (`totalSessions > 0`);
 *  2. dacă niciunul nu are istoric — exercițiul principal, cu țintă pe repetări.
 *     Nu inventăm kilograme pentru un exercițiu niciodată logat.
 *
 * La exerciții cu greutate 0 (bodyweight) ținta rămâne pe repetări.
 * Stretch-urile nu primesc țintă.
 */
fun pickPrTarget(
    exercises: List<ExerciseRecommendation>,
    summaries: Map<String, ExerciseSummary>,
    isLbs: Boolean
): PrTarget? {
    val working = exercises.filter { !it.isStretch }
    if (working.isEmpty()) return null

    val withHistory = working.firstOrNull { (summaries[it.name]?.totalSessions ?: 0) > 0 }
    if (withHistory != null) {
        val best = summaries.getValue(withHistory.name)
        val text = if (best.bestWeight > 0.0) {
            prWeightTargetText(best.bestWeight, best.bestReps, isLbs)
        } else {
            repsTargetText(best.bestReps)
        }
        return PrTarget(withHistory.name, text)
    }

    val main = working.first()
    return PrTarget(main.name, repsTargetFromRange(main.reps))
}

/** „82.5 kg × 5” — cea mai bună serie + un pas (2,5 kg / 5 lb). */
private fun prWeightTargetText(bestWeightKg: Double, bestReps: Int, isLbs: Boolean): String {
    val stepKg = if (isLbs) 5.0 / 2.20462 else 2.5
    val target = (bestWeightKg + stepKg) * (if (isLbs) 2.20462 else 1.0)
    val rounded = kotlin.math.round(target * 2.0) / 2.0
    val number = if (rounded % 1.0 == 0.0) {
        rounded.toInt().toString()
    } else {
        String.format(java.util.Locale.US, "%.1f", rounded)
    }
    return "$number ${if (isLbs) "lb" else "kg"} × $bestReps"
}

private fun repsTargetText(bestReps: Int): String = "${bestReps + 1} reps"

/**
 * Textul „ce ai făcut ultima dată” pentru un exercițiu: „80 kg × 5”, „176 lb × 5” sau „20 reps”
 * la bodyweight. Greutatea se rotunjește la 0,5 în unitatea aleasă, ca restul aplicației.
 */
fun lastTimeText(weightKg: Double, reps: Int, isLbs: Boolean): String {
    if (reps <= 0) return ""
    if (weightKg <= 0.0) return "$reps reps"
    val value = weightKg * (if (isLbs) 2.20462 else 1.0)
    val rounded = kotlin.math.round(value * 2.0) / 2.0
    val number = if (rounded % 1.0 == 0.0) {
        rounded.toInt().toString()
    } else {
        String.format(java.util.Locale.US, "%.1f", rounded)
    }
    return "$number ${if (isLbs) "lb" else "kg"} × $reps"
}

/** „10-12” → 13 reps; „12” → 13 reps; fără interval valid → 11 reps. */
private fun repsTargetFromRange(reps: String): String {
    val dash = reps.indexOf('-')
    val top = if (dash > 0) {
        reps.substring(dash + 1).trim().toIntOrNull()
    } else {
        reps.trim().toIntOrNull()
    }
    return repsTargetText(top ?: 10)
}

object WorkoutCycleGenerator {

    private val muscleGroupPriorities = listOf(
        "chest", "triceps",
        "back", "biceps",
        "legs", "shoulders",
        "abs", "glutes", "hamstrings"
    )

    private val complementaryPairs = listOf(
        listOf("chest", "triceps"),
        listOf("back", "biceps"),
        listOf("legs", "shoulders"),
        listOf("abs", "glutes")
    )

    fun generateCycle(workoutDaysPerWeek: Int, selectedMuscleGroups: List<String>): List<CycleDay> {
        val normalized = selectedMuscleGroups.map {
            val lower = it.lowercase().trim()
            when (lower) {
                "arms" -> "biceps"
                "core" -> "abs"
                "butt" -> "glutes"
                "quads" -> "legs"
                else -> lower
            }
        }.distinct()

        if (workoutDaysPerWeek <= 0 || normalized.isEmpty()) {
            return (1..7).map { CycleDay(it, GymDayType.REST, emptyList()) }
        }

        val groupsToUse = normalized.filter { it in muscleGroupPriorities }
            .sortedBy { muscleGroupPriorities.indexOf(it) }

        val trainingDayGroups = distributeGroupsIntoDays(groupsToUse, workoutDaysPerWeek)
        val cycle = mutableListOf<CycleDay>()
        var currentDay = 1

        for (dayGroups in trainingDayGroups) {
            cycle.add(CycleDay(currentDay, GymDayType.TRAINING, dayGroups))
            currentDay++

            if (currentDay <= 7) {
                cycle.add(CycleDay(currentDay, GymDayType.REST, emptyList()))
                currentDay++
            }
        }

        while (currentDay <= 7) {
            cycle.add(CycleDay(currentDay, GymDayType.REST, emptyList()))
            currentDay++
        }

        return cycle.take(7)
    }

    private fun distributeGroupsIntoDays(
        groups: List<String>,
        numDays: Int
    ): List<List<String>> {
        if (groups.isEmpty()) return emptyList()

        val paired = mutableListOf<List<String>>()
        val remaining = groups.toMutableList()

        for (pair in complementaryPairs) {
            val matchedGroups = pair.filter { it in remaining }
            if (matchedGroups.size == 2) {
                paired.add(matchedGroups)
                remaining.removeAll(matchedGroups)
            } else if (matchedGroups.size == 1 && remaining.size > 0) {
                val single = matchedGroups.first()
                remaining.remove(single)

                val complement = pair.firstOrNull { it in remaining }
                if (complement != null) {
                    paired.add(listOf(single, complement))
                    remaining.remove(complement)
                } else {
                    val nextSolo = remaining.removeFirstOrNull()
                    if (nextSolo != null) {
                        paired.add(listOf(single, nextSolo))
                    } else {
                        paired.add(listOf(single))
                    }
                }
            }
        }

        for (group in remaining) {
            val lastDay = paired.lastOrNull()
            if (lastDay != null && lastDay.size < 3) {
                paired[paired.lastIndex] = lastDay + group
            } else {
                paired.add(listOf(group))
            }
        }

        return paired.take(numDays)
    }

    fun getDayInCycle(startDate: LocalDate, today: LocalDate): Int {
        val daysBetween = ChronoUnit.DAYS.between(startDate, today)
        val dayInCycle = (daysBetween % 7).toInt() + 1
        return if (dayInCycle < 1) dayInCycle + 7 else dayInCycle
    }

    fun getTodayType(cycle: List<CycleDay>, dayInCycle: Int): GymDayType {
        return cycle.firstOrNull { it.dayNumber == dayInCycle }?.dayType ?: GymDayType.REST
    }

    fun getTodayMuscleGroups(cycle: List<CycleDay>, dayInCycle: Int): List<String> {
        return cycle.firstOrNull { it.dayNumber == dayInCycle }?.muscleGroups ?: emptyList()
    }

    // PPL split: focus day -> muscle groups. "legs" covers quads + hamstrings (both live under Picioare).
    private val pplSplit = listOf(
        listOf("chest", "shoulders", "triceps"), // push
        listOf("back", "biceps", "forearms"),    // pull
        listOf("legs", "glutes", "calves")       // legs
    )

    /**
     * The user's training days (Mon=0 … Sun=6). Uses the days chosen in onboarding
     * (selectedDays); falls back to an even spread based on sessionsPerWeek.
     */
    fun trainingDayIndices(profile: UserOnboardingProfile): List<Int> {
        if (profile.selectedDays.isNotEmpty()) {
            return profile.selectedDays.mapNotNull { dayKeyToIndex(it) }.distinct().sorted()
        }
        return defaultTrainingDays(profile.sessionsPerWeek)
    }

    private fun dayKeyToIndex(key: String): Int = when (key) {
        "mon" -> 0
        "tue" -> 1
        "wed" -> 2
        "thu" -> 3
        "fri" -> 4
        "sat" -> 5
        "sun" -> 6
        else -> 0
    }

    private fun defaultTrainingDays(sessionsPerWeek: Int): List<Int> = when (sessionsPerWeek) {
        1 -> listOf(0)
        2 -> listOf(0, 3)
        3 -> listOf(0, 2, 4)
        4 -> listOf(0, 1, 3, 4)
        5 -> listOf(0, 1, 2, 3, 4)
        6 -> listOf(0, 1, 2, 3, 4, 5)
        else -> listOf(0, 2, 4)
    }

    // Weekday as Mon=0 … Sun=6 (LocalDate.dayOfWeek.value is 1=Mon … 7=Sun).
    private fun weekdayIndex(date: LocalDate): Int = (date.dayOfWeek.value + 6) % 7

    // Number of training sessions between startDate and today (inclusive). Drives the PPL rotation.
    private fun trainingSessionCount(startDate: LocalDate, today: LocalDate, trainingDays: List<Int>): Int {
        if (trainingDays.isEmpty()) return 0
        var count = 0
        var day = startDate
        while (!day.isAfter(today)) {
            val idx = (day.dayOfWeek.value + 6) % 7
            if (idx in trainingDays) count++
            day = day.plusDays(1)
        }
        return count
    }

    fun buildTodayWorkout(profile: UserOnboardingProfile, startDate: LocalDate, isDeloadActive: Boolean = false, deloadReductionFactor: Float = 0.65f, mood: Int = PreferencesManager.MOOD_NORMAL): TodayWorkout {
        return planForDate(profile, startDate, LocalDate.now(), isDeloadActive, deloadReductionFactor, mood)
    }

    /**
     * Planul pentru orice dată (azi, mâine, prima zi de antrenament după un repaus).
     * Azi și „Next” de pe cardul de repaus trec prin aceleași reguli, deci nu pot divergea.
     */
    fun planForDate(profile: UserOnboardingProfile, startDate: LocalDate, date: LocalDate, isDeloadActive: Boolean = false, deloadReductionFactor: Float = 0.65f, mood: Int = PreferencesManager.MOOD_NORMAL): TodayWorkout {
        val dayPlan = buildDay(profile, startDate, date, isDeloadActive, deloadReductionFactor, mood)
        // Ziua următoare se arată cu volum normal: starea de azi nu mută antrenamentul de mâine.
        val nextPlan = nextPlannedWorkout(profile, startDate, date, isDeloadActive, deloadReductionFactor)
        return dayPlan.copy(
            nextSessionDate = nextPlan?.date,
            nextMuscleGroups = nextPlan?.muscleGroups ?: emptyList(),
            nextExercises = nextPlan?.exercises ?: emptyList()
        )
    }

    /**
     * Prima zi programată după [from] care are efectiv exerciții (max. 7 zile înainte).
     * O zi de antrenament fără exerciții e tratată ca repaus, deci nu poate fi „următoarea sesiune”.
     */
    private fun nextPlannedWorkout(
        profile: UserOnboardingProfile,
        startDate: LocalDate,
        from: LocalDate,
        isDeloadActive: Boolean,
        deloadReductionFactor: Float
    ): TodayWorkout? {
        val trainingDays = trainingDayIndices(profile)
        if (trainingDays.isEmpty()) return null
        for (offset in 1..7) {
            val day = from.plusDays(offset.toLong())
            if (weekdayIndex(day) !in trainingDays) continue
            val plan = buildDay(profile, startDate, day, isDeloadActive, deloadReductionFactor, PreferencesManager.MOOD_NORMAL)
            if (plan.exercises.isNotEmpty()) return plan
        }
        return null
    }

    private fun buildDay(profile: UserOnboardingProfile, startDate: LocalDate, date: LocalDate, isDeloadActive: Boolean, deloadReductionFactor: Float, mood: Int): TodayWorkout {
        val trainingDays = trainingDayIndices(profile)
        val isTrainingDay = weekdayIndex(date) in trainingDays
        val dayInCycle = getDayInCycle(startDate, date)

        // PPL rotation across the user's actual training days: 1st = push, 2nd = pull, 3rd = legs, then repeats.
        val muscleGroups = if (isTrainingDay) {
            val sessionNumber = trainingSessionCount(startDate, date, trainingDays).coerceAtLeast(1)
            pplSplit[(sessionNumber - 1) % pplSplit.size]
        } else {
            emptyList()
        }

        val exercises = if (isTrainingDay && muscleGroups.isNotEmpty()) {
            // Starea de azi intră direct în generare: obosit → o serie mai puțin
            // și repetări mai mari, energic → o serie în plus (vezi getExercisesForGroup).
            val base = FitnessAssistant.generateWorkoutForGroups(muscleGroups, profile.goal, profile.equipment, profile.experience, mood = mood, gender = profile.gender, dayIndex = dayInCycle)
            if (isDeloadActive) applyDeloadToExercises(base, deloadReductionFactor) else base
        } else {
            emptyList()
        }

        // Zi programată de antrenament, dar fără niciun exercițiu (grupa nu are variante pentru
        // echipamentul ales): e repaus. Astfel cardul, pagina Today's Workout și notificarea
        // spun toate același lucru, în loc ca dashboard-ul să nu afișeze nimic.
        val hasWorkout = isTrainingDay && exercises.isNotEmpty()

        return TodayWorkout(
            date = date,
            dayInCycle = dayInCycle,
            dayType = if (hasWorkout) GymDayType.TRAINING else GymDayType.REST,
            muscleGroups = muscleGroups,
            exercises = exercises,
            isDeloadActive = isDeloadActive,
            energyMood = mood
        )
    }

    private fun applyDeloadToExercises(exercises: List<ExerciseRecommendation>, factor: Float): List<ExerciseRecommendation> {
        val reducedCount = (exercises.size * factor).toInt().coerceAtLeast(1)
        return exercises.take(reducedCount).map { ex ->
            val reducedSets = (ex.sets * factor).toInt().coerceAtLeast(2)
            val reducedReps = reduceReps(ex.reps, factor)
            ex.copy(
                sets = reducedSets,
                reps = reducedReps,
                note = if (ex.note.isNotEmpty()) "${ex.note} (Deload)" else "Deload"
            )
        }
    }

    private fun reduceReps(reps: String, factor: Float): String {
        val dashIdx = reps.indexOf('-')
        if (dashIdx > 0) {
            val min = reps.substring(0, dashIdx).trim().toIntOrNull() ?: return reps
            val max = reps.substring(dashIdx + 1).trim().toIntOrNull() ?: return reps
            val newMin = (min * factor).toInt().coerceAtLeast(5)
            val newMax = (max * factor).toInt().coerceAtLeast(6)
            return "$newMin-$newMax"
        }
        val single = reps.trim().toIntOrNull() ?: return reps
        return (single * factor).toInt().coerceAtLeast(5).toString()
    }

    fun formatGroupName(group: String, strings: Strings? = null): String {
        val romanian = when (group) {
            "chest" -> "Piept"
            "back" -> "Spate"
            "legs" -> "Picioare"
            "shoulders" -> "Umeri"
            "biceps" -> "Biceps"
            "triceps" -> "Triceps"
            "abs" -> "Abdomen"
            "core" -> "Abdomen"
            "glutes" -> "Fese"
            "hamstrings" -> "Picioare"
            "calves" -> "Gambe"
            "forearms" -> "Antebrate"
            "arms" -> "Brațe"
            "quads" -> "Picioare"
            else -> group
        }
        if (strings != null) {
            return LanguageManager.translateMuscleGroup(romanian, strings)
        }
        return romanian.replaceFirstChar { it.uppercase() }
    }

    /** Lista de grupe ca etichetă: ["chest", "shoulders"] → „Piept · Umeri”. */
    fun formatFocusGroups(groups: List<String>, strings: Strings): String =
        groups.joinToString(" · ") { formatGroupName(it, strings) }
}
