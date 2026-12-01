package com.example.kinetic.shared

/**
 * Nutrition math — moved from app NutritionCalculator.kt (F1 batch 1).
 * Only the pure functions moved; getTargets(preferencesManager) stays in
 * the app module (PreferencesManager is Android/platform-specific, F3).
 */

data class NutritionTargets(
    val calories: Int,
    val proteinG: Float,
    val carbsG: Float,
    val fatG: Float
)

object NutritionMath {

    fun calculateBmr(weightKg: Float, heightCm: Float, age: Int, gender: String): Float {
        return if (gender == "male") {
            10f * weightKg + 6.25f * heightCm - 5f * age - 5f
        } else {
            10f * weightKg + 6.25f * heightCm - 5f * age - 161f
        }
    }

    fun activityFactor(level: String): Float {
        return when (level) {
            "sedentary" -> 1.2f
            "lightly_active" -> 1.375f
            "active" -> 1.55f
            "very_active" -> 1.725f
            else -> 1.2f
        }
    }

    fun calculateTdee(bmr: Float, activityLevel: String): Float {
        return bmr * activityFactor(activityLevel)
    }

    fun adjustForGoal(tdee: Float, goal: String): Float {
        return when (goal) {
            "weight_loss" -> tdee - 400f
            "mass" -> tdee + 300f
            "strength" -> tdee + 150f
            else -> tdee
        }
    }

    fun calculateTargets(calories: Float, weightKg: Float, goal: String): NutritionTargets {
        val proteinPerKg = when (goal) {
            "weight_loss" -> 2.0f
            "strength" -> 2.0f
            "mass" -> 1.8f
            else -> 1.8f
        }
        val fatPerKg = 1.0f
        val proteinG = weightKg * proteinPerKg
        val fatG = weightKg * fatPerKg
        val remainingCalories = calories - (proteinG * 4f) - (fatG * 9f)
        val carbsG = (remainingCalories / 4f).coerceAtLeast(0f)

        return NutritionTargets(
            calories = calories.toInt(),
            proteinG = proteinG,
            carbsG = carbsG,
            fatG = fatG
        )
    }

    // ── Calculator Metabolic (Faza 4 — din mockup-urile redesign) ───────────

    /**
     * BMR după Katch-McArdle — folosește masa slabă (LBM), nu greutatea totală.
     * Formula: 370 + 21.6 × LBM(kg), unde LBM = greutate × (1 − %grăsime/100).
     * Mai precis decât Mifflin pentru persoane cu %grăsime cunoscut (bioimpedanță, DEXA).
     */
    fun calculateBmrKatchMcArdle(weightKg: Float, bodyFatPercent: Float): Float {
        if (weightKg <= 0f) return 0f
        val bf = bodyFatPercent.coerceIn(2f, 60f)
        val lbm = weightKg * (1f - bf / 100f)
        return 370f + 21.6f * lbm
    }

    /** BMR combinat: cu %grăsime → Katch-McArdle; fără → Mifflin-St Jeor. */
    fun calculateBmrHybrid(
        weightKg: Float,
        heightCm: Float,
        age: Int,
        gender: String,
        bodyFatPercent: Float?
    ): Float = if (bodyFatPercent != null && bodyFatPercent > 0f) {
        calculateBmrKatchMcArdle(weightKg, bodyFatPercent)
    } else {
        calculateBmr(weightKg, heightCm, age, gender)
    }

    /**
     * TDEE hibrid: BMR (dual-formulă) × multiplicator PAL activitate.
     * Adaugă +10% TEF (termogeneza alimentară) opțional pentru calcule avansate.
     */
    fun calculateTdeeHybrid(
        weightKg: Float,
        heightCm: Float,
        age: Int,
        gender: String,
        bodyFatPercent: Float?,
        activityLevel: String,
        includeTef: Boolean = false
    ): Float {
        val bmr = calculateBmrHybrid(weightKg, heightCm, age, gender, bodyFatPercent)
        var tdee = bmr * activityFactor(activityLevel)
        if (includeTef) tdee *= 1.10f
        return tdee
    }

    /**
     * Deficit/surplus prescris pentru obiectiv (kcal/zi), ca valoare semnată.
     * Din mockup: Recompunere −350, Fat-loss moderat −500, Menținere ±0, Lean bulk +250.
     */
    fun goalAdjustment(goal: String): Int = when (goal) {
        "recomposition" -> -350
        "weight_loss" -> -500
        "maintenance" -> 0
        "mass" -> +250
        "strength" -> +150
        else -> 0
    }

    /** Etichetă humană pentru obiectiv (RO implicit; UI-ul poate suprascrie). */
    fun goalLabel(goal: String): String = when (goal) {
        "recomposition" -> "Recompunere"
        "weight_loss" -> "Fat-loss"
        "maintenance" -> "Menținere"
        "mass" -> "Lean bulk"
        "strength" -> "Forță"
        else -> ""
    }
}
