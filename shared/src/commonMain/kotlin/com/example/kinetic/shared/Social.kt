package com.example.kinetic.shared

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query

/**
 * F2 batch F: social tables.
 * Moved from app SocialEntitiesAndDaos.kt. Same table names + columns.
 * Timestamp defaults removed (no clock in common code).
 */

@Entity(
    tableName = "friendships",
    indices = [
        Index(value = ["userId", "status"]),
        Index(value = ["friendId", "status"]),
        Index(value = ["userId", "friendId"], unique = true)
    ]
)
data class FriendshipEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: String,
    val friendId: String,
    val status: String = "accepted",
    val createdAt: Long
)

@Entity(
    tableName = "feed_posts",
    indices = [Index("createdAt"), Index("authorId")]
)
data class FeedPostEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val authorId: String,
    val content: String,
    val activityType: String = "post",
    val createdAt: Long
)

@Entity(
    tableName = "comments",
    indices = [Index("postId"), Index("authorId")]
)
data class CommentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val postId: Long,
    val authorId: String,
    val content: String,
    val createdAt: Long
)

@Entity(
    tableName = "likes",
    indices = [Index(value = ["postId", "userId"], unique = true)]
)
data class LikeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val postId: Long,
    val userId: String,
    val createdAt: Long
)

@Entity(
    tableName = "leaderboard_entries",
    indices = [Index(value = ["metric", "value"]), Index("userId")]
)
data class LeaderboardEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: String,
    val metric: String,
    val value: Double,
    val periodStart: Long,
    val periodEnd: Long
)

@Entity(tableName = "badges")
data class BadgeEntity(
    @PrimaryKey val key: String,
    val title: String,
    val description: String,
    val icon: String = "",
    val hint: String = ""
)

@Entity(
    tableName = "user_badges",
    indices = [Index(value = ["userId", "badgeKey"], unique = true)]
)
data class UserBadgeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: String,
    val badgeKey: String,
    val awardedAt: Long
)

@Entity(
    tableName = "streaks",
    indices = [Index("userId")]
)
data class StreakEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: String,
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val lastDate: Long = 0
)

@Dao
interface FriendshipDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(friendship: FriendshipEntity)

    @Query("SELECT * FROM friendships WHERE (userId = :userId OR friendId = :userId) AND status = 'accepted'")
    suspend fun getFriendsFor(userId: String): List<FriendshipEntity>

    @Query("DELETE FROM friendships WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT * FROM friendships WHERE friendId = :userId AND status = 'pending'")
    suspend fun getIncomingRequests(userId: String): List<FriendshipEntity>

    @Query("SELECT * FROM friendships WHERE userId = :userId AND friendId = :friendId LIMIT 1")
    suspend fun getBetween(userId: String, friendId: String): FriendshipEntity?

    @Query("SELECT * FROM friendships WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): FriendshipEntity?

    @Query("UPDATE friendships SET status = 'accepted' WHERE id = :id")
    suspend fun accept(id: Long)
}

@Dao
interface FeedDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPost(post: FeedPostEntity)

    @Query("SELECT * FROM feed_posts ORDER BY createdAt DESC LIMIT :limit")
    suspend fun getRecent(limit: Int = 50): List<FeedPostEntity>

    @Query("SELECT * FROM feed_posts WHERE authorId = :authorId ORDER BY createdAt DESC")
    suspend fun getByAuthor(authorId: String): List<FeedPostEntity>
}

@Dao
interface CommentDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComment(comment: CommentEntity)

    @Query("SELECT * FROM comments WHERE postId = :postId ORDER BY createdAt ASC")
    suspend fun getForPost(postId: Long): List<CommentEntity>

    @Query("SELECT COUNT(*) FROM comments WHERE authorId = :userId")
    suspend fun countForUser(userId: String): Int
}

@Dao
interface LikeDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLike(like: LikeEntity)

    @Query("SELECT COUNT(*) FROM likes WHERE postId = :postId")
    suspend fun countForPost(postId: Long): Int

    @Query("DELETE FROM likes WHERE postId = :postId AND userId = :userId")
    suspend fun removeLike(postId: Long, userId: String)

    @Query("SELECT COUNT(*) > 0 FROM likes WHERE postId = :postId AND userId = :userId")
    suspend fun isLikedByUser(postId: Long, userId: String): Boolean
}

