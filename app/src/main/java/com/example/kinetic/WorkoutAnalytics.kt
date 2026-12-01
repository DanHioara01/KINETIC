package com.example.kinetic

import java.util.*

data class MuscleGroupVolume(
    val group: String,
    val volume: Double,
    val sessions: Int,
    val percentage: Double
)

data class WeeklyProgress(
    val weekLabel: String,
    val volume: Double,
    val sessions: Int
)

data class ExerciseProgress(
    val name: String,
    val currentMax: Double,
    val previousMax: Double,
    val changePercent: Double
)

data class PersonalBest(
    val exerciseName: String,
    val maxWeight: Double,
    val reps: Int,
    val achievedAt: Long,
    val isNew: Boolean
)

data class ExerciseDetail(
    val name: String,
    val totalReps: Int,
    val totalVolume: Double,
    val maxWeight: Double,
    val setsCount: Int,
    val weightProgression: String,  // e.g. "20 → 25 kg"
    // Ultimele 8 ședințe în ordine cronologică: greutatea maximă din sesiune
    // (sau totalul de repetări, la exercițiile cu greutate corporală).
    val weightSeries: List<Double> = emptyList()
)

/**
 * Normalizează orice variantă de nume de grupă musculară (RO/EN, cu/fără diacritice,
 * majuscule diferite) la cheia internă canonică din DataProvider.grupeMusculare.
 *
 * De ce e nevoie: unele antrenamente au fost salvate cu numele afișat în engleză
 * (ex. "Neck & Traps" în loc de cheia internă "Gat & Trapezi"), iar Stats le afișa
 * ca două grupe separate — dubluri. Normalizarea le unește la citire și la scriere.
 */
internal fun normalizeMuscleGroupKey(raw: String): String {
    val key = raw.trim()
        // Unele înregistrări vechi au fost salvate cu nume escapat HTML: "Gat &amp; Trapezi".
        .replace("&amp;", "&")
        .lowercase()
        .replace('ă', 'a').replace('â', 'a').replace('î', 'i')
        .replace('ș', 's').replace('ş', 's')
        .replace('ț', 't').replace('ţ', 't')
    return when {
        key == "piept" || key == "chest" -> "Piept"
        key == "spate" || key == "back" -> "Spate"
        key == "umeri" || key == "shoulders" -> "Umeri"
        key == "biceps" -> "Biceps"
        key == "triceps" -> "Triceps"
        key == "abdomen" || key == "core" -> "Abdomen"
        key == "picioare" || key == "legs" || key == "thighs" || key == "coapse" -> "Picioare"
        key == "fese" || key == "fesieri" || key == "glutes" -> "Fese"
        key == "gambe" || key == "calves" -> "Gambe"
        key == "antebrate" || key == "antebrat" || key == "forearms" -> "Antebrate"
        key == "gat & trapezi" || key == "gat si trapezi" ||
            key == "neck & traps" || key == "neck and traps" || key == "traps" -> "Gat & Trapezi"
        key == "cardio" -> "Cardio"
        else -> raw.trim()
    }
}

fun computeMuscleGroupAnalytics(
    workouts: List<AntrenamentEntity>,
    exercises: List<ExercitiuEntity>
): List<MuscleGroupVolume> {
    val groupVolumes = mutableMapOf<String, Double>()
    val groupSessions = mutableMapOf<String, Int>()

    for (w in workouts) {
        val workoutExercises = exercises.filter { it.antrenamentId == w.id }
        val vol = workoutExercises.sumOf { it.greutateKg * it.repetari }
        // Variantele de nume (ex. "Neck & Traps" vs "Gat & Trapezi") se unesc într-una singură.
        val group = normalizeMuscleGroupKey(w.grupaMusculara)
        groupVolumes[group] = (groupVolumes[group] ?: 0.0) + vol
        groupSessions[group] = (groupSessions[group] ?: 0) + 1
    }

    val totalVolume = groupVolumes.values.sum()
    return groupVolumes.map { (group, volume) ->
        MuscleGroupVolume(
            group = group,
            volume = volume,
            sessions = groupSessions[group] ?: 0,
            percentage = if (totalVolume > 0) (volume / totalVolume * 100) else 0.0
        )
    }
        // Grupele cu volum 0 (grupă logată fără seturi) nu aduc informație și produceau
        // rânduri „0 kg" în Stats și puncte moarte în radar. Filtrul stă aici, în sursa
        // comună, ca toate ecranele care folosesc analiza să vadă aceleași grupe.
        .filter { it.volume > 0 }
        .sortedByDescending { it.volume }
}

