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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Schedule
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
import com.example.ninora.core.components.ElderlyFriendlyCard
import com.example.ninora.core.components.PermissionDialog
import com.example.ninora.core.components.PrimaryButton
import com.example.ninora.core.components.SecondaryButton
import com.example.ninora.core.components.StatusBadge
import com.example.ninora.core.constants.NinoraConstants
import com.example.ninora.core.designsystem.NinoraTheme
import com.example.ninora.domain.model.RoutineItem

@Composable
fun RoutineNotificationScreen(
    nextRoutine: RoutineItem?,
    feedbackBanner: String?,
    onCompleteNow: (String) -> Unit,
    onSnooze: (title: String, channelId: String, minutes: Long) -> Unit,
    onOpenFullRoutine: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showPermissionDialog by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted && nextRoutine != null) {
            onSnooze(
                "Routine Reminder: ${nextRoutine.title}",
                NinoraConstants.NOTIFICATION_CHANNEL_ROUTINE,
                1L
            )
        }
    }

    val requestAndSchedule: (Long) -> Unit = { mins ->
        val title = "Routine Reminder: ${nextRoutine?.title ?: "Daily Activity"}"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (granted) {
                onSnooze(title, NinoraConstants.NOTIFICATION_CHANNEL_ROUTINE, mins)
            } else {
                showPermissionDialog = true
            }
        } else {
            onSnooze(title, NinoraConstants.NOTIFICATION_CHANNEL_ROUTINE, mins)
        }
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
            title = stringResource(R.string.routine_reminder_title),
            subtitle = "Gentle daily activity check-in",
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
                    .size(84.dp)
                    .clip(CircleShape)
                    .background(NinoraTheme.colors.successContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.NotificationsActive,
                    contentDescription = null,
                    tint = NinoraTheme.colors.success,
                    modifier = Modifier.size(42.dp)
                )
            }

            if (feedbackBanner != null) {
                StatusBadge(
                    text = feedbackBanner,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.primary
                )
            }

            ElderlyFriendlyCard(
                containerColor = MaterialTheme.colorScheme.surface,
                borderColor = NinoraTheme.colors.success.copy(alpha = 0.4f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusBadge(
                        text = nextRoutine?.period ?: "Today",
                        containerColor = NinoraTheme.colors.successContainer,
                        contentColor = NinoraTheme.colors.success
                    )
                    Text(
                        text = nextRoutine?.timeText ?: "Anytime",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = nextRoutine?.title ?: "All daily activities completed!",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = nextRoutine?.description
                        ?: "Wonderful job staying engaged today. Take a calm break whenever you need.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (nextRoutine != null) {
                PrimaryButton(
                    text = "Mark Activity Completed",
                    leadingIcon = Icons.Rounded.CheckCircle,
                    onClick = { onCompleteNow(nextRoutine.id) }
                )
                SecondaryButton(
                    text = "Remind Me in 15 Minutes",
                    leadingIcon = Icons.Rounded.Snooze,
                    onClick = { requestAndSchedule(15L) }
                )
                SecondaryButton(
                    text = "Send Test Notification (1 min)",
                    leadingIcon = Icons.Rounded.NotificationsActive,
                    onClick = { requestAndSchedule(1L) }
                )
            }

            SecondaryButton(
                text = "Open Full Daily Routine",
                leadingIcon = Icons.Rounded.Schedule,
                onClick = onOpenFullRoutine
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
