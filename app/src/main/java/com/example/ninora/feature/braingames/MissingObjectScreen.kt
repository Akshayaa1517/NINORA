package com.example.ninora.feature.braingames

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Coffee
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.QuestionMark
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.Watch
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ninora.core.components.ElderlyFriendlyCard
import com.example.ninora.core.components.PrimaryButton
import com.example.ninora.core.designsystem.NinoraRadii
import com.example.ninora.core.designsystem.NinoraTheme

private data class TableItem(val id: String, val label: String, val icon: ImageVector, val clue: String)

@Composable
fun MissingObjectScreen(
    onHintClick: (String) -> Unit,
    onCompleted: (scorePercent: Int, completed: Int, total: Int) -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val allItems = remember {
        listOf(
            TableItem("cup", "Cup", Icons.Rounded.Coffee, "You drink warm tea or coffee from this."),
            TableItem("watch", "Watch", Icons.Rounded.Watch, "You wear this on your wrist to tell time."),
            TableItem("keys", "Keys", Icons.Rounded.Key, "You use these to lock and unlock the door."),
            TableItem("glasses", "Glasses", Icons.Rounded.Visibility, "You wear these to help you read clearly.")
        )
    }

    val missingTargets = remember { listOf("glasses", "watch") }
    var roundIndex by remember { mutableIntStateOf(0) }
    var firstTryCorrect by remember { mutableIntStateOf(0) }
    var missed by remember { mutableStateOf(false) }
    var feedback by remember { mutableStateOf<String?>(null) }
    var isRetry by remember { mutableStateOf(false) }
    var paused by remember { mutableStateOf(false) }

    val missingId = missingTargets[roundIndex]
    val missingItem = allItems.first { it.id == missingId }

    if (paused) PauseExitDialog(onResume = { paused = false }, onExit = onExit)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        GameScaffoldTopBar(
            title = "Find the Missing Object",
            onBackClick = { paused = true },
            onPauseClick = { paused = true }
        )
        GameProgressRow(
            stepText = "Round ${roundIndex + 1} of ${missingTargets.size} • Easy",
            scoreText = "Found: $firstTryCorrect / ${missingTargets.size}"
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "What is missing from the table?",
                style = MaterialTheme.typography.titleMedium
            )

            // Full row of 4 objects
            ElderlyFriendlyCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    allItems.forEach { item ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.label,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(34.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(item.label, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }

            // Second row with missing slot (?)
            ElderlyFriendlyCard(
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    allItems.forEach { item ->
                        if (item.id == missingId) {
                            Surface(
                                modifier = Modifier.size(48.dp),
                                shape = RoundedCornerShape(NinoraRadii.small),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.QuestionMark,
                                        contentDescription = "Missing object",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        } else {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = item.label,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(32.dp)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(item.label, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }

            if (feedback != null) {
                PositiveFeedbackBanner(message = feedback!!, isGentleRetry = isRetry)
            }

            // Large 2x2 answer buttons matching Figma Screen 14
            allItems.chunked(2).forEach { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    pair.forEach { option ->
                        PrimaryButton(
                            text = option.label,
                            containerColor = MaterialTheme.colorScheme.surface,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                if (option.id == missingId) {
                                    val nextScore = if (!missed) firstTryCorrect + 1 else firstTryCorrect
                                    firstTryCorrect = nextScore
                                    feedback = "Well spotted! ${missingItem.label} was missing."
                                    isRetry = false
                                    if (roundIndex + 1 >= missingTargets.size) {
                                        onCompleted((nextScore * 100) / missingTargets.size, missingTargets.size, missingTargets.size)
                                    } else {
                                        roundIndex += 1
                                        missed = false
                                    }
                                } else {
                                    missed = true
                                    feedback = "Try again! Compare both rows gently."
                                    isRetry = true
                                }
                            }
                        )
                    }
                }
            }

            HintAudioButton(
                text = "Hear Clue",
                onClick = { onHintClick(missingItem.clue) }
            )
            Text(
                text = "Hint: ${missingItem.clue}",
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = NinoraTheme.colors.info
            )
        }
    }
}
