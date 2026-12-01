package com.example.kinetic

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.kinetic.MessagesHelper
import java.util.Calendar

class GoalProgressReceiver : BroadcastReceiver() {

    companion object {
        const val CHANNEL_ID = "goal_progress"
        const val NOTIFICATION_ID = 8803
        const val REQUEST_CODE = 8803
    }

    override fun onReceive(context: Context, intent: Intent) {
        // Work off the main thread: a short sensor read + Room insert are needed
        // before the notification can be composed.
        val appContext = context.applicationContext
        val pending = goAsync()
        Thread {
            try {
                // Fresh sensor read so the number matches the app even when the
                // periodic steps worker was deferred by Doze/battery optimization.
                TodaySteps.refreshPedometerFromSensor(appContext)
                createNotificationChannel(appContext)
                showNotification(appContext)
            } catch (_: Exception) {
            } finally {
                try {
                    scheduleDaily(appContext)
                } finally {
                    pending.finish()
                }
            }
        }.start()
    }

    private fun showNotification(context: Context) {
        val strings = LanguageManager.getStrings(context)
        // Same combined total as the dashboard and the widget (pedometer + GPS routes).
        val snapshot = TodaySteps.resolve(context)
        val currentSteps = snapshot.steps
        val goal = snapshot.goal
        val percent = (currentSteps * 100f / goal).toInt().coerceAtMost(100)
        val contentText = strings.goalProgressText
            .replace("__PERCENT__", percent.toString())
            .replace("__CURRENT__", currentSteps.toString())
            .replace("__GOAL__", goal.toString())

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("open_dashboard", true)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            NOTIFICATION_ID,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(strings.goalProgressTitle)
            .setContentText(contentText)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
            // Also add to in-app messages
            val db = AppDatabase.getDatabase(context)
            MessagesHelper.addGeneric(db.messageDao(), strings.goalProgressTitle, contentText, "SUCCESS")
        } catch (_: SecurityException) { }
    }

    private fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                LanguageManager.getStrings(context).goalProgressChannelName,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Daily notification to check step goal progress"
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 300, 200, 300)
            }
            context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    fun scheduleDaily(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, GoalProgressReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 18)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (alarmManager.canScheduleExactAlarms()) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    calendar.timeInMillis,
                    pendingIntent
                )
            } else {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    calendar.timeInMillis,
                    pendingIntent
                )
            }
        } else {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                calendar.timeInMillis,
                pendingIntent
            )
        }
    }

    fun cancelAlarm(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, GoalProgressReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }

    fun scheduleIfEnabled(context: Context) {
        scheduleDaily(context)
    }
}
