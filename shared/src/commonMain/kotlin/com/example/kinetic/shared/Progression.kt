package com.example.kinetic.shared

/**
 * Progresie bazată pe RPE (dublă progresie), folosită la sugestia de greutate
 * pentru următoarea sesiune.
 *
 * Regula de aur: creștem greutatea doar când ai atins limita superioară a
 * intervalului de repetări cu rezervă (RPE ≤ 8). Dacă RPE-ul e aproape de eșec,
 * păstrăm greutatea și consolidăm repetările. După două sesiuni fără progres
 * facem un deload local de 10%, nu unul global.
 */
enum class ProgressionAction { HOLD, INCREASE, DECREASE, DELOAD }

data class ProgressionInput(
    val lastWeightKg: Double,
    val lastReps: Int,
    val lastRpe: Int,
    val repMin: Int,
    val repMax: Int,
    /** Câte sesiuni consecutive au avut același vârf de greutate (0 = progres). */
    val consecutiveStalls: Int = 0,
    val stepKg: Double = 2.5
)

data class ProgressionSuggestion(
    val weightKg: Double,
    val targetReps: Int,
    val deltaKg: Double,
    val action: ProgressionAction,
    /** Cod stabil pentru UI (localizare) — nu text. */
    val reasonCode: String
)

/** Rotunjire la 0.5 kg, cât permite cea mai fină pereche de discuri comună. */
fun roundToHalfKg(value: Double): Double = kotlin.math.round(value * 2.0) / 2.0

fun suggestProgression(input: ProgressionInput): ProgressionSuggestion? {
    if (input.lastWeightKg <= 0.0) return null
    val repMin = input.repMin.coerceAtLeast(1)
    val repMax = input.repMax.coerceAtLeast(repMin)
    val step = input.stepKg.coerceAtLeast(0.5)
    val weight = input.lastWeightKg
    val targetReps = input.repMax

    // Deload local: două sesiuni fără nicio creștere de greutate.
    if (input.consecutiveStalls >= 2) {
        val deloaded = roundToHalfKg(weight * 0.9)
        return ProgressionSuggestion(
            weightKg = deloaded,
            targetReps = repMin,
            deltaKg = roundToHalfKg(deloaded - weight),
            action = ProgressionAction.DELOAD,
            reasonCode = "stalled"
        )
    }

    val rpe = input.lastRpe
    return when {
        // Prea greu: sub limita inferioară și aproape de eșec.
        input.lastReps < repMin && rpe >= 9 -> {
            val lighter = roundToHalfKg((weight - step).coerceAtLeast(0.5))
            ProgressionSuggestion(
                weightKg = lighter,
                targetReps = repMin,
                deltaKg = roundToHalfKg(lighter - weight),
                action = ProgressionAction.DECREASE,
                reasonCode = "too_heavy"
            )
        }
        // Limita superioară atinsă cu rezervă → +2.5 kg.
        input.lastReps >= repMax && (rpe == 0 || rpe <= 8) -> {
            val heavier = roundToHalfKg(weight + step)
            ProgressionSuggestion(
                weightKg = heavier,
                targetReps = repMin,
                deltaKg = roundToHalfKg(heavier - weight),
                action = ProgressionAction.INCREASE,
                reasonCode = "top_range_easy"
            )
        }
        // Limita superioară, dar la limită → păstrăm greutatea.
        input.lastReps >= repMax && rpe >= 9 -> ProgressionSuggestion(
            weightKg = weight,
            targetReps = repMax,
            deltaKg = 0.0,
            action = ProgressionAction.HOLD,
            reasonCode = "high_rpe"
        )
        // Sub interval, dar nu la eșec → consolidăm repetările.
        input.lastReps < repMin -> ProgressionSuggestion(
            weightKg = weight,
            targetReps = repMin,
            deltaKg = 0.0,
            action = ProgressionAction.HOLD,
            reasonCode = "build_reps"
        )
        // În interval → adaugă repetări la aceeași greutate.
        else -> ProgressionSuggestion(
            weightKg = weight,
            targetReps = repMax,
            deltaKg = 0.0,
            action = ProgressionAction.HOLD,
            reasonCode = "add_reps"
        )
    }
}

/**
 * Numără sesiunile consecutive (cele mai recente primele) în care vârful de
 * greutate nu a crescut. 0 = ultima sesiune a fost un progres.
 */
fun consecutiveStalls(sessionBestWeightsNewestFirst: List<Double>): Int {
    if (sessionBestWeightsNewestFirst.size < 2) return 0
    var stalls = 0
    for (i in 0 until sessionBestWeightsNewestFirst.lastIndex) {
        val newer = sessionBestWeightsNewestFirst[i]
        val older = sessionBestWeightsNewestFirst[i + 1]
        if (newer > older + 0.01) break
        stalls++
    }
    return stalls
}
