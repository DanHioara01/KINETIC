package com.example.kinetic.shared

import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/** F2 batch A proof: catalog + templates + plans through the shared database. */
class CatalogTest {

    @Test
    fun templatesRoundtrip() = runTest {
        val db = buildKineticDatabase()
        val now = 1700000000000L
        val tid = db.templateDao().insert(
            TemplateEntity(userId = "u1", name = "Push Day", updatedAt = now)
        )
        assertTrue(tid > 0)
        db.templateExerciseDao().insert(
            TemplateExerciseEntity(templateId = tid, exerciseName = "Bench Press", group = "Piept", updatedAt = now)
        )
        val items = db.templateExerciseDao().getForTemplate(tid)
        assertEquals(1, items.size)
        assertEquals("Bench Press", items.first().exerciseName)
        assertEquals(1, db.templateDao().getAllForUser("u1").size)
    }

    @Test
    fun plansRoundtrip() = runTest {
        val db = buildKineticDatabase()
        val now = 1700000000000L
        val pid = db.workoutPlanDao().insert(
            WorkoutPlanEntity(userId = "u1", name = "Plan A", createdAt = now, updatedAt = now)
        )
        assertTrue(pid > 0)
        db.workoutPlanExerciseDao().insertAll(
            listOf(
                WorkoutPlanExerciseEntity(planId = pid, exerciseName = "Squat", orderIndex = 0, updatedAt = now),
                WorkoutPlanExerciseEntity(planId = pid, exerciseName = "Bench Press", orderIndex = 1, updatedAt = now)
            )
        )
        assertEquals(2, db.workoutPlanExerciseDao().getForPlan(pid).size)
        val sid = db.sharedPlanDao().insert(
            SharedPlanEntity(planId = pid, planName = "Plan A", fromUserId = "u1", fromUserName = "A", toUserId = "u2", sharedAt = now)
        )
        assertTrue(sid > 0)
        assertEquals(1, db.sharedPlanDao().getReceived("u2").size)
    }

    @Test
    fun exerciseCatalog() = runTest {
        val db = buildKineticDatabase()
        val now = 1700000000000L
        db.exerciseDefinitionDao().upsertAll(
            listOf(
                ExerciseDefinitionEntity(name = "Squat", group = "Picioare", updatedAt = now),
                ExerciseDefinitionEntity(name = "Bench Press", group = "Piept", updatedAt = now)
            )
        )
        assertEquals(2, db.exerciseDefinitionDao().count())
        db.exerciseDefinitionDao().setFavorite("Squat", true)
        val top = db.exerciseDefinitionDao().getAll().first()
        assertEquals("Squat", top.name)
        assertNotNull(db.exerciseDefinitionDao().getByName("Bench Press"))
    }
}
