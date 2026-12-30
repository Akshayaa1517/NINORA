package com.example.ninora.feature.photomemory

import com.example.ninora.domain.model.PhotoRecord

enum class PhotoMode { CAREGIVER_UPLOAD, EXPLORE }

data class PhotoUnderstandingUiState(
    val mode: PhotoMode = PhotoMode.CAREGIVER_UPLOAD,
    val selectedPhotoUri: String = "",
    val titleInput: String = "",
    val descriptionInput: String = "",
    val sceneLabel: String = "",
    val detectedObjects: List<String> = emptyList(),
    val safetyNotice: String = "NINORA detects generic objects and scenes only. Automatic face identification is disabled to protect accuracy and privacy.",
    val isAnalyzing: Boolean = false,
    val savedBanner: String? = null,
    val errorMessage: String? = null,
    val savedPhotos: List<PhotoRecord> = emptyList()
)

sealed interface PhotoUnderstandingUiEvent {
    data class ModeChanged(val mode: PhotoMode) : PhotoUnderstandingUiEvent
    data class PhotoSelected(val uriString: String) : PhotoUnderstandingUiEvent
    data class TitleChanged(val value: String) : PhotoUnderstandingUiEvent
    data class DescriptionChanged(val value: String) : PhotoUnderstandingUiEvent
    data object AnalyzePhoto : PhotoUnderstandingUiEvent
    data object SaveToMemoryBook : PhotoUnderstandingUiEvent
    data object ClearBanner : PhotoUnderstandingUiEvent
}
