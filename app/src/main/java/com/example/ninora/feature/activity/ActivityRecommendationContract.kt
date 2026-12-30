package com.example.ninora.feature.activity

import com.example.ninora.domain.model.ActivityRecommendation

data class ActivityRecommendationUiState(
    val autoAdjustDifficulty: Boolean = true,
    val selectedInterests: Set<String> = setOf("Family", "Routine"),
    val availableInterests: List<String> = listOf("Family", "Routine", "Kitchen"),
    val topRecommendation: ActivityRecommendation? = null,
    val secondaryRecommendations: List<ActivityRecommendation> = emptyList(),
    val infoBanner: String? = null
)

sealed interface ActivityRecommendationUiEvent {
    data class ToggleInterest(val interest: String) : ActivityRecommendationUiEvent
    data class AutoAdjustChanged(val enabled: Boolean) : ActivityRecommendationUiEvent
    data class StartActivity(val activity: ActivityRecommendation) : ActivityRecommendationUiEvent
    data object DismissInfoBanner : ActivityRecommendationUiEvent
}
