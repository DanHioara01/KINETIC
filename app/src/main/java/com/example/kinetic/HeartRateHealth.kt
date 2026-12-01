package com.example.kinetic

import android.content.Context
import android.os.Build
import androidx.activity.result.contract.ActivityResultContract
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.PermissionController
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.HeartRateRecord
import androidx.health.connect.client.request.ReadRecordsRequest
import androidx.health.connect.client.time.TimeRangeFilter
import java.time.Instant

/**
 * Citirea pulsului din Health Connect (ceas / bandă).
 *
 * Totul e izolat aici și apelat doar pe API 28+, ca aplicația să poată rula
 * în continuare pe dispozitivele vechi (minSdk 24) fără să încarce biblioteca
 * Health Connect.
 */
object HeartRateHealth {

    private const val MIN_SDK = 28

    fun isAvailable(context: Context): Boolean =
        Build.VERSION.SDK_INT >= MIN_SDK && runCatching {
            HealthConnectClient.getSdkStatus(context) == HealthConnectClient.SDK_AVAILABLE
        }.getOrDefault(false)

    fun permission(): String? =
        if (Build.VERSION.SDK_INT >= MIN_SDK) {
            runCatching { HealthPermission.getReadPermission(HeartRateRecord::class) }.getOrNull()
        } else null

    fun permissionContract(): ActivityResultContract<Set<String>, Set<String>>? =
        if (Build.VERSION.SDK_INT >= MIN_SDK) {
            runCatching { PermissionController.createRequestPermissionResultContract() }.getOrNull()
        } else null

    suspend fun hasPermission(context: Context, permission: String): Boolean =
        if (Build.VERSION.SDK_INT < MIN_SDK) {
            false
        } else {
            runCatching {
                val client = HealthConnectClient.getOrCreate(context)
                permission in client.permissionController.getGrantedPermissions()
            }.getOrDefault(false)
        }

    suspend fun readSamples(
        context: Context,
        startMs: Long,
        endMs: Long
    ): List<Pair<Long, Int>> =
        if (Build.VERSION.SDK_INT < MIN_SDK || endMs <= startMs) {
            emptyList()
        } else {
            runCatching {
                val client = HealthConnectClient.getOrCreate(context)
                val response = client.readRecords(
                    ReadRecordsRequest(
                        recordType = HeartRateRecord::class,
                        timeRangeFilter = TimeRangeFilter.between(
                            Instant.ofEpochMilli(startMs),
                            Instant.ofEpochMilli(endMs)
                        )
                    )
                )
                response.records
                    .flatMap { record ->
                        record.samples.map { it.time.toEpochMilli() to it.beatsPerMinute.toInt() }
                    }
                    .sortedBy { it.first }
                    .takeLast(400)
            }.getOrDefault(emptyList())
        }
}
