package com.example.kinetic.shared

import androidx.room.Dao
import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor

/**
 * F2: first Room KMP tables. DeloadWeekEntity moved from app Models.kt;
 * same table name + columns, so the Android database file stays compatible.
 * More tables move here batch by batch (entities stay byte-identical so the
 * app's 30 migrations keep working).
 */

@Entity(
    tableName = "deload_weeks",
    indices = [
        Index(value = ["userId", "completed", "endDate"]),
        Index(value = ["userId", "startDate"])
    ]
)
data class DeloadWeekEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: String = "",
    val startDate: Long = 0L,
    val endDate: Long = 0L,
    val reason: String = "",
    val reductionFactor: Double = 0.65,
    val completed: Boolean = false
)

@Dao
interface DeloadWeekDao {
    @Query("SELECT * FROM deload_weeks WHERE userId = :userId AND completed = 0 AND endDate > :now LIMIT 1")
    suspend fun getActive(userId: String, now: Long): DeloadWeekEntity?

    @Query("SELECT * FROM deload_weeks WHERE userId = :userId ORDER BY startDate DESC")
    suspend fun getHistory(userId: String): List<DeloadWeekEntity>

    @Insert
    suspend fun insert(entity: DeloadWeekEntity): Long

    @Query("UPDATE deload_weeks SET completed = 1 WHERE id = :id")
    suspend fun markCompleted(id: Long)
}

@Database(
    entities = [
        DeloadWeekEntity::class,
        AntrenamentEntity::class,
        ExercitiuEntity::class,
        WorkoutPlanEntity::class,
        WorkoutPlanExerciseEntity::class,
        SharedPlanEntity::class,
        ExerciseDefinitionEntity::class,
        TemplateEntity::class,
        TemplateExerciseEntity::class,
        PersonalRecordEntity::class,
        MuscleRecoveryEntity::class,
        ExerciseMetadataEntity::class,
        BiometricEntity::class,
        WeightGoalEntity::class,
        InjuryRiskEntity::class,
        FoodEntity::class,
        FoodItemEntity::class,
        CardioRouteEntity::class,
        RestDayEntity::class,
        AiChatHistoryEntity::class,
        FriendshipEntity::class,
        FeedPostEntity::class,
        CommentEntity::class,
        LikeEntity::class,
        LeaderboardEntryEntity::class,
        BadgeEntity::class,
        UserBadgeEntity::class,
        StreakEntity::class,
        SubscriptionEntity::class,
        FeatureFlagEntity::class,
        UserProfileEntity::class,
        UserSubscriptionEntity::class,
        AdUnlockEntity::class,
        MessageEntity::class
    ],
    version = 9,
    exportSchema = false
)
@androidx.room.TypeConverters(FoodUnitTypeConverter::class)
@ConstructedBy(KineticDatabaseCtor::class)
abstract class KineticDatabase : RoomDatabase() {
    abstract fun deloadWeekDao(): DeloadWeekDao
    abstract fun antrenamentDao(): AntrenamentDao
    abstract fun exercitiuDao(): ExercitiuDao
    abstract fun workoutPlanDao(): WorkoutPlanDao
    abstract fun workoutPlanExerciseDao(): WorkoutPlanExerciseDao
    abstract fun sharedPlanDao(): SharedPlanDao
    abstract fun exerciseDefinitionDao(): ExerciseDefinitionDao
    abstract fun templateDao(): TemplateDao
    abstract fun templateExerciseDao(): TemplateExerciseDao
    abstract fun personalRecordDao(): PersonalRecordDao
    abstract fun muscleRecoveryDao(): MuscleRecoveryDao
    abstract fun exerciseMetadataDao(): ExerciseMetadataDao
    abstract fun biometricDao(): BiometricDao
    abstract fun weightGoalDao(): WeightGoalDao
    abstract fun injuryRiskDao(): InjuryRiskDao
    abstract fun foodDao(): FoodDao
    abstract fun foodItemDao(): FoodItemDao
    abstract fun cardioRouteDao(): CardioRouteDao
    abstract fun restDayDao(): RestDayDao
    abstract fun aiChatHistoryDao(): AiChatHistoryDao
    abstract fun friendshipDao(): FriendshipDao
    abstract fun feedDao(): FeedDao
    abstract fun commentDao(): CommentDao
    abstract fun likeDao(): LikeDao
    abstract fun leaderboardDao(): LeaderboardDao
    abstract fun badgeDao(): BadgeDao
    abstract fun userBadgeDao(): UserBadgeDao
    abstract fun streakDao(): StreakDao
    abstract fun subscriptionDao(): SubscriptionDao
    abstract fun featureFlagDao(): FeatureFlagDao
    abstract fun userProfileDao(): UserProfileDao
    abstract fun userSubscriptionDao(): UserSubscriptionDao
    abstract fun adUnlockDao(): AdUnlockDao
    abstract fun messageDao(): MessageDao
}

/** Platform provides the builder (driver + file location differ per OS). */
expect fun kineticDatabaseBuilder(): RoomDatabase.Builder<KineticDatabase>

fun buildKineticDatabase(): KineticDatabase =
    kineticDatabaseBuilder().build()

@Suppress("NO_ACTUAL_FOR_EXPECT")
expect object KineticDatabaseCtor : RoomDatabaseConstructor<KineticDatabase>
