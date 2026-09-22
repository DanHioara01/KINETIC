package com.example.kinetic.shared

private class MemoryPrefs : PrefsStore {
    private val map = mutableMapOf<String, String>()

    override suspend fun get(key: String, default: String): String =
        map[key] ?: default

    override suspend fun put(key: String, value: String) {
        map[key] = value
    }

    override suspend fun remove(key: String) {
        map.remove(key)
    }
}

actual fun platformPrefs(name: String): PrefsStore = MemoryPrefs()
