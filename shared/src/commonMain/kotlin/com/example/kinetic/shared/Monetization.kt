package com.example.kinetic.shared

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/**
 * F2 batch F: subscriptions + feature flags + user profiles + messages.
 * Moved from app MonetizationEntitiesAndDaos.kt, SubscriptionModels.kt
 * (entities only), SubscriptionDao.kt and MessageEntities.kt.
 * Same table names + columns. Timestamp defaults removed (no clock in
 * common code). Domain logic (SubscriptionTier, hasAccess) stays in the
 * app module — it depends on AdminManager (F3 services).
 */

@Entity(
    tableName = "subscriptions",
    indices = [Index("userId"), Index("syncUuid")]
)
data class SubscriptionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: String,
    val provider: String = "stripe",
    val subscriptionId: String = "",
    val planId: String = "",
    val status: String = "inactive",
    val currentPeriodEnd: Long = 0,
    val createdAt: Long,
    val syncUuid: String = "",
    val updatedAt: Long
)

@Entity(tableName = "feature_flags")
data class FeatureFlagEntity(
    @PrimaryKey val key: String,
    val enabled: Boolean = false
)

@Entity(tableName = "user_profiles")
data class UserProfileEntity(
    @PrimaryKey val userId: String,
    val loginKey: String,
    val name: String,
    val photoUri: String = "",
    val createdAt: Long
)

@Entity(tableName = "user_subscriptions")
data class UserSubscriptionEntity(
    @PrimaryKey val userId: String,
    val subscriptionType: String = "FREE",
    val subscriptionStatus: String = "ACTIVE",
    val expiryDate: Long? = null,
    val isLifetime: Boolean = false,
    val revenueCatId: String = "",
    val lastSyncedAt: Long
)

@Entity(
    tableName = "ad_unlocks",
    indices = [Index("userId"), Index(value = ["userId", "featureId"])]
)
data class AdUnlockEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: String,
    val featureId: String,
    val unlockedUntil: Long
)

@Entity(
    tableName = "messages",
    indices = [Index(value = ["isRead", "timestamp"]), Index("timestamp")]
)
data class MessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val body: String,
    val type: String,
    val timestamp: Long,
    val isRead: Boolean = false
)

@Dao
interface UserProfileDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(profile: UserProfileEntity)

    @Query("SELECT * FROM user_profiles WHERE loginKey = :loginKey LIMIT 1")
    suspend fun getByLoginKey(loginKey: String): UserProfileEntity?

    @Query("SELECT * FROM user_profiles WHERE userId = :userId LIMIT 1")
    suspend fun getByUserId(userId: String): UserProfileEntity?

    @Query("SELECT * FROM user_profiles WHERE name LIKE '%' || :query || '%' OR userId LIKE '%' || :query || '%'")
    suspend fun search(query: String): List<UserProfileEntity>

    @Query("SELECT * FROM user_profiles")
    suspend fun getAll(): List<UserProfileEntity>
}

@Dao
interface SubscriptionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(subscription: SubscriptionEntity)

    @Query("SELECT * FROM subscriptions WHERE syncUuid = :uuid LIMIT 1")
    suspend fun getByUuid(uuid: String): SubscriptionEntity?

    @Query("SELECT * FROM subscriptions WHERE syncUuid = ''")
    suspend fun getUnsynced(): List<SubscriptionEntity>

    @Query("SELECT * FROM subscriptions WHERE userId = :userId ORDER BY createdAt DESC LIMIT 1")
    suspend fun getForUser(userId: String): SubscriptionEntity?

    @Query("DELETE FROM subscriptions WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface FeatureFlagDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(flag: FeatureFlagEntity)

    @Query("SELECT * FROM feature_flags WHERE key = :key LIMIT 1")
    suspend fun getFlag(key: String): FeatureFlagEntity?

    @Query("SELECT * FROM feature_flags")
    suspend fun getAll(): List<FeatureFlagEntity>
}

@Dao
interface UserSubscriptionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(subscription: UserSubscriptionEntity)

    @Query("SELECT * FROM user_subscriptions WHERE userId = :userId LIMIT 1")
    fun observeForUser(userId: String): Flow<UserSubscriptionEntity?>

    @Query("SELECT * FROM user_subscriptions WHERE userId = :userId LIMIT 1")
    suspend fun getForUser(userId: String): UserSubscriptionEntity?

    @Query("DELETE FROM user_subscriptions WHERE userId = :userId")
    suspend fun deleteForUser(userId: String)
}

@Dao
interface AdUnlockDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(unlock: AdUnlockEntity): Long

    @Query("SELECT * FROM ad_unlocks WHERE userId = :userId AND featureId = :featureId AND unlockedUntil > :now ORDER BY unlockedUntil DESC LIMIT 1")
    suspend fun getActiveUnlock(userId: String, featureId: String, now: Long): AdUnlockEntity?

    @Query("SELECT * FROM ad_unlocks WHERE userId = :userId AND unlockedUntil > :now")
    suspend fun getActiveUnlocks(userId: String, now: Long): List<AdUnlockEntity>

    @Query("SELECT * FROM ad_unlocks WHERE userId = :userId AND unlockedUntil > :now")
    fun observeActiveUnlocks(userId: String, now: Long): Flow<List<AdUnlockEntity>>

    @Query("DELETE FROM ad_unlocks WHERE unlockedUntil < :now")
    suspend fun cleanupExpired(now: Long)

    @Query("SELECT COUNT(*) FROM ad_unlocks WHERE userId = :userId AND id IN (SELECT id FROM ad_unlocks WHERE userId = :userId AND unlockedUntil - :durationMs >= :todayStart)")
    suspend fun getTodayUnlockCount(userId: String, todayStart: Long, durationMs: Long): Int
}

@Dao
interface MessageDao {
    @Query("SELECT * FROM messages ORDER BY timestamp DESC")
    fun observeAll(): Flow<List<MessageEntity>>

    @Query("SELECT * FROM messages WHERE isRead = 0 ORDER BY timestamp DESC")
    fun observeUnread(): Flow<List<MessageEntity>>

    @Query("SELECT * FROM messages WHERE isRead = 1 ORDER BY timestamp DESC")
    fun observeRead(): Flow<List<MessageEntity>>

    @Query("SELECT COUNT(*) FROM messages WHERE isRead = 0")
    fun observeUnreadCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM messages")
    fun observeCount(): Flow<Int>

    @Insert
    suspend fun insert(message: MessageEntity): Long

    @Query("UPDATE messages SET isRead = 1 WHERE id = :id")
    suspend fun markAsRead(id: Long)

    @Query("UPDATE messages SET isRead = 1")
    suspend fun markAllAsRead()

    @Query("DELETE FROM messages WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM messages")
    suspend fun deleteAll()

    @Query("DELETE FROM messages WHERE timestamp < :cutoff")
    suspend fun deleteOlderThan(cutoff: Long)

    @Query("SELECT COUNT(*) FROM messages")
    suspend fun count(): Int
}
