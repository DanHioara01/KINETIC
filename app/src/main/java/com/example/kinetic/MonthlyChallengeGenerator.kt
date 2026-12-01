package com.example.kinetic

import com.example.kinetic.shared.MonthlyChallengeEntity
import java.util.Calendar

/** O etapă din programul unei provocări (titlu + descriere, deja localizate). */
data class ChallengeProgramItem(val title: String, val desc: String)

object MonthlyChallengeGenerator {

    const val SLUG_STRENGTH = "strength_month"
    const val SLUG_HYPERTROPHY = "hypertrophy_month"
    const val SLUG_CARDIO = "cardio_month"
    const val SLUG_SQUATS = "squats_month"
    const val SLUG_CORE = "core_month"

    val allSlugs = listOf(
        SLUG_STRENGTH, SLUG_HYPERTROPHY, SLUG_CARDIO, SLUG_SQUATS, SLUG_CORE
    )

    fun challengesForMonth(year: Int, month: Int): List<MonthlyChallengeEntity> {
        val cal = Calendar.getInstance().apply {
            set(year, month - 1, 1, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val start = cal.timeInMillis
        cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH))
        cal.set(Calendar.HOUR_OF_DAY, 23)
        cal.set(Calendar.MINUTE, 59)
        cal.set(Calendar.SECOND, 59)
        cal.set(Calendar.MILLISECOND, 999)
        val end = cal.timeInMillis
        val now = System.currentTimeMillis()
        val prefix = "m${year}${month}"

        return listOf(
            MonthlyChallengeEntity(
                id = "${prefix}_strength",
                slug = SLUG_STRENGTH,
                title = "chStrengthTitle",
                description = "chStrengthDesc",
                type = "strength",
                targetValue = 1800,
                unit = "reps",
                monthStartMs = start,
                monthEndMs = end,
                createdAt = now
            ),
            MonthlyChallengeEntity(
                id = "${prefix}_hypertrophy",
                slug = SLUG_HYPERTROPHY,
                title = "chHypertrophyTitle",
                description = "chHypertrophyDesc",
                type = "hypertrophy",
                targetValue = 30,
                unit = "days",
                monthStartMs = start,
                monthEndMs = end,
                createdAt = now
            ),
            MonthlyChallengeEntity(
                id = "${prefix}_cardio",
                slug = SLUG_CARDIO,
                title = "chCardioTitle",
                description = "chCardioDesc",
                type = "cardio",
                targetValue = 300000,
                unit = "steps",
                monthStartMs = start,
                monthEndMs = end,
                createdAt = now
            ),
            MonthlyChallengeEntity(
                id = "${prefix}_squats",
                slug = SLUG_SQUATS,
                title = "chSquatsTitle",
                description = "chSquatsDesc",
                type = "squats",
                targetValue = 1500,
                unit = "reps",
                monthStartMs = start,
                monthEndMs = end,
                createdAt = now
            ),
            MonthlyChallengeEntity(
                id = "${prefix}_core",
                slug = SLUG_CORE,
                title = "chCoreTitle",
                description = "chCoreDesc",
                type = "core",
                targetValue = 300,
                unit = "sec",
                monthStartMs = start,
                monthEndMs = end,
                createdAt = now
            )
        )
    }

    fun currentMonthChallenges(): List<MonthlyChallengeEntity> {
        val c = Calendar.getInstance()
        return challengesForMonth(c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1)
    }

    /** Imaginea hero pentru cardurile din Home (frames utilizator). */
    fun homeImageRes(slug: String): Int = when (slug) {
        SLUG_STRENGTH -> R.drawable.home_frame12
        SLUG_HYPERTROPHY -> R.drawable.home_frame13
        SLUG_CARDIO -> R.drawable.home_frame14
        SLUG_SQUATS -> R.drawable.home_frame20
        SLUG_CORE -> R.drawable.home_frame16
        else -> R.drawable.home_frame12
    }

    /** Imaginea hero (cinematic) pentru fiecare provocare. */
    fun imageRes(slug: String): Int = when (slug) {
        SLUG_STRENGTH -> R.drawable.challenge_hero_strength
        SLUG_HYPERTROPHY -> R.drawable.challenge_hero_hypertrophy
        SLUG_CARDIO -> R.drawable.challenge_hero_cardio
        SLUG_SQUATS -> R.drawable.home_frame15
        SLUG_CORE -> R.drawable.challenge_hero_core
        else -> R.drawable.challenge_hero_strength
    }


