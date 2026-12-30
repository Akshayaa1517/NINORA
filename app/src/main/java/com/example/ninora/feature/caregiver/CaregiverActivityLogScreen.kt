package com.example.ninora.feature.caregiver

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.ninora.R
import com.example.ninora.core.components.AppTopBar
import com.example.ninora.core.components.AppTopBarStyle
import com.example.ninora.core.components.ElderlyFriendlyCard
import com.example.ninora.core.components.EmptyState
import com.example.ninora.core.components.StatusBadge
import com.example.ninora.core.designsystem.NinoraTheme
import com.example.ninora.domain.model.AppNotification
import com.example.ninora.domain.model.NotificationCategory
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun CaregiverActivityLogScreen(
    activityLogs: List<ActivityLogEntry>,
    notifications: List<AppNotification>,
    onMarkNotificationRead: (String) -> Unit,
    onMarkAllRead: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedFilter by remember { mutableStateOf("All") }
    val fmt = remember { SimpleDateFormat("MMM d, hh:mm a", Locale.getDefault()) }

    val filteredNotifications = remember(notifications, selectedFilter) {
        when (selectedFilter) {
            "Unread" -> notifications.filter { !it.isRead }
            "Medication" -> notifications.filter { it.category == NotificationCategory.MEDICATION }
            "Routine" -> notifications.filter { it.category == NotificationCategory.ROUTINE }
            else -> notifications
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AppTopBar(
            title = stringResource(R.string.activity_log_title),
            subtitle = "Recent reminders, alerts & activity history",
            style = AppTopBarStyle.LIGHT,
            onBackClick = onBackClick,
            actions = {
                if (notifications.any { !it.isRead }) {
                    TextButton(onClick = onMarkAllRead) {
                        Icon(Icons.Rounded.DoneAll, contentDescription = "Mark all read")
                    }
                }
            }
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(listOf("All", "Unread", "Medication", "Routine")) { tab ->
                FilterChip(
                    selected = selectedFilter == tab,
                    onClick = { selectedFilter = tab },
                    label = { Text(tab) }
                )
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Text("Caregiver & Reminder Alerts", style = MaterialTheme.typography.titleSmall)
            }
            if (filteredNotifications.isEmpty()) {
                item {
                    EmptyState(
                        title = "No alerts here",
                        message = "You're all caught up on reminders and updates.",
                        icon = Icons.Rounded.Notifications
                    )
                }
            } else {
                items(filteredNotifications, key = { it.id }) { alert ->
                    val badgeColor = when (alert.category) {
                        NotificationCategory.MEDICATION -> NinoraTheme.colors.warningContainer to NinoraTheme.colors.warning
                        NotificationCategory.ROUTINE -> NinoraTheme.colors.successContainer to NinoraTheme.colors.success
                        else -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.primary
                    }
                    ElderlyFriendlyCard(
                        borderColor = if (!alert.isRead) MaterialTheme.colorScheme.primary else NinoraTheme.colors.border,
                        onClick = { if (!alert.isRead) onMarkNotificationRead(alert.id) }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatusBadge(
                                text = alert.category.name.lowercase().replaceFirstChar { it.uppercase() },
                                containerColor = badgeColor.first,
                                contentColor = badgeColor.second
                            )
                            Text(
                                text = fmt.format(Date(alert.timestampMillis)),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(alert.title, style = MaterialTheme.typography.titleMedium)
                        Text(
                            alert.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (!alert.isRead) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "Tap to mark as read",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(6.dp))
                Text("Recorded Activity Timeline", style = MaterialTheme.typography.titleSmall)
            }

            if (activityLogs.isEmpty()) {
                item {
                    EmptyState(
                        title = "No logged activity yet",
                        message = "Medication confirmations, routine completions, and brain game sessions appear here.",
                        icon = Icons.Rounded.History
                    )
                }
            } else {
                items(activityLogs, key = { it.id }) { entry ->
                    ElderlyFriendlyCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = when {
                                    entry.title.contains("Medication", true) -> Icons.Rounded.Medication
                                    entry.title.contains("Routine", true) -> Icons.Rounded.Schedule
                                    else -> Icons.Rounded.History
                                },
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.padding(horizontal = 6.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(entry.title, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    entry.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                entry.timeLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    text = stringResource(R.string.missed_activity_disclaimer),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
        }
    }
}
