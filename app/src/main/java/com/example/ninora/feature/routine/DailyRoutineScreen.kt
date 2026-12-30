package com.example.ninora.feature.routine

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.ninora.core.components.AppTextField
import com.example.ninora.core.components.AppTopBar
import com.example.ninora.core.components.AppTopBarStyle
import com.example.ninora.core.components.EmptyState
import com.example.ninora.core.components.PrimaryButton
import com.example.ninora.core.components.RoutineCard
import com.example.ninora.core.designsystem.NinoraRadii

@Composable
fun DailyRoutineScreen(
    uiState: DailyRoutineUiState,
    onEvent: (DailyRoutineUiEvent) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (uiState.showAddDialog) {
        AlertDialog(
            onDismissRequest = { onEvent(DailyRoutineUiEvent.DismissAddDialog) },
            title = { Text("Add Routine Activity", style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    AppTextField(
                        value = uiState.newTime,
                        onValueChange = { onEvent(DailyRoutineUiEvent.NewTimeChanged(it)) },
                        label = "Time (e.g., 10:30 AM)"
                    )
                    AppTextField(
                        value = uiState.newTitle,
                        onValueChange = { onEvent(DailyRoutineUiEvent.NewTitleChanged(it)) },
                        label = "Activity Name"
                    )
                    AppTextField(
                        value = uiState.newDescription,
                        onValueChange = { onEvent(DailyRoutineUiEvent.NewDescriptionChanged(it)) },
                        label = "Short Note (optional)"
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf("Morning", "Afternoon", "Evening")) { period ->
                            FilterChip(
                                selected = uiState.newPeriod == period,
                                onClick = { onEvent(DailyRoutineUiEvent.NewPeriodChanged(period)) },
                                label = { Text(period) }
                            )
                        }
                    }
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
                TextButton(onClick = { onEvent(DailyRoutineUiEvent.SaveRoutine) }) {
                    Text("Save", style = MaterialTheme.typography.labelLarge)
                }
            },
            dismissButton = {
                TextButton(onClick = { onEvent(DailyRoutineUiEvent.DismissAddDialog) }) {
                    Text("Cancel", style = MaterialTheme.typography.labelLarge)
                }
            }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AppTopBar(
            title = "Daily Routine",
            style = AppTopBarStyle.LIGHT,
            onBackClick = onBackClick
        )

        // Progress summary matching Figma Screen 09
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Text(
                text = "${uiState.completedCount} of ${uiState.totalCount} Activities Completed (${uiState.progressPercent}%)",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { uiState.progressPercent / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(NinoraRadii.pill)),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.primaryContainer
            )
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(listOf("All", "Morning", "Afternoon", "Evening")) { period ->
                FilterChip(
                    selected = uiState.selectedPeriod == period,
                    onClick = { onEvent(DailyRoutineUiEvent.PeriodSelected(period)) },
                    label = { Text(period) }
                )
            }
        }

        if (uiState.filteredRoutines.isEmpty()) {
            EmptyState(
                title = "No routine items here",
                message = "Add a calm morning, afternoon, or evening activity.",
                icon = Icons.Rounded.Schedule,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(modifier = Modifier.weight(1f))
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(uiState.filteredRoutines, key = { it.id }) { item ->
                    RoutineCard(
                        timeText = "${item.timeText} • ${item.period}",
                        title = item.title,
                        subtitle = item.description,
                        isCompleted = item.isCompleted,
                        onMarkCompleted = { onEvent(DailyRoutineUiEvent.ToggleCompleted(item)) }
                    )
                }
            }
        }

        PrimaryButton(
            text = "+ Add Routine Activity",
            leadingIcon = Icons.Rounded.Add,
            onClick = { onEvent(DailyRoutineUiEvent.OpenAddDialog) },
            modifier = Modifier.padding(16.dp)
        )
    }
}
