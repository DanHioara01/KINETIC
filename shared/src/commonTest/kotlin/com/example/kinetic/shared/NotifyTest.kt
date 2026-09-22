package com.example.kinetic.shared

import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** F3.3 proof: notifier injection with a recording fake. */
class NotifyTest {

    private class FakeNotifier : Notifier {
        val shown = mutableListOf<Triple<Int, String, String>>()
        val scheduled = mutableListOf<Triple<Int, Int, Int>>()
        override fun ensureChannel(channelId: String, name: String) = Unit
        override fun show(notificationId: Int, channelId: String, title: String, body: String) {
            shown.add(Triple(notificationId, title, body))
        }
        override fun scheduleDaily(notificationId: Int, channelId: String, hour: Int, minute: Int, title: String, body: String) {
            scheduled.add(Triple(notificationId, hour, minute))
        }
        override fun cancelScheduled(notificationId: Int) {
            scheduled.removeAll { it.first == notificationId }
        }
        override fun cancelAll() {
            shown.clear()
            scheduled.clear()
        }
    }

    @Test
    fun injectAndRecord() = runTest {
        val fake = FakeNotifier()
        SharedNotify.init(fake)
        try {
            SharedNotify.notifier.show(1, NotifyChannels.WATER, "Drink", "Water time")
            SharedNotify.notifier.scheduleDaily(2, NotifyChannels.STREAK, 20, 30, "Streak", "Train!")
            assertEquals(1, fake.shown.size)
            assertEquals("Drink", fake.shown.first().second)
            assertEquals(Triple(2, 20, 30), fake.scheduled.first())
            SharedNotify.notifier.cancelScheduled(2)
            assertTrue(fake.scheduled.isEmpty())
        } finally {
            SharedNotify.init(JvmNotifier())
        }
    }
}
