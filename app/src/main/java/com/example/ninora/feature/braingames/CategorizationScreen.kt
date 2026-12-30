package com.example.ninora.feature.braingames

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ninora.core.components.ElderlyFriendlyCard
import com.example.ninora.core.components.PrimaryButton
import com.example.ninora.core.designsystem.NinoraRadii
import com.example.ninora.core.designsystem.NinoraTheme

private data class SortObject(val emoji: String, val name: String, val bucket: String)

@Composable
fun CategorizationScreen(
    onHintClick: (String) -> Unit,
    onCompleted: (scorePercent: Int, completed: Int, total: Int) -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val objects = remember {
        listOf(
            SortObject("🍎", "Apple", "FRUITS"),
            SortObject("🐶", "Dog", "ANIMALS"),
            SortObject("🍌", "Banana", "FRUITS"),
            SortObject("🐱", "Cat", "ANIMALS")
        )
    }

    var index by remember { mutableIntStateOf(0) }
    var firstTryCorrect by remember { mutableIntStateOf(0) }
    var missed by remember { mutableStateOf(false) }
    var feedback by remember { mutableStateOf<String?>(null) }
    var isRetry by remember { mutableStateOf(false) }
    var paused by remember { mutableStateOf(false) }

    val current = objects[index]

    if (paused) PauseExitDialog(onResume = { paused = false }, onExit = onExit)

    fun chooseBucket(bucket: String) {
        if (bucket == current.bucket) {
            val nextScore = if (!missed) firstTryCorrect + 1 else firstTryCorrect
            firstTryCorrect = nextScore
            feedback = "Nice! ${current.name} belongs in ${bucket.lowercase().replaceFirstChar { it.uppercase() }}."
            isRetry = false
            if (index + 1 >= objects.size) {
                onCompleted((nextScore * 100) / objects.size, objects.size, objects.size)
            } else {
                index += 1
                missed = false
            }
        } else {
            missed = true
            feedback = "Try the other basket! Is ${current.name} something we eat or a living pet?"
            isRetry = true
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        GameScaffoldTopBar(
            title = "Object Categorization",
            onBackClick = { paused = true },
            onPauseClick = { paused = true }
        )
        GameProgressRow(
            stepText = "Item ${index + 1} of ${objects.size}",
            scoreText = "Sorted: $firstTryCorrect / ${objects.size}"
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Sort into FRUITS or ANIMALS",
                style = MaterialTheme.typography.titleMedium
            )

            // Large central object card matching Figma Screen 16
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp),
                shape = RoundedCornerShape(NinoraRadii.large),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                shadowElevation = 2.dp
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(text = current.emoji, fontSize = 58.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = current.name,
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }

            if (feedback != null) {
                PositiveFeedbackBanner(message = feedback!!, isGentleRetry = isRetry)
            }

            // Side-by-side category baskets
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ElderlyFriendlyCard(
                    modifier = Modifier.weight(1f),
                    containerColor = NinoraTheme.colors.successContainer,
                    borderColor = NinoraTheme.colors.success.copy(alpha = 0.4f),
                    onClick = { chooseBucket("FRUITS") }
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("🍎 🍌 🍊", fontSize = 26.sp)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("FRUITS", style = MaterialTheme.typography.titleSmall, color = NinoraTheme.colors.success)
                    }
                }
                ElderlyFriendlyCard(
                    modifier = Modifier.weight(1f),
                    containerColor = NinoraTheme.colors.infoContainer,
                    borderColor = NinoraTheme.colors.info.copy(alpha = 0.4f),
                    onClick = { chooseBucket("ANIMALS") }
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("🐶 🐱 🐮", fontSize = 26.sp)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("ANIMALS", style = MaterialTheme.typography.titleSmall, color = NinoraTheme.colors.info)
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PrimaryButton(
                    text = "Put in Fruits",
                    onClick = { chooseBucket("FRUITS") },
                    modifier = Modifier.weight(1f)
                )
                PrimaryButton(
                    text = "Put in Animals",
                    onClick = { chooseBucket("ANIMALS") },
                    modifier = Modifier.weight(1f)
                )
            }

            HintAudioButton(
                text = "Hear Hint",
                onClick = { onHintClick("Where does ${current.name} belong? Fruits or Animals?") }
            )
        }
    }
}
