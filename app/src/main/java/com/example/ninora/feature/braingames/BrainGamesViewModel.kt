package com.example.ninora.feature.braingames

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ninora.data.ai.TextToSpeechService
import com.example.ninora.domain.model.GameSession
import com.example.ninora.domain.model.GameType
import com.example.ninora.domain.repository.GameSessionRepository
import com.example.ninora.domain.repository.PreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

data class GameProgressUiState(
    val userName: String = "Rajesh",
    val languageCode: String = "en",
    val latestSession: GameSession? = null,
    val totalSessions: Int = 0,
    val averageScore: Int = 0
)

@HiltViewModel
class BrainGamesViewModel @Inject constructor(
    private val sessionRepository: GameSessionRepository,
    private val preferencesRepository: PreferencesRepository,
    private val textToSpeechService: TextToSpeechService
) : ViewModel() {

    private val _progressState = MutableStateFlow(GameProgressUiState())
    val progressState: StateFlow<GameProgressUiState> = _progressState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                sessionRepository.observeSessions(),
                preferencesRepository.preferences
            ) { sessions, prefs -> sessions to prefs }.collect { (sessions, prefs) ->
                val avg = if (sessions.isEmpty()) 0 else sessions.map { it.scorePercent }.average().toInt()
                _progressState.update {
                    it.copy(
                        userName = prefs.userName.ifBlank { "Rajesh" },
                        languageCode = prefs.languageCode,
                        latestSession = sessions.firstOrNull(),
                        totalSessions = sessions.size,
                        averageScore = avg
                    )
                }
            }
        }
    }

    fun recordCompletedGame(
        gameType: GameType,
        scorePercent: Int,
        itemsCompleted: Int,
        totalItems: Int
    ) {
        viewModelScope.launch {
            sessionRepository.recordSession(
                GameSession(
                    id = "gs_${UUID.randomUUID()}",
                    gameType = gameType,
                    gameTitle = gameType.displayTitle,
                    scorePercent = scorePercent.coerceIn(0, 100),
                    itemsCompleted = itemsCompleted,
                    totalItems = totalItems
                )
            )
        }
    }

    fun saveMoodFeedback(mood: String) {
        val latest = _progressState.value.latestSession ?: return
        viewModelScope.launch {
            sessionRepository.updateMood(latest.id, mood)
        }
    }

    fun speakHint(text: String) {
        textToSpeechService.speak(text, _progressState.value.languageCode)
    }

    override fun onCleared() {
        super.onCleared()
        textToSpeechService.stop()
    }
}