    /** Imaginea pentru headerul din lista „Provocări lunare". */
    fun listImageRes(slug: String): Int =
        if (slug == SLUG_SQUATS) R.drawable.home_frame15 else imageRes(slug)
    fun localizedTitle(slug: String, strings: Strings): String = when (slug) {
        SLUG_STRENGTH -> strings.chStrengthTitle
        SLUG_HYPERTROPHY -> strings.chHypertrophyTitle
        SLUG_CARDIO -> strings.chCardioTitle
        SLUG_SQUATS -> strings.chSquatsTitle
        SLUG_CORE -> strings.chCoreTitle
        else -> slug
    }

    fun localizedTagline(slug: String, strings: Strings): String = when (slug) {
        SLUG_STRENGTH -> strings.chStrengthTagline
        SLUG_HYPERTROPHY -> strings.chHypertrophyTagline
        SLUG_CARDIO -> strings.chCardioTagline
        SLUG_SQUATS -> strings.chSquatsTagline
        SLUG_CORE -> strings.chCoreTagline
        else -> ""
    }

    fun localizedDesc(slug: String, strings: Strings): String = when (slug) {
        SLUG_STRENGTH -> strings.chStrengthDesc
        SLUG_HYPERTROPHY -> strings.chHypertrophyDesc
        SLUG_CARDIO -> strings.chCardioDesc
        SLUG_SQUATS -> strings.chSquatsDesc
        SLUG_CORE -> strings.chCoreDesc
        else -> ""
    }

    fun localizedFeatures(slug: String, strings: Strings): List<String> = when (slug) {
        SLUG_STRENGTH -> listOf(strings.chStrengthF1, strings.chStrengthF2, strings.chStrengthF3)
        SLUG_HYPERTROPHY -> listOf(strings.chHypertrophyF1, strings.chHypertrophyF2, strings.chHypertrophyF3)
        SLUG_CARDIO -> listOf(strings.chCardioF1, strings.chCardioF2, strings.chCardioF3)
        SLUG_SQUATS -> listOf(strings.chSquatsF1, strings.chSquatsF2, strings.chSquatsF3)
        SLUG_CORE -> listOf(strings.chCoreF1, strings.chCoreF2, strings.chCoreF3)
        else -> emptyList()
    }

    fun localizedFooter(slug: String, strings: Strings): String = when (slug) {
        SLUG_STRENGTH -> strings.chStrengthFooter
        SLUG_HYPERTROPHY -> strings.chHypertrophyFooter
        SLUG_CARDIO -> strings.chCardioFooter
        SLUG_SQUATS -> strings.chSquatsFooter
        SLUG_CORE -> strings.chCoreFooter
        else -> ""
    }

    fun localizedUnit(unit: String, strings: Strings): String = when (unit) {
        "reps" -> strings.challengeRepsWord
        "days" -> strings.challengeDaysWord
        "steps" -> strings.challengeStepsWord
        "km" -> strings.challengeKmWord
        "sec" -> strings.challengeSecWord
        else -> unit
    }

    fun programFor(slug: String, strings: Strings): List<ChallengeProgramItem> = when (slug) {
        SLUG_STRENGTH -> listOf(
            ChallengeProgramItem(strings.progTriadTitle, strings.progTriadDesc),
            ChallengeProgramItem(strings.progPyramidTitle, strings.progPyramidDesc),
            ChallengeProgramItem(strings.progPlankTitle, strings.progPlankDesc),
            ChallengeProgramItem(strings.progTest100Title, strings.progTest100Desc)
        )
        SLUG_HYPERTROPHY -> listOf(
            ChallengeProgramItem(strings.progGvtTitle, strings.progGvtDesc),
            ChallengeProgramItem(strings.progDropSetTitle, strings.progDropSetDesc),
            ChallengeProgramItem(strings.progLinearTitle, strings.progLinearDesc)
        )
        SLUG_CARDIO -> listOf(
            ChallengeProgramItem(strings.progStepsTitle, strings.progStepsDesc),
            ChallengeProgramItem(strings.prog100kmTitle, strings.prog100kmDesc),
            ChallengeProgramItem(strings.progTabataTitle, strings.progTabataDesc)
        )
        SLUG_SQUATS -> listOf(
            ChallengeProgramItem(strings.progSquatPyramidTitle, strings.progSquatPyramidDesc),
            ChallengeProgramItem(strings.progSquatTestTitle, strings.progSquatTestDesc),
            ChallengeProgramItem(strings.progFormTitle, strings.progFormDesc)
        )
        SLUG_CORE -> listOf(
            ChallengeProgramItem(strings.progPlankTitle, strings.progPlankDesc),
            ChallengeProgramItem(strings.progCoreStabilityTitle, strings.progCoreStabilityDesc),
            ChallengeProgramItem(strings.progCoreControlTitle, strings.progCoreControlDesc)
        )
        else -> emptyList()
    }
}
