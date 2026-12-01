package com.example.kinetic

import android.content.Context
import androidx.room.*
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import com.example.kinetic.shared.exerciseIdFor

// F2 batch A: plan entities moved to :shared (Catalog.kt); see Models.kt aliases.

// F2.3: AntrenamentEntity, ExercitiuEntity, ExerciseWithDate moved to
// :shared (Workout.kt). Typealiases live in Models.kt; table schemas unchanged.

// F2 batch A: catalog entities moved to :shared (Catalog.kt); see Models.kt aliases.

// F2 batch B: progress entities moved to :shared (Progress.kt); see Models.kt aliases.

// F2 batch C: health entities moved to :shared (Health.kt); see Models.kt aliases.

// F2 batch D: food entities + converter moved to :shared (Food.kt); see Models.kt aliases.

// F2 batch E: cardio/rest/chat entities moved to :shared (Cardio.kt); see Models.kt aliases.

// F2.3: result classes moved to :shared (Workout.kt); see Models.kt aliases.

// F2.3: AntrenamentDao moved to :shared (Workout.kt); see Models.kt aliases.

// F2.3: ExercitiuDao + SetCountResult moved to :shared (Workout.kt).

// F2 batch A: catalog DAOs moved to :shared (Catalog.kt); see Models.kt aliases.

// F2 batch B: progress DAOs moved to :shared (Progress.kt); see Models.kt aliases.

// F2 batch C: BiometricDao moved to :shared (Health.kt); see Models.kt aliases.

// F2 batch D: FoodDao + FoodItemDao moved to :shared (Food.kt); see Models.kt aliases.

// F2 batch E: cardio/rest/chat DAOs moved to :shared (Cardio.kt); see Models.kt aliases.

// F2 batch B: ExerciseMetadataDao moved to :shared (Progress.kt).

@Dao
interface DeloadWeekDao {
    @Query("SELECT * FROM deload_weeks WHERE userId = :userId AND completed = 0 AND endDate > :now LIMIT 1")
    suspend fun getActive(userId: String, now: Long = System.currentTimeMillis()): DeloadWeekEntity?

    @Query("SELECT * FROM deload_weeks WHERE userId = :userId ORDER BY startDate DESC")
    suspend fun getHistory(userId: String): List<DeloadWeekEntity>

    @Insert
    suspend fun insert(entity: DeloadWeekEntity): Long

    @Query("UPDATE deload_weeks SET completed = 1 WHERE id = :id")
    suspend fun markCompleted(id: Long)
}

// F2 batch C: WeightGoalDao + InjuryRiskDao moved to :shared (Health.kt).

