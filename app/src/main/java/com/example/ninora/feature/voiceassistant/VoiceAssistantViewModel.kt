package com.example.ninora.feature.voiceassistant

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ninora.data.ai.SpeechToTextService
import com.example.ninora.data.ai.TextToSpeechService
import com.example.ninora.domain.repository.PreferencesRepository
import com.example.ninora.domain.usecase.AskMemoryAssistantUseCase
import com.example.ninora.domain.usecase.SetLanguagePreferenceUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class VoiceAssistantViewModel @Inject constructor(
    private val askMemoryAssistantUseCase: AskMemoryAssistantUseCase,
    private val setLanguagePreferenceUseCase: SetLanguagePreferenceUseCase,
    private val preferencesRepository: PreferencesRepository,
    private val speechToTextService: SpeechToTextService,
    private val textToSpeechService: TextToSpeechService
) : ViewModel() {

    private val _uiState = MutableStateFlow(VoiceAssistantUiState())
    val uiState: StateFlow<VoiceAssistantUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            preferencesRepository.preferences.collect { prefs ->
                _uiState.update { it.copy(languageCode = prefs.languageCode) }
            }
        }
    }

    fun onEvent(event: VoiceAssistantUiEvent) {
        when (event) {
            VoiceAssistantUiEvent.ToggleListening -> {
                if (_uiState.value.isListening) stopListening() else startListening()
            }
            VoiceAssistantUiEvent.StopListening -> stopListening()
            VoiceAssistantUiEvent.OnMicPermissionGranted -> startListening()
            is VoiceAssistantUiEvent.LanguageChanged -> viewModelScope.launch {
                setLanguagePreferenceUseCase(event.languageCode)
            }
            is VoiceAssistantUiEvent.QuickCommand -> handleSpokenText(event.command)
        }
    }

    private fun startListening() {
        _uiState.update {
            it.copy(
                isListening = true,
                statusLabel = if (it.languageCode == "ta") "கேட்டுக்கொண்டிருக்கிறது…" else "Listening…",
                errorText = null
            )
        }
        speechToTextService.startListening(
            languageCode = _uiState.value.languageCode,
            onResult = { spoken ->
                _uiState.update { it.copy(isListening = false) }
                handleSpokenText(spoken)
            },
            onError = { error ->
                _uiState.update {
                    it.copy(
                        isListening = false,
                        statusLabel = "Ready to Listen",
                        errorText = error
                    )
                }
            }
        )
    }

    private fun stopListening() {
        speechToTextService.stopListening()
        _uiState.update {
            it.copy(
                isListening = false,
                statusLabel = "Paused"
            )
        }
    }

    private fun handleSpokenText(text: String) {
        val cleaned = text.trim()
        if (cleaned.isEmpty()) return
        _uiState.update {
            it.copy(
                lastHeardText = cleaned,
                statusLabel = "Checking verified memories…",
                errorText = null
            )
        }
        viewModelScope.launch {
            val reply = askMemoryAssistantUseCase(cleaned, _uiState.value.languageCode)
            _uiState.update {
                it.copy(
                    assistantReply = reply.text,
                    isVerifiedReply = reply.isVerified,
                    statusLabel = if (reply.isVerified) "Verified Answer" else "Not in Verified Records"
                )
            }
            textToSpeechService.speak(reply.text, _uiState.value.languageCode)
        }
    }

    override fun onCleared() {
        super.onCleared()
        speechToTextService.stopListening()
        textToSpeechService.stop()
    }
}
