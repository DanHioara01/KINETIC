package com.example.kinetic

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.glance.appwidget.updateAll
import kotlinx.coroutines.runBlocking

/**
 * Acțiunile rapide din notificarea de agendă ([DailyAgendaNotifier]).
 *
 * Momentan doar „+250 ml": scrie apa în aceleași locuri ca ecranul Hydro
 * (PreferencesManager + jurnalul orar + widget), apoi reconstruiește notificarea
 * ca utilizatorul să vadă imediat progresul, fără să deschidă aplicația.
 */
class DailyAgendaActionReceiver : BroadcastReceiver() {

    companion object {
        const val ACTION_ADD_WATER = "com.example.kinetic.DAILY_AGENDA_ADD_WATER"
        const val EXTRA_ML = "ml"
    }

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_ADD_WATER) return

        val ml = intent.getIntExtra(EXTRA_ML, 250).coerceIn(50, 1000)
        val pending = goAsync()
        Thread {
            try {
                val prefs = PreferencesManager(context, UserProfileManager(context))
                prefs.addWaterMl(ml)
                WaterLogStore.add(context, ml, "general")
                runCatching {
                    runBlocking { KineticGlanceWidget().updateAll(context) }
                }
                DailyAgendaNotifier.show(context)
            } catch (_: Exception) {
                // Nu aruncăm din receiver: o eroare de scriere nu trebuie să blocheze notificarea.
            } finally {
                pending.finish()
            }
        }.start()
    }
}
