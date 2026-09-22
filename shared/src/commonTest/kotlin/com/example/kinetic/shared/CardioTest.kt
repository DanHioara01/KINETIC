package com.example.kinetic.shared

import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/** F2 batch E proof: cardio + rest + chat through the shared database. */
class CardioTest {

    @Test
    fun routeAndSummary() = runTest {
        val db = buildKineticDatabase()
        val now = 1700000000000L
        val id = db.cardioRouteDao().insert(
            CardioRouteEntity(
                userId = "u1", name = "Morning run", routePoints = "1.0,2.0;1.1,2.1",
                distanceKm = 5.0, durationMs = 1800000, caloriesBurned = 350.0,
                startTime = now, endTime = now + 1800000, activityType = "running", updatedAt = now
            )
        )
        assertTrue(id > 0)
        assertEquals(5.0, db.cardioRouteDao().getTotalDistance("u1"))
        val summary = db.cardioRouteDao().getTodaySummary("u1", 0L, now + 1)
        assertNotNull(summary)
        assertEquals(5.0, summary.totalDistance)
        assertEquals(350.0, summary.totalCalories)
    }

    @Test
    fun restDays() = runTest {
        val db = buildKineticDatabase()
        val now = 1700000000000L
        val id = db.restDayDao().insert(
            RestDayEntity(userId = "u1", date = now, updatedAt = now)
        )
        assertTrue(id > 0)
        assertEquals(1, db.restDayDao().getAllForUser("u1").size)
        db.restDayDao().markCompleted(id)
        assertNotNull(db.restDayDao().getNextRestDay("u1", 0L))
    }

    @Test
    fun chatSessions() = runTest {
        val db = buildKineticDatabase()
        val now = 1700000000000L
        db.aiChatHistoryDao().insert(
            AiChatHistoryEntity(userId = "u1", sessionId = 7L, role = "user", message = "hi", timestamp = now, updatedAt = now)
        )
        db.aiChatHistoryDao().insert(
            AiChatHistoryEntity(userId = "u1", sessionId = 7L, role = "assistant", message = "hello", timestamp = now + 1, updatedAt = now)
        )
        assertEquals(2, db.aiChatHistoryDao().getForSession("u1", 7L).size)
        assertEquals(listOf(7L), db.aiChatHistoryDao().getSessionIds("u1"))
        assertNotNull(db.aiChatHistoryDao().getFirstUserMessage("u1", 7L))
        db.aiChatHistoryDao().deleteSession("u1", 7L)
        assertEquals(0, db.aiChatHistoryDao().getForSession("u1", 7L).size)
    }
}
