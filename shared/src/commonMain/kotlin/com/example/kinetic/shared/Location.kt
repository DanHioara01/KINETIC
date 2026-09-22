package com.example.kinetic.shared

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlin.math.PI
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * F3.2: location tracking behind an interface (FusedLocationProviderClient
 * on Android, CoreLocation on iOS). Mirrors GpsTrackingService.kt behavior:
 * 1m minimum displacement, speed in km/h.
 */

data class SharedLocation(
    val lat: Double,
    val lng: Double,
    val timestamp: Long,
    val speedKmh: Double = 0.0,
)

interface LocationTracker {
    /** Last known fix, or null when unavailable / permission denied. */
    suspend fun lastLocation(): SharedLocation?

    /** Hot stream of fixes (≥1m apart); cancelled via the collecting scope. */
    fun locations(intervalMs: Long = 1000L): Flow<SharedLocation>
}

private object NoopTracker : LocationTracker {
    override suspend fun lastLocation(): SharedLocation? = null
    override fun locations(intervalMs: Long): Flow<SharedLocation> = emptyFlow()
}

object SharedLocationTracker {
    var tracker: LocationTracker = NoopTracker
        private set

    fun init(tracker: LocationTracker) {
        this.tracker = tracker
    }
}

/** Haversine distance in meters (same formula as the Android service). */
fun haversineMeters(a: SharedLocation, b: SharedLocation): Double {
    fun rad(d: Double) = d * PI / 180.0
    val r = 6371000.0
    val dLat = rad(b.lat - a.lat)
    val dLng = rad(b.lng - a.lng)
    val s1 = sin(dLat / 2)
    val s2 = sin(dLng / 2)
    val h = s1 * s1 + cos(rad(a.lat)) * cos(rad(b.lat)) * s2 * s2
    return 2 * r * asin(sqrt(h))
}
