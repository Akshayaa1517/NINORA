package com.example.ninora.feature.braingames

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Coffee
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalFlorist
import androidx.compose.material.icons.rounded.Park
import androidx.compose.material.icons.rounded.WbSunny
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ninora.core.components.ElderlyFriendlyCard
import com.example.ninora.core.designsystem.NinoraRadii
import com.example.ninora.core.designsystem.NinoraTheme

private data class MatchCardItem(val id: String, val label: String, val icon: ImageVector)

@Composable
fun PictureMatchingScreen(
    onHintClick: (String) -> Unit,
    onCompleted: (scorePercent: Int, completed: Int, total: Int) -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rounds = remember {
        listOf(
            MatchCardItem("flower", "Flower", Icons.Rounded.LocalFlorist),
            MatchCardItem("cup", "Coffee Cup", Icons.Rounded.Coffee),
            MatchCardItem("sun", "Morning Sun", Icons.Rounded.WbSunny)
        )
    }
    val allChoices = remember {
        listOf(
            MatchCardItem("flower", "Flower", Icons.Rounded.LocalFlorist),
            MatchCardItem("cup", "Coffee Cup", Icons.Rounded.Coffee),
            MatchCardItem("park", "Garden Tree", Icons.Rounded.Park),
            MatchCardItem("home", "Home", Icons.Rounded.Home),
            MatchCardItem("sun", "Morning Sun", Icons.Rounded.WbSunny)
        )
    }

    var roundIndex by remember { mutableIntStateOf(0) }
    var firstTryCorrect by remember { mutableIntStateOf(0) }
    var missedThisRound by remember { mutableStateOf(false) }
    var feedback by remember { mutableStateOf<String?>(null) }
    var isRetry by remember { mutableStateOf(false) }
    var paused by remember { mutableStateOf(false) }

    val target = rounds[roundIndex]
    val choices = remember(roundIndex) {
        (listOf(target) + allChoices.filter { it.id != target.id }.take(3)).sortedBy { it.label }
    }

    if (paused) {
        PauseExitDialog(onResume = { paused = false }, onExit = onExit)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        GameScaffoldTopBar(
            title = "Picture Matching Game",
            onBackClick = { paused = true },
            onPauseClick = { paused = true }
        )
        GameProgressRow(
            stepText = "Match ${roundIndex + 1} of ${rounds.size} • Easy",
            scoreText = "Score: $firstTryCorrect / ${rounds.size}"
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            ElderlyFriendlyCard(containerColor = MaterialTheme.colorScheme.primaryContainer) {
                Text(
                    text = "Tap the card that matches this picture",
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Target card
            Surface(
                modifier = Modifier.size(144.dp),
                shape = RoundedCornerShape(NinoraRadii.large),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(2.5.dp, MaterialTheme.colorScheme.primary),
                shadowElevation = 2.dp
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = target.icon,
                        contentDescription = target.label,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(58.dp)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = target.label,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }

            if (feedback != null) {
                PositiveFeedbackBanner(message = feedback!!, isGentleRetry = isRetry)
            }

            // 2x2 accessible choice grid matching Figma Screen 13
            choices.chunked(2).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowItems.forEach { item ->
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(118.dp)
                                .clickable(role = Role.Button) {
                                    if (item.id == target.id) {
                                        val nextScore = if (!missedThisRound) firstTryCorrect + 1 else firstTryCorrect
                                        firstTryCorrect = nextScore
                                        feedback = "Wonderful match! That's the ${target.label}."
                                        isRetry = false
                                        if (roundIndex + 1 >= rounds.size) {
                                            val pct = (nextScore * 100) / rounds.size
                                            onCompleted(pct, rounds.size, rounds.size)
                                        } else {
                                            roundIndex += 1
                                            missedThisRound = false
                                        }
                                    } else {
                                        missedThisRound = true
                                        feedback = "Almost! Look for the ${target.label} picture."
                                        isRetry = true
                                    }
                                },
                            shape = RoundedCornerShape(NinoraRadii.large),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, NinoraTheme.colors.border),
                            shadowElevation = 1.dp
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = item.icon,
                                        contentDescription = item.label,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(item.label, style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }

            HintAudioButton(
                text = "Hear Voice Prompt",
                onClick = { onHintClick("Tap the matching picture of the ${target.label}. Take your time.") }
            )
            Text(
                text = "No timer • Relaxed gentle practice",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
