package com.example.kinetic.shared

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/** F2 batch F proof: social + subscriptions + messages through the shared database. */
class SocialTest {

    @Test
    fun friendships() = runTest {
        val db = buildKineticDatabase()
        val now = 1700000000000L
        db.friendshipDao().upsert(
            FriendshipEntity(userId = "u1", friendId = "u2", status = "pending", createdAt = now)
        )
        assertEquals(1, db.friendshipDao().getIncomingRequests("u2").size)
        val req = db.friendshipDao().getBetween("u1", "u2")
        assertNotNull(req)
        db.friendshipDao().accept(req.id)
        assertEquals(1, db.friendshipDao().getFriendsFor("u1").size)
    }

    @Test
    fun feedLikesComments() = runTest {
        val db = buildKineticDatabase()
        val now = 1700000000000L
        db.feedDao().insertPost(
            FeedPostEntity(authorId = "u1", content = "Hello", createdAt = now)
        )
        val posts = db.feedDao().getRecent(10)
        assertEquals(1, posts.size)
        val pid = posts.first().id
        db.likeDao().insertLike(LikeEntity(postId = pid, userId = "u2", createdAt = now))
        assertEquals(1, db.likeDao().countForPost(pid))
        assertTrue(db.likeDao().isLikedByUser(pid, "u2"))
        db.commentDao().insertComment(
            CommentEntity(postId = pid, authorId = "u2", content = "Nice!", createdAt = now)
        )
        assertEquals(1, db.commentDao().getForPost(pid).size)
        assertEquals(1, db.commentDao().countForUser("u2"))
    }

    @Test
    fun badgesAndStreaks() = runTest {
        val db = buildKineticDatabase()
        val now = 1700000000000L
        db.badgeDao().upsert(
            BadgeEntity(key = "first_workout", title = "First", description = "First workout")
        )
        assertEquals(1, db.badgeDao().getAll().size)
        db.userBadgeDao().award(
            UserBadgeEntity(userId = "u1", badgeKey = "first_workout", awardedAt = now)
        )
        assertEquals(1, db.userBadgeDao().getForUser("u1").size)
        db.streakDao().upsert(StreakEntity(userId = "u1", currentStreak = 5, bestStreak = 9, lastDate = now))
        val streak = db.streakDao().getForUser("u1")
        assertNotNull(streak)
        assertEquals(5, streak.currentStreak)
        db.leaderboardDao().upsert(
            LeaderboardEntryEntity(userId = "u1", metric = "volume", value = 12000.0, periodStart = 0L, periodEnd = now)
        )
        assertEquals(1, db.leaderboardDao().top("volume").size)
    }

    @Test
    fun subscriptionsAndMessages() = runTest {
        val db = buildKineticDatabase()
        val now = 1700000000000L
        db.subscriptionDao().upsert(
            SubscriptionEntity(userId = "u1", createdAt = now, updatedAt = now)
        )
        assertNotNull(db.subscriptionDao().getForUser("u1"))
        db.featureFlagDao().upsert(FeatureFlagEntity(key = "new_ui", enabled = true))
        assertEquals(true, db.featureFlagDao().getFlag("new_ui")?.enabled)
        db.userProfileDao().upsert(
            UserProfileEntity(userId = "u1", loginKey = "mail:x", name = "X", createdAt = now)
        )
        assertEquals(1, db.userProfileDao().search("X").size)
        db.userSubscriptionDao().upsert(
            UserSubscriptionEntity(userId = "u1", lastSyncedAt = now)
        )
        assertNotNull(db.userSubscriptionDao().getForUser("u1"))
        db.adUnlockDao().insert(
            AdUnlockEntity(userId = "u1", featureId = "ai_trainer", unlockedUntil = now + 1000)
        )
        assertEquals(1, db.adUnlockDao().getActiveUnlocks("u1", now).size)
        db.messageDao().insert(
            MessageEntity(title = "Hi", body = "Welcome", type = "INFO", timestamp = now)
        )
        assertEquals(1, db.messageDao().count())
        assertEquals(1, db.messageDao().observeUnreadCount().first())
        db.messageDao().markAllAsRead()
        assertEquals(0, db.messageDao().observeUnread().first().size)
    }
}
