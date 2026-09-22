package com.example.kinetic.shared

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

/** JVM (tests/devtools only): no GPS hardware. */
class JvmLocationTracker : LocationTracker {
    override suspend fun lastLocation(): SharedLocation? = null
    override fun locations(intervalMs: Long): Flow<SharedLocation> = emptyFlow()
}
