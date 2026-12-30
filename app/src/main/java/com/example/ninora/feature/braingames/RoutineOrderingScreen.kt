package com.example.ninora.feature.braingames

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ninora.core.components.ElderlyFriendlyCard
import com.example.ninora.core.components.PrimaryButton

private data class OrderStep(val id: Int, val timeText: String, val label: String)

@Composable
fun RoutineOrderingScreen(
    onHintClick: (String) -> Unit,
    onCompleted: (scorePercent: Int, completed: Int, total: Int) -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    var items by remember {
        mutableStateOf(
            listOf(
                OrderStep(3, "1:00 PM", "Lunch"),
                OrderStep(1, "7:00 AM", "Wake Up"),
                OrderStep(4, "9:00 PM", "Sleep"),
                OrderStep(2, "8:00 AM", "Breakfast")
            )
        )
    }
    var feedback by remember { mutableStateOf<String?>(null) }
    var isRetry by remember { mutableStateOf(false) }
    var paused by remember { mutableStateOf(false) }

    if (paused) PauseExitDialog(onResume = { paused = false }, onExit = onExit)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        GameScaffoldTopBar(
            title = "Daily Routine Ordering",
            onBackClick = { paused = true },
            onPauseClick = { paused = true }
        )
        GameProgressRow(stepText = "Arrange morning to night", scoreText = "Easy • No Timer")

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Use the arrows to move activities in order from morning to night.",
                style = MaterialTheme.typography.bodyLarge
            )

            items.forEachIndexed { index, step ->
                ElderlyFriendlyCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${index + 1}",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(step.timeText, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                            Text(step.label, style = MaterialTheme.typography.titleMedium)
                        }
                        IconButton(
                            enabled = index > 0,
                            onClick = {
                                val mutable = items.toMutableList()
                                val temp = mutable[index - 1]
                                mutable[index - 1] = mutable[index]
                                mutable[index] = temp
                                items = mutable
                                feedback = null
                            }
                        ) {
                            Icon(Icons.Rounded.KeyboardArrowUp, contentDescription = "Move up")
                        }
                        IconButton(
                            enabled = index < items.lastIndex,
                            onClick = {
                                val mutable = items.toMutableList()
                                val temp = mutable[index + 1]
                                mutable[index + 1] = mutable[index]
                                mutable[index] = temp
                                items = mutable
                                feedback = null
                            }
                        ) {
                            Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Move down")
                        }
                    }
                }
            }

            if (feedback != null) {
                PositiveFeedbackBanner(message = feedback!!, isGentleRetry = isRetry)
            }

            PrimaryButton(
                text = "Check Order",
                onClick = {
                    val isOrdered = items.map { it.id } == listOf(1, 2, 3, 4)
                    if (isOrdered) {
                        feedback = "Wonderful! Everything is in morning-to-night order."
                        isRetry = false
                        onCompleted(100, 4, 4)
                    } else {
                        feedback = "Almost there! Start with Wake Up (7:00 AM) and end with Sleep (9:00 PM)."
                        isRetry = true
                    }
                }
            )

            HintAudioButton(
                text = "Hear Hint",
                onClick = { onHintClick("Start with Wake Up at 7 AM, then Breakfast at 8 AM, Lunch at 1 PM, and Sleep at 9 PM.") }
            )
        }
    }
}
