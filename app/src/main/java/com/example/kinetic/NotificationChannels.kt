package com.example.kinetic

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build

/**
 * Creează (și actualizează numele) tuturor canalelor de notificare în limba
 * aplicației. Numele canalului e citit de sistem la afișare, dar Android nu-l
 * re-evaluează la schimbarea limbii — apelând din nou createNotificationChannel
 * cu același ID, numele se actualizează. Deci: ensureAll la pornirea procesului
 * (Application.onCreate) și la schimbarea limbii din setări.
 *
 * Importanța/vibrația replică setările din receptoarele originale; acestea își
 * continuă canalele proprii cu aceleași ID-uri, deci nimic nu se pierde.
 */
object NotificationChannels {
    private val VIBRATE = longArrayOf(0, 300, 200, 300)

    fun ensureAll(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val nm = context.getSystemService(NotificationManager::class.java) ?: return
        val s = LanguageManager.getStrings(context)

        fun channel(id: String, name: String, importance: Int, vibrate: Boolean = true, badge: Boolean = true) {
            if (name.isBlank()) return
            val ch = NotificationChannel(id, name, importance).apply {
                if (vibrate) {
                    enableVibration(true)
                    vibrationPattern = VIBRATE
                }
                setShowBadge(badge)
            }
            nm.createNotificationChannel(ch)
        }

        channel("achievements", s.achievementChannelName, NotificationManager.IMPORTANCE_HIGH)
        channel("biometric_reminders", s.biometricChannelName, NotificationManager.IMPORTANCE_HIGH)
        channel("goal_progress", s.goalProgressChannelName, NotificationManager.IMPORTANCE_HIGH)
        // GPS: LOW + fără badge — notificare persistentă de serviciu, fără intruziune.
        channel("gps_tracking", s.gpsChannelName, NotificationManager.IMPORTANCE_LOW, vibrate = false, badge = false)
        channel("rest_timer", s.restTimerChannelName.ifBlank { "Rest timer" }, NotificationManager.IMPORTANCE_HIGH)
        channel("kinetic_notifications", s.kineticChannelName, NotificationManager.IMPORTANCE_HIGH)
        channel("app_updates", s.kineticChannelName.ifBlank { "KINETIC" }, NotificationManager.IMPORTANCE_HIGH)
        channel("friend_requests", s.friendChannelName, NotificationManager.IMPORTANCE_HIGH)
        // Apă, antrenament, pași și serie merg acum într-un singur canal/notificare.
        channel("daily_agenda", s.dailyAgendaChannelName, NotificationManager.IMPORTANCE_HIGH)
        channel("weekly_summary", s.weeklySummaryChannelName, NotificationManager.IMPORTANCE_HIGH)

        // Canalele vechi, separate, nu mai sunt folosite de niciun cod. Le ștergem ca
        // utilizatorul să nu mai vadă patru comutatoare fără efect în setările Android.
        listOf("water_reminders", "workout_reminders", "streak_reminders", "step_goal").forEach {
            runCatching { nm.deleteNotificationChannel(it) }
        }
    }
}
