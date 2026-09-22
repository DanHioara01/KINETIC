package com.example.kinetic.shared

import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** F3.2 proof: haversine math + tracker injection with a fake flow. */
class LocationTest {

    @Test
    fun haversineKnownDistance() {
        // 0.0088° of latitude ≈ 978m.
        val a = SharedLocation(44.4268, 26.1025, 0L)
        val b = SharedLocation(44.4356, 26.1025, 0L)
        val d = haversineMeters(a, b)
        assertTrue(d in 900.0..1100.0, "expected ~1km of latitude, got $d")
        assertEquals(0.0, haversineMeters(a, a))
    }

    @Test
    fun fakeTrackerFlow() = runTest {
        val points = listOf(
            SharedLocation(0.0, 0.0, 0L),
            SharedLocation(0.0, 0.001, 1000L),
        )
        val fake = object : LocationTracker {
            override suspend fun lastLocation(): SharedLocation? = points.first()
            override fun locations(intervalMs: Long) = flowOf(*points.toTypedArray())
        }
        SharedLocationTracker.init(fake)
        try {
            assertEquals(points.first(), SharedLocationTracker.tracker.lastLocation())
            assertEquals(2, SharedLocationTracker.tracker.locations().toList().size)
        } finally {
            SharedLocationTracker.init(JvmLocationTracker())
        }
    }
}
