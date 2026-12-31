package com.example.ninora.feature.voiceassistant

import android.util.Log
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
        Log.d("NINORA_VOICE", "VoiceAssistantViewModel initialized")
        viewModelScope.launch {
            preferencesRepository.preferences.collect { prefs ->
                Log.d("NINORA_VOICE", "Preferences updated. LanguageCode: ${prefs.languageCode}")
                _uiState.update { it.copy(languageCode = prefs.languageCode) }
            }
        }
    }

    fun onEvent(event: VoiceAssistantUiEvent) {
        Log.d("NINORA_VOICE", "VoiceAssistantViewModel event received: $event")
        when (event) {
            VoiceAssistantUiEvent.ToggleListening -> {
                if (_uiState.value.isListening) {
                    Log.d("NINORA_VOICE", "ToggleListening: currently listening -> stopping")
                    stopListening()
                } else {
                    Log.d("NINORA_VOICE", "ToggleListening: currently idle -> starting")
                    startListening()
                }
            }
            VoiceAssistantUiEvent.StopListening -> {
                Log.d("NINORA_VOICE", "StopListening event triggered")
                stopListening()
            }
            VoiceAssistantUiEvent.OnMicPermissionGranted -> {
                Log.d("NINORA_VOICE", "OnMicPermissionGranted event triggered -> starting")
                startListening()
            }
            is VoiceAssistantUiEvent.LanguageChanged -> {
                Log.d("NINORA_VOICE", "LanguageChanged event: ${event.languageCode}")
                viewModelScope.launch {
                    setLanguagePreferenceUseCase(event.languageCode)
                }
            }
            is VoiceAssistantUiEvent.QuickCommand -> {
                Log.d("NINORA_VOICE", "QuickCommand event: ${event.command}")
                handleSpokenText(event.command)
            }
        }
    }

    private fun startListening() {
        Log.d("NINORA_VOICE", "startListening invoked. Language: ${_uiState.value.languageCode}")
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
                Log.d("NINORA_VOICE", "SpeechToText onResult callback received: '$spoken'")
                _uiState.update { it.copy(isListening = false) }
                handleSpokenText(spoken)
            },
            onError = { error ->
                Log.e("NINORA_VOICE", "SpeechToText onError callback received: $error")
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
        Log.d("NINORA_VOICE", "stopListening invoked")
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
        Log.d("NINORA_VOICE", "handleSpokenText: '$cleaned'")
        if (cleaned.isEmpty()) {
            Log.w("NINORA_VOICE", "handleSpokenText: empty text, ignoring")
            return
        }
        _uiState.update {
            it.copy(
                lastHeardText = cleaned,
                statusLabel = "Checking verified memories…",
                errorText = null
            )
        }
        viewModelScope.launch {
            Log.d("NINORA_VOICE", "Querying AskMemoryAssistantUseCase with query: '$cleaned'")
            val reply = askMemoryAssistantUseCase(cleaned, _uiState.value.languageCode)
            Log.d("NINORA_VOICE", "Backend reply received. IsVerified: ${reply.isVerified}, text length: ${reply.text.length}")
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
        Log.d("NINORA_VOICE", "VoiceAssistantViewModel onCleared called -> releasing TTS and STT")
        super.onCleared()
        speechToTextService.stopListening()
        textToSpeechService.stop()
    }
}
