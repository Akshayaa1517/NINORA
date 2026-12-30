package com.example.ninora.feature.medication

import com.example.ninora.domain.model.EmergencyContact
import com.example.ninora.domain.model.Medication

data class DateStripDay(
    val dayShort: String,
    val dayNumber: String,
    val isSelected: Boolean = false
)

data class MedicationRemindersUiState(
    val days: List<DateStripDay> = emptyList(),
    val selectedDayIndex: Int = 1,
    val completed: List<Medication> = emptyList(),
    val pending: List<Medication> = emptyList(),
    val upcoming: List<Medication> = emptyList(),
    val caregiverNote: String = "A missing confirmation in the app does not confirm that a medication was skipped.",
    val primaryCaregiverContact: EmergencyContact? = null,
    val pendingConfirmMedication: Medication? = null,
    val feedbackBanner: String? = null
)

sealed interface MedicationRemindersUiEvent {
    data class SelectDay(val index: Int) : MedicationRemindersUiEvent
    data class RequestMarkTaken(val medication: Medication) : MedicationRemindersUiEvent
    data object ConfirmMarkTaken : MedicationRemindersUiEvent
    data object DismissConfirmDialog : MedicationRemindersUiEvent
    data class SnoozeMedication(val medicationId: String) : MedicationRemindersUiEvent
    data object ClearBanner : MedicationRemindersUiEvent
}
