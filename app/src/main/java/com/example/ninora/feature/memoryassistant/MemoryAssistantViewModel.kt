package com.example.ninora.feature.memoryassistant

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ninora.data.ai.SpeechToTextService
import com.example.ninora.data.ai.TextToSpeechService
import com.example.ninora.domain.model.AssistantMessage
import com.example.ninora.domain.repository.PreferencesRepository
import com.example.ninora.domain.usecase.AskMemoryAssistantUseCase
import com.example.ninora.domain.usecase.SetLanguagePreferenceUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class MemoryAssistantViewModel @Inject constructor(
    private val askMemoryAssistantUseCase: AskMemoryAssistantUseCase,
    private val setLanguagePreferenceUseCase: SetLanguagePreferenceUseCase,
    private val preferencesRepository: PreferencesRepository,
    private val speechToTextService: SpeechToTextService,
    private val textToSpeechService: TextToSpeechService
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        MemoryAssistantUiState(
            messages = listOf(
                AssistantMessage(
                    id = "welcome",
                    text = "Hello! Ask me about your verified family memories, medication reminders, or today's schedule. I only answer from caregiver-approved information.",
                    isFromUser = false,
                    isVerified = true,
                    relatedTitle = "Verified Memory Assistant"
                )
            )
        )
    )
    val uiState: StateFlow<MemoryAssistantUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            preferencesRepository.preferences.collect { prefs ->
                _uiState.update { it.copy(languageCode = prefs.languageCode) }
            }
        }
    }

    fun onEvent(event: MemoryAssistantUiEvent) {
        when (event) {
            is MemoryAssistantUiEvent.InputChanged -> _uiState.update {
                it.copy(inputText = event.value, voiceError = null)
            }
            is MemoryAssistantUiEvent.SendQuestion -> sendQuestion(event.overrideText ?: _uiState.value.inputText)
            is MemoryAssistantUiEvent.LanguageChanged -> {
                viewModelScope.launch {
                    setLanguagePreferenceUseCase(event.languageCode)
                }
            }
            is MemoryAssistantUiEvent.ReadAloud -> {
                textToSpeechService.speak(event.text, _uiState.value.languageCode)
            }
            MemoryAssistantUiEvent.ToggleVoiceListening -> {
                if (_uiState.value.isListening) {
                    speechToTextService.stopListening()
                    _uiState.update { it.copy(isListening = false) }
                } else {
                    startVoiceCapture()
                }
            }
            MemoryAssistantUiEvent.OnMicPermissionGranted -> {
                _uiState.update { it.copy(needsMicPermission = false) }
                startVoiceCapture()
            }
            MemoryAssistantUiEvent.DismissMicPermissionDialog -> {
                _uiState.update { it.copy(needsMicPermission = false) }
            }
            MemoryAssistantUiEvent.ClearVoiceError -> _uiState.update { it.copy(voiceError = null) }
        }
    }

    private fun startVoiceCapture() {
        _uiState.update { it.copy(isListening = true, voiceError = null) }
        speechToTextService.startListening(
            languageCode = _uiState.value.languageCode,
            onResult = { spoken ->
                _uiState.update { it.copy(isListening = false, inputText = "") }
                sendQuestion(spoken)
            },
            onError = { message ->
                _uiState.update { it.copy(isListening = false, voiceError = message) }
            }
        )
    }

    private fun sendQuestion(rawText: String) {
        val question = rawText.trim()
        if (question.isEmpty()) return

        val userMsg = AssistantMessage(
            id = UUID.randomUUID().toString(),
            text = question,
            isFromUser = true
        )
        _uiState.update {
            it.copy(
                inputText = "",
                isThinking = true,
                messages = it.messages + userMsg
            )
        }

        viewModelScope.launch {
            val reply = askMemoryAssistantUseCase(question, _uiState.value.languageCode)
            _uiState.update {
                it.copy(
                    isThinking = false,
                    messages = it.messages + reply
                )
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        speechToTextService.stopListening()
        textToSpeechService.stop()
    }
}
