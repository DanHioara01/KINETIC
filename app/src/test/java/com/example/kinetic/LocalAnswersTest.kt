package com.example.kinetic

import com.example.kinetic.shared.Strings
import com.example.kinetic.shared.stringsFor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale

/**
 * Teste pentru răspunsurile locale instant din AI Trainer.
 * LocalAnswers e pur Kotlin — nu atinge DB/prefs; snapshot-ul e fabricat manual.
 */
class LocalAnswersTest {

    private val ro = stringsFor("ro")
    private val en = stringsFor("en")
    private val identity: (String) -> String = { it }
    private val roLocale = Locale("ro")
    private val enLocale = Locale("en")

    private fun snapshot(
        waterMl: Int = 0,
        waterGoalMl: Int = 0,
        calories: Double = 0.0,
        calorieGoal: Int = 0,
        protein: Double = 0.0,
        proteinGoalG: Int = 0,
        steps: Int = 0,
        stepsGoal: Int = 0,
        avgRecoveryPct: Int = 100,
        tiredMuscles: List<Pair<String, Int>> = emptyList(),
        isDeloadActive: Boolean = false,
        tomorrowRest: Boolean = true,
        tomorrowGroups: List<String> = emptyList()
    ): AiTodaySnapshot = AiTodaySnapshot(
        waterMl = waterMl,
        waterGoalMl = waterGoalMl,
        calories = calories,
        calorieGoal = calorieGoal,
        protein = protein,
        proteinGoalG = proteinGoalG,
        steps = steps,
        stepsGoal = stepsGoal,
        avgRecoveryPct = avgRecoveryPct,
        tiredMuscles = tiredMuscles,
        isDeloadActive = isDeloadActive,
        tomorrowRest = tomorrowRest,
        tomorrowGroups = tomorrowGroups
    )

    /** Cifrele din răspuns, fără separatori de mii și alte caractere. */
    private fun digits(s: String): String = s.replace(Regex("[^0-9]"), "")

    // ── Detectare intenție ──

    @Test
    fun `detecteaza apa in romana si engleza`() {
        assertEquals(AiIntent.WATER, LocalAnswers.detectIntent("Câtă apă mai am de băut?"))
        assertEquals(AiIntent.WATER, LocalAnswers.detectIntent("cat mai am de baut"))
        assertEquals(AiIntent.WATER, LocalAnswers.detectIntent("How much water do I have left?"))
    }

    @Test
    fun `detecteaza calorii proteina pasi recuperare maine`() {
        assertEquals(AiIntent.CALORIES, LocalAnswers.detectIntent("câte calorii mai am"))
        assertEquals(AiIntent.PROTEIN, LocalAnswers.detectIntent("Câtă proteină mai am?"))
        assertEquals(AiIntent.STEPS, LocalAnswers.detectIntent("Câți pași am făcut azi?"))
        assertEquals(AiIntent.RECOVERY, LocalAnswers.detectIntent("Cum e recuperarea?"))
        assertEquals(AiIntent.TOMORROW, LocalAnswers.detectIntent("Ce antrenament am mâine?"))
    }

    @Test
    fun `intrebarile obisnuite nu sunt captate local`() {
        assertEquals(null, LocalAnswers.detectIntent("Cum să ies din platou?"))
        assertEquals(null, LocalAnswers.detectIntent("What workout do you recommend?"))
        assertEquals(null, LocalAnswers.detectIntent("How can I increase volume?"))
    }

    @Test
    fun `sugestiile existente raman la LLM`() {
        // aiSuggestion3: "Am nevoie de o zi de odihnă?" trebuie să meargă la LLM
        assertEquals(null, LocalAnswers.detectIntent("Am nevoie de o zi de odihnă?"))
        assertEquals(null, LocalAnswers.detectIntent("Do I need a rest day?"))
    }

    // ── Apă ──

    @Test
    fun `apa - cifre exacte in romana`() {
        val answer = LocalAnswers.answer(
            AiIntent.WATER, snapshot(waterMl = 1200, waterGoalMl = 2600),
            ro, identity, roLocale
        )
        val d = digits(answer)
        assertTrue("lipsesc cifrele 1200/2600/1400: $answer", d.contains("1200") && d.contains("2600") && d.contains("1400"))
    }

    @Test
    fun `apa - cifra de pahare e rotita in sus`() {
        // 700 rămași → 3 pahare de 250 ml (2.8 rotit in sus)
        val answer = LocalAnswers.answer(
            AiIntent.WATER, snapshot(waterMl = 1900, waterGoalMl = 2600),
            en, identity, enLocale
        )
        val d = digits(answer)
        assertTrue("lipseste 3 pahare: $answer", d.contains("3"))
    }

    @Test
    fun `apa - varianta de tinta atinsa`() {
        val answer = LocalAnswers.answer(
            AiIntent.WATER, snapshot(waterMl = 2600, waterGoalMl = 2600),
            en, identity, enLocale
        )
        // Varianta „done" nu conține lista de pahare.
        assertTrue(!answer.contains("glasses"))
    }

    @Test
    fun `apa - fara tinta setata raspunde noData`() {
        val answer = LocalAnswers.answer(AiIntent.WATER, snapshot(), en, identity, enLocale)
        assertEquals(en.aiAnsNoData, answer)
    }

    // ── Calorii / proteină / pași ──

    @Test
    fun `calorii - cifre exacte`() {
        val answer = LocalAnswers.answer(
            AiIntent.CALORIES, snapshot(calories = 1450.0, calorieGoal = 2400),
            ro, identity, roLocale
        )
        val d = digits(answer)
        assertTrue("lipsesc 1450/2400/950: $answer", d.contains("1450") && d.contains("2400") && d.contains("950"))
    }

