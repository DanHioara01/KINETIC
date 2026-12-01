package com.example.kinetic

import android.content.SharedPreferences
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Timp activ derivat din PAȘI, nu din evenimente live.
 *
 * Senzorul TYPE_STEP_COUNTER raportează un total cumulativ, deci diferența față
 * de ultima valoare creditată include și pașii făcuți cât timp aplicația a fost
 * închisă. Din această diferență rezultă timpul activ, cu un ritm mediu de
 * ~100 pași/minut (600 ms per pas).
 *
 * Starea trăiește în `pedometer_prefs`, ca să fie partajată de:
 *  - MainActivity (senzorul în foreground),
 *  - StepsSyncWorker (refresh la 15 minute, cu aplicația închisă),
 *  - widget-ul de pe home screen (citește doar `active_time_<zi>`).
 *
 * Operația e idempotentă: fiecare citire actualizează snapshot-ul de pași, deci
 * același pas nu poate fi creditat de două ori.
 */
object ActiveTimeTracker {

    const val PREFS_NAME = "pedometer_prefs"

    /** ~100 pași/minut — ritmul folosit pentru a transforma pași în timp activ. */
    private const val MS_PER_STEP = 600L

    /** Plafon de siguranță per creditare (≈3h20' dintr-o singură diferență). */
    private const val MAX_STEPS_PER_CREDIT = 20_000

    /** Plafon zilnic, ca o zi „coruptă" să nu afișeze 30h de timp activ. */
    private const val MAX_ACTIVE_MS_PER_DAY = 16L * 60L * 60L * 1000L

    fun todayKey(now: Long = System.currentTimeMillis()): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(now))

    fun activeTimeKey(day: String): String = "active_time_$day"

    private fun stepsSnapshotKey(day: String): String = "active_steps_$day"

    /** Timpul activ acumulat azi (ms). */
    @Synchronized
    fun activeMs(prefs: SharedPreferences, day: String = todayKey()): Long =
        prefs.getLong(activeTimeKey(day), 0L)

    /**
     * Creditează timpul activ pentru pașii făcuți de la ultima citire.
     *
     * @param stepsToday pașii de azi (total cumulativ minus baseline-ul zilei)
     * @return timpul activ total al zilei, în ms
     */
    // Senzorul din UI și worker-ul de background rulează în același proces:
    // sincronizarea elimină un read-modify-write pierdut dacă se suprapun.
    @Synchronized
    fun creditSteps(
        prefs: SharedPreferences,
        stepsToday: Int,
        day: String = todayKey()
    ): Long {
        val stepsKey = stepsSnapshotKey(day)

        // Prima citire a zilei (sau prima după update): doar fixăm snapshot-ul,
        // ca să nu credităm retroactiv pași deja numărați de altă logică.
        if (!prefs.contains(stepsKey)) {
            prefs.edit().putInt(stepsKey, stepsToday).apply()
            return activeMs(prefs, day)
        }

        val stored = prefs.getInt(stepsKey, stepsToday)

        // Senzorul a resetat (reboot) sau ziua s-a schimbat: rebazăm, fără credit.
        if (stepsToday < stored) {
            prefs.edit().putInt(stepsKey, stepsToday).apply()
            return activeMs(prefs, day)
        }

        val delta = (stepsToday - stored).coerceAtMost(MAX_STEPS_PER_CREDIT)
        if (delta == 0) return activeMs(prefs, day)

        val total = (activeMs(prefs, day) + delta * MS_PER_STEP)
            .coerceAtMost(MAX_ACTIVE_MS_PER_DAY)
        prefs.edit()
            .putInt(stepsKey, stepsToday)
            .putLong(activeTimeKey(day), total)
            .apply()
        return total
    }
}
