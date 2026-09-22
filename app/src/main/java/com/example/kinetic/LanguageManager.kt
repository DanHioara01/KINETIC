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
    private const val PREF_NAME = "lang_prefs"
    private const val KEY_LANGUAGE = "current_language"
    private var currentLanguage: String = ""

    fun setLanguage(code: String) {
        currentLanguage = code
    }

    fun getLanguage(): String {
        return currentLanguage
    }

    fun getStrings(context: Context): Strings {
        val lang = if (currentLanguage.isNotEmpty()) {
            currentLanguage
        } else {
            val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            val saved = prefs.getString(KEY_LANGUAGE, null)
            if (!saved.isNullOrEmpty()) {
                currentLanguage = saved
                saved
            } else {
                currentLanguage = "en"
                "en"
            }
        }
        return stringsFor(lang)
    }

    fun saveLanguage(context: Context, code: String) {
        currentLanguage = code
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit().putString(KEY_LANGUAGE, code).apply()
    }

    fun loadSavedLanguage(context: Context): String {
        val saved = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getString(KEY_LANGUAGE, null)
        if (!saved.isNullOrEmpty()) {
            currentLanguage = saved
        }
        return currentLanguage
    }

    fun translateMuscleGroup(group: String, strings: Strings): String =
        sharedMuscle(group, strings)

    fun translateEquipment(equipment: String, strings: Strings): String =
        sharedEquipment(equipment, strings)

    fun getTranslatedBadge(badgeKey: String): TranslatedBadge =
        sharedBadge(badgeKey, getLanguage())
}
