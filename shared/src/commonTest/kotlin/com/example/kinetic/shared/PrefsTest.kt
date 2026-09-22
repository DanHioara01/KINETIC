package com.example.kinetic.shared

import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

/** F2.K proof: prefs roundtrip on JVM (memory impl; platform impls share the interface). */
class PrefsTest {

    @Test
    fun roundtrip() = runTest {
        val prefs = platformPrefs("test")
        assertEquals("dflt", prefs.get("k", "dflt"))
        prefs.put("k", "v")
        assertEquals("v", prefs.get("k", "dflt"))
        prefs.remove("k")
        assertEquals("dflt", prefs.get("k", "dflt"))
    }
}
