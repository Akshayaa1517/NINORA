package com.example.ninora.feature.activity

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.QuestionMark
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ninora.core.components.AccessibilitySettingsCard
import com.example.ninora.core.components.ActivityCard
import com.example.ninora.core.components.AppTopBar
import com.example.ninora.core.components.AppTopBarStyle
import com.example.ninora.core.components.AuroraBackground
import com.example.ninora.core.components.ElderlyFriendlyCard
import com.example.ninora.core.components.GameCard
import com.example.ninora.core.components.PrimaryButton
import com.example.ninora.core.components.StatusBadge
import com.example.ninora.domain.model.GameType

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ActivityRecommendationScreen(
    uiState: ActivityRecommendationUiState,
    onEvent: (ActivityRecommendationUiEvent) -> Unit,
    onStartGame: (GameType) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    AuroraBackground(modifier = modifier, variant = 2) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
        AppTopBar(
            title = "AI Activity Recommendations",
            subtitle = "Gentle brain games at your own pace",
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
            Text(
                text = "Your Favorite Interests",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                uiState.availableInterests.forEach { interest ->
                    FilterChip(
                        selected = uiState.selectedInterests.contains(interest),
                        onClick = { onEvent(ActivityRecommendationUiEvent.ToggleInterest(interest)) },
                        label = { Text(interest) }
                    )
                }
            }

            // TODAY'S TOP RECOMMENDATION card matching Figma Screen 10
            uiState.topRecommendation?.let { top ->
                ElderlyFriendlyCard(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                    borderColor = MaterialTheme.colorScheme.primary
                ) {
                    StatusBadge(
                        text = "TODAY'S TOP RECOMMENDATION",
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = top.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = top.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Difficulty: ${top.difficulty} • ${top.encouragement}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    PrimaryButton(
                        text = "START GAME",
                        leadingIcon = Icons.Rounded.Extension,
                        onClick = { onStartGame(mapTitleToGame(top.title)) }
                    )
                }
            }

            if (uiState.secondaryRecommendations.isNotEmpty()) {
                Text(
                    text = "Secondary Recommendations",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                uiState.secondaryRecommendations.forEach { item ->
                    val icon = when {
                        item.category.contains("Sorting", ignoreCase = true) -> Icons.Rounded.Category
                        item.category.contains("Order", ignoreCase = true) -> Icons.Rounded.Schedule
                        else -> Icons.Rounded.AutoAwesome
                    }
                    ActivityCard(
                        title = item.title,
                        description = "${item.description} (${item.difficulty})",
                        icon = icon,
                        badge = item.interestTag,
                        onClick = { onStartGame(mapTitleToGame(item.title)) }
                    )
                }
            }

            // All 5 Accessible Brain Games Hub (Screens 13–16 & 19)
            Text(
                text = "All Relaxing Brain Games",
                style = MaterialTheme.typography.titleMedium
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                GameCard(
                    title = "Picture Matching",
                    subtitle = "Match familiar icons",
                    difficulty = "Easy • No timer",
                    icon = Icons.Rounded.Extension,
                    onClick = { onStartGame(GameType.PICTURE_MATCHING) },
                    modifier = Modifier.weight(1f)
                )
                GameCard(
                    title = "Missing Object",
                    subtitle = "Spot what is gone",
                    difficulty = "Easy • Hints",
                    icon = Icons.Rounded.QuestionMark,
                    onClick = { onStartGame(GameType.MISSING_OBJECT) },
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                GameCard(
                    title = "Routine Ordering",
                    subtitle = "Morning to night",
                    difficulty = "Easy • Arrows",
                    icon = Icons.Rounded.Schedule,
                    onClick = { onStartGame(GameType.ROUTINE_ORDERING) },
                    modifier = Modifier.weight(1f)
                )
                GameCard(
                    title = "Categorization",
                    subtitle = "Fruits or Animals",
                    difficulty = "Easy • Sorting",
                    icon = Icons.Rounded.Category,
                    onClick = { onStartGame(GameType.OBJECT_CATEGORIZATION) },
                    modifier = Modifier.weight(1f)
                )
            }
            GameCard(
                title = "Picture Puzzle",
                subtitle = "2×2 gentle tap-to-swap garden scene",
                difficulty = "Easy • No timer",
                icon = Icons.Rounded.GridView,
                onClick = { onStartGame(GameType.PICTURE_PUZZLE) },
                modifier = Modifier.fillMaxWidth()
            )
            GameCard(
                title = "Personal Memory Quiz",
                subtitle = "Gentle quiz from your approved family & memories",
                difficulty = "Personalized • No timer",
                icon = Icons.Rounded.AutoAwesome,
                onClick = { onStartGame(GameType.MEMORY_QUIZ) },
                modifier = Modifier.fillMaxWidth()
            )

            AccessibilitySettingsCard(
                title = "Adjust Difficulty Automatically",
                subtitle = "Keep activities relaxed and comfortable (no forced timers)",
                icon = Icons.Rounded.Tune,
                checked = uiState.autoAdjustDifficulty,
                onCheckedChange = { onEvent(ActivityRecommendationUiEvent.AutoAdjustChanged(it)) }
            )

            Text(
                text = "Note: Games & scores are for engagement tracking only, not medical diagnosis or cognitive assessment.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        }
    }
}

fun mapTitleToGame(title: String): GameType = when {
    title.contains("Categor", ignoreCase = true) || title.contains("Sort", ignoreCase = true) ->
        GameType.OBJECT_CATEGORIZATION
    title.contains("Order", ignoreCase = true) || title.contains("Routine", ignoreCase = true) ->
        GameType.ROUTINE_ORDERING
    title.contains("Missing", ignoreCase = true) -> GameType.MISSING_OBJECT
    title.contains("Puzzle", ignoreCase = true) -> GameType.PICTURE_PUZZLE
    else -> GameType.PICTURE_MATCHING
}
