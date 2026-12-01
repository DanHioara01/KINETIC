package com.example.kinetic

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject

/**
 * Jurnal orar de hidratare (mockup „Hidratare Zilnică — Jurnal Orar").
 *
 * Stocare: SharedPreferences ca JSON, cu același pattern ca [RecipeStore].
 * Fiecare înregistrare ține timestamp-ul exact al înghițiturii, cantitatea
 * și contextul estimat la momentul logării (post-antrenament, la masă etc.),
 * astfel încât lista „Jurnal Orar" să rămână corectă și după restart.
 */
object WaterLogStore {

    data class WaterLogEntry(
        val timestamp: Long,
        val ml: Int,
        val contextKey: String
    )

    private const val PREFS = "kinetic_water_log"
    private const val KEY = "water_log_json"
    private const val MAX_ENTRIES = 60

    /** Șterge cantitatea dată din cele mai recente înregistrări (undo). */
    fun removeLatest(context: Context, ml: Int) {
        if (ml <= 0) return
        val arr = JSONArray(prefs(context).getString(KEY, "[]"))
        var remaining = ml
        val out = JSONArray()
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            val e = runCatching {
                WaterLogEntry(o.optLong("t", 0L), o.optInt("ml", 0), o.optString("ctx", "general"))
            }.getOrNull() ?: continue
            when {
                remaining <= 0 -> out.put(o)
                e.ml <= remaining -> remaining -= e.ml // entry consumată complet
                else -> {
                    out.put(JSONObject().apply {
                        put("t", e.timestamp)
                        put("ml", e.ml - remaining)
                        put("ctx", e.contextKey)
                    })
                    remaining = 0
                }
            }
        }
        prefs(context).edit().putString(KEY, out.toString()).apply()
    }

    private fun prefs(context: Context): SharedPreferences =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun add(context: Context, ml: Int, contextKey: String) {
        val arr = JSONArray(prefs(context).getString(KEY, "[]"))
        val entry = JSONObject().apply {
            put("t", System.currentTimeMillis())
            put("ml", ml)
            put("ctx", contextKey)
        }
        // Cele mai noi întâi (inserare la început = ordinea din mockup: top → jos)
        val out = JSONArray()
        out.put(entry)
        for (i in 0 until arr.length()) out.put(arr.getJSONObject(i))
        // Păstrează doar ultimele MAX_ENTRIES înregistrări
        val trimmed = JSONArray()
        for (i in 0 until out.length().coerceAtMost(MAX_ENTRIES)) trimmed.put(out.getJSONObject(i))
        prefs(context).edit().putString(KEY, trimmed.toString()).apply()
    }

    /** Intrările de azi, cele mai noi întâi. */
    fun today(context: Context): List<WaterLogEntry> {
        val dayKey = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
            .format(java.util.Date())
        return all(context).filter {
            java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
                .format(java.util.Date(it.timestamp)) == dayKey
        }
    }

    fun all(context: Context): List<WaterLogEntry> {
        return try {
            val arr = JSONArray(prefs(context).getString(KEY, "[]"))
            (0 until arr.length()).mapNotNull { i ->
                runCatching {
                    val o = arr.getJSONObject(i)
                    WaterLogEntry(
                        timestamp = o.optLong("t", 0L),
                        ml = o.optInt("ml", 0),
                        contextKey = o.optString("ctx", "general")
                    )
                }.getOrNull()
            }
        } catch (_: Exception) {
            emptyList()
        }
    }
}
