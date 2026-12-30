package com.example.ninora.feature.medication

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
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ninora.core.components.AppTextField
import com.example.ninora.core.components.AppTopBar
import com.example.ninora.core.components.AppTopBarStyle
import com.example.ninora.core.components.PrimaryButton
import com.example.ninora.core.components.SecondaryButton

@Composable
fun AddMedicationScreen(
    onSave: (name: String, dosage: String, time: String, instructions: String) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    var name by remember { mutableStateOf("") }
    var dosage by remember { mutableStateOf("1 tablet") }
    var frequency by remember { mutableStateOf("Daily") }
    var timeText by remember { mutableStateOf("08:00 AM") }
    var instructions by remember { mutableStateOf("Take with or after food") }
    var error by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AppTopBar(
            title = "Add Medication",
            subtitle = "Set reminder schedule",
            style = AppTopBarStyle.LIGHT,
            onBackClick = onCancel
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AppTextField(
                value = name,
                onValueChange = { name = it; error = null },
                label = "Medicine Name",
                placeholder = "e.g., Morning Vitamin",
                errorMessage = error
            )
            AppTextField(
                value = dosage,
                onValueChange = { dosage = it },
                label = "Dosage"
            )
            Text("Frequency", style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Daily", "Twice Daily", "As Needed").forEach { freq ->
                    FilterChip(
                        selected = frequency == freq,
                        onClick = { frequency = freq },
                        label = { Text(freq) }
                    )
                }
            }
            AppTextField(
                value = timeText,
                onValueChange = { timeText = it },
                label = "Reminder Time (e.g., 08:00 AM)"
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("08:00 AM", "01:30 PM", "08:30 PM").forEach { preset ->
                    FilterChip(
                        selected = timeText == preset,
                        onClick = { timeText = preset },
                        label = { Text(preset) }
                    )
                }
            }
            AppTextField(
                value = instructions,
                onValueChange = { instructions = it },
                label = "Instructions",
                singleLine = false,
                maxLines = 3
            )
            Spacer(modifier = Modifier.height(6.dp))
            PrimaryButton(
                text = "Save Medication",
                onClick = {
                    if (name.isBlank()) {
                        error = "Please enter the medicine name."
                    } else {
                        onSave(name, "$dosage • $frequency", timeText, instructions)
                        onCancel()
                    }
                }
            )
            SecondaryButton(text = "Cancel", onClick = onCancel)
        }
    }
}
