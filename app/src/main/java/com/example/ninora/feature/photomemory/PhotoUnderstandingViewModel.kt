package com.example.ninora.feature.photomemory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ninora.domain.repository.PhotoRepository
import com.example.ninora.domain.usecase.AnalyzePhotoUseCase
import com.example.ninora.domain.usecase.SavePhotoMemoryUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PhotoUnderstandingViewModel @Inject constructor(
    private val analyzePhotoUseCase: AnalyzePhotoUseCase,
    private val savePhotoMemoryUseCase: SavePhotoMemoryUseCase,
    photoRepository: PhotoRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PhotoUnderstandingUiState())
    val uiState: StateFlow<PhotoUnderstandingUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            photoRepository.observePhotos().collect { photos ->
                _uiState.update { it.copy(savedPhotos = photos) }
            }
        }
    }

    fun onEvent(event: PhotoUnderstandingUiEvent) {
        when (event) {
            is PhotoUnderstandingUiEvent.ModeChanged -> _uiState.update { it.copy(mode = event.mode) }
            is PhotoUnderstandingUiEvent.PhotoSelected -> {
                _uiState.update {
                    it.copy(
                        selectedPhotoUri = event.uriString,
                        savedBanner = null,
                        errorMessage = null
                    )
                }
                analyzeCurrent()
            }
            is PhotoUnderstandingUiEvent.TitleChanged -> _uiState.update {
                it.copy(titleInput = event.value, errorMessage = null)
            }
            is PhotoUnderstandingUiEvent.DescriptionChanged -> _uiState.update {
                it.copy(descriptionInput = event.value, errorMessage = null)
            }
            PhotoUnderstandingUiEvent.AnalyzePhoto -> analyzeCurrent()
            PhotoUnderstandingUiEvent.SaveToMemoryBook -> saveToMemoryBook()
            PhotoUnderstandingUiEvent.ClearBanner -> _uiState.update { it.copy(savedBanner = null) }
        }
    }

    private fun analyzeCurrent() {
        val state = _uiState.value
        viewModelScope.launch {
            _uiState.update { it.copy(isAnalyzing = true, errorMessage = null) }
            val result = analyzePhotoUseCase(state.selectedPhotoUri, state.titleInput)
            _uiState.update {
                it.copy(
                    isAnalyzing = false,
                    sceneLabel = result.sceneLabel,
                    detectedObjects = result.detectedObjects,
                    descriptionInput = it.descriptionInput.ifBlank { result.suggestedDescription },
                    safetyNotice = result.notice
                )
            }
        }
    }

    private fun saveToMemoryBook() {
        val state = _uiState.value
        if (state.titleInput.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Please add a short title before saving.") }
            return
        }
        viewModelScope.launch {
            savePhotoMemoryUseCase(
                uri = state.selectedPhotoUri,
                title = state.titleInput,
                sceneLabel = state.sceneLabel.ifBlank { "Everyday Scene" },
                detectedObjects = state.detectedObjects.ifEmpty { listOf("Household Scene") },
                description = state.descriptionInput.ifBlank { "Caregiver-approved photo memory." }
            )
            _uiState.update {
                it.copy(
                    titleInput = "",
                    descriptionInput = "",
                    selectedPhotoUri = "",
                    detectedObjects = emptyList(),
                    sceneLabel = "",
                    savedBanner = "Saved to your Memory Book!"
                )
            }
        }
    }
}
