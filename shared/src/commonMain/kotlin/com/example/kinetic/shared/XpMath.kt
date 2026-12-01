package com.example.kinetic.shared

/**
 * Sistem XP / Level „Volcanic" (Faza 4 — din mockup-urile redesign).
 *
 * Curbă de progresie: nivelul n necesită 1000 + (n-1) × 250 XP
 * (Lvl 1→2: 1.000, Lvl 2→3: 1.250, Lvl 3→4: 1.500 …).
 * XP-ul se câștigă din antrenamente finalizate, PR-uri noi și streak-uri.
 *
 * Pur Kotlin (fără dependențe de platformă) — testabil prin jvmTest.
 */
object XpMath {

    /** XP necesar pentru a trece de la [level] la [level] + 1. */
    fun xpForLevel(level: Int): Int = 1000 + (level - 1).coerceAtLeast(0) * 250

    /** XP total cumulat necesar pentru a AJUNGE la [level] (de la nivelul 1). */
    fun totalXpToReach(level: Int): Int {
        var sum = 0
        for (l in 1 until level.coerceAtLeast(1)) sum += xpForLevel(l)
        return sum
    }

    /** Rezultatul descompunerii unui total de XP. */
    data class LevelState(
        val level: Int,
        val xpIntoLevel: Int,
        val xpForNext: Int,
        val progress: Float
    )

    /** Descompune totalul de XP în (nivel, XP în nivel, XP necesar următorului nivel, progres 0..1). */
    fun levelFromXp(totalXp: Int): LevelState {
        var level = 1
        var remaining = totalXp.coerceAtLeast(0)
        while (remaining >= xpForLevel(level) && level < 999) {
            remaining -= xpForLevel(level)
            level++
        }
        val needed = xpForLevel(level)
        return LevelState(
            level = level,
            xpIntoLevel = remaining,
            xpForNext = needed,
            progress = remaining.toFloat() / needed.toFloat()
        )
    }

    /**
     * Rangul după nivel — etichetele din Trophy Room / hero profile.
     * 1-5 Beginner, 6-10 Rookie, 11-15 Athlete, 16-20 Advanced,
     * 21-25 Pro Athlete, 26-30 Elite, 31-40 Champion, 41+ Fitness Legend.
     */
    fun tierForLevel(level: Int): String = when (level) {
        in 0..5 -> "Beginner"
        in 6..10 -> "Rookie"
        in 11..15 -> "Athlete"
        in 16..20 -> "Advanced"
        in 21..25 -> "Pro Athlete"
        in 26..30 -> "Elite"
        in 31..40 -> "Champion"
        else -> "Fitness Legend"
    }

    /** XP primit pentru un antrenament finalizat. */
    fun xpForWorkout(completedExercises: Int): Int = 100 + completedExercises * 15

    /** Bonus XP pentru un PR nou. */
    const val XP_PER_PR = 250

    /** Bonus XP zilnic pentru streak activ (se aplică o dată pe zi). */
    fun xpForStreakDay(streakDays: Int): Int = 25 + (streakDays.coerceAtMost(30) * 5)
}
