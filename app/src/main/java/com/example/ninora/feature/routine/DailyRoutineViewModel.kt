package com.example.ninora.feature.routine

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ninora.domain.usecase.AddRoutineUseCase
import com.example.ninora.domain.usecase.ObserveRoutinesUseCase
import com.example.ninora.domain.usecase.ToggleRoutineCompletedUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DailyRoutineViewModel @Inject constructor(
    observeRoutines: ObserveRoutinesUseCase,
    private val toggleRoutineCompleted: ToggleRoutineCompletedUseCase,
    private val addRoutine: AddRoutineUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(DailyRoutineUiState())
    val uiState: StateFlow<DailyRoutineUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            observeRoutines().collect { list ->
                _uiState.update { state ->
                    val completed = list.count { it.isCompleted }
                    val total = list.size
                    val percent = if (total == 0) 0 else (completed * 100) / total
                    state.copy(
                        routines = list,
                        filteredRoutines = filterList(list, state.selectedPeriod),
                        completedCount = completed,
                        totalCount = total,
                        progressPercent = percent
                    )
                }
            }
        }
    }

    fun onEvent(event: DailyRoutineUiEvent) {
        when (event) {
            is DailyRoutineUiEvent.PeriodSelected -> _uiState.update { state ->
                state.copy(
                    selectedPeriod = event.period,
                    filteredRoutines = filterList(state.routines, event.period)
                )
            }
            is DailyRoutineUiEvent.ToggleCompleted -> viewModelScope.launch {
                toggleRoutineCompleted(event.routine.id, !event.routine.isCompleted)
            }
            DailyRoutineUiEvent.OpenAddDialog -> _uiState.update {
                it.copy(showAddDialog = true, addError = null)
            }
            DailyRoutineUiEvent.DismissAddDialog -> _uiState.update {
                it.copy(showAddDialog = false, addError = null)
            }
            is DailyRoutineUiEvent.NewTimeChanged -> _uiState.update { it.copy(newTime = event.value, addError = null) }
            is DailyRoutineUiEvent.NewTitleChanged -> _uiState.update { it.copy(newTitle = event.value, addError = null) }
            is DailyRoutineUiEvent.NewDescriptionChanged -> _uiState.update { it.copy(newDescription = event.value) }
            is DailyRoutineUiEvent.NewPeriodChanged -> _uiState.update { it.copy(newPeriod = event.period) }
            DailyRoutineUiEvent.SaveRoutine -> saveNewRoutine()
        }
    }

    private fun saveNewRoutine() {
        val state = _uiState.value
        if (state.newTime.isBlank() || state.newTitle.isBlank()) {
            _uiState.update { it.copy(addError = "Please enter both time and activity name.") }
            return
        }
        viewModelScope.launch {
            addRoutine(
                timeText = state.newTime,
                title = state.newTitle,
                description = state.newDescription.ifBlank { "Scheduled daily activity." },
                period = state.newPeriod
            )
            _uiState.update {
                it.copy(
                    showAddDialog = false,
                    newTime = "",
                    newTitle = "",
                    newDescription = "",
                    addError = null
                )
            }
        }
    }

    private fun filterList(
        routines: List<com.example.ninora.domain.model.RoutineItem>,
        period: String
    ) = if (period == "All") routines else routines.filter { it.period.equals(period, ignoreCase = true) }
}
