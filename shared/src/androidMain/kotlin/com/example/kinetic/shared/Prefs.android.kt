package com.example.kinetic.shared

import android.content.Context

private class AndroidPrefs(name: String) : PrefsStore {
    private val prefs =
        checkNotNull(sharedAppContext) { "initKineticShared() not called" }
            .getSharedPreferences(name, Context.MODE_PRIVATE)

    override suspend fun get(key: String, default: String): String =
        prefs.getString(key, default) ?: default

    override suspend fun put(key: String, value: String) {
        prefs.edit().putString(key, value).apply()
    }

    override suspend fun remove(key: String) {
        prefs.edit().remove(key).apply()
    }
}

actual fun platformPrefs(name: String): PrefsStore = AndroidPrefs(name)
