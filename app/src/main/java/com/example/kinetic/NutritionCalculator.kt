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

        if (gender.isBlank() || age <= 0) {
            return NutritionTargets(calories = 0, proteinG = 0f, carbsG = 0f, fatG = 0f)
        }

        val bmr = NutritionMath.calculateBmr(weight, height, age, gender)
        val tdee = NutritionMath.calculateTdee(bmr, activityLevel)
        val adjusted = NutritionMath.adjustForGoal(tdee, goal)
        return NutritionMath.calculateTargets(adjusted, weight, goal)
    }
}
