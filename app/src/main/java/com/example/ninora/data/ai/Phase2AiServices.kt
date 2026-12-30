package com.example.ninora.data.ai

import com.example.ninora.domain.model.ActivityRecommendation
import com.example.ninora.domain.model.PhotoAnalysisResult
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Replaceable interface for generic object & scene detection (e.g., MobileNet, EfficientNet Lite, YOLO).
 * SAFETY RULE: Must NEVER perform automatic face identification or claim to know who a person is.
 */
interface PhotoUnderstandingService {
    suspend fun analyzePhoto(
        uriString: String,
        hintTitle: String
    ): PhotoAnalysisResult
}

/**
 * Replaceable interface for transparent, rule-based activity recommendation (extensible to ML later).
 * Makes zero medical claims.
 */
interface ActivityRecommendationEngine {
    fun recommend(
        available: List<ActivityRecommendation>,
        preferredInterests: Set<String>,
        autoAdjustDifficulty: Boolean
    ): List<ActivityRecommendation>
}

/**
 * Local Phase 2 generic scene/object analyzer using filename/title keywords and conservative defaults.
 * Ready to be swapped for an on-device TFLite/LiteRT model without changing ViewModels or UI.
 */
@Singleton
class LocalGenericPhotoUnderstandingService @Inject constructor() : PhotoUnderstandingService {
    override suspend fun analyzePhoto(
        uriString: String,
        hintTitle: String
    ): PhotoAnalysisResult {
        val text = "$hintTitle $uriString".lowercase()
        val objects = linkedSetOf<String>()
        var scene = "Everyday Moment"

        when {
            text.containsAny("garden", "park", "tree", "flower", "walk") -> {
                scene = "Outdoor Garden Scene"
                objects.addAll(listOf("Garden Path", "Trees", "Flowers", "Sunlight"))
            }
            text.containsAny("birthday", "cake", "party", "celebration") -> {
                scene = "Celebration Setting"
                objects.addAll(listOf("Cake", "Table", "Decorations", "Plates"))
            }
            text.containsAny("coffee", "tea", "cup", "lunch", "dinner", "food") -> {
                scene = "Dining & Kitchen Scene"
                objects.addAll(listOf("Table", "Cup", "Plate", "Chair"))
            }
            text.containsAny("train", "toy", "book", "room", "home") -> {
                scene = "Indoor Living Room"
                objects.addAll(listOf("Table", "Sofa", "Window", "Everyday Objects"))
            }
            else -> {
                scene = "Indoor / Outdoor Scene"
                objects.addAll(listOf("Background Scene", "Lighting", "Household Object"))
            }
        }

        val description = "Detected generic scene: $scene. Add your own caregiver-approved description to link this photo to a verified memory."
        return PhotoAnalysisResult(
            sceneLabel = scene,
            detectedObjects = objects.toList(),
            suggestedDescription = description
        )
    }

    private fun String.containsAny(vararg keys: String): Boolean =
        keys.any { this.contains(it) }
}

/**
 * Transparent rule-based recommendation engine based on user interests and optional difficulty preference.
 */
@Singleton
class RuleBasedActivityRecommendationEngine @Inject constructor() : ActivityRecommendationEngine {
    override fun recommend(
        available: List<ActivityRecommendation>,
        preferredInterests: Set<String>,
        autoAdjustDifficulty: Boolean
    ): List<ActivityRecommendation> {
        if (available.isEmpty()) return emptyList()
        val normalizedInterests = preferredInterests.map { it.lowercase() }.toSet()

        val ranked = available.sortedByDescending { item ->
            var score = 0
            if (item.isTopRecommendation) score += 3
            if (normalizedInterests.contains(item.interestTag.lowercase())) score += 4
            if (autoAdjustDifficulty && item.difficulty.equals("Easy", ignoreCase = true)) score += 2
            score
        }

        return ranked.mapIndexed { index, item ->
            item.copy(
                isTopRecommendation = index == 0,
                difficulty = if (autoAdjustDifficulty) "Easy" else item.difficulty
            )
        }
    }
}