@Database(
    entities = [
        AntrenamentEntity::class,
        ExercitiuEntity::class,
        ExerciseDefinitionEntity::class,
        TemplateEntity::class,
        TemplateExerciseEntity::class,
        PersonalRecordEntity::class,
        MuscleRecoveryEntity::class,
        ExerciseMetadataEntity::class,
        FriendshipEntity::class,
        FeedPostEntity::class,
        CommentEntity::class,
        LikeEntity::class,
        LeaderboardEntryEntity::class,
        BadgeEntity::class,
        UserBadgeEntity::class,
        StreakEntity::class,
        ChallengeEntity::class,
        ChallengeEntryEntity::class,
        ChallengeDailyEntity::class,
        SubscriptionEntity::class,
        FeatureFlagEntity::class,
        UserProfileEntity::class,
        BiometricEntity::class,
        FoodEntity::class,
        FoodItemEntity::class,
        CardioRouteEntity::class,
        RestDayEntity::class,
        AiChatHistoryEntity::class,
        UserSubscriptionEntity::class,
        AdUnlockEntity::class,
        DeloadWeekEntity::class,
        WeightGoalEntity::class,
        InjuryRiskEntity::class,
        MessageEntity::class,
        WorkoutPlanEntity::class,
        RecipeEntity::class,
        RecipeIngredientEntity::class,
        WorkoutPlanExerciseEntity::class,
        SharedPlanEntity::class,
        MonthlyChallengeEntity::class,
        MonthlyChallengeProgressEntity::class,
        MonthlyChallengeDayLogEntity::class,
        MonthlyChallengeMemberEntity::class
    ],
    version = 39,
    exportSchema = true
)
@TypeConverters(FoodUnitTypeConverter::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun antrenamentDao(): AntrenamentDao
    abstract fun exercitiuDao(): ExercitiuDao
    abstract fun exerciseDefinitionDao(): ExerciseDefinitionDao
    abstract fun templateDao(): TemplateDao
    abstract fun templateExerciseDao(): TemplateExerciseDao
    abstract fun personalRecordDao(): PersonalRecordDao
    abstract fun muscleRecoveryDao(): MuscleRecoveryDao
    abstract fun exerciseMetadataDao(): ExerciseMetadataDao
    abstract fun friendshipDao(): FriendshipDao
    abstract fun feedDao(): FeedDao
    abstract fun commentDao(): CommentDao
    abstract fun likeDao(): LikeDao
    abstract fun leaderboardDao(): LeaderboardDao
    abstract fun badgeDao(): BadgeDao
    abstract fun userBadgeDao(): UserBadgeDao
    abstract fun streakDao(): StreakDao
    abstract fun challengeDao(): ChallengeDao
    abstract fun monthlyChallengeDao(): MonthlyChallengeDao
    abstract fun challengeDailyDao(): ChallengeDailyDao
    abstract fun subscriptionDao(): SubscriptionDao
    abstract fun featureFlagDao(): FeatureFlagDao
    abstract fun userProfileDao(): UserProfileDao
    abstract fun biometricDao(): BiometricDao
    abstract fun foodDao(): FoodDao
    abstract fun foodItemDao(): FoodItemDao
    abstract fun cardioRouteDao(): CardioRouteDao
    abstract fun restDayDao(): RestDayDao
    abstract fun aiChatHistoryDao(): AiChatHistoryDao
    abstract fun userSubscriptionDao(): UserSubscriptionDao
    abstract fun adUnlockDao(): AdUnlockDao
    abstract fun deloadWeekDao(): DeloadWeekDao
    abstract fun weightGoalDao(): WeightGoalDao
    abstract fun injuryRiskDao(): InjuryRiskDao
    abstract fun messageDao(): MessageDao
    abstract fun recipeDao(): RecipeDao
    abstract fun workoutPlanDao(): WorkoutPlanDao
    abstract fun workoutPlanExerciseDao(): WorkoutPlanExerciseDao
    abstract fun sharedPlanDao(): SharedPlanDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS friendships (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, userId TEXT NOT NULL, friendId TEXT NOT NULL, status TEXT NOT NULL DEFAULT 'pending', createdAt INTEGER NOT NULL DEFAULT 0)")
            }
        }
        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS feed_posts (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, authorId TEXT NOT NULL, content TEXT NOT NULL, activityType TEXT NOT NULL DEFAULT 'post', createdAt INTEGER NOT NULL DEFAULT 0)")
                db.execSQL("CREATE TABLE IF NOT EXISTS comments (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, postId INTEGER NOT NULL, authorId TEXT NOT NULL, content TEXT NOT NULL, createdAt INTEGER NOT NULL DEFAULT 0)")
                db.execSQL("CREATE TABLE IF NOT EXISTS likes (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, postId INTEGER NOT NULL, userId TEXT NOT NULL, createdAt INTEGER NOT NULL DEFAULT 0)")
            }
        }
        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS leaderboard_entries (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, userId TEXT NOT NULL, metric TEXT NOT NULL, value REAL NOT NULL, periodStart INTEGER NOT NULL, periodEnd INTEGER NOT NULL)")
                db.execSQL("CREATE TABLE IF NOT EXISTS badges (key TEXT NOT NULL PRIMARY KEY, title TEXT NOT NULL, description TEXT NOT NULL, icon TEXT NOT NULL DEFAULT '')")
                db.execSQL("CREATE TABLE IF NOT EXISTS user_badges (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, userId TEXT NOT NULL, badgeKey TEXT NOT NULL, awardedAt INTEGER NOT NULL DEFAULT 0)")
                db.execSQL("CREATE TABLE IF NOT EXISTS streaks (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, userId TEXT NOT NULL, currentStreak INTEGER NOT NULL DEFAULT 0, bestStreak INTEGER NOT NULL DEFAULT 0, lastDate INTEGER NOT NULL DEFAULT 0)")
            }
        }
        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS subscriptions (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, userId TEXT NOT NULL, provider TEXT NOT NULL DEFAULT 'stripe', subscriptionId TEXT NOT NULL DEFAULT '', planId TEXT NOT NULL DEFAULT '', status TEXT NOT NULL DEFAULT 'inactive', currentPeriodEnd INTEGER NOT NULL DEFAULT 0, createdAt INTEGER NOT NULL DEFAULT 0)")
                db.execSQL("CREATE TABLE IF NOT EXISTS feature_flags (key TEXT NOT NULL PRIMARY KEY, enabled INTEGER NOT NULL DEFAULT 0)")
            }
        }
        private val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS personal_records (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, userId TEXT NOT NULL, exerciseName TEXT NOT NULL, weight REAL NOT NULL, reps INTEGER NOT NULL, date INTEGER NOT NULL DEFAULT 0)")
            }
        }
        private val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE exercitii ADD COLUMN notes TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE exercises ADD COLUMN isFavorite INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE exercises ADD COLUMN usageCount INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE personal_records ADD COLUMN volume REAL NOT NULL DEFAULT 0")
            }
        }
        private val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS muscle_recovery (grupaMusculara TEXT NOT NULL PRIMARY KEY, level REAL NOT NULL DEFAULT 0, lastUpdated INTEGER NOT NULL DEFAULT 0)")
                db.execSQL("CREATE TABLE IF NOT EXISTS exercise_metadata (exerciseName TEXT NOT NULL PRIMARY KEY, grupaMusculara TEXT NOT NULL, isFavorite INTEGER NOT NULL DEFAULT 0, isCustom INTEGER NOT NULL DEFAULT 0)")
            }
        }

        private val MIGRATION_8_9 = object : Migration(8, 9) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE exercises ADD COLUMN equipment TEXT NOT NULL DEFAULT ''")
            }
        }

        private val MIGRATION_9_10 = object : Migration(9, 10) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS user_profiles (userId TEXT NOT NULL PRIMARY KEY, loginKey TEXT NOT NULL, name TEXT NOT NULL, photoUri TEXT NOT NULL DEFAULT '', createdAt INTEGER NOT NULL DEFAULT 0)")
            }
        }

        private val MIGRATION_10_11 = object : Migration(10, 11) {
            override fun migrate(db: SupportSQLiteDatabase) {
            }
        }

        private val MIGRATION_11_12 = object : Migration(11, 12) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS biometric_entries (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        userId TEXT NOT NULL,
                        timestamp INTEGER NOT NULL DEFAULT 0,
                        weightKg REAL NOT NULL DEFAULT 0,
                        bodyFatPercent REAL NOT NULL DEFAULT 0,
                        waistCm REAL NOT NULL DEFAULT 0,
                        hipsCm REAL NOT NULL DEFAULT 0,
                        thighsCm REAL NOT NULL DEFAULT 0,
                        chestCm REAL NOT NULL DEFAULT 0,
                        armsCm REAL NOT NULL DEFAULT 0,
                        notes TEXT NOT NULL DEFAULT ''
                    )
                """.trimIndent())
            }
        }

        private val MIGRATION_12_13 = object : Migration(12, 13) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS food_entries (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        userId TEXT NOT NULL,
                        barcode TEXT NOT NULL DEFAULT '',
                        name TEXT NOT NULL,
                        brand TEXT NOT NULL DEFAULT '',
                        mealType TEXT NOT NULL DEFAULT 'snack',
                        servingSize REAL NOT NULL DEFAULT 100,
                        servingUnit TEXT NOT NULL DEFAULT 'g',
                        calories REAL NOT NULL DEFAULT 0,
                        proteinG REAL NOT NULL DEFAULT 0,
                        carbsG REAL NOT NULL DEFAULT 0,
                        fatG REAL NOT NULL DEFAULT 0,
                        fiberG REAL NOT NULL DEFAULT 0,
                        timestamp INTEGER NOT NULL DEFAULT 0
                    )
                """.trimIndent())
            }
        }

        private val MIGRATION_13_14 = object : Migration(13, 14) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS cardio_routes (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        userId TEXT NOT NULL,
                        name TEXT NOT NULL,
                        routePoints TEXT NOT NULL DEFAULT '',
                        distanceKm REAL NOT NULL DEFAULT 0,
                        durationMs INTEGER NOT NULL DEFAULT 0,
                        avgSpeedKmh REAL NOT NULL DEFAULT 0,
                        avgPaceMinKm REAL NOT NULL DEFAULT 0,
                        caloriesBurned REAL NOT NULL DEFAULT 0,
                        startTime INTEGER NOT NULL DEFAULT 0,
                        endTime INTEGER NOT NULL DEFAULT 0,
                        activityType TEXT NOT NULL DEFAULT 'running'
                    )
                """.trimIndent())
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS rest_days (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        userId TEXT NOT NULL,
                        date INTEGER NOT NULL DEFAULT 0,
                        type TEXT NOT NULL DEFAULT 'rest',
                        notes TEXT NOT NULL DEFAULT '',
                        activities TEXT NOT NULL DEFAULT '',
                        completed INTEGER NOT NULL DEFAULT 0
                    )
                """.trimIndent())
            }
        }

        private val MIGRATION_14_15 = object : Migration(14, 15) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS ai_chat_history (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        userId TEXT NOT NULL,
                        sessionId INTEGER NOT NULL DEFAULT 0,
                        role TEXT NOT NULL,
                        message TEXT NOT NULL,
                        timestamp INTEGER NOT NULL DEFAULT 0
                    )
                """.trimIndent())
            }
        }

        private val MIGRATION_15_16 = object : Migration(15, 16) {
            override fun migrate(db: SupportSQLiteDatabase) {
                val tables = listOf(
                    "antrenamente",
                    "exercitii",
                    "exercises",
                    "templates",
                    "template_exercises",
                    "personal_records",
                    "biometric_entries",
                    "food_entries",
                    "cardio_routes",
                    "rest_days",
                    "ai_chat_history",
                    "subscriptions"
                )
                for (table in tables) {
                    db.execSQL("ALTER TABLE `$table` ADD COLUMN syncUuid TEXT NOT NULL DEFAULT ''")
                    db.execSQL("ALTER TABLE `$table` ADD COLUMN updatedAt INTEGER NOT NULL DEFAULT 0")
                }
                db.execSQL("ALTER TABLE `muscle_recovery` ADD COLUMN syncUuid TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `muscle_recovery` ADD COLUMN updatedAt INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `exercise_metadata` ADD COLUMN syncUuid TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `exercise_metadata` ADD COLUMN updatedAt INTEGER NOT NULL DEFAULT 0")
            }
        }

        private val MIGRATION_16_17 = object : Migration(16, 17) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // muscle_recovery: add userId, change PK to (grupaMusculara, userId)
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `muscle_recovery_new` (
                        `grupaMusculara` TEXT NOT NULL,
                        `userId` TEXT NOT NULL DEFAULT 'simple',
                        `level` REAL NOT NULL DEFAULT 0,
                        `lastUpdated` INTEGER NOT NULL DEFAULT 0,
                        `syncUuid` TEXT NOT NULL DEFAULT '',
                        `updatedAt` INTEGER NOT NULL DEFAULT 0,
                        PRIMARY KEY(`grupaMusculara`, `userId`)
                    )
                """.trimIndent())
                db.execSQL("INSERT INTO `muscle_recovery_new` (`grupaMusculara`, `userId`, `level`, `lastUpdated`, `syncUuid`, `updatedAt`) SELECT `grupaMusculara`, 'simple', `level`, `lastUpdated`, `syncUuid`, `updatedAt` FROM `muscle_recovery`")
                db.execSQL("DROP TABLE `muscle_recovery`")
                db.execSQL("ALTER TABLE `muscle_recovery_new` RENAME TO `muscle_recovery`")

                // exercise_metadata: add userId, change PK to (exerciseName, userId)
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `exercise_metadata_new` (
                        `exerciseName` TEXT NOT NULL,
                        `userId` TEXT NOT NULL DEFAULT 'simple',
                        `grupaMusculara` TEXT NOT NULL,
                        `isFavorite` INTEGER NOT NULL DEFAULT 0,
                        `isCustom` INTEGER NOT NULL DEFAULT 0,
                        `syncUuid` TEXT NOT NULL DEFAULT '',
                        `updatedAt` INTEGER NOT NULL DEFAULT 0,
                        PRIMARY KEY(`exerciseName`, `userId`)
                    )
                """.trimIndent())
                db.execSQL("INSERT INTO `exercise_metadata_new` (`exerciseName`, `userId`, `grupaMusculara`, `isFavorite`, `isCustom`, `syncUuid`, `updatedAt`) SELECT `exerciseName`, 'simple', `grupaMusculara`, `isFavorite`, `isCustom`, `syncUuid`, `updatedAt` FROM `exercise_metadata`")
                db.execSQL("DROP TABLE `exercise_metadata`")
                db.execSQL("ALTER TABLE `exercise_metadata_new` RENAME TO `exercise_metadata`")
            }
        }

        private val MIGRATION_17_18 = object : Migration(17, 18) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `badges` ADD COLUMN `hint` TEXT NOT NULL DEFAULT ''")
            }
        }

        private val MIGRATION_18_19 = object : Migration(18, 19) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `user_subscriptions` (
                        `userId` TEXT NOT NULL,
                        `subscriptionType` TEXT NOT NULL DEFAULT 'FREE',
                        `subscriptionStatus` TEXT NOT NULL DEFAULT 'ACTIVE',
                        `expiryDate` INTEGER,
                        `isLifetime` INTEGER NOT NULL DEFAULT 0,
                        `revenueCatId` TEXT NOT NULL DEFAULT '',
                        `lastSyncedAt` INTEGER NOT NULL DEFAULT 0,
                        PRIMARY KEY(`userId`)
                    )
                """.trimIndent())
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `ad_unlocks` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `userId` TEXT NOT NULL,
                        `featureId` TEXT NOT NULL,
                        `unlockedUntil` INTEGER NOT NULL
                    )
                """.trimIndent())
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_ad_unlocks_userId` ON `ad_unlocks` (`userId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_ad_unlocks_userId_featureId` ON `ad_unlocks` (`userId`, `featureId`)")
            }
        }

        private val MIGRATION_19_20 = object : Migration(19, 20) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `deload_weeks` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `userId` TEXT NOT NULL,
                        `startDate` INTEGER NOT NULL,
                        `endDate` INTEGER NOT NULL,
                        `reason` TEXT NOT NULL,
                        `reductionFactor` REAL NOT NULL,
                        `completed` INTEGER NOT NULL
                    )
                """.trimIndent())
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_deload_weeks_userId` ON `deload_weeks` (`userId`)")
            }
        }

        // v20 -> v21: no schema change recorded (latent gap). Empty migration keeps the chain intact
        // so existing databases at v20 can upgrade instead of crashing with "missing migration".
        private val MIGRATION_20_21 = object : Migration(20, 21) {
            override fun migrate(db: SupportSQLiteDatabase) { }
        }

        private val MIGRATION_21_22 = object : Migration(21, 22) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `antrenamente` ADD COLUMN `durationMs` INTEGER NOT NULL DEFAULT 0")
            }
        }

        private val MIGRATION_23_24 = object : Migration(23, 24) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `food_items` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `name` TEXT NOT NULL,
                        `caloriesPer100g` REAL NOT NULL,
                        `proteinPer100g` REAL NOT NULL,
                        `carbsPer100g` REAL NOT NULL,
                        `fatPer100g` REAL NOT NULL,
                        `unitType` TEXT NOT NULL,
                        `gramsPerPiece` REAL
                    )
                """.trimIndent())
            }
        }

        private fun columnExists(db: SupportSQLiteDatabase, table: String, column: String): Boolean {
            var exists = false
            db.query("PRAGMA table_info(`$table`)").use { cursor ->
                val nameIdx = cursor.getColumnIndexOrThrow("name")
                while (cursor.moveToNext()) {
                    if (cursor.getString(nameIdx) == column) {
                        exists = true
                        break
                    }
                }
            }
            return exists
        }

        private fun addColumnIfMissing(db: SupportSQLiteDatabase, table: String, column: String, definition: String) {
            if (!columnExists(db, table, column)) {
                db.execSQL("ALTER TABLE `$table` ADD COLUMN $column $definition")
            }
        }

        private val MIGRATION_24_25 = object : Migration(24, 25) {
            override fun migrate(db: SupportSQLiteDatabase) {
                addColumnIfMissing(db, "food_items", "nameEn", "TEXT NOT NULL DEFAULT ''")
                addColumnIfMissing(db, "food_items", "nameRu", "TEXT NOT NULL DEFAULT ''")
                addColumnIfMissing(db, "food_items", "nameUk", "TEXT NOT NULL DEFAULT ''")
                addColumnIfMissing(db, "food_items", "nameFr", "TEXT NOT NULL DEFAULT ''")
                addColumnIfMissing(db, "food_items", "nameDe", "TEXT NOT NULL DEFAULT ''")
                addColumnIfMissing(db, "food_items", "nameEs", "TEXT NOT NULL DEFAULT ''")
                addColumnIfMissing(db, "food_items", "nameIt", "TEXT NOT NULL DEFAULT ''")
                addColumnIfMissing(db, "food_items", "nameTr", "TEXT NOT NULL DEFAULT ''")
                addColumnIfMissing(db, "food_items", "namePt", "TEXT NOT NULL DEFAULT ''")
                addColumnIfMissing(db, "food_items", "namePl", "TEXT NOT NULL DEFAULT ''")
            }
        }

        private val MIGRATION_25_26 = object : Migration(25, 26) {
            override fun migrate(db: SupportSQLiteDatabase) {
                addColumnIfMissing(db, "food_items", "searchKey", "TEXT NOT NULL DEFAULT ''")
            }
        }

        // 26→27: identitate stabilă a exercițiilor (Exercise ID + alias-uri).
        // Coloane noi adăugate aditiv — datele existente rămân intacte.
        private val MIGRATION_26_27 = object : Migration(26, 27) {
            override fun migrate(db: SupportSQLiteDatabase) {
                addColumnIfMissing(db, "exercitii", "exerciseId", "TEXT NOT NULL DEFAULT ''")
                addColumnIfMissing(db, "exercise_metadata", "exerciseId", "TEXT NOT NULL DEFAULT ''")
                addColumnIfMissing(db, "exercises", "exerciseId", "TEXT NOT NULL DEFAULT ''")
                addColumnIfMissing(db, "template_exercises", "exerciseId", "TEXT NOT NULL DEFAULT ''")
                addColumnIfMissing(db, "personal_records", "exerciseId", "TEXT NOT NULL DEFAULT ''")
            }
        }

        // 27→28: set types (warm-up/working/drop/AMRAP/paused/tempo) + RPE per set.
        private val MIGRATION_27_28 = object : Migration(27, 28) {
            override fun migrate(db: SupportSQLiteDatabase) {
                addColumnIfMissing(db, "exercitii", "setType", "TEXT NOT NULL DEFAULT 'working'")
                addColumnIfMissing(db, "exercitii", "rpe", "INTEGER NOT NULL DEFAULT 0")
            }
        }

        private val MIGRATION_22_23 = object : Migration(22, 23) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `weight_goals` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `userId` TEXT NOT NULL,
                        `targetWeightKg` REAL NOT NULL,
                        `startWeightKg` REAL NOT NULL,
                        `deadlineTimestamp` INTEGER NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        `isActive` INTEGER NOT NULL,
                        `syncUuid` TEXT NOT NULL,
                        `updatedAt` INTEGER NOT NULL
                    )
                """.trimIndent())
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `injury_risks` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `userId` TEXT NOT NULL,
                        `muscleGroup` TEXT NOT NULL,
                        `riskLevel` REAL NOT NULL,
                        `reason` TEXT NOT NULL,
                        `assessedAt` INTEGER NOT NULL,
                        `syncUuid` TEXT NOT NULL,
                        `updatedAt` INTEGER NOT NULL
                    )
                """.trimIndent())
            }
        }

        /** One-time backfill: completează exerciseId (canonic, cu alias-uri) pe rândurile existente. */
        private fun startExerciseIdBackfill(db: AppDatabase) {
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val exDao = db.exercitiuDao()
                    for (row in exDao.getWithoutExerciseId()) {
                        if (row.numeExercitiu.isNotBlank()) exDao.updateExerciseId(row.id, exerciseIdFor(row.numeExercitiu))
                    }
                    val metaDao = db.exerciseMetadataDao()
                    for (row in metaDao.getWithoutExerciseId()) {
                        if (row.exerciseName.isNotBlank()) metaDao.updateExerciseId(row.exerciseName, row.userId, exerciseIdFor(row.exerciseName))
                    }
                    val prDao = db.personalRecordDao()
                    for (row in prDao.getWithoutExerciseId()) {
                        if (row.exerciseName.isNotBlank()) prDao.updateExerciseId(row.id, exerciseIdFor(row.exerciseName))
                    }
                    val tplDao = db.templateExerciseDao()
                    for (row in tplDao.getWithoutExerciseId()) {
                        if (row.exerciseName.isNotBlank()) tplDao.updateExerciseId(row.id, exerciseIdFor(row.exerciseName))
                    }
                    val defDao = db.exerciseDefinitionDao()
                    for (row in defDao.getWithoutExerciseId()) {
                        if (row.name.isNotBlank()) defDao.updateExerciseId(row.id, exerciseIdFor(row.name))
                    }
                } catch (_: Exception) {}
            }
        }

        private val MIGRATION_28_29 = object : Migration(28, 29) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS messages (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, title TEXT NOT NULL, body TEXT NOT NULL, type TEXT NOT NULL, timestamp INTEGER NOT NULL, isRead INTEGER NOT NULL DEFAULT 0)"
                )
            }
        }

        private val MIGRATION_29_30 = object : Migration(29, 30) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS workout_plans (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        userId TEXT NOT NULL,
                        name TEXT NOT NULL,
                        description TEXT NOT NULL DEFAULT '',
                        daysPerWeek INTEGER NOT NULL DEFAULT 3,
                        createdAt INTEGER NOT NULL,
                        syncUuid TEXT NOT NULL DEFAULT '',
                        updatedAt INTEGER NOT NULL
                    )
                """.trimIndent())
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS workout_plan_exercises (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        planId INTEGER NOT NULL,
                        exerciseName TEXT NOT NULL,
                        muscleGroup TEXT NOT NULL DEFAULT '',
                        equipment TEXT NOT NULL DEFAULT '',
                        setType TEXT NOT NULL DEFAULT 'working',
                        targetReps INTEGER NOT NULL DEFAULT 10,
                        targetWeight REAL NOT NULL DEFAULT 0,
                        sets INTEGER NOT NULL DEFAULT 3,
                        orderIndex INTEGER NOT NULL DEFAULT 0,
                        notes TEXT NOT NULL DEFAULT '',
                        syncUuid TEXT NOT NULL DEFAULT '',
                        updatedAt INTEGER NOT NULL,
                        FOREIGN KEY (planId) REFERENCES workout_plans(id) ON DELETE CASCADE
                    )
                """.trimIndent())
                db.execSQL("CREATE INDEX IF NOT EXISTS index_workout_plan_exercises_planId ON workout_plan_exercises(planId)")
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS shared_plans (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        planId INTEGER NOT NULL,
                        planName TEXT NOT NULL,
                        fromUserId TEXT NOT NULL,
                        fromUserName TEXT NOT NULL,
                        toUserId TEXT NOT NULL,
                        status TEXT NOT NULL DEFAULT 'pending',
                        sharedAt INTEGER NOT NULL
                    )
                """.trimIndent())
            }
        }

        private val MIGRATION_30_31 = object : Migration(30, 31) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // createdAt pe seturi — backfill din data antrenamentului părinte
                db.execSQL("ALTER TABLE `exercitii` ADD COLUMN `createdAt` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("UPDATE `exercitii` SET `createdAt` = COALESCE((SELECT `data` FROM `antrenamente` WHERE `antrenamente`.`id` = `exercitii`.`antrenamentId`), 0)")
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS recipes (
                        id TEXT NOT NULL PRIMARY KEY,
                        userId TEXT NOT NULL DEFAULT '',
                        name TEXT NOT NULL,
                        imageUri TEXT NOT NULL DEFAULT '',
                        videoUrl TEXT NOT NULL DEFAULT '',
                        stepsJson TEXT NOT NULL DEFAULT '[]',
                        prepMinutes INTEGER NOT NULL DEFAULT 0,
                        difficulty TEXT NOT NULL DEFAULT '',
                        servings INTEGER NOT NULL DEFAULT 1,
                        kcalPerServing REAL NOT NULL DEFAULT 0,
                        proteinPerServing REAL NOT NULL DEFAULT 0,
                        carbsPerServing REAL NOT NULL DEFAULT 0,
                        fatPerServing REAL NOT NULL DEFAULT 0,
                        totalGrams REAL NOT NULL DEFAULT 0,
                        searchKey TEXT NOT NULL DEFAULT '',
                        isSeed INTEGER NOT NULL DEFAULT 0,
                        syncUuid TEXT NOT NULL DEFAULT '',
                        createdAt INTEGER NOT NULL,
                        updatedAt INTEGER NOT NULL
                    )
                """.trimIndent())
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS recipe_ingredients (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        recipeId TEXT NOT NULL,
                        name TEXT NOT NULL,
                        grams REAL NOT NULL DEFAULT 0,
                        calories REAL NOT NULL DEFAULT 0,
                        proteinG REAL NOT NULL DEFAULT 0,
                        carbsG REAL NOT NULL DEFAULT 0,
                        fatG REAL NOT NULL DEFAULT 0,
                        FOREIGN KEY (recipeId) REFERENCES recipes(id) ON DELETE CASCADE
                    )
                """.trimIndent())
                db.execSQL("CREATE INDEX IF NOT EXISTS index_recipe_ingredients_recipeId ON recipe_ingredients(recipeId)")
            }
        }

        private val MIGRATION_31_32 = object : Migration(31, 32) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `recipes` ADD COLUMN `meal` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `recipes` ADD COLUMN `nameEn` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `recipes` ADD COLUMN `nameRu` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `recipes` ADD COLUMN `nameUk` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `recipes` ADD COLUMN `nameFr` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `recipes` ADD COLUMN `nameDe` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `recipes` ADD COLUMN `nameEs` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `recipes` ADD COLUMN `nameIt` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `recipes` ADD COLUMN `nameTr` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `recipes` ADD COLUMN `namePt` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `recipes` ADD COLUMN `namePl` TEXT NOT NULL DEFAULT ''")
            }
        }

        private val MIGRATION_34_35 = object : Migration(34, 35) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS `challenge_daily` (`challengeId` TEXT NOT NULL, `day` TEXT NOT NULL, `reps` INTEGER NOT NULL, `lastTs` INTEGER NOT NULL, PRIMARY KEY(`challengeId`, `day`))")
            }
        }

        /**
         * 35 → 36: indecși pentru interogările fierbinți (sync + istorice pe utilizator).
         *
         * Până acum existau doar indecșii de foreign key, deci fiecare `WHERE syncUuid = ?`
         * și fiecare sumar zilnic (userId + dată) făcea full table scan. Numele indecșilor
         * respectă exact convenția Room (`index_<tabel>_<coloane>`), altfel validarea
         * schemei eșuează la deschiderea bazei.
         *
         * Indecșii unici (likes / friendships / user_badges) sunt precedați de deduplicare,
         * ca migrarea să nu eșueze pe instalații care au deja rânduri duplicate.
         */
        internal val MIGRATION_35_36 = object : Migration(35, 36) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Curăță un index orfan creat de o migrare veche (28→29), dar care nu
                // există în schema entităților. Fără el, validarea Room la 36 ar eșua.
                db.execSQL("DROP INDEX IF EXISTS `index_deload_weeks_userId`")

                // ── deduplicare înainte de indecșii UNIQUE ──
                db.execSQL("DELETE FROM `friendships` WHERE `id` NOT IN (SELECT MIN(`id`) FROM `friendships` GROUP BY `userId`, `friendId`)")
                db.execSQL("DELETE FROM `likes` WHERE `id` NOT IN (SELECT MIN(`id`) FROM `likes` GROUP BY `postId`, `userId`)")
                db.execSQL("DELETE FROM `user_badges` WHERE `id` NOT IN (SELECT MIN(`id`) FROM `user_badges` GROUP BY `userId`, `badgeKey`)")

                // ── workout / catalog ──
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_antrenamente_userId_data` ON `antrenamente` (`userId`, `data`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_antrenamente_syncUuid` ON `antrenamente` (`syncUuid`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_exercitii_syncUuid` ON `exercitii` (`syncUuid`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_exercitii_exerciseId` ON `exercitii` (`exerciseId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_recipes_userId` ON `recipes` (`userId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_recipes_syncUuid` ON `recipes` (`syncUuid`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_workout_plans_userId` ON `workout_plans` (`userId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_workout_plans_syncUuid` ON `workout_plans` (`syncUuid`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_workout_plan_exercises_syncUuid` ON `workout_plan_exercises` (`syncUuid`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_shared_plans_toUserId_sharedAt` ON `shared_plans` (`toUserId`, `sharedAt`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_shared_plans_planId_toUserId` ON `shared_plans` (`planId`, `toUserId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_exercises_syncUuid` ON `exercises` (`syncUuid`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_exercises_name` ON `exercises` (`name`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_exercises_group` ON `exercises` (`group`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_exercises_exerciseId` ON `exercises` (`exerciseId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_templates_userId` ON `templates` (`userId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_templates_syncUuid` ON `templates` (`syncUuid`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_template_exercises_syncUuid` ON `template_exercises` (`syncUuid`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_template_exercises_exerciseId` ON `template_exercises` (`exerciseId`)")

                // ── progres ──
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_personal_records_userId_exerciseName` ON `personal_records` (`userId`, `exerciseName`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_personal_records_userId_date` ON `personal_records` (`userId`, `date`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_personal_records_syncUuid` ON `personal_records` (`syncUuid`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_personal_records_exerciseId` ON `personal_records` (`exerciseId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_muscle_recovery_userId` ON `muscle_recovery` (`userId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_muscle_recovery_syncUuid` ON `muscle_recovery` (`syncUuid`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_exercise_metadata_userId_grupaMusculara` ON `exercise_metadata` (`userId`, `grupaMusculara`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_exercise_metadata_userId_isFavorite` ON `exercise_metadata` (`userId`, `isFavorite`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_exercise_metadata_syncUuid` ON `exercise_metadata` (`syncUuid`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_exercise_metadata_exerciseId` ON `exercise_metadata` (`exerciseId`)")

                // ── sănătate / nutriție / cardio ──
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_biometric_entries_userId_timestamp` ON `biometric_entries` (`userId`, `timestamp`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_biometric_entries_syncUuid` ON `biometric_entries` (`syncUuid`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_weight_goals_userId_isActive` ON `weight_goals` (`userId`, `isActive`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_weight_goals_syncUuid` ON `weight_goals` (`syncUuid`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_injury_risks_userId_muscleGroup` ON `injury_risks` (`userId`, `muscleGroup`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_injury_risks_userId_assessedAt` ON `injury_risks` (`userId`, `assessedAt`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_injury_risks_syncUuid` ON `injury_risks` (`syncUuid`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_food_entries_userId_timestamp` ON `food_entries` (`userId`, `timestamp`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_food_entries_syncUuid` ON `food_entries` (`syncUuid`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_cardio_routes_userId_startTime` ON `cardio_routes` (`userId`, `startTime`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_cardio_routes_syncUuid` ON `cardio_routes` (`syncUuid`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_rest_days_userId_date` ON `rest_days` (`userId`, `date`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_rest_days_syncUuid` ON `rest_days` (`syncUuid`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_ai_chat_history_userId_timestamp` ON `ai_chat_history` (`userId`, `timestamp`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_ai_chat_history_userId_sessionId_timestamp` ON `ai_chat_history` (`userId`, `sessionId`, `timestamp`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_ai_chat_history_syncUuid` ON `ai_chat_history` (`syncUuid`)")

                // ── social ──
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_friendships_userId_status` ON `friendships` (`userId`, `status`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_friendships_friendId_status` ON `friendships` (`friendId`, `status`)")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_friendships_userId_friendId` ON `friendships` (`userId`, `friendId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_feed_posts_createdAt` ON `feed_posts` (`createdAt`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_feed_posts_authorId` ON `feed_posts` (`authorId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_comments_postId` ON `comments` (`postId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_comments_authorId` ON `comments` (`authorId`)")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_likes_postId_userId` ON `likes` (`postId`, `userId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_leaderboard_entries_metric_value` ON `leaderboard_entries` (`metric`, `value`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_leaderboard_entries_userId` ON `leaderboard_entries` (`userId`)")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_user_badges_userId_badgeKey` ON `user_badges` (`userId`, `badgeKey`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_streaks_userId` ON `streaks` (`userId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_challenges_weekStartMs_weekEndMs` ON `challenges` (`weekStartMs`, `weekEndMs`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_challenges_weekEndMs` ON `challenges` (`weekEndMs`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_challenge_entries_challengeId` ON `challenge_entries` (`challengeId`)")

                // ── monetizare / mesaje / deload ──
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_subscriptions_userId` ON `subscriptions` (`userId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_subscriptions_syncUuid` ON `subscriptions` (`syncUuid`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_messages_isRead_timestamp` ON `messages` (`isRead`, `timestamp`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_messages_timestamp` ON `messages` (`timestamp`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_deload_weeks_userId_completed_endDate` ON `deload_weeks` (`userId`, `completed`, `endDate`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_deload_weeks_userId_startDate` ON `deload_weeks` (`userId`, `startDate`)")
            }
        }

        internal val MIGRATION_36_37 = object : Migration(36, 37) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS `monthly_challenges` (`id` TEXT NOT NULL, `slug` TEXT NOT NULL, `title` TEXT NOT NULL, `description` TEXT NOT NULL, `type` TEXT NOT NULL, `targetValue` INTEGER NOT NULL, `unit` TEXT NOT NULL, `monthStartMs` INTEGER NOT NULL, `monthEndMs` INTEGER NOT NULL, `imageUrl` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_monthly_challenges_monthStartMs` ON `monthly_challenges` (`monthStartMs`)")
                db.execSQL("DROP INDEX IF EXISTS `index_monthly_challenges_monthStartMs`")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_monthly_challenges_monthEndMs` ON `monthly_challenges` (`monthEndMs`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_monthly_challenges_monthStartMs_monthEndMs` ON `monthly_challenges` (`monthStartMs`, `monthEndMs`)")
                db.execSQL("CREATE TABLE IF NOT EXISTS `monthly_challenge_progress` (`userId` TEXT NOT NULL, `challengeId` TEXT NOT NULL, `totalValue` INTEGER NOT NULL, `chosenSplit` TEXT NOT NULL, `isVerified` INTEGER NOT NULL, `lastUpdatedAt` INTEGER NOT NULL, PRIMARY KEY(`userId`, `challengeId`))")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_monthly_challenge_progress_challengeId` ON `monthly_challenge_progress` (`challengeId`)")
                db.execSQL("CREATE TABLE IF NOT EXISTS `monthly_challenge_day_logs` (`userId` TEXT NOT NULL, `challengeId` TEXT NOT NULL, `dayIndex` INTEGER NOT NULL, `value` INTEGER NOT NULL, `isVerified` INTEGER NOT NULL, `loggedAt` INTEGER NOT NULL, PRIMARY KEY(`userId`, `challengeId`, `dayIndex`))")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_monthly_challenge_day_logs_challengeId` ON `monthly_challenge_day_logs` (`challengeId`)")
            }
        }
        internal val MIGRATION_37_38 = object : Migration(37, 38) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("DROP INDEX IF EXISTS `index_monthly_challenges_monthStartMs`")
            }
        }
        internal val MIGRATION_38_39 = object : Migration(38, 39) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS `monthly_challenge_members` (`challengeId` TEXT NOT NULL, `userId` TEXT NOT NULL, `displayName` TEXT NOT NULL, `avatarUrl` TEXT NOT NULL, `isBot` INTEGER NOT NULL, `joinedAt` INTEGER NOT NULL, PRIMARY KEY(`challengeId`, `userId`))")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_monthly_challenge_members_challengeId` ON `monthly_challenge_members` (`challengeId`)")
            }
        }


        private val MIGRATION_33_34 = object : Migration(33, 34) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS `challenges` (`id` TEXT NOT NULL, `slug` TEXT NOT NULL, `exerciseId` TEXT NOT NULL, `exerciseName` TEXT NOT NULL, `targetReps` INTEGER NOT NULL, `weekStartMs` INTEGER NOT NULL, `weekEndMs` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                db.execSQL("CREATE TABLE IF NOT EXISTS `challenge_entries` (`userId` TEXT NOT NULL, `challengeId` TEXT NOT NULL, `totalReps` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`userId`, `challengeId`))")
            }
        }

        private val MIGRATION_32_33 = object : Migration(32, 33) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `recipe_ingredients` ADD COLUMN `nameEn` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `recipe_ingredients` ADD COLUMN `nameRu` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `recipe_ingredients` ADD COLUMN `nameUk` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `recipe_ingredients` ADD COLUMN `nameFr` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `recipe_ingredients` ADD COLUMN `nameDe` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `recipe_ingredients` ADD COLUMN `nameEs` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `recipe_ingredients` ADD COLUMN `nameIt` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `recipe_ingredients` ADD COLUMN `nameTr` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `recipe_ingredients` ADD COLUMN `namePt` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `recipe_ingredients` ADD COLUMN `namePl` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `recipes` ADD COLUMN `stepsEn` TEXT NOT NULL DEFAULT '[]'")
                db.execSQL("ALTER TABLE `recipes` ADD COLUMN `stepsRu` TEXT NOT NULL DEFAULT '[]'")
                db.execSQL("ALTER TABLE `recipes` ADD COLUMN `stepsUk` TEXT NOT NULL DEFAULT '[]'")
                db.execSQL("ALTER TABLE `recipes` ADD COLUMN `stepsFr` TEXT NOT NULL DEFAULT '[]'")
                db.execSQL("ALTER TABLE `recipes` ADD COLUMN `stepsDe` TEXT NOT NULL DEFAULT '[]'")
                db.execSQL("ALTER TABLE `recipes` ADD COLUMN `stepsEs` TEXT NOT NULL DEFAULT '[]'")
                db.execSQL("ALTER TABLE `recipes` ADD COLUMN `stepsIt` TEXT NOT NULL DEFAULT '[]'")
                db.execSQL("ALTER TABLE `recipes` ADD COLUMN `stepsTr` TEXT NOT NULL DEFAULT '[]'")
                db.execSQL("ALTER TABLE `recipes` ADD COLUMN `stepsPt` TEXT NOT NULL DEFAULT '[]'")
                db.execSQL("ALTER TABLE `recipes` ADD COLUMN `stepsPl` TEXT NOT NULL DEFAULT '[]'")
            }
        }

                private fun seedDemoMessages(db: AppDatabase) {
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val dao = db.messageDao()
                    if (dao.count() > 0) return@launch
                    val s = LanguageManager.getStrings(AppHolder.context ?: return@launch)
                    val now = System.currentTimeMillis()
                    dao.insert(MessageEntity(title = s.seedWelcomeTitle, body = s.seedWelcomeText, type = "SUCCESS", timestamp = now - 3600000))
                    dao.insert(MessageEntity(title = s.seedHydrationTitle, body = s.seedHydrationText, type = "REMINDER", timestamp = now - 7200000))
                    dao.insert(MessageEntity(title = s.seedInboxTitle, body = s.seedInboxText, type = "INFO", timestamp = now - 10800000))
                } catch (_: Exception) {}
            }
        }

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "kinetic.db"
                )
                    // Migrații sigure: lanțul complet 1→28 e acoperit, deci NU folosim
                    // fallbackToDestructiveMigration — dacă o migrare lipsește, app-ul
                    // eșuează controlat în loc să șteargă datele utilizatorilor.
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7, MIGRATION_7_8, MIGRATION_8_9, MIGRATION_9_10, MIGRATION_10_11, MIGRATION_11_12, MIGRATION_12_13, MIGRATION_13_14, MIGRATION_14_15, MIGRATION_15_16, MIGRATION_16_17, MIGRATION_17_18, MIGRATION_18_19, MIGRATION_19_20, MIGRATION_20_21, MIGRATION_21_22, MIGRATION_22_23, MIGRATION_23_24, MIGRATION_24_25, MIGRATION_25_26, MIGRATION_26_27, MIGRATION_27_28, MIGRATION_28_29, MIGRATION_29_30, MIGRATION_30_31, MIGRATION_31_32, MIGRATION_32_33, MIGRATION_33_34, MIGRATION_34_35, MIGRATION_35_36, MIGRATION_36_37, MIGRATION_37_38, MIGRATION_38_39)
                    .build()
                startExerciseIdBackfill(instance)
                INSTANCE = instance
                seedDemoMessages(instance)
                instance
            }
        }
    }
}
