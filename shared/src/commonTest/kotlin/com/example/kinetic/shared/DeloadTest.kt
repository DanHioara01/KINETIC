package com.example.kinetic.shared

import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** F2 proof: shared Room database does real CRUD on JVM (BundledSQLiteDriver). */
class DeloadTest {

    private suspend fun dao(): DeloadWeekDao {
        val db = buildKineticDatabase()
        return db.deloadWeekDao()
    }

    @Test
    fun insertAndHistory() = runTest {
        val dao = dao()
        val id = dao.insert(
            DeloadWeekEntity(userId = "u1", startDate = 1000L, endDate = 2000L, reason = "test")
        )
        assertTrue(id > 0)
        val history = dao.getHistory("u1")
        assertEquals(1, history.size)
        assertEquals("test", history.first().reason)
        assertEquals(0.65, history.first().reductionFactor)
    }

    @Test
    fun activeAndComplete() = runTest {
        val dao = dao()
        val id = dao.insert(
            DeloadWeekEntity(userId = "u2", startDate = 1000L, endDate = 9000L)
        )
        assertNotNull(dao.getActive("u2", now = 5000L))
        assertNull(dao.getActive("u2", now = 9500L))
        dao.markCompleted(id)
        assertNull(dao.getActive("u2", now = 5000L))
        assertEquals(1, dao.getHistory("u2").size)
    }
}
