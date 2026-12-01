package com.example.kinetic

/**
 * Cele 13 grupe desenabile în harta 3D de recuperare.
 *
 * Datele de recuperare rămân stocate pe cheile existente din
 * [com.example.kinetic.shared.DataProvider.grupeMusculare] („Picioare", „Spate",
 * „Abdomen" etc.). Enum-ul desparte vizual acele chei în sub-grupe anatomice
 * (cvadricepși/femurali, spate superior/inferior, abdomen/oblici) fără nicio
 * modificare în Room, ViewModel sau logica de antrenament.
 *
 * [recoveryKeys] sunt în ordine de specificitate: prima cheie existentă în
 * hartă câștigă. Astfel „Cvadricepși" poate rafina „Picioare" fără să fie
 * mascat de valoarea agregată, iar o cheie viitoare pentru oblici are
 * prioritate în fața lui „Abdomen". Excepție: spatele superior combină
 * lats + trapez și afișează nivelul cel mai ridicat dintre ele.
 */
enum class MuscleGroup(
    val labelRo: String,
    val recoveryKeys: List<String>,
    /** Cheia existentă întoarsă către filtrele ecranului când utilizatorul atinge grupa. */
    val catalogKey: String,
    /** Pentru grupele compuse din două chei (ex. lats + trapez) se ia nivelul cel mai ridicat. */
    val combineKeysWithMax: Boolean = false
) {
    CHEST("Piept", listOf("Piept"), "Piept"),
    SHOULDERS("Umeri", listOf("Umeri"), "Umeri"),
    BICEPS("Biceps", listOf("Biceps"), "Biceps"),
    TRICEPS("Triceps", listOf("Triceps"), "Triceps"),
    FOREARMS("Antebraț", listOf("Antebrate"), "Antebrate"),
    ABS("Abdomen", listOf("Abdomen"), "Abdomen"),
    OBLIQUES("Oblici", listOf("Oblici", "Abdomen"), "Abdomen"),
    UPPER_BACK("Spate superior", listOf("Spate superior", "Gat & Trapezi", "Spate"), "Spate", combineKeysWithMax = true),
    LOWER_BACK("Spate inferior", listOf("Spate inferior", "Spate"), "Spate"),
    GLUTES("Fesieri", listOf("Fese"), "Fese"),
    QUADS("Cvadricepși", listOf("Cvadricepși", "Picioare"), "Picioare"),
    HAMSTRINGS("Femurali", listOf("Femurali", "Picioare"), "Picioare"),
    CALVES("Gambe", listOf("Gambe"), "Gambe");

    /** Nivelul 0..1 de oboseală pentru această grupă, din harta existentă. */
    fun levelIn(recovery: Map<String, Double>): Float {
        if (combineKeysWithMax) {
            var best = 0f
            var found = false
            for (key in recoveryKeys) {
                val value = recovery[key] ?: continue
                val level = value.toFloat().coerceIn(0f, 1f)
                if (!found || level > best) best = level
                found = true
            }
            return best
        }
        for (key in recoveryKeys) {
            recovery[key]?.let { return it.toFloat().coerceIn(0f, 1f) }
        }
        return 0f
    }
}
