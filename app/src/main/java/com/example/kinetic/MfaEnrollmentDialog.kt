package com.example.kinetic

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.kinetic.ui.theme.Ember
import com.example.kinetic.ui.theme.JetBrainsMono
import com.google.firebase.auth.TotpSecret
import kotlinx.coroutines.launch

private enum class MfaStep { INTRO, SETUP, DONE }

private class MfaTexts(
    val title: String,
    val intro: String,
    val benefits: List<String>,
    val enable: String,
    val skip: String,
    val setupTitle: String,
    val setupHint: String,
    val secretLabel: String,
    val copy: String,
    val codeLabel: String,
    val confirm: String,
    val cancel: String,
    val doneTitle: String,
    val doneBody: String,
    val done: String
)

private fun mfaTexts(language: String): MfaTexts =
    if (language.startsWith("ro", ignoreCase = true)) {
        MfaTexts(
            title = "Protejează-ți contul (MFA)",
            intro = "Adaugă un al doilea pas la autentificare: pe lângă parolă, aplicația va cere un cod de 6 cifre generat pe telefonul tău.",
            benefits = listOf(
                "Chiar dacă cineva află parola, nu poate intra în cont.",
                "Funcționează offline, cu Google Authenticator, Authy sau 1Password.",
                "Poți sări peste acest pas acum și să-l activezi mai târziu."
            ),
            enable = "Activează MFA",
            skip = "Sari peste",
            setupTitle = "Adaugă contul în aplicație",
            setupHint = "Deschide aplicația de autentificare (Google Authenticator, Authy, 1Password), alege „Adaugă cont” → „Introdu cheia manual” și lipește cheia de mai jos. Tip: TOTP, 6 cifre, 30 secunde.",
            secretLabel = "Cheie manuală (TOTP)",
            copy = "Copiază cheia",
            codeLabel = "Cod din aplicație (6 cifre)",
            confirm = "Confirmă",
            cancel = "Anulează",
            doneTitle = "MFA este activ",
            doneBody = "De acum, la fiecare autentificare vei introduce și codul din aplicația de autentificare.",
            done = "Continuă"
        )
    } else {
        MfaTexts(
            title = "Protect your account (MFA)",
            intro = "Add a second step to sign-in: besides your password, the app will ask for a 6-digit code generated on your phone.",
            benefits = listOf(
                "Even if someone learns your password, they cannot get in.",
                "Works offline with Google Authenticator, Authy or 1Password.",
                "You can skip this now and enable it later."
            ),
            enable = "Enable MFA",
            skip = "Skip",
            setupTitle = "Add the account to your app",
            setupHint = "Open your authenticator app (Google Authenticator, Authy, 1Password), choose “Add account” → “Enter a setup key” and paste the key below. Type: TOTP, 6 digits, 30 seconds.",
            secretLabel = "Manual key (TOTP)",
            copy = "Copy key",
            codeLabel = "Code from app (6 digits)",
            confirm = "Confirm",
            cancel = "Cancel",
            doneTitle = "MFA is on",
            doneBody = "From now on, every sign-in will also ask for the code from your authenticator app.",
            done = "Continue"
        )
    }

private fun formatSecret(secret: String): String = secret.chunked(4).joinToString(" ")

/**
 * Dialogul din Setări: arată starea MFA și permite activarea sau dezactivarea
 * oricând. Cei care au apăsat „Sari peste” la înregistrare ajung aici.
 */
