package com.example.kinetic

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/**
 * Single source of truth for "today's steps".
 *
 * The dashboard, the home-screen widget and all notifications must show the same
 * number: hardware pedometer steps + steps estimated from today's saved GPS routes
 * (distance × 1312). While a GPS session is live, the larger estimate wins — adding
 * the pedometer on top would double-count the same movement.
 *
 * Mirrors exactly the formula used by MainActivity.totalSteps and
 * KineticStepsWidget.loadStepsData.
 */
object TodaySteps {

    data class Snapshot(val steps: Int, val goal: Int)

    fun resolve(context: Context): Snapshot {
        val prefs = PreferencesManager(context, UserProfileManager(context))
        val goal = prefs.getStepGoal().coerceAtLeast(1)
        val pedometer = prefs.getTodaySteps().coerceIn(0, 99999)

        // Saved GPS routes: prefer the baseline persisted by the app after each
        // session; fall back to the snapshot cached by the widget.
        val routeKm = if (prefs.hasTodayCardioBaseline()) {
            prefs.getTodayCardioBaselineDist().coerceAtLeast(0.0)
        } else {
            runCatching { prefs.getTodayCachedCardioSummary()?.totalDistance ?: 0.0 }
                .getOrDefault(0.0)
        }
        val routeSteps = (routeKm * 1312).toInt().coerceIn(0, 99999)

        val sessionActive = GpsTrackingState.isTracking || GpsTrackingState.isPaused
        val liveSteps = if (sessionActive) GpsTrackingState.estimatedSteps else 0
        val steps = (
            if (sessionActive) maxOf(routeSteps + liveSteps, pedometer)
            else routeSteps + pedometer
        ).coerceIn(0, 99999)

        return Snapshot(steps, goal)
    }

    /**
     * Reads the step-counter sensor once (max [timeoutMs]) and persists today's
     * pedometer value, so notifications fired while the app is closed are fresh
     * even when the periodic worker was deferred by Doze/battery optimization.
     *
     * Never regresses the persisted value: keeps the larger of fresh/persisted,
     * so a mid-day reboot (sensor counter reset) does not erase steps.
     * Returns the persisted value, or null when no sensor event arrived.
     */
    fun refreshPedometerFromSensor(context: Context, timeoutMs: Long = 1500L): Int? {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager ?: return null
        val stepCounter = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER) ?: return null

        val todayKey = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val pedometerPrefs = context.getSharedPreferences("pedometer_prefs", Context.MODE_PRIVATE)
        val baseline = pedometerPrefs.getFloat("initial_steps_$todayKey", -1f).toInt()

        val latch = CountDownLatch(1)
        var counterValue: Int? = null
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                if (counterValue == null) {
                    counterValue = event.values[0].toInt()
                    latch.countDown()
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        return try {
            sensorManager.registerListener(listener, stepCounter, SensorManager.SENSOR_DELAY_NORMAL)
            latch.await(timeoutMs, TimeUnit.MILLISECONDS)
            val value = counterValue ?: return null

            val initial = if (baseline < 0 || value < baseline) {
                // First read of the day, or the counter reset on device reboot.
                pedometerPrefs.edit().putFloat("initial_steps_$todayKey", value.toFloat()).apply()
                value
            } else {
                baseline
            }
            val stepsToday = (value - initial).coerceAtLeast(0)
            val prefs = PreferencesManager(context, UserProfileManager(context))
            val merged = maxOf(stepsToday, prefs.getTodaySteps())
            prefs.setTodaySteps(merged)
            merged
        } catch (_: Exception) {
            null
        } finally {
            runCatching { sensorManager.unregisterListener(listener) }
        }
    }
}
