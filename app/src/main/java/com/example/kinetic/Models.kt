package com.example.kinetic

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * F1 batch 1: pure training models moved to :shared
 * (com.example.kinetic.shared.TrainingModels.kt). This file keeps
 * source-compatible aliases so app code compiles unchanged, plus the
 * Room entity (stays here until F2 Room KMP).
 */

typealias SetEntry = com.example.kinetic.shared.SetEntry
typealias SetTypes = com.example.kinetic.shared.SetTypes
typealias ExerciseEntry = com.example.kinetic.shared.ExerciseEntry
typealias TrainingSession = com.example.kinetic.shared.TrainingSession
typealias ExerciseStats = com.example.kinetic.shared.ExerciseStats
typealias VolumeSummary = com.example.kinetic.shared.VolumeSummary
typealias ProgresLunar = com.example.kinetic.shared.ProgresLunar
typealias DeloadAdjustedValues = com.example.kinetic.shared.DeloadAdjustedValues
typealias DeloadExerciseReduction = com.example.kinetic.shared.DeloadExerciseReduction
typealias DeloadTrigger = com.example.kinetic.shared.DeloadTrigger
typealias ExerciseDefinition = com.example.kinetic.shared.ExerciseDefinition
typealias ExerciseListItem = com.example.kinetic.shared.ExerciseListItem
typealias TemplateExercise = com.example.kinetic.shared.TemplateExercise
typealias WorkoutTemplate = com.example.kinetic.shared.WorkoutTemplate

@Entity(tableName = "deload_weeks")
data class DeloadWeekEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: String = "",
    val startDate: Long = 0L,
    val endDate: Long = 0L,
    val reason: String = "",
    val reductionFactor: Double = 0.65,
    val completed: Boolean = false
)
