package com.example.kinetic.shared

import kotlin.math.exp
import kotlin.math.pow

/**
 * Strength calculators — moved from app OneRMCalculator.kt + PlateCalculator.kt
 * (F1 batch 1). Only the pure math moved:
 * - UI (Compose screens) stays in the app module.
 * - Plate colors (Compose Color) stay in the app; shared returns weight+count.
 */

data class OneRMResult(
    val formula: String,
    val weight: Double
)

fun calculate1RM(weightKg: Double, reps: Int): List<OneRMResult> {
    if (reps <= 0 || weightKg <= 0) return emptyList()
    if (reps == 1) return listOf(OneRMResult("Actual 1RM", weightKg))

    return listOf(
        OneRMResult("Epley", weightKg * (1 + reps / 30.0)),
        OneRMResult("Brzycki", weightKg * (36.0 / (37.0 - reps))),
        OneRMResult("Lombardi", weightKg * reps.toDouble().pow(0.10)),
        OneRMResult("O'Conner", weightKg * (1 + reps * 0.025)),
        OneRMResult("Mayhew", weightKg * (100.0 / (52.2 + 41.9 * exp(-0.055 * reps)))),
        OneRMResult("Wathen", weightKg * (100.0 / (48.8 + 53.8 * exp(-0.075 * reps)))),
        OneRMResult("Lander", weightKg * (100.0 / (101.3 - 2.67123 * reps)))
    )
}

fun getRepsForPercent(oneRm: Double, percent: Double): Int {
    val targetWeight = oneRm * percent
    return when {
        percent >= 0.95 -> 1
        percent >= 0.90 -> 2
        percent >= 0.85 -> 3
        percent >= 0.80 -> 4
        percent >= 0.75 -> 6
        percent >= 0.70 -> 8
        percent >= 0.65 -> 10
        percent >= 0.60 -> 12
        percent >= 0.55 -> 15
        else -> 20
    }
}

/** Plates per side (count), without UI colors — the app maps weight → color. */
data class PlateSpec(
    val weightKg: Double,
    val count: Int
)

fun calculatePlates(targetWeightKg: Double, barWeightKg: Double = 20.0): List<PlateSpec> {
    val plateWeights = listOf(25.0, 20.0, 15.0, 10.0, 5.0, 2.5, 1.25, 0.5, 0.25)

    var remaining = (targetWeightKg - barWeightKg) / 2.0
    if (remaining < 0) return emptyList()

    val plates = mutableListOf<PlateSpec>()
    for (weight in plateWeights) {
        if (remaining >= weight - 0.001) {
            val count = (remaining / weight).toInt()
            if (count > 0) {
                plates.add(PlateSpec(weight, count))
                remaining -= count * weight
            }
        }
    }
    return plates
}
