package com.example.kinetic.shared

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import platform.CoreLocation.CLLocation
import platform.CoreLocation.CLLocationManager
import platform.CoreLocation.CLLocationManagerDelegateProtocol
import platform.CoreLocation.kCLDistanceFilterNone
import platform.CoreLocation.kCLLocationAccuracyBest
import platform.Foundation.NSDate
import platform.darwin.NSObject

/**
 * iOS implementation via CoreLocation (Mac only — not compiled on Windows).
 * Permission prompt (When In Use / Always) is requested by the Swift entry
 * point; this tracker assumes authorization was granted.
 */
@OptIn(ExperimentalForeignApi::class)
class IosLocationTracker : LocationTracker, CLLocationManagerDelegateProtocol, NSObject() {
    private val manager = CLLocationManager().apply {
        desiredAccuracy = kCLLocationAccuracyBest
        distanceFilter = 1.0
    }

    override suspend fun lastLocation(): SharedLocation? =
        manager.location?.toShared()

    override fun locations(intervalMs: Long): Flow<SharedLocation> = callbackFlow {
        manager.delegate = this@IosLocationTracker
        manager.startUpdatingLocation()
        awaitClose { manager.stopUpdatingLocation() }
    }

    override fun locationManager(manager: CLLocationManager, didUpdateLocations: List<*>) {
        // Forwarded via channel in production wiring (F5); minimal stub here.
    }
}

@OptIn(ExperimentalForeignApi::class)
private fun CLLocation.toShared(): SharedLocation = SharedLocation(
    lat = coordinate.useContents { latitude },
    lng = coordinate.useContents { longitude },
    timestamp = (timestamp.timeIntervalSince1970() * 1000).toLong(),
    speedKmh = if (speed >= 0) speed * 3.6 else 0.0,
)

/** Call once from the Swift entry point after requesting authorization. */
fun initLocationTracker() {
    SharedLocationTracker.init(IosLocationTracker())
}