@Composable
fun MfaSettingsDialog(
    language: String,
    enrolled: Boolean,
    onEnable: () -> Unit,
    onDismiss: () -> Unit,
    onEnrolledChanged: (Boolean) -> Unit
) {
    val ro = language.startsWith("ro", ignoreCase = true)
    val manager = remember { MfaManager() }
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    Dialog(
        onDismissRequest = { if (!busy) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
                .widthIn(max = 440.dp),
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text(
                    text = if (ro) "Autentificare în doi pași (MFA)"
                    else "Two-step verification (MFA)",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = if (ro) {
                        if (enrolled)
                            "MFA este activ. La fiecare autentificare vei introduce codul din aplicația de autentificare."
                        else
                            "MFA este dezactivat. Activează-l pentru ca parola singură să nu mai fie suficientă pentru intrarea în cont."
                    } else {
                        if (enrolled)
                            "MFA is on. Every sign-in asks for the code from your authenticator app."
                        else
                            "MFA is off. Turn it on so your password alone cannot get into the account."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                error?.let {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss, enabled = !busy) {
                        Text(
                            if (ro) "Închide" else "Close",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    if (busy) {
                        CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                    } else if (enrolled) {
                        TextButton(onClick = {
                            scope.launch {
                                busy = true
                                error = null
                                manager.disable()
                                    .onSuccess {
                                        onEnrolledChanged(false)
                                        onDismiss()
                                    }
                                    .onFailure { error = it.message }
                                busy = false
                            }
                        }) {
                            Text(
                                if (ro) "Dezactivează MFA" else "Disable MFA",
                                color = MaterialTheme.colorScheme.error,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else {
                        TextButton(onClick = onEnable) {
                            Text(
                                if (ro) "Activează MFA" else "Enable MFA",
                                color = Ember,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Pasul al doilea de la autentificare, pentru conturile cu MFA activ: cere codul
 * din aplicația de autentificare după ce parola a fost acceptată.
 */
@Composable
fun MfaSignInDialog(
    language: String,
    code: String,
    error: String?,
    onCodeChange: (String) -> Unit,
    onCancel: () -> Unit,
    onConfirm: () -> Unit
) {
    val ro = language.startsWith("ro", ignoreCase = true)
    Dialog(
        onDismissRequest = onCancel,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
                .widthIn(max = 420.dp),
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text(
                    text = if (ro) "Verificare în doi pași" else "Two-step verification",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = if (ro)
                        "Introdu codul de 6 cifre din aplicația de autentificare."
                    else
                        "Enter the 6-digit code from your authenticator app.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(16.dp))
                OutlinedTextField(
                    value = code,
                    onValueChange = { onCodeChange(it.filter { c -> c.isDigit() }.take(6)) },
                    label = {
                        Text(if (ro) "Cod (6 cifre)" else "Code (6 digits)")
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    modifier = Modifier.fillMaxWidth()
                )
                error?.let {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onCancel) {
                        Text(
                            if (ro) "Anulează" else "Cancel",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    TextButton(onClick = onConfirm, enabled = code.length == 6) {
                        Text(
                            if (ro) "Confirmă" else "Confirm",
                            color = Ember,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

/**
 * Pop-up-ul de MFA afișat după înregistrare, înainte de onboarding.
 * Are buton de skip: utilizatorul poate activa MFA mai târziu.
 */
@Composable
fun MfaEnrollmentDialog(
    language: String,
    showSkip: Boolean = true,
    onDismiss: () -> Unit
) {
    val t = remember(language) { mfaTexts(language) }
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    val manager = remember { MfaManager() }

    var step by remember { mutableStateOf(MfaStep.INTRO) }
    var secret by remember { mutableStateOf<TotpSecret?>(null) }
    var code by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }

    Dialog(
        // Se închide doar prin butoanele dialogului ("Sari peste" / "Continuă"),
        // ca pasul de securitate să fie conștient, nu accidental.
        onDismissRequest = {},
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false
        )
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
                .widthIn(max = 460.dp),
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp)
            ) {
                Text(
                    text = when (step) {
                        MfaStep.INTRO -> t.title
                        MfaStep.SETUP -> t.setupTitle
                        MfaStep.DONE -> t.doneTitle
                    },
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(12.dp))

                when (step) {
                    MfaStep.INTRO -> {
                        Text(
                            text = t.intro,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(12.dp))
                        t.benefits.forEach { line ->
                            Row(modifier = Modifier.padding(vertical = 3.dp)) {
                                Text("•  ", color = Ember, fontWeight = FontWeight.Bold)
                                Text(
                                    text = line,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        error?.let {
                            Spacer(Modifier.height(12.dp))
                            Text(
                                it,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        Spacer(Modifier.height(20.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(onClick = onDismiss) {
                                Text(
                                    // În setări nu are sens „Sari peste”: e o acțiune pornită
                                    // de utilizator, deci butonul devine „Anulează”.
                                    if (showSkip) t.skip else t.cancel,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            if (busy) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(22.dp),
                                    strokeWidth = 2.dp
                                )
                            } else {
                                TextButton(
                                    onClick = {
                                        scope.launch {
                                            busy = true
                                            error = null
                                            manager.beginEnrollment()
                                                .onSuccess {
                                                    secret = it
                                                    step = MfaStep.SETUP
                                                }
                                                .onFailure { error = it.message }
                                            busy = false
                                        }
                                    }
                                ) {
                                    Text(t.enable, color = Ember, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    MfaStep.SETUP -> {
                        Text(
                            text = t.setupHint,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        secret?.let { s ->
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = t.secretLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = formatSecret(s.sharedSecretKey),
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = JetBrainsMono
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            TextButton(onClick = {
                                clipboard.setText(AnnotatedString(s.sharedSecretKey))
                            }) {
                                Text(t.copy, color = Ember)
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = code,
                            onValueChange = { input ->
                                code = input.filter { it.isDigit() }.take(6)
                                error = null
                            },
                            label = { Text(t.codeLabel) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            modifier = Modifier.fillMaxWidth()
                        )
                        error?.let {
                            Spacer(Modifier.height(8.dp))
                            Text(
                                it,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        Spacer(Modifier.height(16.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(onClick = onDismiss) {
                                Text(t.cancel, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Spacer(Modifier.width(8.dp))
                            if (busy) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(22.dp),
                                    strokeWidth = 2.dp
                                )
                            } else {
                                TextButton(
                                    enabled = code.length == 6,
                                    onClick = {
                                        val s = secret ?: return@TextButton
                                        scope.launch {
                                            busy = true
                                            error = null
                                            manager.confirmEnrollment(s, code)
                                                .onSuccess { step = MfaStep.DONE }
                                                .onFailure { error = it.message }
                                            busy = false
                                        }
                                    }
                                ) {
                                    Text(t.confirm, color = Ember, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    MfaStep.DONE -> {
                        Text(
                            text = t.doneBody,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(20.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(onClick = onDismiss) {
                                Text(t.done, color = Ember, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
