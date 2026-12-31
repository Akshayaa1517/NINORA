package com.example.ninora.feature.settings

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ninora.R
import com.example.ninora.core.components.AccessibilitySettingsCard
import com.example.ninora.core.components.AppTopBar
import com.example.ninora.core.components.AppTopBarStyle
import com.example.ninora.core.components.GlassCard
import com.example.ninora.core.components.LanguageSelector
import com.example.ninora.core.components.PrimaryButton
import com.example.ninora.core.components.SecondaryButton
import com.example.ninora.data.ai.TextToSpeechService
import com.example.ninora.data.local.AudioSettings
import com.example.ninora.data.local.AudioSettingsStore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LanguageAudioSettingsViewModel @Inject constructor(
    private val audioSettingsStore: AudioSettingsStore,
    private val ttsService: TextToSpeechService
) : ViewModel() {

    val audioSettings: StateFlow<AudioSettings> = audioSettingsStore.settings.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AudioSettings()
    )

    fun updateSettings(transform: (AudioSettings) -> AudioSettings) {
        viewModelScope.launch {
            audioSettingsStore.save(transform(audioSettings.value))
        }
    }

    fun testVoice(languageCode: String) {
        val sample = if (languageCode == "ta") {
            "வணக்கம். நான் நினோரா. உங்கள் குரல் அமைப்புகள் தயாராக உள்ளன."
        } else {
            "Hello! I am Ninora. Your voice guidance speed and clarity are ready."
        }
        ttsService.speak(sample, languageCode, audioSettings.value.speechSpeed)
    }

    override fun onCleared() {
        ttsService.stop()
        super.onCleared()
    }
}

@Composable
fun LanguageAudioSettingsScreen(
    languageCode: String,
    audioSettings: AudioSettings,
    onLanguageChange: (String) -> Unit,
    onUpdateAudio: ((AudioSettings) -> AudioSettings) -> Unit,
    onTestVoice: () -> Unit,
    onOpenTamilInterface: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        MaterialTheme.colorScheme.background
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            AppTopBar(
                title = stringResource(R.string.language_audio_title),
                subtitle = "Customize voice speed, clarity, and language",
                style = AppTopBarStyle.LIGHT,
                onBackClick = onBackClick
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                GlassCard {
                    Text("Display & Voice Language", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(10.dp))
                    LanguageSelector(selectedCode = languageCode, onSelect = onLanguageChange)
                    Spacer(modifier = Modifier.height(12.dp))
                    SecondaryButton(
                        text = "Open Complete Tamil Interface (தமிழ்)",
                        leadingIcon = Icons.Rounded.Language,
                        onClick = onOpenTamilInterface,
                        height = 48.dp
                    )
                }

                AccessibilitySettingsCard(
                    title = "Voice Guidance",
                    subtitle = "Read important answers and reminders aloud",
                    icon = Icons.Rounded.RecordVoiceOver,
                    checked = audioSettings.voiceGuideEnabled,
                    onCheckedChange = { enabled -> onUpdateAudio { it.copy(voiceGuideEnabled = enabled) } }
                )

                GlassCard {
                    Text(
                        text = "Speech Speed: ${"%.2f".format(audioSettings.speechSpeed)}x",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Slider(
                        value = audioSettings.speechSpeed,
                        onValueChange = { speed -> onUpdateAudio { it.copy(speechSpeed = speed) } },
                        valueRange = 0.6f..1.3f
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Slower", style = MaterialTheme.typography.labelSmall)
                        Text("Normal", style = MaterialTheme.typography.labelSmall)
                        Text("Faster", style = MaterialTheme.typography.labelSmall)
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Reminder Volume Preference: ${(audioSettings.volumeLevel * 100).toInt()}%",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Slider(
                        value = audioSettings.volumeLevel,
                        onValueChange = { vol -> onUpdateAudio { it.copy(volumeLevel = vol) } },
                        valueRange = 0.2f..1.0f
                    )
                }

                GlassCard {
                    Text("Voice Tone Profile", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Female Calm", "Warm Neutral", "Clear Slow").forEach { accent ->
                            FilterChip(
                                selected = audioSettings.voiceAccent == accent,
                                onClick = { onUpdateAudio { it.copy(voiceAccent = accent) } },
                                label = { Text(accent) }
                            )
                        }
                    }
                }

                AccessibilitySettingsCard(
                    title = "Guided Tooltips",
                    subtitle = "Show helpful labels beside icons",
                    icon = Icons.Rounded.HelpOutline,
                    checked = audioSettings.guidedTooltipsEnabled,
                    onCheckedChange = { enabled -> onUpdateAudio { it.copy(guidedTooltipsEnabled = enabled) } }
                )

                PrimaryButton(
                    text = "Test Voice Output",
                    leadingIcon = Icons.AutoMirrored.Rounded.VolumeUp,
                    onClick = onTestVoice
                )
            }
        }
    }
}
