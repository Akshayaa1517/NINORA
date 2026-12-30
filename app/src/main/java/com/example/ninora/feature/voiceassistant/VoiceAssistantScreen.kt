package com.example.ninora.feature.voiceassistant

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.ninora.core.components.LanguageSelector
import com.example.ninora.core.designsystem.NinoraPurple
import com.example.ninora.core.designsystem.NinoraPurpleDark
import com.example.ninora.core.designsystem.NinoraPurpleDeep
import com.example.ninora.core.designsystem.NinoraRadii
import com.example.ninora.core.designsystem.NinoraTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VoiceAssistantScreen(
    uiState: VoiceAssistantUiState,
    onEvent: (VoiceAssistantUiEvent) -> Unit,
    onBackClick: () -> Unit,
    onOpenEmergency: () -> Unit,
    onOpenFamily: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) onEvent(VoiceAssistantUiEvent.OnMicPermissionGranted)
    }

    val reducedMotion = NinoraTheme.reducedMotion
    val pulseScale = if (uiState.isListening && !reducedMotion) {
        val transition = rememberInfiniteTransition(label = "voice_pulse")
        val anim by transition.animateFloat(
            initialValue = 1f,
            targetValue = 1.15f,
            animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
            label = "pulse_scale"
        )
        anim
    } else {
        1f
    }

    val quickCommands = if (uiState.languageCode == "ta") {
        listOf("என் மகள் யார்?", "அடுத்த மாத்திரை எப்போது?", "குடும்பத்தைக் காட்டு", "அவசர உதவி")
    } else {
        listOf("Who is my daughter?", "When is my next medicine?", "Show family photos", "Call emergency contact")
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(NinoraPurpleDeep, NinoraPurpleDark, NinoraPurple)
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar matching Figma Screen 11
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }
                Text(
                    text = "Voice Assistant - ${uiState.statusLabel}",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            LanguageSelector(
                selectedCode = uiState.languageCode,
                onSelect = { onEvent(VoiceAssistantUiEvent.LanguageChanged(it)) }
            )

            Spacer(modifier = Modifier.height(34.dp))

            // Glowing concentric microphone ring
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(210.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(204.dp)
                        .scale(pulseScale)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.08f))
                )
                Box(
                    modifier = Modifier
                        .size(156.dp)
                        .scale(pulseScale)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.14f))
                )
                Surface(
                    modifier = Modifier
                        .size(104.dp)
                        .clickable(role = Role.Button) {
                            val granted = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.RECORD_AUDIO
                            ) == PackageManager.PERMISSION_GRANTED
                            if (granted || uiState.isListening) {
                                onEvent(VoiceAssistantUiEvent.ToggleListening)
                            } else {
                                micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }
                        },
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.24f),
                    border = BorderStroke(2.dp, Color.White.copy(alpha = 0.65f))
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (uiState.isListening) Icons.Rounded.Stop else Icons.Rounded.Mic,
                            contentDescription = if (uiState.isListening) "Stop listening" else "Start listening",
                            tint = Color.White,
                            modifier = Modifier.size(48.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(26.dp))

            if (uiState.lastHeardText.isNotBlank()) {
                Text(
                    text = "YOU SAID",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.7f)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "\"${uiState.lastHeardText}\"",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(16.dp))
            }

            Text(
                text = "NINORA",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.7f)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(NinoraRadii.large),
                color = Color.White.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.24f))
            ) {
                Text(
                    text = uiState.assistantReply,
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(16.dp)
                )
            }

            if (uiState.errorText != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = uiState.errorText,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFFFD6A5),
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(22.dp))
            Text(
                text = "Quick Voice Commands",
                style = MaterialTheme.typography.labelMedium,
                color = Color.White.copy(alpha = 0.8f)
            )
            Spacer(modifier = Modifier.height(10.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                quickCommands.forEach { cmd ->
                    Surface(
                        modifier = Modifier.clickable(role = Role.Button) {
                            when (cmd) {
                                "Show family photos", "குடும்பத்தைக் காட்டு" -> onOpenFamily()
                                "Call emergency contact", "அவசர உதவி" -> onOpenEmergency()
                                else -> onEvent(VoiceAssistantUiEvent.QuickCommand(cmd))
                            }
                        },
                        shape = RoundedCornerShape(NinoraRadii.pill),
                        color = Color.White.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.3f))
                    ) {
                        Text(
                            text = cmd,
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .clickable(role = Role.Button) { onEvent(VoiceAssistantUiEvent.StopListening) },
                shape = RoundedCornerShape(NinoraRadii.medium),
                color = Color.White.copy(alpha = 0.22f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = if (uiState.isListening) "Stop Listening / Pause" else "Pause Voice Mode",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = Color.White
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
