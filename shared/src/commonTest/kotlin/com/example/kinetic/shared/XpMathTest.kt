package com.example.kinetic.shared

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Faza 4: motor XP/Level + formule metablice duale (Katch-McArdle). */
class XpMathTest {

    @Test
    fun xpCurveMatchesDesign() {
        // Lvl 1→2: 1.000, apoi +250 per nivel
        assertEquals(1000, XpMath.xpForLevel(1))
        assertEquals(1250, XpMath.xpForLevel(2))
        assertEquals(1500, XpMath.xpForLevel(3))
    }

    @Test
    fun levelFromXpSegmentsCorrectly() {
        // 0 XP → nivel 1, 0/1000
        var s = XpMath.levelFromXp(0)
        assertEquals(1, s.level)
        assertEquals(0, s.xpIntoLevel)
        assertEquals(1000, s.xpForNext)

        // exact 1.000 XP → nivel 2 la 0 XP în nivel
        s = XpMath.levelFromXp(1000)
        assertEquals(2, s.level)
        assertEquals(0, s.xpIntoLevel)

        // 8.420 XP → nivel 7 (1000+1250+1500+1750+2000+2250 = 9.750 > 8.420)
        s = XpMath.levelFromXp(8420)
        assertEquals(6, s.level)
        assertTrue(s.xpIntoLevel < s.xpForNext)
        assertTrue(s.progress in 0f..1f)
    }

    @Test
    fun tiersMapToLevelBands() {
        assertEquals("Beginner", XpMath.tierForLevel(1))
        assertEquals("Athlete", XpMath.tierForLevel(15))
        assertEquals("Pro Athlete", XpMath.tierForLevel(24))
        assertEquals("Elite", XpMath.tierForLevel(30))
        assertEquals("Fitness Legend", XpMath.tierForLevel(50))
    }

    // ── Edge cases (extensie volcanic redesign) ──

    @Test
    fun negativeXpClampsToLevelOne() {
        val s = XpMath.levelFromXp(-50)
        assertEquals(1, s.level)
        assertEquals(0, s.xpIntoLevel)
        assertEquals(0f, s.progress)
    }

    @Test
    fun xpForNextMatchesCurveAtEveryLevel() {
        // 1000 + (n-1)*250 pentru niveluri eșantionate
        assertEquals(1000, XpMath.xpForLevel(1))
        assertEquals(2250, XpMath.xpForLevel(6))  // contul de test: LV 6 → 200/2250
        assertEquals(1000 + 98 * 250, XpMath.xpForLevel(99))
    }

    @Test
    fun totalXpToReachIsCumulativeSum() {
        // Lv 6 → 1000+1250+1500+1750+2000 = 7500
        assertEquals(7500, XpMath.totalXpToReach(6))
        // Lv 1 → 0 (deja acolo)
        assertEquals(0, XpMath.totalXpToReach(1))
        // coeraj negativ → tratează ca nivel 1
        assertEquals(0, XpMath.totalXpToReach(-3))
    }

    @Test
    fun levelStateIsInternallyConsistent() {
        // pentru o grilă de valori: level, xpIntoLevel, xpForNext, progress coerente
        for (xp in listOf(0, 999, 1000, 2250, 7500, 7725, 50000)) {
            val s = XpMath.levelFromXp(xp)
            assertTrue(s.xpIntoLevel >= 0 && s.xpIntoLevel < s.xpForNext, "xp=$xp → into=${s.xpIntoLevel} next=${s.xpForNext}")
            assertTrue(s.progress in 0f..1f)
            assertEquals(
                XpMath.totalXpToReach(s.level) + s.xpIntoLevel, xp,
                "XP total reconstruit nu se potrivește pentru xp=$xp"
            )
            // Cheltuind tot nivelul curent, aterizezi exact pe nivelul următor;
            // cu 1 XP mai puțin, rămâi pe același nivel.
            assertEquals(
                s.level + 1,
                XpMath.levelFromXp(XpMath.totalXpToReach(s.level) + s.xpForNext).level,
                "boundary xp=$xp"
            )
            assertEquals(
                s.level,
                XpMath.levelFromXp(XpMath.totalXpToReach(s.level) + s.xpForNext - 1).level,
                "pre-boundary xp=$xp"
            )
        }
    }

