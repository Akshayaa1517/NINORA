package com.example.ninora.feature.voiceassistant

data class VoiceAssistantUiState(
    val languageCode: String = "en",
    val isListening: Boolean = false,
    val lastHeardText: String = "",
    val assistantReply: String = "Tap the microphone or pick a quick voice command below.",
    val statusLabel: String = "Ready to Listen",
    val isVerifiedReply: Boolean = false,
    val errorText: String? = null
)

sealed interface VoiceAssistantUiEvent {
    data object ToggleListening : VoiceAssistantUiEvent
    data object StopListening : VoiceAssistantUiEvent
    data object OnMicPermissionGranted : VoiceAssistantUiEvent
    data class LanguageChanged(val languageCode: String) : VoiceAssistantUiEvent
    data class QuickCommand(val command: String) : VoiceAssistantUiEvent
}
