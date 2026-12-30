package com.example.ninora

import com.example.ninora.data.ai.LocalGenericPhotoUnderstandingService
import com.example.ninora.data.ai.RuleBasedActivityRecommendationEngine
import com.example.ninora.domain.model.ActivityRecommendation
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Phase2AiServicesTest {

    @Test
    fun `photo analyzer detects garden objects and explicitly disables face identification`() = runTest {
        val service = LocalGenericPhotoUnderstandingService()
        val result = service.analyzePhoto("content://media/garden_walk.jpg", "Morning Garden Walk")

        assertTrue(result.detectedObjects.contains("Garden Path"))
        assertTrue(result.sceneLabel.contains("Garden", ignoreCase = true))
        assertTrue(result.notice.contains("Face identification is intentionally disabled", ignoreCase = true))
    }

    @Test
    fun `rule based recommendation prioritizes matching interests and applies easy difficulty`() {
        val engine = RuleBasedActivityRecommendationEngine()
        val items = listOf(
            ActivityRecommendation(
                id = "a1",
                title = "Routine Ordering",
                description = "Arrange steps",
                category = "Ordering",
                difficulty = "Medium",
                encouragement = "Relax",
                interestTag = "Routine",
                isTopRecommendation = false
            ),
            ActivityRecommendation(
                id = "a2",
                title = "Sorting Kitchen Items",
                description = "Sort items",
                category = "Sorting",
                difficulty = "Medium",
                encouragement = "Take your time",
                interestTag = "Kitchen",
                isTopRecommendation = false
            )
        )

        val ranked = engine.recommend(
            available = items,
            preferredInterests = setOf("Kitchen"),
            autoAdjustDifficulty = true
        )

        assertEquals("a2", ranked.first().id)
        assertTrue(ranked.first().isTopRecommendation)
        assertEquals("Easy", ranked.first().difficulty)
    }
}
