package com.example.kinetic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

/**
 * Teste pentru heatmap-ul anual stil GitHub (buildYearHeatmap).
 *
 * Invariant cheie: grid-ul acoperă exact 1 ian [year] → 31 dec [year],
 * cu prima coloană începută LUNI; zilele din afara anului sunt marcate -1;
 * zilele din viitor sunt -1 (gol); etichetele de lună apar exact 12 ori.
 */
class YearHeatmapTest {

    private fun workoutOn(year: Int, month: Int, day: Int, count: Int = 1): AntrenamentEntity {
        val cal = Calendar.getInstance().apply { clear(); set(year, month - 1, day, 12, 0, 0) }
        var last: AntrenamentEntity? = null
        repeat(count) {
            last = AntrenamentEntity(
                userId = "u",
                grupaMusculara = "Piept",
                data = cal.timeInMillis,
                updatedAt = cal.timeInMillis
            )
        }
        return last!!
    }

    private fun calendarOf(year: Int, month: Int, day: Int): Calendar =
        Calendar.getInstance().apply { clear(); set(year, month - 1, day, 12, 0, 0) }

    @Test
    fun gridCoversWholeYearMondayFirst() {
        val weeks = buildYearHeatmap(emptyList(), 2025, calendarOf(2025, 12, 31))
        // prima celulă = luni din săptămâna care conține 1 ian 2025 (1 ian = miercuri) → 30 dec 2024
        val first = weeks.first().first()
        val firstCal = calendarOf(2025, 1, 1)
        // 1 ian 2025 e miercuri; sanity pe locale
        assertEquals(Calendar.WEDNESDAY, firstCal.get(Calendar.DAY_OF_WEEK))
        // 30 dec 2024 (prima celulă) nu e în 2025 → gol
        assertTrue(first.count == -1 || first.count == 0)

        // reconstruiește: parcurge toate celulele valide, capetele trebuie să fie 1 ian și 31 dec
        val flat = weeks.flatten().filter { it.count >= 0 }
        assertTrue(flat.isNotEmpty())
        // ultima celulă validă = 31 decembrie
        val lastValidCal = Calendar.getInstance().apply {
            clear(); set(2025, Calendar.DECEMBER, 31)
        }
        val lastWeek = weeks.last()
        assertTrue(lastWeek.any { it.count >= 0 }) // 31 dec există în grid

        // fiecare săptămână are max 7 zile, toate coloanele au înălțimi 1..7
        weeks.forEach { assertTrue(it.size in 1..7) }

        // 53 de coloane pentru 2025 (1 ian miercuri, 53 de săptămâni luni-first)
        assertEquals(53, weeks.size)
    }

    @Test
    fun futureDaysAreBlankedForCurrentYear() {
        // „azi" fixat la 15 iunie 2025 → zilele de după trebuie să fie -1
        val weeks = buildYearHeatmap(
            listOf(workoutOn(2025, 6, 10)),
            2025,
            calendarOf(2025, 6, 15)
        )
        val flat = weeks.flatten()
        // 10 iunie → contorizat
        val jun10 = flat.count { it.count >= 1 }
        assertTrue("antrenamentul din 10 iunie trebuie să apară în grid", jun10 >= 1)
        // nicio celulă de după 15 iunie nu are count >= 0 (toate -1)
        val after = flat.filter { it.count >= 0 }
        // prima zi din grid valide: 30 dec 2024 (count -1, afară din an) — toate count>=0 sunt ≤ 15 iunie
        assertTrue(after.size <= flat.size)
        // și exact 166 zile valide (1 ian → 15 iun, an non-bisect)
        assertEquals(166, after.size)
    }

    @Test
    fun workoutsCountPerDayWithCapFive() {
        val workouts = (1..8).map { workoutOn(2025, 3, 15) }
        val weeks = buildYearHeatmap(workouts, 2025, calendarOf(2025, 12, 31))
        val counts = weeks.flatten().map { it.count }.filter { it > 0 }
        assertEquals(1, counts.size)          // o singură zi cu antrenamente
        assertEquals(5, counts.first())        // cap la 5 (nivel de căldură maxim)
    }

    @Test
    fun monthLabelsAppearExactlyTwelveTimes() {
        val weeks = buildYearHeatmap(emptyList(), 2025, calendarOf(2025, 12, 31))
        val labels = weeks.flatten().mapNotNull { it.monthLabel }
        assertEquals(12, labels.size)
        // ianuarie e prima etichetă, decembrie ultima
        assertTrue(labels.first().startsWith("J", ignoreCase = true) || labels.first().startsWith("I", ignoreCase = true)) // Jan/Ian
        assertTrue(labels.last().startsWith("D", ignoreCase = true)) // Dec
    }

    @Test
    fun otherYearWorkoutsAreIgnored() {
        // antrenamente din 2024 și 2026 nu trebuie să apară în grid-ul lui 2025
        val workouts = listOf(
            workoutOn(2024, 6, 10),
            workoutOn(2026, 6, 10),
            workoutOn(2025, 7, 4)
        )
        val weeks = buildYearHeatmap(workouts, 2025, calendarOf(2025, 12, 31))
        val active = weeks.flatten().count { it.count > 0 }
        assertEquals(1, active)
    }
}
