package com.example.ninora.domain.model

data class PhotoRecord(
    val id: String,
    val uri: String,
    val title: String,
    val sceneLabel: String,
    val detectedObjects: List<String>,
    val description: String,
    val linkedMemoryId: String? = null,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val isCaregiverApproved: Boolean = true
)

data class PhotoAnalysisResult(
    val sceneLabel: String,
    val detectedObjects: List<String>,
    val suggestedDescription: String,
    val notice: String = "Generic object and scene labels only. Face identification is intentionally disabled."
)

data class ActivityRecommendation(
    val id: String,
    val title: String,
    val description: String,
    val category: String,
    val difficulty: String,
    val encouragement: String,
    val interestTag: String,
    val isTopRecommendation: Boolean = false
)
