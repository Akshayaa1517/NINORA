package com.example.ninora.feature.routine

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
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
import com.example.ninora.domain.model.RoutineItem

@Composable
fun ManageRoutineScreen(
    routines: List<RoutineItem>,
    onAddRoutine: (time: String, title: String, period: String, description: String) -> Unit,
    onDeleteRoutine: (String) -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showAdd by remember { mutableStateOf(false) }
    var time by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var period by remember { mutableStateOf("Morning") }

    if (showAdd) {
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("Add Routine Activity", style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    AppTextField(value = time, onValueChange = { time = it }, label = "Time (e.g., 10:00 AM)")
                    AppTextField(value = title, onValueChange = { title = it }, label = "Activity Title")
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Morning", "Afternoon", "Evening").forEach { p ->
                            FilterChip(selected = period == p, onClick = { period = p }, label = { Text(p) })
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (time.isNotBlank() && title.isNotBlank()) {
                            onAddRoutine(time, title, period, "Scheduled by caregiver")
                            time = ""; title = ""; showAdd = false
                        }
                    }
                ) { Text("Add") }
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
            title = "Manage Routine",
            subtitle = "Edit daily activities",
            style = AppTopBarStyle.LIGHT,
            onBackClick = onDone
        )

        SecondaryButton(
            text = "+ Add Activity",
            leadingIcon = Icons.Rounded.Add,
            onClick = { showAdd = true },
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(routines, key = { it.id }) { item ->
                ElderlyFriendlyCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${item.timeText} • ${item.period}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(item.title, style = MaterialTheme.typography.titleMedium)
                        }
                        IconButton(onClick = { onDeleteRoutine(item.id) }) {
                            Icon(
                                imageVector = Icons.Rounded.Delete,
                                contentDescription = "Delete ${item.title}",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }

        PrimaryButton(
            text = "Save Schedule",
            onClick = onDone,
            modifier = Modifier.padding(16.dp)
        )
    }
}
