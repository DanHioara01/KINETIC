package com.example.kinetic

import android.content.Context
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Anunță o singură dată pe zi că ținta de pași a fost atinsă.
 *
 * Nu mai creează o notificare separată: actualizează notificarea unică de agendă
 * ([DailyAgendaNotifier]), unde rândul de pași apare cu bifă. Păstrăm doar garda
 * „o dată pe zi", ca notificarea să nu fie reconstruită la fiecare citire de senzor.
 *
 * Folosit atât din tracker-ul zilnic (MainActivity), cât și din sesiunile GPS
 * (GpsTrackingService), ca ținta să fie anunțată indiferent cum au fost numărați pașii.
 */
object StepGoalNotifier {

    private const val PREFS_NAME = "step_goal_prefs"

    /** Canalele sunt create acum de [DailyAgendaNotifier]; păstrat pentru apelanții existenți. */
    fun ensureChannel(context: Context) {
        DailyAgendaNotifier.ensureChannel(context)
    }

    /** Actualizează agenda dacă [currentSteps] a atins [goal] și nu am anunțat deja azi. */
    fun notifyIfGoalReached(context: Context, currentSteps: Int, goal: Int) {
        if (goal <= 0 || currentSteps < goal) return

        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        if (prefs.getBoolean(today, false)) return

        prefs.edit().putBoolean(today, true).apply()
        DailyAgendaNotifier.show(context)
    }
}
