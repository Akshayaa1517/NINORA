package com.example.ninora.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ninora.domain.model.MedicationStatus
import com.example.ninora.domain.model.UserRole
import com.example.ninora.domain.repository.EmergencyRepository
import com.example.ninora.domain.repository.PreferencesRepository
import com.example.ninora.domain.usecase.ObserveMedicationsUseCase
import com.example.ninora.domain.usecase.ObserveRoutinesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val preferencesRepository: PreferencesRepository,
    observeMedications: ObserveMedicationsUseCase,
    observeRoutines: ObserveRoutinesUseCase,
    emergencyRepository: EmergencyRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        HomeUiState(
            dateLabel = SimpleDateFormat("EEEE, MMM d, yyyy", Locale.getDefault()).format(Date())
        )
    )
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                preferencesRepository.preferences,
                observeMedications(),
                observeRoutines(),
                emergencyRepository.observeContacts()
            ) { prefs, meds, routines, contacts ->
                val nextMed = meds.firstOrNull { it.status == MedicationStatus.PENDING }
                    ?: meds.firstOrNull { it.status == MedicationStatus.UPCOMING }
                    ?: meds.firstOrNull()
                val nextRoutine = routines.firstOrNull { !it.isCompleted } ?: routines.firstOrNull()
                Triple(
                    Triple(prefs, nextMed, nextRoutine),
                    contacts,
                    Unit
                )
            }.collect { (bundle, contacts, _) ->
                val (prefs, nextMed, nextRoutine) = bundle
                _uiState.update { state ->
                    state.copy(
                        userName = prefs.userName.ifBlank { "Rajesh" },
                        userRole = prefs.userRole,
                        languageCode = prefs.languageCode,
                        upcomingMedication = nextMed,
                        nextRoutine = nextRoutine,
                        emergencyContacts = contacts
                    )
                }
            }
        }
    }

    fun onEvent(event: HomeUiEvent) {
        when (event) {
            HomeUiEvent.ToggleCaregiverMode -> {
                val current = _uiState.value
                val nextRole = if (current.userRole == UserRole.CAREGIVER) UserRole.ELDERLY else UserRole.CAREGIVER
                viewModelScope.launch {
                    preferencesRepository.setSession(
                        userId = "local_active",
                        userName = current.userName,
                        role = nextRole
                    )
                    _uiState.update {
                        it.copy(
                            feedbackMessage = if (nextRole == UserRole.CAREGIVER) {
                                "Switched to Caregiver Mode"
                            } else {
                                "Switched to Elderly User Mode"
                            }
                        )
                    }
                }
            }
            HomeUiEvent.OpenEmergencySheet -> _uiState.update { it.copy(showEmergencySheet = true) }
            HomeUiEvent.DismissEmergencySheet -> _uiState.update { it.copy(showEmergencySheet = false) }
            HomeUiEvent.OpenGamesPreview -> _uiState.update { it.copy(showGamesComingSoonDialog = true) }
            HomeUiEvent.DismissGamesPreview -> _uiState.update { it.copy(showGamesComingSoonDialog = false) }
            HomeUiEvent.ClearFeedback -> _uiState.update { it.copy(feedbackMessage = null) }
        }
    }
}
