package com.example.kinetic

import com.example.kinetic.shared.AntrenamentEntity
import com.example.kinetic.shared.ExercitiuEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Dubluri de grupe musculare în Stats: antrenamente salvate cu numele afișat în
 * engleză (ex. "Neck & Traps") plus cele cu cheia internă ("Gat & Trapezi")
 * apăreau ca două grupe separate. Normalizarea le unește.
 */
class WorkoutAnalyticsTest {

    private fun workout(id: Long, group: String) = AntrenamentEntity(
        id = id, userId = "u", grupaMusculara = group, data = 0L, updatedAt = 0L
    )

    private fun exercise(antrenamentId: Long, kg: Double, reps: Int) = ExercitiuEntity(
        antrenamentId = antrenamentId, numeExercitiu = "Shrug",
        greutateKg = kg, repetari = reps, updatedAt = 0L
    )

    // ── Normalizare chei ──

    @Test
    fun `neck and traps devine cheia interna`() {
        assertEquals("Gat & Trapezi", normalizeMuscleGroupKey("Neck & Traps"))
        assertEquals("Gat & Trapezi", normalizeMuscleGroupKey("Gât & Trapezi"))
        assertEquals("Gat & Trapezi", normalizeMuscleGroupKey("gat & trapezi"))
        assertEquals("Gat & Trapezi", normalizeMuscleGroupKey("Neck and Traps"))
        // Varianta veche escapată HTML din DB: "Gat &amp; Trapezi"
        assertEquals("Gat & Trapezi", normalizeMuscleGroupKey("Gat &amp; Trapezi"))
    }

    @Test
    fun `toate variantele ro si en se unesc`() {
        assertEquals("Piept", normalizeMuscleGroupKey("chest"))
        assertEquals("Piept", normalizeMuscleGroupKey("Piept"))
        assertEquals("Spate", normalizeMuscleGroupKey("Back"))
        assertEquals("Umeri", normalizeMuscleGroupKey("Shoulders"))
        assertEquals("Abdomen", normalizeMuscleGroupKey("Core"))
        assertEquals("Picioare", normalizeMuscleGroupKey("Legs"))
        assertEquals("Picioare", normalizeMuscleGroupKey("Thighs"))
        assertEquals("Fese", normalizeMuscleGroupKey("Glutes"))
        assertEquals("Fese", normalizeMuscleGroupKey("Fesieri"))
        assertEquals("Gambe", normalizeMuscleGroupKey("Calves"))
        assertEquals("Antebrate", normalizeMuscleGroupKey("Forearms"))
        assertEquals("Antebrate", normalizeMuscleGroupKey("Antebrat"))
        assertEquals("Cardio", normalizeMuscleGroupKey("cardio"))
    }

    @Test
    fun `cheile canonice raman neschimbate`() {
        assertEquals("Piept", normalizeMuscleGroupKey("Piept"))
        assertEquals("Gat & Trapezi", normalizeMuscleGroupKey("Gat & Trapezi"))
        assertEquals("Antebrate", normalizeMuscleGroupKey("Antebrate"))
    }

    @Test
    fun `grupe necunoscute sunt pastrate`() {
        assertEquals("Full Body", normalizeMuscleGroupKey("Full Body"))
        assertEquals("Custom", normalizeMuscleGroupKey("  Custom  "))
    }

    // ── Analytics: dublurile se unesc ──

    @Test
    fun `volume - neck traps si gat trapezi intra intr-o singura grupa`() {
        val workouts = listOf(
            workout(1, "Neck & Traps"),
            workout(2, "Gat & Trapezi")
        )
        val exercises = listOf(
            exercise(1, kg = 100.0, reps = 2), // 200
            exercise(2, kg = 50.0, reps = 4)   // 200
        )
        val result = computeMuscleGroupAnalytics(workouts, exercises)
        assertEquals(1, result.size)
        assertEquals("Gat & Trapezi", result.first().group)
        assertEquals(400.0, result.first().volume, 0.01)
        assertEquals(2, result.first().sessions)
        assertEquals(100.0, result.first().percentage, 0.01)
    }

    @Test
    fun `volume - grupele distincte raman separate`() {
        val workouts = listOf(
            workout(1, "Piept"),
            workout(2, "chest"),
            workout(3, "Spate")
        )
        val exercises = listOf(
            exercise(1, kg = 60.0, reps = 10), // 600
            exercise(2, kg = 40.0, reps = 10), // 400
            exercise(3, kg = 100.0, reps = 10) // 1000
        )
        val result = computeMuscleGroupAnalytics(workouts, exercises)
        assertEquals(2, result.size)
        assertTrue(result.any { it.group == "Spate" })
        val chest = result.first { it.group == "Piept" }
        assertEquals(1000.0, chest.volume, 0.01)
        assertEquals(2, chest.sessions)
    }
}
