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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.ContactPhone
import androidx.compose.material.icons.rounded.GroupAdd
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Label
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ninora.R
import com.example.ninora.core.components.ActivityCard
import com.example.ninora.core.components.AppTopBar
import com.example.ninora.core.components.ElderlyFriendlyCard
import com.example.ninora.core.components.SecondaryButton
import com.example.ninora.core.components.StatusBadge

@Composable
fun CaregiverDashboardScreen(
    uiState: CaregiverOpsUiState,
    unreadAlertsCount: Int,
    onOpenAddMedication: () -> Unit,
    onOpenManageRoutine: () -> Unit,
    onOpenEmergencySetup: () -> Unit,
    onOpenReports: () -> Unit,
    onOpenAddFamily: () -> Unit,
    onOpenMemorySearch: () -> Unit,
    onOpenRoutineNotification: () -> Unit,
    onOpenMedicationNotification: () -> Unit,
    onOpenLanguageAudio: () -> Unit,
    onOpenActivityLog: () -> Unit,
    onOpenManageTags: () -> Unit,
    onOpenLinkedAccounts: () -> Unit,
    onOpenHelpGuide: () -> Unit,
    onOpenBackupSync: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AppTopBar(
            title = stringResource(R.string.caregiver_hub_title),
            subtitle = "Manage care schedules, memories & alerts",
            onBackClick = onBackClick
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (uiState.feedbackBanner != null) {
                StatusBadge(
                    text = uiState.feedbackBanner,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.primary
                )
            }

            // Overview KPI strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CaregiverKpi("Routine", "${uiState.routineCompletionPercent}%", Modifier.weight(1f))
                CaregiverKpi("Medications", "${uiState.medications.size}", Modifier.weight(1f))
                CaregiverKpi("Alerts", "$unreadAlertsCount", Modifier.weight(1f))
            }

            Text("Daily Care Management", style = MaterialTheme.typography.titleSmall)
            ActivityCard(
                title = "Add Medication & Schedule",
                description = "Create gentle medication reminders and notes",
                icon = Icons.Rounded.Medication,
                onClick = onOpenAddMedication
            )
            ActivityCard(
                title = "Manage Daily Routine",
                description = "Add or remove morning, afternoon & evening steps",
                icon = Icons.Rounded.Schedule,
                onClick = onOpenManageRoutine
            )
            ActivityCard(
                title = "Emergency Contact Setup",
                description = "Set primary contact and trusted phone numbers",
                icon = Icons.Rounded.ContactPhone,
                onClick = onOpenEmergencySetup
            )
            ActivityCard(
                title = "Add Family Member & Memory",
                description = "Create caregiver-approved family book entries",
                icon = Icons.Rounded.GroupAdd,
                onClick = onOpenAddFamily
            )

            Text("Monitoring & Notifications", style = MaterialTheme.typography.titleSmall)
            ActivityCard(
                title = "Activity Log & Alerts",
                description = "View medication, routine & game history",
                icon = Icons.Rounded.History,
                badge = if (unreadAlertsCount > 0) "$unreadAlertsCount unread" else null,
                onClick = onOpenActivityLog
            )
            ActivityCard(
                title = "Cognitive Engagement Reports",
                description = "Non-medical summary charts & share report",
                icon = Icons.Rounded.Assessment,
                onClick = onOpenReports
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SecondaryButton(
                    text = "Med Alert View",
                    leadingIcon = Icons.Rounded.NotificationsActive,
                    onClick = onOpenMedicationNotification,
                    height = 48.dp,
                    modifier = Modifier.weight(1f)
                )
                SecondaryButton(
                    text = "Routine Alert",
                    leadingIcon = Icons.Rounded.NotificationsActive,
                    onClick = onOpenRoutineNotification,
                    height = 48.dp,
                    modifier = Modifier.weight(1f)
                )
            }

            Text("Memories, Sharing & Advanced Settings", style = MaterialTheme.typography.titleSmall)
            ActivityCard(
                title = "Memory Search & Exploration",
                description = "Filter approved family profiles & journal moments",
                icon = Icons.Rounded.Search,
                onClick = onOpenMemorySearch
            )
            ActivityCard(
                title = "Manage Memories & Photo Tags",
                description = "Edit tags, approve items, or remove entries",
                icon = Icons.Rounded.Label,
                onClick = onOpenManageTags
            )
            ActivityCard(
                title = "Linked Accounts & Sharing",
                description = "Invite codes & granular sharing controls",
                icon = Icons.Rounded.Link,
                onClick = onOpenLinkedAccounts
            )
            ActivityCard(
                title = "Language & Audio Settings",
                description = "English / தமிழ் voice speed & clarity",
                icon = Icons.Rounded.Language,
                onClick = onOpenLanguageAudio
            )
            ActivityCard(
                title = "Backup, Sync & Settings",
                description = "Local JSON backup, Firebase readiness & privacy",
                icon = Icons.Rounded.CloudSync,
                onClick = onOpenBackupSync
            )
            ActivityCard(
                title = "Help & Accessibility Guide",
                description = "Easy tips, spoken guide & safety disclaimers",
                icon = Icons.Rounded.HelpOutline,
                onClick = onOpenHelpGuide
            )

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun CaregiverKpi(label: String, value: String, modifier: Modifier = Modifier) {
    ElderlyFriendlyCard(modifier = modifier) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                value,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
