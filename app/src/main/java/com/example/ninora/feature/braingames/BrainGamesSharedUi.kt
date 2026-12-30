package com.example.ninora.feature.braingames

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.ninora.core.components.AppTopBar
import com.example.ninora.core.components.AppTopBarStyle
import com.example.ninora.core.components.ConfirmationDialog
import com.example.ninora.core.components.SecondaryButton
import com.example.ninora.core.components.StatusBadge
import com.example.ninora.core.designsystem.NinoraTheme

@Composable
fun GameScaffoldTopBar(
    title: String,
    style: AppTopBarStyle = AppTopBarStyle.PURPLE,
    onBackClick: () -> Unit,
    onPauseClick: () -> Unit
) {
    AppTopBar(
        title = title,
        style = style,
        onBackClick = onBackClick,
        actions = {
            IconButton(onClick = onPauseClick) {
                Icon(
                    imageVector = Icons.Rounded.Pause,
                    contentDescription = "Pause game",
                    tint = if (style == AppTopBarStyle.PURPLE) Color.White else MaterialTheme.colorScheme.onSurface
                )
            }
        }
    )
}

@Composable
fun GameProgressRow(
    stepText: String,
    scoreText: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stepText,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        StatusBadge(
            text = scoreText,
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
fun HintAudioButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    SecondaryButton(
        text = text,
        leadingIcon = Icons.AutoMirrored.Rounded.VolumeUp,
        onClick = onClick,
        height = 48.dp,
        modifier = modifier
    )
}

@Composable
fun PositiveFeedbackBanner(
    message: String,
    isGentleRetry: Boolean = false,
    modifier: Modifier = Modifier
) {
    StatusBadge(
        text = message,
        containerColor = if (isGentleRetry) NinoraTheme.colors.warningContainer else NinoraTheme.colors.successContainer,
        contentColor = if (isGentleRetry) NinoraTheme.colors.warning else NinoraTheme.colors.success,
        modifier = modifier
    )
}

@Composable
fun PauseExitDialog(
    onResume: () -> Unit,
    onExit: () -> Unit
) {
    ConfirmationDialog(
        title = "Game Paused",
        message = "Take a rest whenever you like. There is no timer.",
        confirmText = "Resume",
        dismissText = "Exit to Hub",
        onConfirm = onResume,
        onDismiss = onExit
    )
}
