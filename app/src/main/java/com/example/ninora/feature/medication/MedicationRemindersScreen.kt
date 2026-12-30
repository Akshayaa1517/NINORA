package com.example.ninora.feature.medication

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ninora.R
import com.example.ninora.core.components.AppTopBar
import com.example.ninora.core.components.ConfirmationDialog
import com.example.ninora.core.components.ElderlyFriendlyCard
import com.example.ninora.core.components.MedicationCard
import com.example.ninora.core.components.MedicationCardStatus
import com.example.ninora.core.components.SecondaryButton
import com.example.ninora.core.components.StatusBadge
import com.example.ninora.core.designsystem.NinoraRadii
import com.example.ninora.core.designsystem.NinoraTheme

@Composable
fun MedicationRemindersScreen(
    uiState: MedicationRemindersUiState,
    onEvent: (MedicationRemindersUiEvent) -> Unit,
    onBackClick: () -> Unit,
    onCallPhone: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    uiState.pendingConfirmMedication?.let { med ->
        ConfirmationDialog(
            title = "Confirm Medication",
            message = "Mark ${med.name} (${med.scheduledTime}) as taken?",
            confirmText = "Yes, Taken",
            onConfirm = { onEvent(MedicationRemindersUiEvent.ConfirmMarkTaken) },
            onDismiss = { onEvent(MedicationRemindersUiEvent.DismissConfirmDialog) }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AppTopBar(
            title = stringResource(R.string.medication_reminders),
            onBackClick = onBackClick
        )

        // Horizontal date strip matching Figma Screen 06
        Surface(color = MaterialTheme.colorScheme.surface) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                uiState.days.forEachIndexed { index, day ->
                    Surface(
                        modifier = Modifier
                            .clickable(role = Role.Tab) { onEvent(MedicationRemindersUiEvent.SelectDay(index)) },
                        shape = RoundedCornerShape(NinoraRadii.medium),
                        color = if (day.isSelected) MaterialTheme.colorScheme.primary else Color.Transparent
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = day.dayShort,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (day.isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = day.dayNumber,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (day.isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (uiState.feedbackBanner != null) {
                item {
                    StatusBadge(
                        text = uiState.feedbackBanner,
                        containerColor = NinoraTheme.colors.successContainer,
                        contentColor = NinoraTheme.colors.success
                    )
                }
            }

            items(uiState.completed, key = { "c_${it.id}" }) { med ->
                MedicationCard(
                    name = med.name,
                    dosage = med.dosage,
                    scheduledTime = med.scheduledTime,
                    instructions = med.instructions,
                    status = MedicationCardStatus.COMPLETED,
                    statusNote = med.lastTakenAtLabel?.let { "Confirmed taken at $it" }
                )
            }

            items(uiState.pending, key = { "p_${it.id}" }) { med ->
                MedicationCard(
                    name = med.name,
                    dosage = med.dosage,
                    scheduledTime = med.scheduledTime,
                    instructions = med.instructions,
                    status = MedicationCardStatus.PENDING,
                    onMarkTaken = { onEvent(MedicationRemindersUiEvent.RequestMarkTaken(med)) },
                    onSnooze = { onEvent(MedicationRemindersUiEvent.SnoozeMedication(med.id)) }
                )
            }

            items(uiState.upcoming, key = { "u_${it.id}" }) { med ->
                MedicationCard(
                    name = med.name,
                    dosage = med.dosage,
                    scheduledTime = med.scheduledTime,
                    instructions = med.instructions,
                    status = MedicationCardStatus.UPCOMING
                )
            }

            item {
                ElderlyFriendlyCard(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = "Caregiver Note",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = uiState.caregiverNote,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            item {
                SecondaryButton(
                    text = stringResource(R.string.need_help_call_caregiver),
                    leadingIcon = Icons.Rounded.Call,
                    onClick = {
                        uiState.primaryCaregiverContact?.phoneNumber?.let { onCallPhone(it) }
                    }
                )
            }
        }
    }
}
