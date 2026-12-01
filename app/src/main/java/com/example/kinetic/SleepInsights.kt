package com.example.kinetic

import android.content.Context
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.SleepSessionRecord
import androidx.health.connect.client.request.ReadRecordsRequest
import androidx.health.connect.client.time.TimeRangeFilter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.Duration
import java.time.Instant

/**
 * Somnul nopții trecute, citit din Health Connect — singurul semnal de recuperare
 * care lipsea din model (antrenamentele spun ce ai obosit, somnul spune cât ai reparat).
 *
 * Returnează null dacă Health Connect nu e disponibil, permisiunea READ_SLEEP nu a
 * fost acordată sau nu există o sesiune de somn în ultimele 24h. Nu cere niciodată
 * permisiuni de aici: ecranul Rest/Sleep le cere, restul aplicației doar citește.
 */
object SleepInsights {

    /** Minute dormite noaptea trecută, sau null dacă nu putem ști. */
    suspend fun lastNightMinutes(context: Context): Int? = withContext(Dispatchers.IO) {
        if (HealthConnectClient.getSdkStatus(context) != HealthConnectClient.SDK_AVAILABLE) return@withContext null
        val client = runCatching { HealthConnectClient.getOrCreate(context) }.getOrNull()
            ?: return@withContext null
        val permission = HealthPermission.getReadPermission(SleepSessionRecord::class)
        val granted = runCatching {
            permission in client.permissionController.getGrantedPermissions()
        }.getOrDefault(false)
        if (!granted) return@withContext null

        val now = Instant.now()
        val response = runCatching {
            client.readRecords(
                ReadRecordsRequest(
                    recordType = SleepSessionRecord::class,
                    timeRangeFilter = TimeRangeFilter.between(now.minus(Duration.ofHours(36)), now)
                )
            )
        }.getOrNull() ?: return@withContext null

        val session = response.records
            .filter { it.endTime.isAfter(now.minus(Duration.ofHours(24))) }
            .maxByOrNull { it.endTime }
            ?: return@withContext null

        Duration.between(session.startTime, session.endTime).toMinutes().toInt().coerceIn(0, 24 * 60)
    }
}
