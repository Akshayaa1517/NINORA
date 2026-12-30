package com.example.ninora.feature.notifications

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Snooze
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.ninora.R
import com.example.ninora.core.components.AppTopBar
import com.example.ninora.core.components.AppTopBarStyle
import com.example.ninora.core.components.ConfirmationDialog
import com.example.ninora.core.components.ElderlyFriendlyCard
import com.example.ninora.core.components.PermissionDialog
import com.example.ninora.core.components.PrimaryButton
import com.example.ninora.core.components.SecondaryButton
import com.example.ninora.core.components.StatusBadge
import com.example.ninora.core.constants.NinoraConstants
import com.example.ninora.core.designsystem.NinoraTheme
import com.example.ninora.domain.model.EmergencyContact
import com.example.ninora.domain.model.Medication
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MedicationNotificationScreen(
    pendingMedication: Medication?,
    primaryCaregiver: EmergencyContact?,
    feedbackBanner: String?,
    onMarkTakenNow: (medicationId: String, timeLabel: String) -> Unit,
    onSnooze: (title: String, channelId: String, minutes: Long) -> Unit,
    onCallCaregiver: (String) -> Unit,
    onOpenMedicationList: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showConfirm by remember { mutableStateOf(false) }
    var showPermissionDialog by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted && pendingMedication != null) {
            onSnooze(
                "Medication Reminder: ${pendingMedication.name}",
                NinoraConstants.NOTIFICATION_CHANNEL_MEDICATION,
                1L
            )
        }
    }

    val scheduleWithPermission: (Long) -> Unit = { mins ->
        val title = "Medication Reminder: ${pendingMedication?.name ?: "Medication"}"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (granted) onSnooze(title, NinoraConstants.NOTIFICATION_CHANNEL_MEDICATION, mins)
            else showPermissionDialog = true
        } else {
            onSnooze(title, NinoraConstants.NOTIFICATION_CHANNEL_MEDICATION, mins)
        }
    }

    if (showConfirm && pendingMedication != null) {
        ConfirmationDialog(
            title = "Confirm Taken",
            message = "Did you take ${pendingMedication.name} (${pendingMedication.dosage})?",
            confirmText = "Yes, Taken",
            onConfirm = {
                val label = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
                onMarkTakenNow(pendingMedication.id, label)
                showConfirm = false
            },
            onDismiss = { showConfirm = false }
        )
    }

    if (showPermissionDialog) {
        PermissionDialog(
            title = stringResource(R.string.notification_permission_title),
            explanation = stringResource(R.string.notification_permission_body),
            onGrant = {
                showPermissionDialog = false
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            },
            onDismiss = { showPermissionDialog = false }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AppTopBar(
            title = stringResource(R.string.medication_reminder_title),
            subtitle = "Clear, gentle medication alert",
            style = AppTopBarStyle.LIGHT,
            onBackClick = onBackClick
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(88.dp)
                    .clip(CircleShape)
                    .background(NinoraTheme.colors.warningContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Medication,
                    contentDescription = null,
                    tint = NinoraTheme.colors.warning,
                    modifier = Modifier.size(46.dp)
                )
            }

            if (feedbackBanner != null) {
                StatusBadge(
                    text = feedbackBanner,
                    containerColor = NinoraTheme.colors.successContainer,
                    contentColor = NinoraTheme.colors.success
                )
            }

            ElderlyFriendlyCard(
                containerColor = NinoraTheme.colors.warningContainer.copy(alpha = 0.6f),
                borderColor = NinoraTheme.colors.warning.copy(alpha = 0.45f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusBadge(
                        text = pendingMedication?.scheduledTime ?: "All caught up",
                        containerColor = NinoraTheme.colors.warning.copy(alpha = 0.16f),
                        contentColor = NinoraTheme.colors.warning
                    )
                    Text(
                        text = pendingMedication?.status?.name ?: "DONE",
                        style = MaterialTheme.typography.labelMedium,
                        color = NinoraTheme.colors.warning
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = pendingMedication?.name ?: "No Pending Medications",
                    style = MaterialTheme.typography.headlineSmall
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = pendingMedication?.let { "${it.dosage} • ${it.instructions}" }
                        ?: "You have no pending medication confirmations right now.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (!pendingMedication?.caregiverNote.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Caregiver Note: ${pendingMedication?.caregiverNote}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            if (pendingMedication != null) {
                PrimaryButton(
                    text = "I Have Taken This",
                    leadingIcon = Icons.Rounded.CheckCircle,
                    onClick = { showConfirm = true }
                )
                SecondaryButton(
                    text = "Snooze 15 Minutes",
                    leadingIcon = Icons.Rounded.Snooze,
                    onClick = { scheduleWithPermission(15L) }
                )
                SecondaryButton(
                    text = "Schedule Reminder (1 min)",
                    leadingIcon = Icons.Rounded.NotificationsActive,
                    onClick = { scheduleWithPermission(1L) }
                )
            }

            primaryCaregiver?.let { caregiver ->
                SecondaryButton(
                    text = "Call Caregiver (${caregiver.name})",
                    leadingIcon = Icons.Rounded.Call,
                    onClick = { onCallCaregiver(caregiver.phoneNumber) }
                )
            }

            SecondaryButton(
                text = "View All Medication Reminders",
                onClick = onOpenMedicationList
            )

            Text(
                text = stringResource(R.string.missed_activity_disclaimer),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}
