package com.example.ninora.feature.activity

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ninora.domain.usecase.ObserveActivityRecommendationsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ActivityRecommendationViewModel @Inject constructor(
    private val observeRecommendations: ObserveActivityRecommendationsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ActivityRecommendationUiState())
    val uiState: StateFlow<ActivityRecommendationUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            _uiState
                .map { it.selectedInterests to it.autoAdjustDifficulty }
                .distinctUntilChanged()
                .flatMapLatest { (interests, autoAdjust) ->
                    observeRecommendations(interests, autoAdjust)
                }
                .collect { items ->
                    _uiState.update { state ->
                        state.copy(
                            topRecommendation = items.firstOrNull(),
                            secondaryRecommendations = items.drop(1)
                        )
                    }
                }
        }
    }

    fun onEvent(event: ActivityRecommendationUiEvent) {
        when (event) {
            is ActivityRecommendationUiEvent.ToggleInterest -> _uiState.update { state ->
                val next = state.selectedInterests.toMutableSet()
                if (!next.add(event.interest)) next.remove(event.interest)
                state.copy(selectedInterests = next)
            }
            is ActivityRecommendationUiEvent.AutoAdjustChanged -> _uiState.update {
                it.copy(autoAdjustDifficulty = event.enabled)
            }
            is ActivityRecommendationUiEvent.StartActivity -> _uiState.update {
                it.copy(
                    infoBanner = "Wonderful choice! \"${event.activity.title}\" will launch inside the Brain Games module in Phase 3. Take your time and enjoy."
                )
            }
            ActivityRecommendationUiEvent.DismissInfoBanner -> _uiState.update {
                it.copy(infoBanner = null)
            }
        }
    }
}
