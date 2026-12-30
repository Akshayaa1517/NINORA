package com.example.ninora.feature.emergency

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ninora.core.components.AppTextField
import com.example.ninora.core.components.AppTopBar
import com.example.ninora.core.components.AppTopBarStyle
import com.example.ninora.core.components.ElderlyFriendlyCard
import com.example.ninora.core.components.PrimaryButton
import com.example.ninora.core.components.SecondaryButton
import com.example.ninora.core.components.StatusBadge
import com.example.ninora.core.designsystem.NinoraTheme
import com.example.ninora.domain.model.EmergencyContact

@Composable
fun EmergencyContactSetupScreen(
    contacts: List<EmergencyContact>,
    onAddContact: (name: String, relation: String, phone: String, isPrimary: Boolean) -> Unit,
    onSetPrimary: (String) -> Unit,
    onDeleteContact: (String) -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showAdd by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var relation by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }

    if (showAdd) {
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("Add Emergency Contact", style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    AppTextField(value = name, onValueChange = { name = it }, label = "Full Name")
                    AppTextField(value = relation, onValueChange = { relation = it }, label = "Relationship")
                    AppTextField(value = phone, onValueChange = { phone = it }, label = "Phone Number")
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (name.isNotBlank() && phone.isNotBlank()) {
                            onAddContact(name, relation.ifBlank { "Family" }, phone, contacts.isEmpty())
                            name = ""; relation = ""; phone = ""; showAdd = false
                        }
                    }
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showAdd = false }) { Text("Cancel") }
            }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AppTopBar(
            title = "Emergency Contacts",
            subtitle = "Manage emergency numbers and order",
            style = AppTopBarStyle.LIGHT,
            onBackClick = onDone
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                ElderlyFriendlyCard(
                    containerColor = NinoraTheme.colors.emergencyContainer,
                    borderColor = NinoraTheme.colors.emergency.copy(alpha = 0.25f)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.WarningAmber,
                            contentDescription = null,
                            tint = NinoraTheme.colors.emergency
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "The primary contact is dialed first by the 2-second Emergency Call button.",
                            style = MaterialTheme.typography.bodySmall,
                            color = NinoraTheme.colors.emergency
                        )
                    }
                }
            }

            items(contacts, key = { it.id }) { contact ->
                ElderlyFriendlyCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(contact.name, style = MaterialTheme.typography.titleMedium)
                                if (contact.isPrimary) {
                                    Spacer(modifier = Modifier.width(8.dp))
                                    StatusBadge(
                                        text = "Primary",
                                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                                        contentColor = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            Text(contact.relationship, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(contact.phoneNumber, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        }
                        if (!contact.isPrimary) {
                            IconButton(onClick = { onSetPrimary(contact.id) }) {
                                Icon(Icons.Rounded.Star, contentDescription = "Set as primary", tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                        IconButton(onClick = { onDeleteContact(contact.id) }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Delete contact", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }

            item {
                SecondaryButton(
                    text = "+ Add New Emergency Contact",
                    leadingIcon = Icons.Rounded.Add,
                    onClick = { showAdd = true }
                )
            }
        }

        PrimaryButton(
            text = "Save Contacts",
            onClick = onDone,
            modifier = Modifier.padding(16.dp)
        )
    }
}
