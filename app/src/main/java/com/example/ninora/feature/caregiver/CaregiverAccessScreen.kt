package com.example.ninora.feature.caregiver

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ninora.core.components.AccessibilitySettingsCard
import com.example.ninora.core.components.AppTextField
import com.example.ninora.core.components.AppTopBar
import com.example.ninora.core.components.ConfirmationDialog
import com.example.ninora.core.components.ElderlyFriendlyCard
import com.example.ninora.core.components.PrimaryButton
import com.example.ninora.core.components.SecondaryButton
import com.example.ninora.core.components.StatusBadge
import com.example.ninora.core.designsystem.NinoraTheme

@Composable
fun CaregiverAccessScreen(
    uiState: CaregiverAccessUiState,
    viewModel: CaregiverAccessViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val perms = uiState.permissions

    if (uiState.showInviteDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.setInviteDialogVisible(false) },
            title = { Text("Invite Secondary Caregiver", style = MaterialTheme.typography.titleLarge) },
            text = {
                AppTextField(
                    value = uiState.inviteInput,
                    onValueChange = viewModel::onInviteInputChanged,
                    label = "Email or Phone Number"
                )
            },
            confirmButton = {
                TextButton(onClick = viewModel::sendInvite) {
                    Text("Send Invite", style = MaterialTheme.typography.labelLarge)
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.setInviteDialogVisible(false) }) {
                    Text("Cancel", style = MaterialTheme.typography.labelLarge)
                }
            }
        )
    }

    if (uiState.showRevokeConfirm) {
        ConfirmationDialog(
            title = "Revoke Caregiver Access?",
            message = "This resets the linked caregiver permissions on this device. You can re-configure access at any time.",
            confirmText = "Revoke",
            onConfirm = viewModel::confirmRevoke,
            onDismiss = { viewModel.setRevokeDialogVisible(false) }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AppTopBar(
            title = "Caregiver Access & Links",
            onBackClick = onBackClick
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Authorized Family Members", style = MaterialTheme.typography.titleSmall)

            ElderlyFriendlyCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(perms.caregiverName, style = MaterialTheme.typography.titleMedium)
                        Text(
                            perms.caregiverRelation,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (perms.isVerified) {
                        StatusBadge(
                            text = "Verified & Linked",
                            containerColor = NinoraTheme.colors.successContainer,
                            contentColor = NinoraTheme.colors.success
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Rounded.Verified,
                            contentDescription = "Verified caregiver",
                            tint = NinoraTheme.colors.success
                        )
                    }
                }
            }

            if (uiState.statusBanner != null) {
                StatusBadge(
                    text = uiState.statusBanner,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.primary
                )
            }

            Text("Caregiver Permissions", style = MaterialTheme.typography.titleSmall)

            AccessibilitySettingsCard(
                title = "View Daily Routine & Activity Logs",
                subtitle = "Share completion updates with your caregiver",
                icon = Icons.Rounded.Schedule,
                checked = perms.canViewRoutineLogs,
                onCheckedChange = { checked -> viewModel.updatePermissions { it.copy(canViewRoutineLogs = checked) } }
            )
            AccessibilitySettingsCard(
                title = "Edit Medication Schedules",
                subtitle = "Allow caregiver to update reminder times",
                icon = Icons.Rounded.Medication,
                checked = perms.canEditMedications,
                onCheckedChange = { checked -> viewModel.updatePermissions { it.copy(canEditMedications = checked) } }
            )
            AccessibilitySettingsCard(
                title = "Add / Edit Family Memories",
                subtitle = "Approve photos and family descriptions",
                icon = Icons.Rounded.EditNote,
                checked = perms.canEditMemories,
                onCheckedChange = { checked -> viewModel.updatePermissions { it.copy(canEditMemories = checked) } }
            )
            AccessibilitySettingsCard(
                title = "Receive Missed Reminder Alerts",
                subtitle = "Optional gentle follow-up reminders",
                icon = Icons.Rounded.NotificationsActive,
                checked = perms.receiveMissedAlerts,
                onCheckedChange = { checked -> viewModel.updatePermissions { it.copy(receiveMissedAlerts = checked) } }
            )

            Spacer(modifier = Modifier.height(4.dp))
            PrimaryButton(
                text = "+ Invite Secondary Caregiver",
                leadingIcon = Icons.Rounded.PersonAdd,
                onClick = { viewModel.setInviteDialogVisible(true) }
            )
            SecondaryButton(
                text = "Revoke Caregiver Access",
                borderColor = MaterialTheme.colorScheme.error,
                contentColor = MaterialTheme.colorScheme.error,
                onClick = { viewModel.setRevokeDialogVisible(true) }
            )
        }
    }
}
