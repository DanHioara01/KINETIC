package com.example.kinetic.shared

import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/** F2 batch B proof: records + recovery + metadata through the shared database. */
class ProgressTest {

    @Test
    fun personalRecords() = runTest {
        val db = buildKineticDatabase()
        val now = 1700000000000L
        db.personalRecordDao().upsert(
            PersonalRecordEntity(userId = "u1", exerciseName = "Squat", weight = 120.0, reps = 5, volume = 600.0, date = now, updatedAt = now)
        )
        val best = db.personalRecordDao().getBest("u1", "Squat")
        assertNotNull(best)
        assertEquals(120.0, best.weight)
        assertEquals(1, db.personalRecordDao().getAllForUser("u1").size)
    }

    @Test
    fun recoveryAndMetadata() = runTest {
        val db = buildKineticDatabase()
        val now = 1700000000000L
        db.muscleRecoveryDao().upsert(
            MuscleRecoveryEntity(grupaMusculara = "Piept", userId = "u1", level = 0.4, lastUpdated = now, updatedAt = now)
        )
        assertEquals(0.4, db.muscleRecoveryDao().getByGroup("u1", "Piept")?.level)
        db.exerciseMetadataDao().upsert(
            ExerciseMetadataEntity(exerciseName = "Bench Press", userId = "u1", grupaMusculara = "Piept", updatedAt = now)
        )
        db.exerciseMetadataDao().setFavorite("u1", "Bench Press", true)
        val favs = db.exerciseMetadataDao().getFavorites("u1")
        assertEquals(1, favs.size)
        assertTrue(favs.first().isFavorite)
    }
}
