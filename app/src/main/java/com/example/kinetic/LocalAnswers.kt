package com.example.kinetic

import com.example.kinetic.shared.Strings
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.ceil

/**
 * Răspunsuri LOCALE instant pentru întrebările numerice frecvente (apă, calorii,
 * proteină, pași, recuperare, planul de mâine). Serverul AI e pe Render free tier
 * (cold start 50–90s), dar cifrele sunt deja pe telefon — nu are sens să aștepți.
 *
 * Pentru orice altă întrebare, chat-ul merge la LLM ca înainte; LLM-ul are acum
 * aceleași date prin secțiunea `=== TODAY (exact numbers) ===`.
 *
 * Obiect pur Kotlin (fără Android) — testabil unitar.
 */
enum class AiIntent { WATER, CALORIES, PROTEIN, STEPS, RECOVERY, TOMORROW, TODAY_PLAN, WEEK, STREAK, SLEEP }

object LocalAnswers {

    /**
     * Detectarea intenției din textul liber. Chei RO + EN, fără diacritice
     * (utilizatorii scriu adesea "pasi", "maine", "calorii" fără ș/ț).
     * Dacă nu se potrivește nimic, întrebarea pleacă la LLM — zero pierdere.
     */
    fun detectIntent(text: String): AiIntent? {
        val q = text.lowercase()
            .replace('ă', 'a').replace('â', 'a').replace('î', 'i')
            .replace('ș', 's').replace('ş', 's').replace('ț', 't').replace('ţ', 't')
        return when {
            containsAny(q, "apa", "de baut", "bea ", "pahar", "hidrat", "water", "drink", "hydrat") -> AiIntent.WATER
            containsAny(q, "calori", "kcal", "mancat", "consumat", "eaten", "i ate", "am mancat") -> AiIntent.CALORIES
            containsAny(q, "protein") -> AiIntent.PROTEIN
            containsAny(q, "pas", "step", "walk") -> AiIntent.STEPS
            containsAny(q, "saptaman", "week", "how many workouts", "cate antrenamente") -> AiIntent.WEEK
            containsAny(q, "serie", "streak", "in a row", "zile la rand") -> AiIntent.STREAK
            containsAny(q, "ce fac azi", "azi ce fac", "ce antrenez azi", "planul de azi",
                "today's plan", "todays plan", "what should i do today", "what do i train today",
                "what am i training today") -> AiIntent.TODAY_PLAN
            containsAny(q, "somn", "sleep", "dormit", "slept") -> AiIntent.SLEEP
            containsAny(q, "recuper", "recovery", "refacut", "obosit", "tired") -> AiIntent.RECOVERY
            containsAny(q, "maine", "tomorrow") -> AiIntent.TOMORROW
            else -> null
        }
    }

    private fun containsAny(text: String, vararg needles: String): Boolean =
        needles.any { text.contains(it) }

    /**
     * Limba în care a scris utilizatorul, ghicită din textul liber:
     * diacriticele românești decid imediat; altfel numărăm cuvinte exclusive
     * RO vs EN. Fără o diferență clară → limba aplicației (fallback).
     *
     * De ce: răspunsurile (locale și LLM) trebuie să fie în limba ÎNTREBĂRII,
     * nu în limba interfeței — utilizatorul poate avea aplicația pe engleză
     * dar să întrebe în română.
     */
    fun detectMessageLanguage(text: String, appLanguage: String): String {
        val q = text.lowercase()
        if (q.any { it == 'ă' || it == 'â' || it == 'î' || it == 'ș' || it == 'ş' || it == 'ț' || it == 'ţ' }) return "ro"
        val words = q.split(Regex("[^a-zăâîșțşţ]+")).filter { it.isNotBlank() }.toSet()
        val roMarkers = setOf(
            "mai", "este", "sunt", "trebuie", "mancat", "consumat", "maine", "azi",
            "odihna", "recuperare", "recuperarea", "antrenament", "antrenamente",
            "calorii", "caloriile", "proteina", "proteine", "pasi", "baut", "bea",
            "fac", "facut", "greutate", "muschi", "platon", "saptamana", "am", "de",
            "si", "sa", "din", "la", "ce", "cat", "cate", "cum", "care", "pentru"
        )
        val enMarkers = setOf(
            "the", "you", "your", "how", "much", "left", "my", "what", "tomorrow",
            "today", "water", "drink", "steps", "calories", "protein", "recovery",
            "should", "have", "has", "need", "many", "workout", "train", "drank"
        )
        val roScore = words.count { it in roMarkers }
        val enScore = words.count { it in enMarkers }
        return when {
            roScore > enScore -> "ro"
            enScore > roScore -> "en"
            else -> appLanguage
        }
    }

