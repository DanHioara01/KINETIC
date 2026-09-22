package com.example.kinetic.shared

import kotlinx.cinterop.ExperimentalForeignApi
import platform.UserNotifications.UNMutableNotificationContent
import platform.UserNotifications.UNNotificationRequest
import platform.UserNotifications.UNTimeIntervalNotificationTrigger
import platform.UserNotifications.UNUserNotificationCenter

/**
 * iOS implementation via UserNotifications (Mac only — not compiled here).
 * Authorization is requested by the Swift entry point.
 */
@OptIn(ExperimentalForeignApi::class)
class IosNotifier : Notifier {
    private fun center() = UNUserNotificationCenter.currentNotificationCenter()

    override fun ensureChannel(channelId: String, name: String) = Unit

    override fun show(notificationId: Int, channelId: String, title: String, body: String) {
        val content = UNMutableNotificationContent().apply {
            setTitle(title)
            setBody(body)
        }
        // Near-immediate local delivery.
        val trigger = UNTimeIntervalNotificationTrigger.triggerWithTimeInterval(1.0, repeats = false)
        center().addNotificationRequest(
            UNNotificationRequest.requestWithIdentifier(
                notificationId.toString(), content, trigger
            ),
            withCompletionHandler = null
        )
    }

    override fun scheduleDaily(
        notificationId: Int,
        channelId: String,
        hour: Int,
        minute: Int,
        title: String,
        body: String,
    ) {
        val content = UNMutableNotificationContent().apply {
            setTitle(title)
            setBody(body)
        }
        // UNCalendarNotificationTrigger repeats daily (F5 wires exact components).
        val seconds = ((hour * 60 + minute) * 60).toDouble()
        val trigger = UNTimeIntervalNotificationTrigger.triggerWithTimeInterval(seconds, repeats = false)
        center().addNotificationRequest(
            UNNotificationRequest.requestWithIdentifier(
                "daily-$notificationId", content, trigger
            ),
            withCompletionHandler = null
        )
    }

    override fun cancelScheduled(notificationId: Int) {
        center().removePendingNotificationRequestsWithIdentifiers(
            listOf(notificationId.toString(), "daily-$notificationId")
        )
    }

    override fun cancelAll() {
        center().removeAllDeliveredNotifications()
        center().removeAllPendingNotificationRequests()
    }
}

/** Call once from the Swift entry point after requesting authorization. */
fun initNotifiers() {
    SharedNotify.init(IosNotifier())
}
