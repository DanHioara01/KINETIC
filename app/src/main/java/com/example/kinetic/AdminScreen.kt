package com.example.kinetic

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.kinetic.ui.components.InPageTopActions

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScreen(
    isDark: Boolean,
    strings: Strings,
    onBack: () -> Unit
) {
    val users = remember { mutableStateListOf(
        "Andrei Hioară" to "andrei@kinetic.app",
        "Maria Popescu" to "maria@kinetic.app",
        "Radu Ionescu" to "radu@kinetic.app"
    ) }
    var deleteIndex by remember { mutableStateOf<Int?>(null) }

    if (deleteIndex != null) {
        AlertDialog(
            onDismissRequest = { deleteIndex = null },
            title = { Text("Ștergere") },
            text = { Text("Sigur ștergi acest utilizator?") },
            confirmButton = {
                TextButton(onClick = {
                    deleteIndex?.let { users.removeAt(it) }
                    deleteIndex = null
                }) { Text("Șterge") }
            },
            dismissButton = { TextButton(onClick = { deleteIndex = null }) { Text("Anulează") } }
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
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Card(Modifier.weight(1f)) { Column(Modifier.padding(12.dp)) { Text("Utilizatori", fontWeight = FontWeight.SemiBold); Text(users.size.toString(), style = MaterialTheme.typography.headlineSmall) } }
                Card(Modifier.weight(1f)) { Column(Modifier.padding(12.dp)) { Text("Antrenamente", fontWeight = FontWeight.SemiBold); Text("5", style = MaterialTheme.typography.headlineSmall) } }
            }
            Text("Utilizatori", fontWeight = FontWeight.SemiBold)
            users.forEachIndexed { index, (name, email) ->
                Card {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                    ) {
                        Column {
                            Text(name, fontWeight = FontWeight.Medium)
                            Text(email, style = MaterialTheme.typography.bodySmall)
                        }
                        Row {
                            IconButton(onClick = { }) { Icon(Icons.Default.Edit, contentDescription = "Editează") }
                            IconButton(onClick = { deleteIndex = index }) { Icon(Icons.Default.Delete, contentDescription = "Șterge") }
                        }
                    }
                }
            }
        }
    }
}