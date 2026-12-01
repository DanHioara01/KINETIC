package com.example.kinetic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Teste pentru progresul badge-urilor blocate (extensia volcanic redesign).
 *
 * buildBadgeProgressMap e funcția pură extrasă din computeBadgeProgress —
 * sursa de adevăr e aceeași ca BadgeEngine.checkAndAward:
 *   first_workout: 1 antrenament | 7day/30day: streak | pr_machine: 10 PR
 *   century_club: 100 antrenamente | social: 10 prieteni | helping: 10 comentarii
 *   1000kg_club: sesiune de 1000 kg
 */
class BadgeProgressTest {

    @Test
    fun emptyUserHasZeroProgressEverywhere() {
        val m = buildBadgeProgressMap(
            workoutCount = 0, streakDays = 0, prCount = 0,
            acceptedFriends = 0, commentCount = 0, maxSessionKg = 0.0
        )
        assertEquals(8, m.size)
        assertEquals(0 to 1, m["first_workout"])
        assertEquals(0 to 7, m["7day_streak"])
        assertEquals(0 to 30, m["30day_streak"])
        assertEquals(0 to 10, m["pr_machine"])
        assertEquals(0 to 100, m["century_club"])
        assertEquals(0 to 10, m["social_butterfly"])
        assertEquals(0 to 10, m["helping_hand"])
        assertEquals(0 to 1000, m["1000kg_club"])
    }

    @Test
    fun testAccountValuesMatchSession() {
        // Contul de test din sesiune: 77 antrenamente, streak 1, 7 PR,
        // 1 prieten, 0 comentarii, max sesiune 12000 kg
        val m = buildBadgeProgressMap(
            workoutCount = 77, streakDays = 1, prCount = 7,
            acceptedFriends = 1, commentCount = 0, maxSessionKg = 12000.0
        )
        assertEquals(77 to 100, m["century_club"])
        assertEquals(7 to 10, m["pr_machine"])
        assertEquals(1 to 7, m["7day_streak"])
        assertEquals(1 to 30, m["30day_streak"])
        assertEquals(1 to 10, m["social_butterfly"])
        assertEquals(0 to 10, m["helping_hand"])
        // sesiunea de 12.000 kg ≥ 1.000 → badge-ul e practic câștigat
        assertEquals(12000 to 1000, m["1000kg_club"])
    }

    @Test
    fun thresholdsMatchBadgeEngineCriteria() {
        val m = buildBadgeProgressMap(0, 0, 0, 0, 0, 0.0)
        // Țintele trebuie să fie identice cu pragurile din BadgeEngine.checkAndAward
        assertEquals(1, m["first_workout"]!!.second)
        assertEquals(7, m["7day_streak"]!!.second)
        assertEquals(30, m["30day_streak"]!!.second)
        assertEquals(10, m["pr_machine"]!!.second)
        assertEquals(100, m["century_club"]!!.second)
        assertEquals(10, m["social_butterfly"]!!.second)
        assertEquals(10, m["helping_hand"]!!.second)
        assertEquals(1000, m["1000kg_club"]!!.second)
    }

    @Test
    fun fractionComputationStaysWithinBounds() {
        // cum calculează BadgesGrid fracția pentru bară
        val m = buildBadgeProgressMap(77, 1, 7, 1, 0, 12000.0)
        m.values.forEach { (cur, target) ->
            val frac = if (target > 0) (cur.toFloat() / target).coerceIn(0f, 1f) else 0f
            assertTrue(frac in 0f..1f)
        }
        // 77/100 → 0.77
        val cc = m["century_club"]!!
        assertEquals(0.77f, cc.first.toFloat() / cc.second, 0.001f)
    }

    @Test
    fun partialSessionKgTruncatesToInt() {
        // 999.9 kg → 999 (ncă sub prag); 1000.0 → exact la prag
        val under = buildBadgeProgressMap(0, 0, 0, 0, 0, 999.9)
        val at = buildBadgeProgressMap(0, 0, 0, 0, 0, 1000.0)
        assertEquals(999, under["1000kg_club"]!!.first)
        assertEquals(1000, at["1000kg_club"]!!.first)
        assertTrue(under["1000kg_club"]!!.first < under["1000kg_club"]!!.second)
        assertTrue(at["1000kg_club"]!!.first >= at["1000kg_club"]!!.second)
    }
}