    /**
     * Compozează răspunsul în limba aplicației (template-urile din Strings).
     * `translateGroup` traduce cheile interne ale grupelor musculare în limba curentă.
     * Cheile PPL vin uneori minuscule ("chest") — tabela de traducere e case-sensitive
     * ("Chest"), deci normalizăm capitalizarea înainte de traducere.
     */
    fun answer(
        intent: AiIntent,
        s: AiTodaySnapshot,
        strings: Strings,
        translateGroup: (String) -> String,
        locale: Locale = Locale.getDefault()
    ): String {
        val nf = NumberFormat.getIntegerInstance(locale)
        val tg: (String) -> String = { g -> translateGroup(g.replaceFirstChar { c -> c.uppercase() }) }
        fun n(v: Double): String = nf.format(Math.round(v))
        fun n(v: Int): String = nf.format(v.toLong())
        fun n(v: Long): String = nf.format(v)

        return when (intent) {
            AiIntent.WATER -> {
                if (s.waterGoalMl <= 0) return strings.aiAnsNoData
                val left = (s.waterGoalMl - s.waterMl).coerceAtLeast(0)
                if (left <= 0) String.format(locale, strings.aiAnsWaterDone, n(s.waterMl), n(s.waterGoalMl))
                else String.format(
                    locale, strings.aiAnsWater,
                    n(s.waterMl), n(s.waterGoalMl), n(left), n(ceil(left / 250.0).toLong())
                )
            }
            AiIntent.CALORIES -> {
                if (s.calorieGoal <= 0) return strings.aiAnsNoData
                val left = (s.calorieGoal - Math.round(s.calories)).coerceAtLeast(0)
                if (left <= 0) String.format(locale, strings.aiAnsCaloriesDone, n(s.calorieGoal))
                else String.format(locale, strings.aiAnsCalories, n(s.calories), n(s.calorieGoal), n(left.toInt()))
            }
            AiIntent.PROTEIN -> {
                if (s.proteinGoalG <= 0) return strings.aiAnsNoData
                val left = (s.proteinGoalG - Math.round(s.protein)).coerceAtLeast(0)
                if (left <= 0) String.format(locale, strings.aiAnsProteinDone, n(s.proteinGoalG))
                else String.format(locale, strings.aiAnsProtein, n(s.protein), n(s.proteinGoalG), n(left.toInt()))
            }
            AiIntent.STEPS -> {
                if (s.stepsGoal <= 0) return strings.aiAnsNoData
                val left = (s.stepsGoal - s.steps).coerceAtLeast(0)
                if (left <= 0) String.format(locale, strings.aiAnsStepsDone, n(s.steps))
                else String.format(locale, strings.aiAnsSteps, n(s.steps), n(s.stepsGoal), n(left))
            }
            AiIntent.RECOVERY -> {
                val head = String.format(locale, strings.aiAnsRecovery, s.avgRecoveryPct)
                val deload = if (s.isDeloadActive) " " + strings.aiAnsDeload else ""
                val sleep = s.sleepMinutes?.let { m ->
                    " " + String.format(locale, strings.aiAnsSleep, n(m / 60), n(m % 60))
                }.orEmpty()
                val body = if (s.tiredMuscles.isEmpty()) strings.aiAnsRecoveryFresh
                else String.format(
                    locale, strings.aiAnsRecoveryTired,
                    s.tiredMuscles.joinToString(", ") { (g, pct) -> "${tg(g)} $pct%" }
                )
                "$head $body$deload$sleep"
            }
            AiIntent.TOMORROW ->
                if (s.tomorrowRest) strings.aiAnsTomorrowRest
                else String.format(
                    locale, strings.aiAnsTomorrowTrain,
                    s.tomorrowGroups.joinToString(", ") { tg(it) }
                )
            AiIntent.TODAY_PLAN ->
                if (s.isRestDay) strings.aiAnsTodayRest
                else String.format(locale, strings.aiAnsTodayTrain, s.todayGroups.joinToString(", ") { tg(it) })
            AiIntent.WEEK -> String.format(
                locale, strings.aiAnsWeek, n(s.workoutsThisWeek), n(s.sessionsPerWeekTarget)
            )
            AiIntent.STREAK -> String.format(locale, strings.aiAnsStreak, n(s.workoutStreakDays))
            AiIntent.SLEEP -> s.sleepMinutes?.let { m ->
                String.format(locale, strings.aiAnsSleep, n(m / 60), n(m % 60))
            } ?: strings.aiAnsSleepUnknown
        }
    }
}
