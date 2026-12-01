package com.example.kinetic

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import com.example.kinetic.ui.theme.*
import com.example.kinetic.ui.components.InPageTopActions

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactScreen(
    isDark: Boolean,
    strings: Strings,
    onBack: () -> Unit
) {
    val p = appPalette(isDark)
    var nume by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var mesaj by remember { mutableStateOf("") }
    var numeErr by remember { mutableStateOf<String?>(null) }
    var emailErr by remember { mutableStateOf<String?>(null) }
    var mesajErr by remember { mutableStateOf<String?>(null) }
    var showSuccess by remember { mutableStateOf(false) }

    fun validate(): Boolean {
        var ok = true
        if (nume.isBlank()) { numeErr = strings.contactNameRequired; ok = false } else numeErr = null
        if (!email.matches(Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$"))) { emailErr = strings.contactEmailInvalid; ok = false } else emailErr = null
        if (mesaj.length < 10) { mesajErr = strings.contactMessageMin; ok = false } else mesajErr = null
        return ok
    }

    if (showSuccess) {
        AlertDialog(
            onDismissRequest = { showSuccess = false },
            title = { Text(strings.contactMessageSent) },
            text = { Text(strings.contactThankYou) },
            confirmButton = { TextButton(onClick = { showSuccess = false }) { Text("OK") } }
        )
    }

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            InPageTopActions(onBack = onBack, horizontalPadding = 0.dp)
            Text(strings.contactInfo, fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold)
            Text("${strings.email}: contact@kinetic.app")
            Text("Telefon: +373 69 000 000")
            Text("Adresă: Cahul, Moldova")
            HorizontalDivider()
            Text(strings.contactSendMessage, fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold)
            OutlinedTextField(value = nume, onValueChange = { nume = it }, label = { Text(strings.contactName) }, isError = numeErr != null, modifier = Modifier.fillMaxWidth())
            numeErr?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text(strings.email) }, isError = emailErr != null, modifier = Modifier.fillMaxWidth(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email))
            emailErr?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            OutlinedTextField(value = mesaj, onValueChange = { mesaj = it }, label = { Text(strings.contactMessage) }, isError = mesajErr != null, modifier = Modifier.fillMaxWidth(), minLines = 3)
            mesajErr?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            Button(onClick = { if (validate()) showSuccess = true }, modifier = Modifier.fillMaxWidth()) {
                Text(strings.contactSend)
            }
        }
    }
}