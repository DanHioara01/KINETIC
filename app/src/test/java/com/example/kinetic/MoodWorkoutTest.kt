package com.example.kinetic

import com.example.kinetic.shared.LastSessionSet
import com.example.kinetic.shared.lastSessionsFromSets
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

/**
 * Starea de azi („How do you feel”) modelează antrenamentul generat:
 * obosit → mai puține serii, energic → o serie în plus, iar starea rămâne pe model
 * ca ecranul de antrenament să poată afișa banner-ul și ținta de PR.
 */
class MoodWorkoutTest {

    /** Ziua de azi ca cheie de onboarding, ca `selectedDays` să acopere ziua curentă. */
    private fun todayKey(): String =
        listOf("mon", "tue", "wed", "thu", "fri", "sat", "sun")[(LocalDate.now().dayOfWeek.value + 6) % 7]

    private fun profile() = UserOnboardingProfile(
        goal = "mass",
        experience = "intermediate",
        equipment = "full_gym",
        sessionsPerWeek = 3,
        selectedDays = listOf(todayKey()),
        selectedGroups = listOf("chest", "back", "legs")
    )

    private fun buildWorkout(mood: Int) = WorkoutCycleGenerator.buildTodayWorkout(
        profile = profile(),
        startDate = LocalDate.now().minusDays(7),
        isDeloadActive = false,
        deloadReductionFactor = 0.65f,
        mood = mood
    )

    private fun setsOf(mood: Int): Int {
        val workout = buildWorkout(mood)
        assertEquals("ziua de azi trebuie să fie zi de antrenament pentru profilul de test", GymDayType.TRAINING, workout.dayType)
        return workout.exercises.filter { !it.isStretch }.sumOf { it.sets }
    }

    @Test
    fun tiredLowersVolumeAndEnergeticRaisesIt() {
        val tired = setsOf(PreferencesManager.MOOD_TIRED)
        val normal = setsOf(PreferencesManager.MOOD_NORMAL)
        val energic = setsOf(PreferencesManager.MOOD_ENERGIC)

        assertTrue("obosit ($tired) ar trebui < normal ($normal)", tired < normal)
        assertTrue("energic ($energic) ar trebui > normal ($normal)", energic > normal)
    }

    @Test
    fun estimatedDurationTracksVolume() {
        val tired = estimateWorkoutMinutes(buildWorkout(PreferencesManager.MOOD_TIRED).exercises)
        val normal = estimateWorkoutMinutes(buildWorkout(PreferencesManager.MOOD_NORMAL).exercises)
        val energic = estimateWorkoutMinutes(buildWorkout(PreferencesManager.MOOD_ENERGIC).exercises)

        assertTrue("durata obosit ($tired) < normal ($normal)", tired < normal)
        assertTrue("durata energic ($energic) > normal ($normal)", energic > normal)
    }

    @Test
    fun moodIsKeptOnTheWorkoutModel() {
        assertEquals(PreferencesManager.MOOD_ENERGIC, buildWorkout(PreferencesManager.MOOD_ENERGIC).energyMood)
    }

    @Test
    fun prTargetPrefersTheFirstExerciseWithHistory() {
        val exercises = listOf(
            ExerciseRecommendation("Band Split Squat", "legs", 4, "10-12"),
            ExerciseRecommendation("Barbell Bench Press", "chest", 4, "10-12"),
            ExerciseRecommendation("Warm-up", "chest", 1, "30s", isStretch = true)
        )
        val summaries = mapOf(
            "Barbell Bench Press" to ExerciseSummary("Barbell Bench Press", 80.0, 5, 3)
        )

        val target = pickPrTarget(exercises, summaries, isLbs = false)

        assertEquals("Barbell Bench Press", target?.exerciseName)
        assertEquals("82.5 kg × 5", target?.text)
    }

    @Test
    fun prTargetFallsBackToRepsWhenNothingHasHistory() {
        val exercises = listOf(
            ExerciseRecommendation("Band Split Squat", "legs", 4, "10-12"),
            ExerciseRecommendation("Curtsey Squat", "glutes", 4, "8-10")
        )

        val target = pickPrTarget(exercises, emptyMap(), isLbs = false)

        assertEquals("Band Split Squat", target?.exerciseName)
        assertEquals("13 reps", target?.text)
    }

    @Test
    fun prTargetUsesRepsForBodyweightHistory() {
        val exercises = listOf(ExerciseRecommendation("Push-up", "chest", 4, "10-12"))
        val summaries = mapOf("Push-up" to ExerciseSummary("Push-up", 0.0, 20, 12))

        val target = pickPrTarget(exercises, summaries, isLbs = false)

        assertEquals("Push-up", target?.exerciseName)
        assertEquals("21 reps", target?.text)
    }

    @Test
    fun prTargetNeverLandsOnAWarmUpStretch() {
        val exercises = listOf(
            ExerciseRecommendation("All Fours Squad Stretch", "legs", 1, "30s", isStretch = true)
        )

        assertEquals(null, pickPrTarget(exercises, emptyMap(), isLbs = false))
    }

    @Test
    fun lastSessionKeepsTheHeaviestSetAndItsReps() {
        val rows = listOf(
            LastSessionSet("Barbell Bench Press", 70.0, 8, 1_000L),
            LastSessionSet("Barbell Bench Press", 80.0, 5, 1_000L),
            LastSessionSet("Barbell Bench Press", 77.5, 6, 1_000L),
            LastSessionSet("Push-up", 0.0, 18, 1_000L),
            LastSessionSet("Push-up", 0.0, 22, 1_000L)
        )

        val last = lastSessionsFromSets(rows)
        val bench = last.getValue("Barbell Bench Press")

        assertEquals("cea mai grea serie din ultima sesiune", 80.0, bench.weightKg, 0.001)
        assertEquals("repetările acelei serii, nu maximul de repetări", 5, bench.reps)
        assertEquals(3, bench.setCount)
        // Bodyweight: greutate 0, deci rămâne cea mai bună serie de repetări.
        assertEquals(22, last.getValue("Push-up").reps)
    }

    @Test
    fun lastTimeTextShowsWeightAndRepsOrJustReps() {
        assertEquals("80 kg × 5", lastTimeText(80.0, 5, isLbs = false))
        assertEquals("176.5 lb × 5", lastTimeText(80.0, 5, isLbs = true))
        assertEquals("20 reps", lastTimeText(0.0, 20, isLbs = false))
        assertEquals("", lastTimeText(80.0, 0, isLbs = false))
    }

    @Test
    fun defaultMoodIsNormal() {
        val workout = WorkoutCycleGenerator.buildTodayWorkout(profile(), LocalDate.now().minusDays(7))
        assertEquals(PreferencesManager.MOOD_NORMAL, workout.energyMood)
    }
}
