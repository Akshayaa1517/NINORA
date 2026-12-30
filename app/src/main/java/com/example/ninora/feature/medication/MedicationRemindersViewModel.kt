package com.example.ninora.feature.medication

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ninora.domain.model.MedicationStatus
import com.example.ninora.domain.repository.EmergencyRepository
import com.example.ninora.domain.usecase.MarkMedicationTakenUseCase
import com.example.ninora.domain.usecase.ObserveMedicationsUseCase
import com.example.ninora.domain.usecase.SnoozeMedicationUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class MedicationRemindersViewModel @Inject constructor(
    observeMedications: ObserveMedicationsUseCase,
    emergencyRepository: EmergencyRepository,
    private val markMedicationTakenUseCase: MarkMedicationTakenUseCase,
    private val snoozeMedicationUseCase: SnoozeMedicationUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        MedicationRemindersUiState(days = buildWeekStrip(selectedIndex = 1))
    )
    val uiState: StateFlow<MedicationRemindersUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                observeMedications(),
                emergencyRepository.observeContacts()
            ) { meds, contacts -> meds to contacts }.collect { (meds, contacts) ->
                _uiState.update { state ->
                    state.copy(
                        completed = meds.filter { it.status == MedicationStatus.COMPLETED },
                        pending = meds.filter { it.status == MedicationStatus.PENDING },
                        upcoming = meds.filter { it.status == MedicationStatus.UPCOMING },
                        primaryCaregiverContact = contacts.firstOrNull { it.isPrimary } ?: contacts.firstOrNull()
                    )
                }
            }
        }
    }

    fun onEvent(event: MedicationRemindersUiEvent) {
        when (event) {
            is MedicationRemindersUiEvent.SelectDay -> _uiState.update {
                it.copy(selectedDayIndex = event.index, days = buildWeekStrip(event.index))
            }
            is MedicationRemindersUiEvent.RequestMarkTaken -> _uiState.update {
                it.copy(pendingConfirmMedication = event.medication)
            }
            MedicationRemindersUiEvent.ConfirmMarkTaken -> {
                val target = _uiState.value.pendingConfirmMedication ?: return
                _uiState.update { it.copy(pendingConfirmMedication = null) }
                viewModelScope.launch {
                    markMedicationTakenUseCase(target.id)
                    _uiState.update { it.copy(feedbackBanner = "${target.name} marked as taken.") }
                }
            }
            MedicationRemindersUiEvent.DismissConfirmDialog -> _uiState.update {
                it.copy(pendingConfirmMedication = null)
            }
            is MedicationRemindersUiEvent.SnoozeMedication -> {
                viewModelScope.launch {
                    snoozeMedicationUseCase(event.medicationId, 15)
                    _uiState.update { it.copy(feedbackBanner = "Reminder snoozed for 15 minutes.") }
                }
            }
            MedicationRemindersUiEvent.ClearBanner -> _uiState.update { it.copy(feedbackBanner = null) }
        }
    }

    private fun buildWeekStrip(selectedIndex: Int): List<DateStripDay> {
        val dayFmt = SimpleDateFormat("EEE", Locale.getDefault())
        val numFmt = SimpleDateFormat("d", Locale.getDefault())
        return (-1..3).mapIndexed { idx, offset ->
            val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, offset) }
            DateStripDay(
                dayShort = dayFmt.format(cal.time),
                dayNumber = numFmt.format(cal.time),
                isSelected = idx == selectedIndex
            )
        }
    }
}
