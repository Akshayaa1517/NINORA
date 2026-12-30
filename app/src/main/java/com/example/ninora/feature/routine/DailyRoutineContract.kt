package com.example.ninora.feature.routine

import com.example.ninora.domain.model.RoutineItem

data class DailyRoutineUiState(
    val selectedPeriod: String = "All",
    val routines: List<RoutineItem> = emptyList(),
    val filteredRoutines: List<RoutineItem> = emptyList(),
    val completedCount: Int = 0,
    val totalCount: Int = 0,
    val progressPercent: Int = 0,
    val showAddDialog: Boolean = false,
    val newTime: String = "",
    val newTitle: String = "",
    val newDescription: String = "",
    val newPeriod: String = "Morning",
    val addError: String? = null
)

sealed interface DailyRoutineUiEvent {
    data class PeriodSelected(val period: String) : DailyRoutineUiEvent
    data class ToggleCompleted(val routine: RoutineItem) : DailyRoutineUiEvent
    data object OpenAddDialog : DailyRoutineUiEvent
    data object DismissAddDialog : DailyRoutineUiEvent
    data class NewTimeChanged(val value: String) : DailyRoutineUiEvent
    data class NewTitleChanged(val value: String) : DailyRoutineUiEvent
    data class NewDescriptionChanged(val value: String) : DailyRoutineUiEvent
    data class NewPeriodChanged(val period: String) : DailyRoutineUiEvent
    data object SaveRoutine : DailyRoutineUiEvent
}
