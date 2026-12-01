package com.example.kinetic

import androidx.annotation.DrawableRes

class BadgeEngine(private val db: AppDatabase) {
    companion object {
        @DrawableRes
        fun badgeIconRes(key: String): Int = when (key) {
            "challenge_winner" -> R.drawable.trophy_1st
            "first_workout" -> R.drawable.ach_first_workout
            "7day_streak", "30day_streak" -> R.drawable.ach_streak
            "pr_machine" -> R.drawable.trophy_star
            "century_club" -> R.drawable.ach_100
            "social_butterfly" -> R.drawable.ach_butterfly
            "helping_hand" -> R.drawable.ach_helping_hand
            "1000kg_club" -> R.drawable.ach_bicep
            else -> R.drawable.ach_first_workout
        }

        val ALL_BADGES = listOf(
            BadgeEntity(key = "first_workout", title = "First Workout", description = "Completed your first workout", icon = "🏋️", hint = "Loghează primul tău antrenament"),
            BadgeEntity(key = "7day_streak", title = "7-Day Streak", description = "Trained 7 days in a row", icon = "🔥", hint = "Antrenează-te 7 zile consecutive"),
            BadgeEntity(key = "30day_streak", title = "30-Day Streak", description = "Trained 30 days in a row", icon = "🔥", hint = "Antrenează-te 30 zile consecutive"),
            BadgeEntity(key = "pr_machine", title = "PR Machine", description = "Set 10 personal records", icon = "🏆", hint = "Setează 10 recorduri personale"),
            BadgeEntity(key = "century_club", title = "Century Club", description = "Logged 100 workouts", icon = "💯", hint = "Loghează 100 de antrenamente"),
            BadgeEntity(key = "social_butterfly", title = "Social Butterfly", description = "Added 10 friends", icon = "🦋", hint = "Adaugă 10 prieteni"),
            BadgeEntity(key = "helping_hand", title = "Helping Hand", description = "Commented on 10 posts", icon = "🤝", hint = "Comentează la 10 postări"),
            BadgeEntity(key = "1000kg_club", title = "1000kg Club", description = "Lifted 1000kg total in one session", icon = "💪", hint = "Ridică 1000kg total într-o sesiune"),
            BadgeEntity(key = "challenge_winner", title = "Challenge Winner", description = "Won the weekly challenge", icon = "🏆", hint = "Câștigă provocarea săptămânii")
        )
    }

    suspend fun seedBadges() {
        for (badge in ALL_BADGES) {
            db.badgeDao().upsert(badge)
        }
    }

    suspend fun awardIfAbsent(userId: String, badgeKey: String): Boolean {
        val existing = db.userBadgeDao().getForUser(userId)
        if (existing.none { it.badgeKey == badgeKey }) {
            db.userBadgeDao().award(UserBadgeEntity(userId = userId, badgeKey = badgeKey, awardedAt = System.currentTimeMillis()))
            return true
        }
        return false
    }

    suspend fun checkAndAward(userId: String): List<String> {
        val newlyAwarded = mutableListOf<String>()
        val workouts = db.antrenamentDao().getAllForUser(userId)
        if (workouts.isNotEmpty() && awardIfAbsent(userId, "first_workout")) newlyAwarded.add("first_workout")
        if (workouts.size >= 100 && awardIfAbsent(userId, "century_club")) newlyAwarded.add("century_club")

        val streak = db.streakDao().getForUser(userId)
        if (streak != null && streak.currentStreak >= 7 && awardIfAbsent(userId, "7day_streak")) newlyAwarded.add("7day_streak")
        if (streak != null && streak.currentStreak >= 30 && awardIfAbsent(userId, "30day_streak")) newlyAwarded.add("30day_streak")

        val prCount = db.personalRecordDao().getAllForUser(userId).size
        if (prCount >= 10 && awardIfAbsent(userId, "pr_machine")) newlyAwarded.add("pr_machine")

        val acceptedFriends = db.friendshipDao().getFriendsFor(userId).count { it.status == "accepted" }
        if (acceptedFriends >= 10 && awardIfAbsent(userId, "social_butterfly")) newlyAwarded.add("social_butterfly")

        val myComments = db.commentDao().countForUser(userId)
        if (myComments >= 10 && awardIfAbsent(userId, "helping_hand")) newlyAwarded.add("helping_hand")

        val has1000kgSession = workouts.any { it.totalWeight >= 1000.0 }
        if (has1000kgSession && awardIfAbsent(userId, "1000kg_club")) newlyAwarded.add("1000kg_club")

        return newlyAwarded
    }
}
