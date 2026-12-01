package com.example.kinetic

import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kinetic.shared.Strings

/**
 * Pastilă discretă care arată starea sync-ului.
 * Starea „synced” nu se afișează: salvarea reușită e implicită și nu merită un badge permanent.
 */
@Composable
fun SyncStatusPill(
    strings: Strings,
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    val status by SyncStateStore.status.collectAsState()
    val pending by SyncStateStore.pendingCount.collectAsState()
    if (status == SyncStatus.IDLE || status == SyncStatus.SYNCED) return

    val (label, color) = when (status) {
        SyncStatus.SYNCING -> strings.syncSyncing.ifBlank { "Syncing…" } to Color(0xFF3B82F6)
        SyncStatus.SYNCED -> strings.syncSaved.ifBlank { "Saved to server" } to Color(0xFF22A06B)
        SyncStatus.OFFLINE -> {
            val base = strings.syncOffline.ifBlank { "Offline · will save" }
            val suffix = if (pending > 0) " ($pending)" else ""
            (base + suffix) to Color(0xFFD97706)
        }
        SyncStatus.ERROR -> strings.syncError.ifBlank { "Sync error" } to Color(0xFFDC2626)
        SyncStatus.IDLE -> return
    }

    // Punctul pulsează doar cât se lucrează, ca să nu atragă atenția inutil.
    val transition = rememberInfiniteTransition(label = "syncPulse")
    val pulse by transition.animateFloat(
        initialValue = 1f,
        targetValue = 0.35f,
        animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse),
        label = "syncPulseAlpha"
    )
    val dotAlpha by animateFloatAsState(
        targetValue = if (status == SyncStatus.SYNCING) pulse else 1f,
        label = "syncDotAlpha"
    )

    val bg = if (isDark) color.copy(alpha = 0.16f) else color.copy(alpha = 0.10f)
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .padding(horizontal = 9.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Spacer(
            Modifier
                .size(6.dp)
                .alpha(dotAlpha)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (isDark) Color.White.copy(alpha = 0.86f) else color,
            letterSpacing = 0.2.sp
        )
    }
}