@Dao
interface LeaderboardDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entry: LeaderboardEntryEntity)

    @Query("SELECT * FROM leaderboard_entries WHERE metric = :metric ORDER BY value DESC LIMIT :limit")
    suspend fun top(metric: String, limit: Int = 50): List<LeaderboardEntryEntity>
}

@Dao
interface BadgeDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(badge: BadgeEntity)

    @Query("SELECT * FROM badges")
    suspend fun getAll(): List<BadgeEntity>
}

@Dao
interface UserBadgeDao {
    @Insert
    suspend fun award(badge: UserBadgeEntity)

    @Query("SELECT * FROM user_badges WHERE userId = :userId")
    suspend fun getForUser(userId: String): List<UserBadgeEntity>
}

@Dao
interface StreakDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(streak: StreakEntity)

    @Query("SELECT * FROM streaks WHERE userId = :userId LIMIT 1")
    suspend fun getForUser(userId: String): StreakEntity?
}

/** Provocarea săptămânii (definită de server, cache local). */
@Entity(
    tableName = "challenges",
    indices = [Index(value = ["weekStartMs", "weekEndMs"]), Index("weekEndMs")]
)
data class ChallengeEntity(
    @PrimaryKey val id: String,
    val slug: String,
    val exerciseId: String,
    val exerciseName: String,
    val targetReps: Int,
    val weekStartMs: Long,
    val weekEndMs: Long,
    val createdAt: Long
)

/** Progresul propriu la o provocare (reps cumulate). */
@Entity(
    tableName = "challenge_entries",
    primaryKeys = ["userId", "challengeId"],
    indices = [Index("challengeId")]
)
data class ChallengeEntryEntity(
    val userId: String,
    val challengeId: String,
    val totalReps: Int = 0,
    val updatedAt: Long
)

@Dao
interface ChallengeDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertChallenge(challenge: ChallengeEntity)

    @Query("SELECT * FROM challenges WHERE weekStartMs <= :now AND weekEndMs > :now ORDER BY weekStartMs DESC LIMIT 1")
    suspend fun currentChallenge(now: Long): ChallengeEntity?

    @Query("SELECT * FROM challenges ORDER BY weekStartMs DESC LIMIT :limit")
    suspend fun recent(limit: Int = 8): List<ChallengeEntity>

    @Query("DELETE FROM challenges WHERE weekEndMs < :cutoff")
    suspend fun pruneOlderThan(cutoff: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertEntry(entry: ChallengeEntryEntity)

    @Query("SELECT * FROM challenge_entries WHERE userId = :userId AND challengeId = :challengeId LIMIT 1")
    suspend fun entryFor(userId: String, challengeId: String): ChallengeEntryEntity?

    @Query("SELECT * FROM challenge_entries WHERE challengeId = :challengeId")
    suspend fun entriesFor(challengeId: String): List<ChallengeEntryEntity>

    @Query("DELETE FROM challenge_entries WHERE challengeId NOT IN (SELECT id FROM challenges)")
    suspend fun pruneOrphanEntries()

    @Query("DELETE FROM challenge_entries WHERE userId = :userId AND challengeId = :challengeId")
    suspend fun deleteEntry(userId: String, challengeId: String)
}

/** Log zilnic al provocării (streak + activity feed propriu). */
@Entity(
    tableName = "challenge_daily",
    primaryKeys = ["challengeId", "day"]
)
data class ChallengeDailyEntity(
    val challengeId: String,
    /** yyyy-MM-dd (local) */
    val day: String,
    val reps: Int = 0,
    val lastTs: Long = 0L
)

@Dao
interface ChallengeDailyDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entry: ChallengeDailyEntity)

    @Query("SELECT * FROM challenge_daily WHERE challengeId = :challengeId ORDER BY day DESC")
    suspend fun daysFor(challengeId: String): List<ChallengeDailyEntity>

    @Query("DELETE FROM challenge_daily WHERE challengeId = :challengeId")
    suspend fun clearFor(challengeId: String)

    @Query("DELETE FROM challenge_daily WHERE challengeId NOT IN (SELECT id FROM challenges)")
    suspend fun pruneOrphans()
}
