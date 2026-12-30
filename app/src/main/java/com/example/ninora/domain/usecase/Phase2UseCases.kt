package com.example.ninora.domain.usecase

import com.example.ninora.data.ai.ActivityRecommendationEngine
import com.example.ninora.data.ai.PhotoUnderstandingService
import com.example.ninora.domain.model.ActivityRecommendation
import com.example.ninora.domain.model.MemoryCategory
import com.example.ninora.domain.model.MemoryItem
import com.example.ninora.domain.model.PhotoAnalysisResult
import com.example.ninora.domain.model.PhotoRecord
import com.example.ninora.domain.model.RoutineItem
import com.example.ninora.domain.repository.ActivityRepository
import com.example.ninora.domain.repository.MemoryRepository
import com.example.ninora.domain.repository.PhotoRepository
import com.example.ninora.domain.repository.RoutineRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import javax.inject.Inject

class AnalyzePhotoUseCase @Inject constructor(
    private val service: PhotoUnderstandingService
) {
    suspend operator fun invoke(uriString: String, hintTitle: String): PhotoAnalysisResult =
        service.analyzePhoto(uriString, hintTitle)
}

class SavePhotoMemoryUseCase @Inject constructor(
    private val photoRepository: PhotoRepository,
    private val memoryRepository: MemoryRepository
) {
    suspend operator fun invoke(
        uri: String,
        title: String,
        sceneLabel: String,
        detectedObjects: List<String>,
        description: String
    ) {
        val now = System.currentTimeMillis()
        val memoryId = "mem_photo_${UUID.randomUUID()}"
        val dateLabel = SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(Date(now))
        photoRepository.savePhoto(
            PhotoRecord(
                id = "photo_${UUID.randomUUID()}",
                uri = uri,
                title = title.trim(),
                sceneLabel = sceneLabel,
                detectedObjects = detectedObjects,
                description = description.trim(),
                linkedMemoryId = memoryId,
                createdAtMillis = now,
                isCaregiverApproved = true
            )
        )
        memoryRepository.addMemory(
            MemoryItem(
                id = memoryId,
                title = title.trim(),
                description = description.trim(),
                dateLabel = dateLabel,
                timestampMillis = now,
                category = MemoryCategory.FAMILY_EVENTS,
                tags = (listOf(sceneLabel) + detectedObjects.take(2)).distinct(),
                photoUri = uri.ifBlank { null },
                audioUri = "tts://local",
                isCaregiverApproved = true
            )
        )
    }
}

class ToggleRoutineCompletedUseCase @Inject constructor(
    private val routineRepository: RoutineRepository
) {
    suspend operator fun invoke(routineId: String, completed: Boolean) =
        routineRepository.toggleRoutineCompleted(routineId, completed)
}

class AddRoutineUseCase @Inject constructor(
    private val routineRepository: RoutineRepository
) {
    suspend operator fun invoke(timeText: String, title: String, description: String, period: String) {
        routineRepository.addRoutine(
            RoutineItem(
                id = "rt_${UUID.randomUUID()}",
                timeText = timeText.trim(),
                title = title.trim(),
                description = description.trim(),
                period = period,
                isCompleted = false
            )
        )
    }
}

class ObserveActivityRecommendationsUseCase @Inject constructor(
    private val repository: ActivityRepository,
    private val engine: ActivityRecommendationEngine
) {
    operator fun invoke(
        preferredInterests: Set<String> = setOf("Family", "Routine"),
        autoAdjustDifficulty: Boolean = true
    ): Flow<List<ActivityRecommendation>> = repository.observeRecommendations().map { items ->
        engine.recommend(items, preferredInterests, autoAdjustDifficulty)
    }
}
