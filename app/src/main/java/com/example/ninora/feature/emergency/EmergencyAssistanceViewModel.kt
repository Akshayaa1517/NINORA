package com.example.ninora.feature.emergency

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ninora.domain.repository.EmergencyRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EmergencyAssistanceViewModel @Inject constructor(
    emergencyRepository: EmergencyRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(EmergencyAssistanceUiState())
    val uiState: StateFlow<EmergencyAssistanceUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            emergencyRepository.observeContacts().collect { contacts ->
                _uiState.update {
                    it.copy(
                        contacts = contacts,
                        primaryContact = contacts.firstOrNull { c -> c.isPrimary } ?: contacts.firstOrNull()
                    )
                }
            }
        }
    }

    fun onEvent(event: EmergencyAssistanceUiEvent) {
        when (event) {
            is EmergencyAssistanceUiEvent.RequestCall -> _uiState.update {
                it.copy(pendingCallContact = event.contact)
            }
            EmergencyAssistanceUiEvent.RequestPrimaryEmergencyCall -> _uiState.update { state ->
                state.copy(pendingCallContact = state.primaryContact)
            }
            EmergencyAssistanceUiEvent.DismissConfirmDialog -> _uiState.update {
                it.copy(pendingCallContact = null)
            }
        }
    }
}
