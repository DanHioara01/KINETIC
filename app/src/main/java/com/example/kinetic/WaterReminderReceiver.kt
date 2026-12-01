package com.example.kinetic

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import java.util.Calendar

/**
 * Mementourile de hidratare programate de utilizator.
 *
 * Fiecare alarmă nu mai postează propria notificare: actualizează notificarea
 * unică de agendă ([DailyAgendaNotifier]), ca să nu se adune șase notificări pe zi.
 * Programarea (oră, repetare zilnică) rămâne neschimbată.
 */
class WaterReminderReceiver : BroadcastReceiver() {

    companion object {
        const val ACTION_SCHEDULE_NEXT = "com.example.kinetic.SCHEDULE_NEXT_WATER_REMINDER"

        fun notificationIdForAlarm(alarmId: Int): Int = 7000 + alarmId
        fun requestCodeForAlarm(alarmId: Int): Int = 7000 + alarmId
    }

    override fun onReceive(context: Context, intent: Intent) {
        val alarmId = intent.getIntExtra("alarm_id", -1)

        if (intent.action == ACTION_SCHEDULE_NEXT && alarmId >= 0) {
            scheduleAlarm(context, alarmId)
            return
        }

        val prefsManager = PreferencesManager(context, UserProfileManager(context))
        val alarms = prefsManager.getWaterReminders()
        val alarm = alarms.find { it.id == alarmId && it.enabled } ?: return

        DailyAgendaNotifier.show(context)
        try {
            val db = AppDatabase.getDatabase(context)
            MessagesHelper.addWaterReminder(db.messageDao())
        } catch (_: Exception) {
        }
        scheduleAlarm(context, alarmId)
    }

    fun scheduleAlarm(context: Context, alarmId: Int) {
        val prefsManager = PreferencesManager(context, UserProfileManager(context))
        val alarm = prefsManager.getWaterReminders().find { it.id == alarmId } ?: return
        if (!alarm.enabled) return

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, WaterReminderReceiver::class.java).apply {
            putExtra("alarm_id", alarmId)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCodeForAlarm(alarmId),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, alarm.hour)
            set(Calendar.MINUTE, alarm.minute)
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

    fun cancelAlarm(context: Context, alarmId: Int) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, WaterReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCodeForAlarm(alarmId),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }

    fun scheduleAllEnabledAlarms(context: Context) {
        val prefsManager = PreferencesManager(context, UserProfileManager(context))
        prefsManager.getWaterReminders().filter { it.enabled }.forEach { alarm ->
            scheduleAlarm(context, alarm.id)
        }
    }

    fun cancelAllAlarms(context: Context) {
        val prefsManager = PreferencesManager(context, UserProfileManager(context))
        prefsManager.getWaterReminders().forEach { alarm ->
            cancelAlarm(context, alarm.id)
        }
    }
}
