package com.example.ninora.feature.journal

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ninora.data.ai.TextToSpeechService
import com.example.ninora.domain.model.MemoryItem
import com.example.ninora.domain.repository.MemoryRepository
import com.example.ninora.domain.repository.PreferencesRepository
import com.example.ninora.domain.usecase.ObserveMemoriesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class MemoryJournalViewModel @Inject constructor(
    private val observeMemories: ObserveMemoriesUseCase,
    private val memoryRepository: MemoryRepository,
    private val preferencesRepository: PreferencesRepository,
    private val textToSpeechService: TextToSpeechService
) : ViewModel() {

    private val _uiState = MutableStateFlow(MemoryJournalUiState())
    val uiState: StateFlow<MemoryJournalUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            preferencesRepository.preferences.collect { prefs ->
                _uiState.update { it.copy(languageCode = prefs.languageCode) }
            }
        }
        viewModelScope.launch {
            _uiState
                .map { it.searchQuery to it.selectedCategory }
                .distinctUntilChanged()
                .flatMapLatest { (query, category) -> observeMemories(query, category) }
                .collect { items ->
                    _uiState.update { it.copy(memories = items) }
                }
        }
    }

    fun onEvent(event: MemoryJournalUiEvent) {
        when (event) {
            is MemoryJournalUiEvent.SearchChanged -> _uiState.update { it.copy(searchQuery = event.query) }
            is MemoryJournalUiEvent.CategorySelected -> _uiState.update { it.copy(selectedCategory = event.category) }
            is MemoryJournalUiEvent.PlayAudioDescription -> {
                val m = event.memory
                textToSpeechService.speak("${m.title}. ${m.description}", _uiState.value.languageCode)
            }
            MemoryJournalUiEvent.OpenAddDialog -> _uiState.update { it.copy(showAddDialog = true, addError = null) }
            MemoryJournalUiEvent.DismissAddDialog -> _uiState.update { it.copy(showAddDialog = false, addError = null) }
            is MemoryJournalUiEvent.NewTitleChanged -> _uiState.update { it.copy(newTitle = event.value, addError = null) }
            is MemoryJournalUiEvent.NewDescriptionChanged -> _uiState.update { it.copy(newDescription = event.value, addError = null) }
            is MemoryJournalUiEvent.NewTagsChanged -> _uiState.update { it.copy(newTags = event.value) }
            is MemoryJournalUiEvent.NewCategoryChanged -> _uiState.update { it.copy(newCategory = event.category) }
            MemoryJournalUiEvent.SaveMemory -> saveMemory()
        }
    }

    private fun saveMemory() {
        val state = _uiState.value
        if (state.newTitle.isBlank() || state.newDescription.isBlank()) {
            _uiState.update { it.copy(addError = "Please enter a title and description.") }
            return
        }
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val dateLabel = SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(Date(now))
            val tags = state.newTags.split(",").map { it.trim() }.filter { it.isNotEmpty() }
            memoryRepository.addMemory(
                MemoryItem(
                    id = "mem_${UUID.randomUUID()}",
                    title = state.newTitle.trim(),
                    description = state.newDescription.trim(),
                    dateLabel = dateLabel,
                    timestampMillis = now,
                    category = state.newCategory,
                    tags = tags.ifEmpty { listOf(state.newCategory.label) },
                    audioUri = "tts://local",
                    isCaregiverApproved = true
                )
            )
            _uiState.update {
                it.copy(
                    showAddDialog = false,
                    newTitle = "",
                    newDescription = "",
                    newTags = "",
                    addError = null
                )
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        textToSpeechService.stop()
    }
}
