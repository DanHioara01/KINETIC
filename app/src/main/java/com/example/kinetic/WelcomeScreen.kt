package com.example.kinetic

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseInOutCubic
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kinetic.ui.theme.Varien
import kotlinx.coroutines.delay

/**
 * Starea de lansare: WelcomeScreen (splash-ul Compose „KINETIC") ține ecranul acoperit
 * până când conținutul real e gata, ca după splash să apară direct dashboard-ul
 * complet — fără faza de spinner roșu (abonament) și fără skeleton-ul care apoi
 * „sare" la layout-ul final când datele de azi ajung.
 */
object AppLaunchState {
    val isReady = kotlinx.coroutines.flow.MutableStateFlow(false)
}

/**
 * Splash scurt cu logo „KINETIC" pe negru pur.
 * Scena 3D DNA a fost scoasă pentru pornire rapidă (~0.8s).
 * Secvență: zoom + fade-in 400ms pe text → hold → (așteaptă conținutul, max 2s)
 * → ieșire: textul crește 1.0 → 1.06 în timp ce ecranul se stinge (300ms) → onFinished().
 * Fundalul negru e opac din primul cadru (doar TEXTUL se fade-in), ca dashboard-ul
 * de dedesubt să nu se vadă niciodată.
 */
@Composable
fun WelcomeScreen(
    userName: String,
    strings: Strings,
    isDark: Boolean,
    onFinished: () -> Unit
) {
    var finished by remember { mutableStateOf(false) }

    // Zoom + fade-in sincronizate (400ms): textul „KINETIC" crește ușor (0.94 → 1)
    // pe măsură ce apare — animația din splash-ul vechi. Animatable explicit care
    // pornește din 0: un animateFloatAsState(targetValue = 1f) pornește direct din
    // țintă la prima compunere, deci textul apărea instant, fără nicio animație.
    // Scalarea se aplică doar TEXTULUI (nu containerului cu fundal negru), ca să nu
    // se vadă marginile la umflare; scalarea se oprește exact la 1.0, mărimea pe
    // care o are dublura din LoginScreen — predarea e fără salt vizibil.
    val appear = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        appear.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 400, easing = EaseInOutCubic)
        )
    }
    val alpha = appear.value

    // Fade-out la final: întregul splash (fundal negru + text) se stinge în 300ms,
    // dezvăluind dashboard-ul — sau dublura identică din LoginScreen. În timpul
    // ieșirii textul crește de la 1.0 la 1.06 (vezi logoScale), deci crossfade-ul
    // cu dublura din LoginScreen poate lăsa o fantomă de ~6%, neglijabilă.
    // Animat doar când `exiting` devine true; valoarea inițială (1f) e chiar
    // ținta, deci la prima compunere nu pornește nicio animație.
    var exiting by remember { mutableStateOf(false) }
    val exitAlpha by animateFloatAsState(
        targetValue = if (exiting) 0f else 1f,
        animationSpec = tween(durationMillis = 300, easing = EaseInOutCubic),
        label = "splashExitAlpha"
    )

    // Scalarea totală a textului: intrare 0.94 → 1.0 (appear), apoi ieșire
    // 1.0 → 1.06 sincronizată cu fade-out-ul — animația „se mărea și disparea"
    // din splash-ul vechi. (1 - exitAlpha) e 0 la start și crește la 1 exact
    // pe măsură ce textul se stinge, deci zoom-ul și dispariția sunt simultane.
    val logoScale = 0.94f + 0.06f * appear.value + 0.06f * (1f - exitAlpha)

    LaunchedEffect(Unit) {
        // fade-in 400 + hold ~200; apoi splash-ul așteaptă conținutul real
        // (dashboard-ul complet, cu datele de azi), max 2s de siguranță ca
        // să nu rămânem pe splash dacă rețeaua e lentă.
        delay(600)
        val deadline = System.currentTimeMillis() + 2000
        while (!AppLaunchState.isReady.value && System.currentTimeMillis() < deadline) {
            delay(50)
        }
        if (!finished) {
            finished = true
            // Ieșirea cu fade (300ms) înainte de onFinished: splash-ul rămâne
            // montat până se stinge complet, altfel ar dispărea instant.
            exiting = true
            delay(300)
            onFinished()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            // Opac din primul cadru (exitAlpha = 1), abia apoi se stinge la ieșire.
            .alpha(exitAlpha),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "KINETIC",
            fontFamily = Varien,
            fontSize = 64.sp,
            letterSpacing = 16.sp,
            fontWeight = FontWeight.Normal,
            color = Color.White,
            // Fade-in pe text (fundalul e deja opac); ieșirea o face containerul.
            modifier = Modifier
                .alpha(alpha)
                .scale(logoScale)
        )
    }
}