    @Test
    fun `proteina - cifre exacte`() {
        val answer = LocalAnswers.answer(
            AiIntent.PROTEIN, snapshot(protein = 90.0, proteinGoalG = 160),
            en, identity, enLocale
        )
        val d = digits(answer)
        assertTrue(d.contains("90") && d.contains("160") && d.contains("70"))
    }

    @Test
    fun `pasi - cifre exacte`() {
        val answer = LocalAnswers.answer(
            AiIntent.STEPS, snapshot(steps = 5400, stepsGoal = 8000),
            en, identity, enLocale
        )
        val d = digits(answer)
        assertTrue(d.contains("5400") && d.contains("8000") && d.contains("2600"))
    }

    @Test
    fun `calorii fara tinta - noData`() {
        val answer = LocalAnswers.answer(AiIntent.CALORIES, snapshot(calories = 500.0), en, identity, enLocale)
        assertEquals(en.aiAnsNoData, answer)
    }

    // ── Recuperare ──

    @Test
    fun `recuperare - toate grupele refacute`() {
        val answer = LocalAnswers.answer(
            AiIntent.RECOVERY, snapshot(avgRecoveryPct = 96),
            ro, identity, roLocale
        )
        assertTrue(answer.contains("96"))
        assertTrue(answer.contains(ro.aiAnsRecoveryFresh))
    }

    @Test
    fun `recuperare - listeaza grupele obosite traduse`() {
        val answer = LocalAnswers.answer(
            AiIntent.RECOVERY,
            snapshot(avgRecoveryPct = 62, tiredMuscles = listOf("Piept" to 65, "Spate" to 58)),
            ro, identity, roLocale
        )
        assertTrue(answer.contains("62"))
        assertTrue(answer.contains("Piept 65%"))
        assertTrue(answer.contains("Spate 58%"))
    }

    @Test
    fun `recuperare - traduce grupa in engleza`() {
        val answer = LocalAnswers.answer(
            AiIntent.RECOVERY,
            snapshot(avgRecoveryPct = 62, tiredMuscles = listOf("Piept" to 65)),
            en, { com.example.kinetic.shared.translateMuscleGroup(it, en) }, enLocale
        )
        assertTrue(answer.contains("Chest 65%"))
    }

    @Test
    fun `recuperare - mentioneaza deload`() {
        val answer = LocalAnswers.answer(
            AiIntent.RECOVERY, snapshot(avgRecoveryPct = 90, isDeloadActive = true),
            en, identity, enLocale
        )
        assertTrue(answer.contains(en.aiAnsDeload))
    }

    // ── Mâine ──

    @Test
    fun `maine - zi de odihna`() {
        val answer = LocalAnswers.answer(AiIntent.TOMORROW, snapshot(tomorrowRest = true), ro, identity, roLocale)
        assertEquals(ro.aiAnsTomorrowRest, answer)
    }

    @Test
    fun `maine - antrenament cu grupe traduse`() {
        val answer = LocalAnswers.answer(
            AiIntent.TOMORROW, snapshot(tomorrowRest = false, tomorrowGroups = listOf("chest", "shoulders", "triceps")),
            ro, { com.example.kinetic.shared.translateMuscleGroup(it, ro) }, roLocale
        )
        assertTrue("answer='$answer'", answer.isNotBlank())
        assertTrue("answer='$answer'", answer.contains("Piept") && answer.contains("Umeri") && answer.contains("Triceps"))
    }

    // ── Detectare limbă ──

    @Test
    fun `limba mesajului - romana cu si fara diacritice`() {
        assertEquals("ro", LocalAnswers.detectMessageLanguage("Câtă apă mai am de băut?", "en"))
        assertEquals("ro", LocalAnswers.detectMessageLanguage("cat mai am de baut", "en"))
        assertEquals("ro", LocalAnswers.detectMessageLanguage("ce antrenament am maine?", "en"))
    }

    @Test
    fun `limba mesajului - engleza`() {
        assertEquals("en", LocalAnswers.detectMessageLanguage("How much water do I have left?", "ro"))
        assertEquals("en", LocalAnswers.detectMessageLanguage("What's tomorrow's workout?", "ro"))
    }

    @Test
    fun `limba mesajului - neclar foloseste limba aplicatiei`() {
        assertEquals("en", LocalAnswers.detectMessageLanguage("1234?", "en"))
        assertEquals("ro", LocalAnswers.detectMessageLanguage("1234?", "ro"))
    }

    // ── Șabloanele funcționează în toate limbile (fără %s rămas necompletat) ──

    @Test
    fun `toate limbile au sabloanele completate`() {
        val langs = listOf("ro", "en", "ru", "uk", "fr", "de", "es", "it", "tr", "pt", "pl")
        langs.forEach { lang ->
            val strings = stringsFor(lang)
            val snap = snapshot(
                waterMl = 1200, waterGoalMl = 2600,
                calories = 1450.0, calorieGoal = 2400,
                protein = 90.0, proteinGoalG = 160,
                steps = 5400, stepsGoal = 8000,
                avgRecoveryPct = 62,
                tiredMuscles = listOf("Piept" to 65),
                tomorrowRest = false, tomorrowGroups = listOf("chest")
            )
            AiIntent.entries.forEach { intent ->
                val answer = LocalAnswers.answer(intent, snap, strings, identity, Locale(lang))
                assertTrue("limba $lang, intent $intent e gol", answer.isNotBlank())
                assertTrue("limba $lang, intent $intent are placeholder ramas: $answer", !answer.contains("%s"))
            }
        }
    }
}
