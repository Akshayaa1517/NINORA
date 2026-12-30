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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ninora.core.components.AppTopBarStyle
import com.example.ninora.core.components.ElderlyFriendlyCard
import com.example.ninora.core.components.PrimaryButton
import com.example.ninora.core.designsystem.NinoraRadii
import com.example.ninora.core.designsystem.NinoraTheme

private data class PuzzleTile(val correctPosition: Int, val emoji: String, val label: String)

@Composable
fun PicturePuzzleScreen(
    onHintClick: (String) -> Unit,
    onCompleted: (scorePercent: Int, completed: Int, total: Int) -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    // 2x2 Garden Scene Puzzle (tap two tiles to swap — super accessible, no tricky drag!)
    var tiles by remember {
        mutableStateOf(
            listOf(
                PuzzleTile(2, "🌼", "Flowers"),
                PuzzleTile(0, "☀️", "Sun"),
                PuzzleTile(3, "🏡", "Home"),
                PuzzleTile(1, "☁️", "Cloud")
            )
        )
    }
    var selectedIndex by remember { mutableStateOf<Int?>(null) }
    var feedback by remember { mutableStateOf<String?>(null) }
    var isRetry by remember { mutableStateOf(false) }
    var paused by remember { mutableStateOf(false) }

    if (paused) PauseExitDialog(onResume = { paused = false }, onExit = onExit)

    fun onTileTap(idx: Int) {
        val currentSelected = selectedIndex
        if (currentSelected == null) {
            selectedIndex = idx
        } else if (currentSelected == idx) {
            selectedIndex = null
        } else {
            val mutable = tiles.toMutableList()
            val temp = mutable[currentSelected]
            mutable[currentSelected] = mutable[idx]
            mutable[idx] = temp
            tiles = mutable
            selectedIndex = null
            feedback = null
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        GameScaffoldTopBar(
            title = "Picture Puzzle",
            style = AppTopBarStyle.LIGHT,
            onBackClick = { paused = true },
            onPauseClick = { paused = true }
        )
        GameProgressRow(stepText = "Puzzle 1 of 1 • Easy", scoreText = "Tap two tiles to swap")

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            ElderlyFriendlyCard(containerColor = MaterialTheme.colorScheme.primaryContainer) {
                Text(
                    text = "Arrange the scene: Top row (Sun, Cloud) • Bottom row (Flowers, Home)",
                    style = MaterialTheme.typography.titleSmall,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // 2x2 puzzle grid
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                listOf(0 to 1, 2 to 3).forEach { (leftIdx, rightIdx) ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        listOf(leftIdx, rightIdx).forEach { idx ->
                            val tile = tiles[idx]
                            val isSelected = selectedIndex == idx
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(142.dp)
                                    .clickable(role = Role.Button) { onTileTap(idx) },
                                shape = RoundedCornerShape(NinoraRadii.large),
                                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    width = if (isSelected) 3.dp else 1.5.dp,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else NinoraTheme.colors.border
                                ),
                                shadowElevation = 2.dp
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(tile.emoji, fontSize = 48.sp)
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = tile.label,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
                                        )
                                        Text(
                                            text = "Slot ${idx + 1}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (feedback != null) {
                PositiveFeedbackBanner(message = feedback!!, isGentleRetry = isRetry)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PrimaryButton(
                    text = "Check Puzzle",
                    modifier = Modifier.weight(1f),
                    onClick = {
                        val solved = tiles.map { it.correctPosition } == listOf(0, 1, 2, 3)
                        if (solved) {
                            feedback = "Beautiful scene! You completed the puzzle."
                            isRetry = false
                            onCompleted(100, 4, 4)
                        } else {
                            feedback = "Almost! Put Sun & Cloud on top, Flowers & Home below."
                            isRetry = true
                        }
                    }
                )
                HintAudioButton(
                    text = "Get Hint",
                    modifier = Modifier.weight(1f),
                    onClick = {
                        onHintClick("Put the Sun in the top left, Cloud in the top right, Flowers bottom left, and Home bottom right.")
                    }
                )
            }
        }
    }
}
