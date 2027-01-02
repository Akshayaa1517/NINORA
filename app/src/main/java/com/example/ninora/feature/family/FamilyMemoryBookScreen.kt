package com.example.ninora.feature.family

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.ninora.R
import com.example.ninora.core.components.AppTextField
import com.example.ninora.core.components.AppTopBar
import com.example.ninora.core.components.AuroraBackground
import com.example.ninora.core.components.EmptyState
import com.example.ninora.core.components.FamilyMemberCard
import com.example.ninora.core.components.PrimaryButton
import com.example.ninora.core.components.SearchTextField
import com.example.ninora.core.components.SecondaryButton

@Composable
fun FamilyMemoryBookScreen(
    uiState: FamilyMemoryBookUiState,
    onEvent: (FamilyMemoryBookUiEvent) -> Unit,
    onBackClick: () -> Unit,
    onCallPhone: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    uiState.selectedMember?.let { member ->
        AlertDialog(
            onDismissRequest = { onEvent(FamilyMemoryBookUiEvent.DismissMemberDetail) },
            title = { Text("${member.name} • ${member.relationship}", style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(member.description, style = MaterialTheme.typography.bodyLarge)
                    if (member.location.isNotBlank()) {
                        Text(
                            text = "Location: ${member.location}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (member.phoneNumber.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        SecondaryButton(
                            text = "Call ${member.name}",
                            leadingIcon = Icons.Rounded.Call,
                            onClick = { onCallPhone(member.phoneNumber) }
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { onEvent(FamilyMemoryBookUiEvent.DismissMemberDetail) }) {
                    Text("Close", style = MaterialTheme.typography.labelLarge)
                }
            }
        )
    }

    if (uiState.showAddDialog) {
        AlertDialog(
            onDismissRequest = { onEvent(FamilyMemoryBookUiEvent.DismissAddDialog) },
            title = { Text("Add Family Member", style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    AppTextField(
                        value = uiState.newName,
                        onValueChange = { onEvent(FamilyMemoryBookUiEvent.NewNameChanged(it)) },
                        label = "Full Name"
                    )
                    AppTextField(
                        value = uiState.newRelationship,
                        onValueChange = { onEvent(FamilyMemoryBookUiEvent.NewRelationshipChanged(it)) },
                        label = "Relationship (e.g., Daughter)"
                    )
                    AppTextField(
                        value = uiState.newPhone,
                        onValueChange = { onEvent(FamilyMemoryBookUiEvent.NewPhoneChanged(it)) },
                        label = "Phone Number (optional)"
                    )
                    AppTextField(
                        value = uiState.newDescription,
                        onValueChange = { onEvent(FamilyMemoryBookUiEvent.NewDescriptionChanged(it)) },
                        label = "Caregiver-Approved Description",
                        singleLine = false,
                        maxLines = 3
                    )
                    if (uiState.addError != null) {
                        Text(
                            text = uiState.addError,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { onEvent(FamilyMemoryBookUiEvent.SaveNewMember) }) {
                    Text("Save", style = MaterialTheme.typography.labelLarge)
                }
            },
            dismissButton = {
                TextButton(onClick = { onEvent(FamilyMemoryBookUiEvent.DismissAddDialog) }) {
                    Text("Cancel", style = MaterialTheme.typography.labelLarge)
                }
            }
        )
    }

    AuroraBackground(modifier = modifier, variant = 1) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
        AppTopBar(
            title = stringResource(R.string.family_memory_book),
            onBackClick = onBackClick
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            SearchTextField(
                query = uiState.searchQuery,
                onQueryChange = { onEvent(FamilyMemoryBookUiEvent.SearchChanged(it)) },
                placeholder = stringResource(R.string.search_family)
            )
        }

        if (uiState.members.isEmpty()) {
            EmptyState(
                title = "No matching family members",
                message = "Try a different search or add a new caregiver-approved member.",
                icon = Icons.Rounded.Groups,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(modifier = Modifier.weight(1f))
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(uiState.members, key = { it.id }) { member ->
                    FamilyMemberCard(
                        name = member.name,
                        relationship = member.relationship,
                        description = member.description,
                        photoUri = member.photoUri,
                        isCaregiverApproved = member.isCaregiverApproved,
                        onViewPhotos = { onEvent(FamilyMemoryBookUiEvent.SelectMember(member)) },
                        onCall = member.phoneNumber.takeIf { it.isNotBlank() }?.let { phone ->
                            { onCallPhone(phone) }
                        }
                    )
                }
            }
        }

        PrimaryButton(
            text = stringResource(R.string.add_family_member),
            leadingIcon = Icons.Rounded.Add,
            onClick = { onEvent(FamilyMemoryBookUiEvent.OpenAddDialog) },
            modifier = Modifier.padding(16.dp)
        )
      }
    }
}
