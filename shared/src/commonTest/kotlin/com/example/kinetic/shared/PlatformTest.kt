package com.example.kinetic.shared

import kotlin.test.Test
import kotlin.test.assertTrue

class PlatformTest {
    @Test
    fun greetingMentionsShared() {
        assertTrue(sharedGreeting().startsWith("Kinetic shared"))
    }
}
