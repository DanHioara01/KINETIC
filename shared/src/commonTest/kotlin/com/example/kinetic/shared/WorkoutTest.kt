package com.example.kinetic.shared

import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/** F2.3 proof: antrenamente + exercitii work through the shared database. */
class WorkoutTest {

    private suspend fun db(): KineticDatabase = buildKineticDatabase()

    @Test
    fun logAndReadWorkout() = runTest {
        val db = db()
        val now = 1700000000000L
        val id = db.antrenamentDao().insert(
            AntrenamentEntity(userId = "u1", grupaMusculara = "Piept", data = now, totalWeight = 2500.0, updatedAt = now)
        )
        assertTrue(id > 0)
        db.exercitiuDao().insertAll(
            listOf(
                ExercitiuEntity(antrenamentId = id, numeExercitiu = "Bench Press", setIndex = 0, greutateKg = 100.0, repetari = 8, updatedAt = now),
                ExercitiuEntity(antrenamentId = id, numeExercitiu = "Bench Press", setIndex = 1, greutateKg = 100.0, repetari = 6, updatedAt = now)
            )
        )
        val sets = db.exercitiuDao().getForAntrenament(id)
        assertEquals(2, sets.size)
        assertEquals(1400.0, sets.sumOf { it.greutateKg * it.repetari })
        assertEquals(2500.0, db.antrenamentDao().sumVolumeForUser("u1"))
        assertEquals(1, db.antrenamentDao().countForUser("u1"))
    }

    @Test
    fun historyAndFrequent() = runTest {
        val db = db()
        val now = 1700000000000L
        val id = db.antrenamentDao().insert(
            AntrenamentEntity(userId = "u2", grupaMusculara = "Spate", data = now, updatedAt = now)
        )
        db.exercitiuDao().insert(
            ExercitiuEntity(antrenamentId = id, numeExercitiu = "Barbell Row", setIndex = 0, greutateKg = 80.0, repetari = 10, updatedAt = now)
        )
        val hist = db.exercitiuDao().getHistoryForExercise("u2", "Barbell Row", "barbell_row")
        assertEquals(1, hist.size)
        val freq = db.exercitiuDao().getMostFrequentExercise("u2", 0L, now + 1)
        assertNotNull(freq)
        assertEquals("Barbell Row", freq.numeExercitiu)
        val best = db.exercitiuDao().getBestSetForExercise("u2", "Barbell Row")
        assertNotNull(best)
        assertEquals(80.0, best.greutateKg)
    }
}
