package com.example.kinetic.shared

/**
 * F2.K: multiplatform key-value storage. Replaces SharedPreferences /
 * PreferencesManager backing in F3+ services. iOS uses NSUserDefaults,
 * Android uses SharedPreferences, JVM tests use memory.
 */
interface PrefsStore {
    suspend fun get(key: String, default: String): String
    suspend fun put(key: String, value: String)
    suspend fun remove(key: String)
}

expect fun platformPrefs(name: String = "kinetic"): PrefsStore
