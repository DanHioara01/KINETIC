package com.example.kinetic.shared

/**
 * F3.3: local notifications behind an interface (NotificationManager +
 * AlarmManager on Android, UserNotifications on iOS). Mirrors the channel
 * + receiver pattern of WaterReminderReceiver & co. Exact alarms need the
 * SCHEDULE_EXACT_ALARM permission (already in the app manifest).
 */

interface Notifier {
    fun ensureChannel(channelId: String, name: String)
    fun show(notificationId: Int, channelId: String, title: String, body: String)
    fun scheduleDaily(notificationId: Int, channelId: String, hour: Int, minute: Int, title: String, body: String)
    fun cancelScheduled(notificationId: Int)
    fun cancelAll()
}

private object NoopNotifier : Notifier {
    override fun ensureChannel(channelId: String, name: String) = Unit
    override fun show(notificationId: Int, channelId: String, title: String, body: String) = Unit
    override fun scheduleDaily(notificationId: Int, channelId: String, hour: Int, minute: Int, title: String, body: String) = Unit
    override fun cancelScheduled(notificationId: Int) = Unit
    override fun cancelAll() = Unit
}

object SharedNotify {
    var notifier: Notifier = NoopNotifier
        private set

    fun init(notifier: Notifier) {
        this.notifier = notifier
    }
}

object NotifyChannels {
    const val WATER = "water"
    const val WORKOUT = "workout"
    const val STREAK = "streak"
    const val GOAL = "goal"
}
