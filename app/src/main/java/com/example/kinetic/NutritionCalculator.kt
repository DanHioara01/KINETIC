package com.example.kinetic

import com.example.kinetic.shared.NutritionMath

/**
 * F1 batch 1: pure math moved to :shared (NutritionMath). Only the
 * PreferencesManager-based helper stays here (platform-specific, F3).
 */
typealias NutritionTargets = com.example.kinetic.shared.NutritionTargets

object NutritionCalculator {

    fun getTargets(preferencesManager: PreferencesManager): NutritionTargets {
        val weight = preferencesManager.getUserWeight()
        val height = preferencesManager.getUserHeight()
        val age = preferencesManager.getUserAge()
        val gender = preferencesManager.getUserGender()
        val activityLevel = preferencesManager.getActivityLevel()
        val goal = preferencesManager.getFitnessGoal()

        // Țintă personalizată din Calculatorul Metabolic are prioritate.
        val customTarget = preferencesManager.getCustomCalorieTarget()

        if (gender.isBlank() || age <= 0) {
            if (customTarget > 0) {
                return NutritionMath.calculateTargets(
                    customTarget.toFloat(), weight,
                    if (goal.isBlank()) "maintenance" else goal
                )
            }
            return NutritionTargets(calories = 0, proteinG = 0f, carbsG = 0f, fatG = 0f)
        }

        // TDEE hibrid: folosește %grăsime salvat (Katch-McArdle) dacă există.
        val bodyFat = preferencesManager.getUserBodyFatPercent()
        val bmr = NutritionMath.calculateBmrHybrid(
            weight, height, age, gender,
            if (bodyFat > 0f) bodyFat else null
        )
        val tdee = NutritionMath.calculateTdee(bmr, activityLevel)
        val adjusted = if (customTarget > 0) customTarget.toFloat() else NutritionMath.adjustForGoal(tdee, goal)
        return NutritionMath.calculateTargets(
            adjusted, weight,
            if (goal.isBlank()) "maintenance" else goal
        )
    }
}
