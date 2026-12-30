package com.example.ninora.feature.reports

import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ninora.core.components.AppTopBar
import com.example.ninora.core.components.AppTopBarStyle
import com.example.ninora.core.components.ElderlyFriendlyCard
import com.example.ninora.core.components.PrimaryButton
import com.example.ninora.core.components.SegmentedToggle

@Composable
fun EngagementReportsScreen(
    gamesPlayed: Int,
    averageScore: Int,
    routineCompletionPercent: Int,
    onShareReport: (String) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val barValues = remember(selectedTab, routineCompletionPercent, gamesPlayed) {
        val base = (routineCompletionPercent / 100f).coerceIn(0.25f, 1f)
        if (selectedTab == 0) listOf(0.5f, 0.7f, 0.65f, 0.85f, base, 0.75f, 0.9f)
        else listOf(0.6f, 0.75f, 0.8f, 0.72f, base, 0.88f, 0.82f)
    }
    val barColor = MaterialTheme.colorScheme.primary
    val trackColor = MaterialTheme.colorScheme.primaryContainer

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AppTopBar(
            title = "Activity Reports",
            subtitle = "Engagement tracking overview",
            style = AppTopBarStyle.LIGHT,
            onBackClick = onBackClick
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SegmentedToggle(
                options = listOf("Weekly", "Monthly", "Caregiver"),
                selectedIndex = selectedTab,
                onOptionSelected = { selectedTab = it }
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ReportKpi("Games Played", "$gamesPlayed", Modifier.weight(1f))
                ReportKpi("Avg Score", "$averageScore%", Modifier.weight(1f))
                ReportKpi("Routine", "$routineCompletionPercent%", Modifier.weight(1f))
            }

            ElderlyFriendlyCard {
                Text("Daily Activity Engagement", style = MaterialTheme.typography.titleSmall)
                Spacer(modifier = Modifier.height(12.dp))
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                ) {
                    val slotWidth = size.width / barValues.size
                    val barWidth = slotWidth * 0.56f
                    barValues.forEachIndexed { i, fraction ->
                        val left = i * slotWidth + (slotWidth - barWidth) / 2f
                        drawRoundRect(
                            color = trackColor,
                            topLeft = Offset(left, 0f),
                            size = Size(barWidth, size.height),
                            cornerRadius = CornerRadius(10f, 10f)
                        )
                        val barHeight = size.height * fraction
                        drawRoundRect(
                            color = barColor,
                            topLeft = Offset(left, size.height - barHeight),
                            size = Size(barWidth, barHeight),
                            cornerRadius = CornerRadius(10f, 10f)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    listOf("M", "T", "W", "T", "F", "S", "S").forEach { d ->
                        Text(d, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            ElderlyFriendlyCard(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)) {
                Text("Engagement Note", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "These metrics summarize activity engagement only. They are NOT a medical diagnosis or cognitive assessment.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            PrimaryButton(
                text = "Share Summary Report",
                leadingIcon = Icons.Rounded.Share,
                onClick = {
                    val summary = "NINORA Engagement Summary\n- Games Played: $gamesPlayed\n- Average Score: $averageScore%\n- Routine Completion: $routineCompletionPercent%\n(For engagement tracking only; not a medical diagnosis.)"
                    onShareReport(summary)
                }
            )
        }
    }
}

@Composable
private fun ReportKpi(label: String, value: String, modifier: Modifier = Modifier) {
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
