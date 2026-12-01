package com.example.kinetic

import android.os.Bundle
import android.widget.ScrollView
import android.widget.TextView
import androidx.activity.ComponentActivity

/**
 * Ecranul de explicație cerut de Health Connect înainte de a cere permisiunea
 * (acțiunea androidx.health.ACTION_SHOW_PERMISSIONS_RATIONALE).
 */
class HealthConnectRationaleActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val padding = (24 * resources.displayMetrics.density).toInt()
        val text = TextView(this).apply {
            text = """
                Kinetic reads sleep data from Health Connect to show last night's
                recovery on the Rest & Deload page.

                What we read: sleep sessions (start, end and sleep stages) for the
                last night only. During a cardio session we also read heart rate
                samples from your connected watch to show your pulse, minimum and
                maximum values in the Cardio screen.
                What we never do: we do not read other health data, do not sell or
                share this data, and it is not sent to our servers.
                You can revoke access any time from Health Connect settings.
            """.trimIndent()
            textSize = 15f
            setPadding(padding, padding * 2, padding, padding)
        }

        setContentView(ScrollView(this).apply { addView(text) })
    }
}
