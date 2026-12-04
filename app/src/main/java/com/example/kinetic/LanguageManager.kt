package com.example.kinetic

import android.content.Context
import com.example.kinetic.shared.stringsFor
import com.example.kinetic.shared.getTranslatedBadge as sharedBadge
import com.example.kinetic.shared.translateMuscleGroup as sharedMuscle
import com.example.kinetic.shared.translateEquipment as sharedEquipment

/**
 * F1 batch 2: strings data + translators moved to :shared (Strings.kt).
 * This object keeps the Android persistence + source-compatible API so
 * app code compiles unchanged. iOS uses stringsFor() directly.
 */

typealias Strings = com.example.kinetic.shared.Strings
typealias TranslatedBadge = com.example.kinetic.shared.TranslatedBadge

object LanguageManager {
    /** Limbile disponibile în aplicație. */
    private val SUPPORTED = setOf("ro", "en", "ru")

    private const val PREF_NAME = "lang_prefs"
    private const val KEY_LANGUAGE = "current_language"
    private var currentLanguage: String = "ro"
    // Limba salvată în prefs se citește o singură dată per proces (la prima
    // folosire sau din Application.onCreate). Fără asta, un proces rece
    // (alarme, FCM, servicii) folosea valoarea implicită „ro" în loc de limba
    // aleasă — notificări în limba greșită.
    private var loadedFromPrefs = false

    fun setLanguage(code: String) {
        currentLanguage = code
    }

    fun getLanguage(): String {
        return currentLanguage
    }

    fun getStrings(context: Context): Strings {
        if (!loadedFromPrefs) {
            loadSavedLanguage(context)
            loadedFromPrefs = true
        }
        return stringsFor(currentLanguage)
    }

    fun saveLanguage(context: Context, code: String) {
        currentLanguage = code
        loadedFromPrefs = true
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit().putString(KEY_LANGUAGE, code).apply()
    }

    fun loadSavedLanguage(context: Context): String {
        val saved = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getString(KEY_LANGUAGE, null)
        if (!saved.isNullOrEmpty()) {
            // Doar română, engleză și rusă mai sunt suportate: o limbă veche salvată
            // (ex. „de", „fr") cade pe română în loc să rămână agățată.
            currentLanguage = if (saved in SUPPORTED) saved else "ro"
        }
        loadedFromPrefs = true
        // Romanian is now the default language
        return currentLanguage
    }

    fun translateMuscleGroup(group: String, strings: Strings): String {
        // Cheia internă rămâne „Gat & Trapezi" în toate locurile care o folosesc
        // (hartă anatomică, iconițe, repository). Doar AFIȘAREA se face în limba
        // curentă — și fără HTML entity-ul care ajungea pe ecran ca „&amp;".
        if (group.equals("Gat & Trapezi", ignoreCase = true)) {
            return if (getLanguage().startsWith("ro", ignoreCase = true)) "Gât & Trapezi"
            else "Neck & Traps"
        }
        return sharedMuscle(group, strings)
    }

    fun translateEquipment(equipment: String, strings: Strings): String =
        sharedEquipment(equipment, strings)

    fun getTranslatedBadge(badgeKey: String): TranslatedBadge =
        sharedBadge(badgeKey, getLanguage())
}