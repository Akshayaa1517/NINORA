package com.example.ninora.domain.usecase

import com.example.ninora.core.common.NinoraResult
import com.example.ninora.domain.model.AssistantMessage
import com.example.ninora.domain.model.FamilyMember
import com.example.ninora.domain.model.Medication
import com.example.ninora.domain.model.MemoryCategory
import com.example.ninora.domain.model.MemoryItem
import com.example.ninora.domain.model.RoutineItem
import com.example.ninora.domain.model.UserProfile
import com.example.ninora.domain.model.UserRole
import com.example.ninora.domain.repository.AuthRepository
import com.example.ninora.domain.repository.FamilyRepository
import com.example.ninora.domain.repository.MedicationRepository
import com.example.ninora.domain.repository.MemoryRepository
import com.example.ninora.domain.repository.PreferencesRepository
import com.example.ninora.domain.repository.RoutineRepository
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

/**
 * Replaceable AI interface for strictly retrieval-based personal memory Q&A.
 * Must NEVER invent family names, dates, events, or relationships.
 */
interface MemoryAssistantEngine {
    suspend fun answerQuestion(
        question: String,
        languageCode: String
    ): AssistantMessage
}

class ValidateAndLoginUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(
        identifier: String,
        password: String,
        role: UserRole
    ): NinoraResult<UserProfile> {
        val trimmedId = identifier.trim()
        if (trimmedId.isEmpty()) {
            return NinoraResult.Error("Please enter your email or phone number.")
        }
        val isEmail = trimmedId.contains("@") && trimmedId.contains(".")
        val digitsOnly = trimmedId.filter { it.isDigit() }
        val isPhone = digitsOnly.length >= 10
        if (!isEmail && !isPhone) {
            return NinoraResult.Error("Enter a valid email address or 10-digit phone number.")
        }
        if (password.length < 4) {
            return NinoraResult.Error("Password must be at least 4 characters.")
        }
        return authRepository.login(trimmedId, password, role)
    }
}

class VoiceLoginUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(role: UserRole): NinoraResult<UserProfile> =
        authRepository.loginWithVoice(role)
}

class ObserveFamilyMembersUseCase @Inject constructor(
    private val repository: FamilyRepository
) {
    operator fun invoke(query: String = ""): Flow<List<FamilyMember>> =
        repository.observeFamilyMembers(query)
}

class ObserveMemoriesUseCase @Inject constructor(
    private val repository: MemoryRepository
) {
    operator fun invoke(
        query: String = "",
        category: MemoryCategory = MemoryCategory.ALL
    ): Flow<List<MemoryItem>> = repository.observeMemories(
        query = query,
        category = if (category == MemoryCategory.ALL) null else category.name
    )
}

class ObserveMedicationsUseCase @Inject constructor(
    private val repository: MedicationRepository
) {
    operator fun invoke(): Flow<List<Medication>> = repository.observeMedications()
}

class MarkMedicationTakenUseCase @Inject constructor(
    private val repository: MedicationRepository
) {
    suspend operator fun invoke(medicationId: String) {
        val timeLabel = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
        repository.markMedicationTaken(medicationId, timeLabel)
    }
}

class SnoozeMedicationUseCase @Inject constructor(
    private val repository: MedicationRepository
) {
    suspend operator fun invoke(medicationId: String, minutes: Int = 15) {
        repository.snoozeMedication(medicationId, minutes)
    }
}

class ObserveRoutinesUseCase @Inject constructor(
    private val repository: RoutineRepository
) {
    operator fun invoke(): Flow<List<RoutineItem>> = repository.observeRoutines()
}

class AskMemoryAssistantUseCase @Inject constructor(
    private val assistantEngine: MemoryAssistantEngine
) {
    suspend operator fun invoke(question: String, languageCode: String): AssistantMessage {
        val trimmed = question.trim()
        require(trimmed.isNotEmpty()) { "Question cannot be empty" }
        return assistantEngine.answerQuestion(trimmed, languageCode)
    }
}

class SetLanguagePreferenceUseCase @Inject constructor(
    private val preferencesRepository: PreferencesRepository
) {
    suspend operator fun invoke(languageCode: String) =
        preferencesRepository.setLanguage(languageCode)
}