fun computeWeeklyProgress(
    workouts: List<AntrenamentEntity>,
    exercises: List<ExercitiuEntity>,
    weeks: Int = 12
): List<WeeklyProgress> {
    val result = mutableListOf<WeeklyProgress>()

    for (i in weeks - 1 downTo 0) {
        val weekCal = Calendar.getInstance().apply {
            add(Calendar.WEEK_OF_YEAR, -i)
            set(Calendar.DAY_OF_WEEK, firstDayOfWeek)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val weekStart = weekCal.timeInMillis
        weekCal.add(Calendar.WEEK_OF_YEAR, 1)
        val weekEnd = weekCal.timeInMillis

        val weekWorkouts = workouts.filter { it.data in weekStart until weekEnd }
        val weekVolume = weekWorkouts.sumOf { w ->
            exercises.filter { it.antrenamentId == w.id }.sumOf { it.greutateKg * it.repetari }
        }

        result.add(WeeklyProgress(
            weekLabel = "W${weeks - i}",
            volume = weekVolume,
            sessions = weekWorkouts.size
        ))
    }
    return result
}

fun computeExerciseProgress(
    allExercises: List<ExercitiuEntity>,
    workouts: List<AntrenamentEntity>
): List<ExerciseProgress> {
    val cal = Calendar.getInstance()
    val now = cal.timeInMillis
    cal.add(Calendar.WEEK_OF_YEAR, -4)
    val fourWeeksAgo = cal.timeInMillis
    cal.add(Calendar.WEEK_OF_YEAR, -4)
    val eightWeeksAgo = cal.timeInMillis

    val recentWorkoutIds = workouts.filter { it.data >= fourWeeksAgo }.map { it.id }.toSet()
    val prevWorkoutIds = workouts.filter { it.data in eightWeeksAgo until fourWeeksAgo }.map { it.id }.toSet()

    val recentExercises = allExercises.filter { it.antrenamentId in recentWorkoutIds }
    val prevExercises = allExercises.filter { it.antrenamentId in prevWorkoutIds }

    val recentMaxes = recentExercises.groupBy { it.numeExercitiu }
        .mapValues { (_, sets) -> sets.maxOfOrNull { it.greutateKg } ?: 0.0 }
    val prevMaxes = prevExercises.groupBy { it.numeExercitiu }
        .mapValues { (_, sets) -> sets.maxOfOrNull { it.greutateKg } ?: 0.0 }

    return recentMaxes.map { (name, currentMax) ->
        val prevMax = prevMaxes[name] ?: 0.0
        val change = if (prevMax > 0) ((currentMax - prevMax) / prevMax * 100) else 0.0
        ExerciseProgress(name, currentMax, prevMax, change)
    }.sortedByDescending { it.changePercent }
}

fun computePersonalBests(
    allExercises: List<ExercitiuEntity>,
    workouts: List<AntrenamentEntity>
): List<PersonalBest> {
    val oneMonthAgo = Calendar.getInstance().apply {
        add(Calendar.MONTH, -1)
    }.timeInMillis

    val exerciseMaxes = allExercises.groupBy { it.numeExercitiu }
        .mapValues { (_, sets) ->
            val maxSet = sets.maxByOrNull { it.greutateKg }
            maxSet?.let {
                val workout = workouts.find { w -> w.id == it.antrenamentId }
                Triple(it.greutateKg, workout?.data ?: 0L, workout?.data ?: 0L >= oneMonthAgo)
            } ?: Triple(0.0, 0L, false)
        }

    val exerciseReps = allExercises.groupBy { it.numeExercitiu }
        .mapValues { (_, sets) ->
            val maxSet = sets.maxByOrNull { it.greutateKg }
            maxSet?.repetari ?: 0
        }

    return exerciseMaxes.map { (name, data) ->
        val (maxWeight, achievedAt, isNew) = data
        PersonalBest(
            exerciseName = name,
            maxWeight = maxWeight,
            reps = exerciseReps[name] ?: 0,
            achievedAt = achievedAt,
            isNew = isNew
        )
    }.sortedByDescending { it.maxWeight }
}

fun computeExerciseDetails(
    exercises: List<ExercitiuEntity>,
    workouts: List<AntrenamentEntity> = emptyList()
): List<ExerciseDetail> {
    val workoutDates = workouts.associate { it.id to it.data }
    return exercises.groupBy { it.numeExercitiu }.map { (name, sets) ->
        val totalReps = sets.sumOf { it.repetari }
        val totalVolume = sets.sumOf { it.greutateKg * it.repetari }
        val maxWeight = sets.maxOfOrNull { it.greutateKg } ?: 0.0
        val uniqueWeights = sets.map { it.greutateKg }.distinct().sorted()
        val weightProgression = if (uniqueWeights.size >= 2) {
            "${uniqueWeights.first().toInt()} → ${uniqueWeights.last().toInt()} kg"
        } else if (uniqueWeights.size == 1) {
            "${uniqueWeights.first().toInt()} kg"
        } else "0 kg"
        val weightSeries = sets.groupBy { it.antrenamentId }
            .mapNotNull { (workoutId, sessionSets) ->
                val date = workoutDates[workoutId] ?: return@mapNotNull null
                val topSet = sessionSets.maxOfOrNull { it.greutateKg } ?: 0.0
                val value = if (topSet > 0.0) topSet else sessionSets.sumOf { it.repetari }.toDouble()
                date to value
            }
            .sortedBy { it.first }
            .map { it.second }
            .takeLast(8)
        ExerciseDetail(
            name = name,
            totalReps = totalReps,
            totalVolume = totalVolume,
            maxWeight = maxWeight,
            setsCount = sets.size,
            weightProgression = weightProgression,
            weightSeries = weightSeries
        )
    }.sortedByDescending { it.totalVolume }
}
