package com.example.kinetic.shared

import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** F2 batch C proof: biometrics + goals + injury risks through the shared database. */
class HealthTest {

    @Test
    fun biometrics() = runTest {
        val db = buildKineticDatabase()
        val now = 1700000000000L
        val id = db.biometricDao().insert(
            BiometricEntity(userId = "u1", timestamp = now, weightKg = 80.5, updatedAt = now)
        )
        assertTrue(id > 0)
        val latest = db.biometricDao().getLatest("u1")
        assertNotNull(latest)
        assertEquals(80.5, latest.weightKg)
    }

    @Test
    fun weightGoals() = runTest {
        val db = buildKineticDatabase()
        val now = 1700000000000L
        db.weightGoalDao().insert(
            WeightGoalEntity(userId = "u1", targetWeightKg = 75.0, startWeightKg = 80.0, createdAt = now, updatedAt = now)
        )
        assertNotNull(db.weightGoalDao().getActiveGoal("u1"))
        db.weightGoalDao().deactivateAll("u1")
        assertNull(db.weightGoalDao().getActiveGoal("u1"))
        assertEquals(1, db.weightGoalDao().getAllForUser("u1").size)
    }

    @Test
    fun injuryRisks() = runTest {
        val db = buildKineticDatabase()
        val now = 1700000000000L
        db.injuryRiskDao().insert(
            InjuryRiskEntity(userId = "u1", muscleGroup = "Piept", riskLevel = 0.8, assessedAt = now, updatedAt = now)
        )
        val got = db.injuryRiskDao().getForGroup("u1", "Piept")
        assertNotNull(got)
        assertEquals(0.8, got.riskLevel)
    }
}
