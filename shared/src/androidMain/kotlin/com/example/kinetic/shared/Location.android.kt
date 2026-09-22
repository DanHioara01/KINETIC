package com.example.kinetic.shared

import android.annotation.SuppressLint
import android.os.Looper
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class AndroidLocationTracker : LocationTracker {
    private fun client() =
        LocationServices.getFusedLocationProviderClient(checkNotNull(sharedAppContext))

    @SuppressLint("MissingPermission")
    override suspend fun lastLocation(): SharedLocation? {
        return try {
            val loc = client().lastLocation.await() ?: return null
            SharedLocation(
                lat = loc.latitude,
                lng = loc.longitude,
                timestamp = loc.time,
                speedKmh = if (loc.hasSpeed()) loc.speed * 3.6 else 0.0,
            )
        } catch (_: SecurityException) {
            null
        } catch (_: Exception) {
            null
        }
    }

    @SuppressLint("MissingPermission")
    override fun locations(intervalMs: Long): Flow<SharedLocation> = callbackFlow {
        val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, intervalMs).apply {
            setMinUpdateDistanceMeters(1f)
            setWaitForAccurateLocation(true)
        }.build()
        var last: SharedLocation? = null
        val callback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                val loc = result.lastLocation ?: return
                val point = SharedLocation(
                    lat = loc.latitude,
                    lng = loc.longitude,
                    timestamp = loc.time,
                    speedKmh = if (loc.hasSpeed()) loc.speed * 3.6 else 0.0,
                )
                val prev = last
                if (prev == null || haversineMeters(prev, point) >= 1.0) {
                    last = point
                    trySend(point)
                }
            }
        }
        try {
            client().requestLocationUpdates(request, callback, Looper.getMainLooper())
        } catch (_: SecurityException) {
            close()
            return@callbackFlow
        }
        awaitClose { runCatching { client().removeLocationUpdates(callback) } }
    }
}

/** Call once from Application.onCreate (alongside initKineticShared). */
fun initLocationTracker() {
    SharedLocationTracker.init(AndroidLocationTracker())
}
