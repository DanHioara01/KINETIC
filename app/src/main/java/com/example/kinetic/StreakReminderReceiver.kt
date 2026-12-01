package com.example.kinetic

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import java.util.Calendar

/**
 * Memento-ul de serie (19:00).
 *
 * Nu mai postează o notificare proprie: actualizează notificarea unică de agendă
 * ([DailyAgendaNotifier]), care afișează deja seria curentă.
 */
class StreakReminderReceiver : BroadcastReceiver() {

    companion object {
        const val REQUEST_CODE = 8802
    }

    override fun onReceive(context: Context, intent: Intent) {
        DailyAgendaNotifier.show(context)
        try {
            val db = AppDatabase.getDatabase(context)
            MessagesHelper.addStreakMessage(db.messageDao(), currentStreak(context))
        } catch (_: Exception) {
        }
        scheduleDaily(context)
    }

    private fun currentStreak(context: Context): Int {
        val userId = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid ?: return 0
        return try {
            val db = AppDatabase.getDatabase(context)
            kotlinx.coroutines.runBlocking { db.streakDao().getForUser(userId) }?.currentStreak ?: 0
        } catch (_: Exception) {
            0
        }
    }

    fun scheduleDaily(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, StreakReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 19)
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
        val intent = Intent(context, StreakReminderReceiver::class.java)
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
