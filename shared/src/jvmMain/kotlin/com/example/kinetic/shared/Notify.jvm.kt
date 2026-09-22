package com.example.kinetic.shared

/** JVM (tests/devtools only): notifications are a no-op. */
class JvmNotifier : Notifier {
    override fun ensureChannel(channelId: String, name: String) = Unit
    override fun show(notificationId: Int, channelId: String, title: String, body: String) = Unit
    override fun scheduleDaily(notificationId: Int, channelId: String, hour: Int, minute: Int, title: String, body: String) = Unit
    override fun cancelScheduled(notificationId: Int) = Unit
    override fun cancelAll() = Unit
}
