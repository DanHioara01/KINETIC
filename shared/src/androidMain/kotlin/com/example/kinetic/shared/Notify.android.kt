package com.example.kinetic.shared

import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build

/** Delivers alarms scheduled via [AndroidNotifier.scheduleDaily]. Manifest-registered (see app manifest). */
class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getIntExtra(EXTRA_ID, 0)
        val channel = intent.getStringExtra(EXTRA_CHANNEL) ?: NotifyChannels.WORKOUT
        val title = intent.getStringExtra(EXTRA_TITLE) ?: return
        val body = intent.getStringExtra(EXTRA_BODY) ?: ""
        SharedNotify.notifier.show(id, channel, title, body)
    }

    companion object {
        const val EXTRA_ID = "nid"
        const val EXTRA_CHANNEL = "nchannel"
        const val EXTRA_TITLE = "ntitle"
        const val EXTRA_BODY = "nbody"
    }
}

class AndroidNotifier : Notifier {
    private fun ctx(): Context = checkNotNull(sharedAppContext) { "initKineticShared() not called" }

    private fun manager(): NotificationManager =
        ctx().getSystemService(NotificationManager::class.java)

    override fun ensureChannel(channelId: String, name: String) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        manager().createNotificationChannel(
            NotificationChannel(channelId, name, NotificationManager.IMPORTANCE_DEFAULT)
        )
    }

    override fun show(notificationId: Int, channelId: String, title: String, body: String) {
        val notification = Notification.Builder(ctx(), channelId)
            .setContentTitle(title)
            .setContentText(body)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setAutoCancel(true)
            .build()
        try {
            manager().notify(notificationId, notification)
        } catch (_: SecurityException) {
            // POST_NOTIFICATIONS not granted — skip silently.
        }
    }

    override fun scheduleDaily(
        notificationId: Int,
        channelId: String,
        hour: Int,
        minute: Int,
        title: String,
        body: String,
    ) {
        val context = ctx()
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(ReminderReceiver.EXTRA_ID, notificationId)
            putExtra(ReminderReceiver.EXTRA_CHANNEL, channelId)
            putExtra(ReminderReceiver.EXTRA_TITLE, title)
            putExtra(ReminderReceiver.EXTRA_BODY, body)
        }
        val pending = PendingIntent.getBroadcast(
            context, notificationId, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val triggerAt = nextDailyTriggerMillis(hour, minute)
        val alarms = context.getSystemService(AlarmManager::class.java)
        try {
            alarms.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
        } catch (_: SecurityException) {
            // Exact alarms denied — fall back to inexact.
            alarms.set(AlarmManager.RTC_WAKEUP, triggerAt, pending)
        }
    }

    override fun cancelScheduled(notificationId: Int) {
        val context = ctx()
        val intent = Intent(context, ReminderReceiver::class.java)
        val pending = PendingIntent.getBroadcast(
            context, notificationId, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        context.getSystemService(AlarmManager::class.java).cancel(pending)
    }

    override fun cancelAll() {
        manager().cancelAll()
    }
}

/** Next wall-clock trigger for a daily hour:minute (pure, unit-testable). */
fun nextDailyTriggerMillis(hour: Int, minute: Int, now: Long = System.currentTimeMillis()): Long {
    val cal = java.util.Calendar.getInstance().apply {
        timeInMillis = now
        set(java.util.Calendar.HOUR_OF_DAY, hour)
        set(java.util.Calendar.MINUTE, minute)
        set(java.util.Calendar.SECOND, 0)
        set(java.util.Calendar.MILLISECOND, 0)
    }
    if (cal.timeInMillis <= now) cal.add(java.util.Calendar.DAY_OF_YEAR, 1)
    return cal.timeInMillis
}

/** Call once from Application.onCreate (alongside initKineticShared). */
fun initNotifiers() {
    SharedNotify.init(AndroidNotifier())
}
