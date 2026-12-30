package com.example.ninora.feature.emergency

import com.example.ninora.domain.model.EmergencyContact

data class EmergencyAssistanceUiState(
    val contacts: List<EmergencyContact> = emptyList(),
    val primaryContact: EmergencyContact? = null,
    val pendingCallContact: EmergencyContact? = null
)

sealed interface EmergencyAssistanceUiEvent {
    data class RequestCall(val contact: EmergencyContact) : EmergencyAssistanceUiEvent
    data object RequestPrimaryEmergencyCall : EmergencyAssistanceUiEvent
    data object DismissConfirmDialog : EmergencyAssistanceUiEvent
}
