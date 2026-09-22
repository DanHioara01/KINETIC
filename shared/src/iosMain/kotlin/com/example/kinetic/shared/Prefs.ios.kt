package com.example.kinetic.shared

import platform.Foundation.NSUserDefaults

private class IosPrefs(name: String) : PrefsStore {
    private val defaults = NSUserDefaults(suiteName = name)

    override suspend fun get(key: String, default: String): String =
        defaults.stringForKey(key) ?: default

    override suspend fun put(key: String, value: String) {
        defaults.setObject(value, forKey = key)
    }

    override suspend fun remove(key: String) {
        defaults.removeObjectForKey(key)
    }
}

actual fun platformPrefs(name: String): PrefsStore = IosPrefs(name)
