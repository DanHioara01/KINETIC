package com.example.kinetic

/**
 * F1 batch 1 + F2: pure training models moved to :shared
 * (com.example.kinetic.shared.TrainingModels.kt / Deload.kt). This file keeps
 * source-compatible aliases so app code compiles unchanged.
 * (Room entities move to shared in F2; DeloadWeekEntity already moved.)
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
typealias DeloadWeekEntity = com.example.kinetic.shared.DeloadWeekEntity
typealias AntrenamentEntity = com.example.kinetic.shared.AntrenamentEntity
typealias ExercitiuEntity = com.example.kinetic.shared.ExercitiuEntity
typealias ExerciseWithDate = com.example.kinetic.shared.ExerciseWithDate
typealias MostFrequentExercise = com.example.kinetic.shared.MostFrequentExercise
typealias ExerciseSummary = com.example.kinetic.shared.ExerciseSummary
typealias SetCountResult = com.example.kinetic.shared.SetCountResult
typealias AntrenamentDao = com.example.kinetic.shared.AntrenamentDao
typealias ExercitiuDao = com.example.kinetic.shared.ExercitiuDao
typealias WorkoutPlanEntity = com.example.kinetic.shared.WorkoutPlanEntity
typealias WorkoutPlanExerciseEntity = com.example.kinetic.shared.WorkoutPlanExerciseEntity
typealias SharedPlanEntity = com.example.kinetic.shared.SharedPlanEntity
typealias ExerciseDefinitionEntity = com.example.kinetic.shared.ExerciseDefinitionEntity
typealias TemplateEntity = com.example.kinetic.shared.TemplateEntity
typealias TemplateExerciseEntity = com.example.kinetic.shared.TemplateExerciseEntity
typealias ExerciseDefinitionDao = com.example.kinetic.shared.ExerciseDefinitionDao
typealias TemplateDao = com.example.kinetic.shared.TemplateDao
typealias TemplateExerciseDao = com.example.kinetic.shared.TemplateExerciseDao
typealias WorkoutPlanDao = com.example.kinetic.shared.WorkoutPlanDao
typealias WorkoutPlanExerciseDao = com.example.kinetic.shared.WorkoutPlanExerciseDao
typealias SharedPlanDao = com.example.kinetic.shared.SharedPlanDao
typealias PersonalRecordEntity = com.example.kinetic.shared.PersonalRecordEntity
typealias MuscleRecoveryEntity = com.example.kinetic.shared.MuscleRecoveryEntity
typealias ExerciseMetadataEntity = com.example.kinetic.shared.ExerciseMetadataEntity
typealias PersonalRecordDao = com.example.kinetic.shared.PersonalRecordDao
typealias MuscleRecoveryDao = com.example.kinetic.shared.MuscleRecoveryDao
typealias ExerciseMetadataDao = com.example.kinetic.shared.ExerciseMetadataDao
typealias BiometricEntity = com.example.kinetic.shared.BiometricEntity
typealias WeightGoalEntity = com.example.kinetic.shared.WeightGoalEntity
typealias InjuryRiskEntity = com.example.kinetic.shared.InjuryRiskEntity
typealias BiometricDao = com.example.kinetic.shared.BiometricDao
typealias WeightGoalDao = com.example.kinetic.shared.WeightGoalDao
typealias InjuryRiskDao = com.example.kinetic.shared.InjuryRiskDao
typealias FoodEntity = com.example.kinetic.shared.FoodEntity
typealias FoodUnitType = com.example.kinetic.shared.FoodUnitType
typealias FoodUnitTypeConverter = com.example.kinetic.shared.FoodUnitTypeConverter
typealias FoodItemEntity = com.example.kinetic.shared.FoodItemEntity
typealias FoodDao = com.example.kinetic.shared.FoodDao
typealias FoodItemDao = com.example.kinetic.shared.FoodItemDao
typealias CardioRouteEntity = com.example.kinetic.shared.CardioRouteEntity
typealias CardioSummary = com.example.kinetic.shared.CardioSummary
typealias RestDayEntity = com.example.kinetic.shared.RestDayEntity
typealias AiChatHistoryEntity = com.example.kinetic.shared.AiChatHistoryEntity
typealias CardioRouteDao = com.example.kinetic.shared.CardioRouteDao
typealias RestDayDao = com.example.kinetic.shared.RestDayDao
typealias AiChatHistoryDao = com.example.kinetic.shared.AiChatHistoryDao
typealias FriendshipEntity = com.example.kinetic.shared.FriendshipEntity
typealias FeedPostEntity = com.example.kinetic.shared.FeedPostEntity
typealias CommentEntity = com.example.kinetic.shared.CommentEntity
typealias LikeEntity = com.example.kinetic.shared.LikeEntity
typealias LeaderboardEntryEntity = com.example.kinetic.shared.LeaderboardEntryEntity
typealias BadgeEntity = com.example.kinetic.shared.BadgeEntity
typealias UserBadgeEntity = com.example.kinetic.shared.UserBadgeEntity
typealias StreakEntity = com.example.kinetic.shared.StreakEntity
typealias FriendshipDao = com.example.kinetic.shared.FriendshipDao
typealias FeedDao = com.example.kinetic.shared.FeedDao
typealias CommentDao = com.example.kinetic.shared.CommentDao
typealias LikeDao = com.example.kinetic.shared.LikeDao
typealias LeaderboardDao = com.example.kinetic.shared.LeaderboardDao
typealias BadgeDao = com.example.kinetic.shared.BadgeDao
typealias UserBadgeDao = com.example.kinetic.shared.UserBadgeDao
typealias StreakDao = com.example.kinetic.shared.StreakDao
typealias SubscriptionEntity = com.example.kinetic.shared.SubscriptionEntity
typealias FeatureFlagEntity = com.example.kinetic.shared.FeatureFlagEntity
typealias UserProfileEntity = com.example.kinetic.shared.UserProfileEntity
typealias SubscriptionDao = com.example.kinetic.shared.SubscriptionDao
typealias FeatureFlagDao = com.example.kinetic.shared.FeatureFlagDao
typealias UserProfileDao = com.example.kinetic.shared.UserProfileDao
typealias UserSubscriptionDao = com.example.kinetic.shared.UserSubscriptionDao
typealias AdUnlockDao = com.example.kinetic.shared.AdUnlockDao
typealias MessageEntity = com.example.kinetic.shared.MessageEntity
typealias MessageDao = com.example.kinetic.shared.MessageDao
typealias ExerciseDefinition = com.example.kinetic.shared.ExerciseDefinition
typealias ExerciseListItem = com.example.kinetic.shared.ExerciseListItem
typealias TemplateExercise = com.example.kinetic.shared.TemplateExercise
typealias WorkoutTemplate = com.example.kinetic.shared.WorkoutTemplate
