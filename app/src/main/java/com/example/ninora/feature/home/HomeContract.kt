package com.example.ninora.feature.home

import com.example.ninora.domain.model.EmergencyContact
import com.example.ninora.domain.model.Medication
import com.example.ninora.domain.model.RoutineItem
import com.example.ninora.domain.model.UserRole

data class HomeUiState(
    val userName: String = "Rajesh",
    val userRole: UserRole = UserRole.ELDERLY,
    val dateLabel: String = "",
    val languageCode: String = "en",
    val upcomingMedication: Medication? = null,
    val nextRoutine: RoutineItem? = null,
    val emergencyContacts: List<EmergencyContact> = emptyList(),
    val showEmergencySheet: Boolean = false,
    val showGamesComingSoonDialog: Boolean = false,
    val feedbackMessage: String? = null
)

sealed interface HomeUiEvent {
    data object ToggleCaregiverMode : HomeUiEvent
    data object OpenEmergencySheet : HomeUiEvent
    data object DismissEmergencySheet : HomeUiEvent
    data object OpenGamesPreview : HomeUiEvent
    data object DismissGamesPreview : HomeUiEvent
    data object ClearFeedback : HomeUiEvent
}
