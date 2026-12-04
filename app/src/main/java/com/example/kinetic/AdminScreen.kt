package com.example.kinetic

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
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
    var searchQuery by remember { mutableStateOf("") }
    var editIndex by remember { mutableStateOf<Int?>(null) }
    var editName by remember { mutableStateOf("") }
    var editEmail by remember { mutableStateOf("") }

    // Căutare după nume sau email, fără diacritice (același comportament ca /users/search).
    fun normalize(s: String) = s.lowercase()
        .replace("ș", "s").replace("ş", "s")
        .replace("ț", "t").replace("ţ", "t")
        .replace("ă", "a").replace("â", "a").replace("î", "i")

    val filtered = users.withIndex().filter { (_, user) ->
        searchQuery.isBlank() ||
            normalize(user.first).contains(normalize(searchQuery)) ||
            normalize(user.second).contains(normalize(searchQuery))
    }

    // ── Dialog ștergere (cere confirmare înainte de a elimina utilizatorul) ──
    if (deleteIndex != null) {
        AlertDialog(
            onDismissRequest = { deleteIndex = null },
            title = { Text(strings.delete.ifBlank { "Ștergere" }) },
            text = { Text("Sigur ștergi acest utilizator?") },
            confirmButton = {
                TextButton(onClick = {
                    deleteIndex?.let { users.removeAt(it) }
                    deleteIndex = null
                }) { Text(strings.delete.ifBlank { "Șterge" }) }
            },
            dismissButton = {
                TextButton(onClick = { deleteIndex = null }) {
                    Text(strings.cancel.ifBlank { "Anulează" })
                }
            }
        )
    }

    // ── Dialog editare (butonul "Editează" chiar modifică utilizatorul) ──
    if (editIndex != null) {
        AlertDialog(
            onDismissRequest = { editIndex = null },
            title = { Text(strings.edit.ifBlank { "Editează" }) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = editName,
                        onValueChange = { editName = it },
                        label = { Text("Nume") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = editEmail,
                        onValueChange = { editEmail = it },
                        label = { Text("Email") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        editIndex?.let { index ->
                            users[index] = editName.trim() to editEmail.trim()
                            editIndex = null
                        }
                    },
                    // Validare: nu se poate salva un utilizator fără nume sau email.
                    enabled = editName.isNotBlank() && editEmail.isNotBlank()
                ) { Text(strings.save.ifBlank { "Salvează" }) }
            },
            dismissButton = {
                TextButton(onClick = { editIndex = null }) {
                    Text(strings.cancel.ifBlank { "Anulează" })
                }
            }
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
                Card(Modifier.weight(1f)) {
                    Column(Modifier.padding(12.dp)) {
                        Text("Utilizatori", fontWeight = FontWeight.SemiBold)
                        Text(users.size.toString(), style = MaterialTheme.typography.headlineSmall)
                    }
                }
                Card(Modifier.weight(1f)) {
                    Column(Modifier.padding(12.dp)) {
                        Text(
                            strings.workouts.ifBlank { "Antrenamente" },
                            fontWeight = FontWeight.SemiBold
                        )
                        Text("5", style = MaterialTheme.typography.headlineSmall)
                    }
                }
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text(strings.searchUsers.ifBlank { "Caută utilizator" }) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true
            )

            Text("Utilizatori", fontWeight = FontWeight.SemiBold)

            if (filtered.isEmpty()) {
                // Stare de listă goală: fără rezultate, nu o listă care pare blocată.
                Text(
                    if (searchQuery.isBlank()) "Niciun utilizator"
                    else "Niciun utilizator pentru \"$searchQuery\"",
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(filtered) { _, entry ->
                        val (index, user) = entry
                        Card {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(user.first, fontWeight = FontWeight.Medium)
                                    Text(user.second, style = MaterialTheme.typography.bodySmall)
                                }
                                Row {
                                    IconButton(onClick = {
                                        editIndex = index
                                        editName = user.first
                                        editEmail = user.second
                                    }) {
                                        Icon(
                                            Icons.Default.Edit,
                                            contentDescription = strings.edit.ifBlank { "Editează" }
                                        )
                                    }
                                    IconButton(onClick = { deleteIndex = index }) {
                                        Icon(
                                            Icons.Default.Delete,
                                            contentDescription = strings.delete.ifBlank { "Șterge" }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