    @Test
    fun highXpDoesNotOverflowLoop() {
        // 999 e capul buclei; XP enorm → nivel 999
        val s = XpMath.levelFromXp(Int.MAX_VALUE)
        assertEquals(999, s.level)
    }

    @Test
    fun tierBoundariesExact() {
        assertEquals("Beginner", XpMath.tierForLevel(0))
        assertEquals("Beginner", XpMath.tierForLevel(5))
        assertEquals("Rookie", XpMath.tierForLevel(6))
        assertEquals("Rookie", XpMath.tierForLevel(10))
        assertEquals("Athlete", XpMath.tierForLevel(11))
        assertEquals("Advanced", XpMath.tierForLevel(16))
        assertEquals("Pro Athlete", XpMath.tierForLevel(21))
        assertEquals("Elite", XpMath.tierForLevel(26))
        assertEquals("Champion", XpMath.tierForLevel(31))
        assertEquals("Fitness Legend", XpMath.tierForLevel(41))
        assertEquals("Fitness Legend", XpMath.tierForLevel(100))
    }

    @Test
    fun xpRewardsMatchDesign() {
        // antrenament: 100 + 15×exerciții
        assertEquals(100, XpMath.xpForWorkout(0))
        assertEquals(250, XpMath.xpForWorkout(10))
        // PR fix
        assertEquals(250, XpMath.XP_PER_PR)
        // streak: 25 + 5×zile, cap la 30 de zile
        assertEquals(30, XpMath.xpForStreakDay(1))
        assertEquals(175, XpMath.xpForStreakDay(30))
        assertEquals(175, XpMath.xpForStreakDay(120)) // cap
    }

    @Test
    fun katchMcArdleMatchesFormula() {
        // 78.5 kg la 14.5% grăsime → LBM 67.11 kg → BMR = 370 + 21.6 × 67.11 ≈ 1819.7
        val bmr = NutritionMath.calculateBmrKatchMcArdle(78.5f, 14.5f)
        assertEquals(1819.7f, bmr, 1.5f)
    }

    @Test
    fun hybridPrefersKatchWhenBodyFatPresent() {
        val withBf = NutritionMath.calculateBmrHybrid(78.5f, 182f, 28, "male", 14.5f)
        val katch = NutritionMath.calculateBmrKatchMcArdle(78.5f, 14.5f)
        assertEquals(katch, withBf)
        // fără %grăsime → cade pe Mifflin
        val mifflin = NutritionMath.calculateBmr(78.5f, 182f, 28, "male")
        assertEquals(mifflin, NutritionMath.calculateBmrHybrid(78.5f, 182f, 28, "male", null))
    }

    @Test
    fun tdeeHybridUsesPalAndTef() {
        val bmr = 1840f
        val tdee = NutritionMath.calculateTdeeHybrid(
            weightKg = 78.5f, heightCm = 182f, age = 28, gender = "male",
            bodyFatPercent = null, activityLevel = "very_active"
        )
        // Mifflin 78.5/182/28/male ≈ 1820.6; ×1.725 ≈ 3140 — doar sanity range
        assertTrue(tdee > 2500f && tdee < 4000f)
        val withTef = NutritionMath.calculateTdeeHybrid(
            weightKg = 78.5f, heightCm = 182f, age = 28, gender = "male",
            bodyFatPercent = null, activityLevel = "very_active", includeTef = true
        )
        assertEquals(tdee * 1.10f, withTef, 0.5f)
        assertTrue(bmr > 0)
    }

    @Test
    fun goalAdjustmentsMatchMockup() {
        assertEquals(-350, NutritionMath.goalAdjustment("recomposition"))
        assertEquals(-500, NutritionMath.goalAdjustment("weight_loss"))
        assertEquals(0, NutritionMath.goalAdjustment("maintenance"))
        assertEquals(250, NutritionMath.goalAdjustment("mass"))
    }
}
