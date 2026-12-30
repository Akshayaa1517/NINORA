package com.example.ninora.feature.memoryassistant

import com.example.ninora.domain.model.AssistantMessage

data class MemoryAssistantUiState(
    val languageCode: String = "en",
    val inputText: String = "",
    val messages: List<AssistantMessage> = emptyList(),
    val isThinking: Boolean = false,
    val isListening: Boolean = false,
    val voiceError: String? = null,
    val needsMicPermission: Boolean = false
)

sealed interface MemoryAssistantUiEvent {
    data class InputChanged(val value: String) : MemoryAssistantUiEvent
    data class SendQuestion(val overrideText: String? = null) : MemoryAssistantUiEvent
    data class LanguageChanged(val languageCode: String) : MemoryAssistantUiEvent
    data class ReadAloud(val text: String) : MemoryAssistantUiEvent
    data object ToggleVoiceListening : MemoryAssistantUiEvent
    data object OnMicPermissionGranted : MemoryAssistantUiEvent
    data object DismissMicPermissionDialog : MemoryAssistantUiEvent
    data object ClearVoiceError : MemoryAssistantUiEvent
}
