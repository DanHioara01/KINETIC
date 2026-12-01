package com.example.kinetic

import android.content.Context
import android.os.Bundle
import com.google.firebase.analytics.FirebaseAnalytics

/**
 * Punct unic de trimitere a evenimentelor de funnel către Firebase Analytics.
 *
 * Toate apelurile sunt best-effort: dacă SDK-ul nu e disponibil (build fără
 * Google Services, emulator fără Play), aplicația merge mai departe.
 */
object Analytics {
    private var analytics: FirebaseAnalytics? = null

    fun init(context: Context) {
        if (analytics != null) return
        analytics = runCatching {
            FirebaseAnalytics.getInstance(context.applicationContext)
        }.getOrNull()
    }

    fun log(name: String, params: Map<String, Any?> = emptyMap()) {
        val fa = analytics ?: return
        runCatching {
            val bundle = Bundle()
            for ((key, value) in params) {
                when (value) {
                    null -> Unit
                    is String -> bundle.putString(key, value)
                    is Int -> bundle.putInt(key, value)
                    is Long -> bundle.putLong(key, value)
                    is Double -> bundle.putDouble(key, value)
                    is Float -> bundle.putFloat(key, value)
                    is Boolean -> bundle.putBoolean(key, value)
                    else -> bundle.putString(key, value.toString())
                }
            }
            fa.logEvent(name, bundle)
        }
    }

    /** Trimite evenimentul o singură dată per instalare (funnel „first_*”). */
    fun logOnce(context: Context, key: String, name: String, params: Map<String, Any?> = emptyMap()) {
        val prefs = PreferencesManager(context, UserProfileManager(context))
        if (prefs.hasLoggedAnalyticsEvent(key)) return
        prefs.markAnalyticsEventLogged(key)
        log(name, params)
    }
}
