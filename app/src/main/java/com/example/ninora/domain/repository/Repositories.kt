package com.example.ninora.domain.repository

import com.example.ninora.core.common.NinoraResult
import com.example.ninora.domain.model.AppPreferences
import com.example.ninora.domain.model.EmergencyContact
import com.example.ninora.domain.model.FamilyMember
import com.example.ninora.domain.model.Medication
import com.example.ninora.domain.model.MemoryItem
import com.example.ninora.domain.model.RoutineItem
import com.example.ninora.domain.model.UserProfile
import com.example.ninora.domain.model.UserRole
import kotlinx.coroutines.flow.Flow

interface PreferencesRepository {
    val preferences: Flow<AppPreferences>
    suspend fun setSession(userId: String, userName: String, role: UserRole)
    suspend fun clearSession()
    suspend fun setLanguage(languageCode: String)
    suspend fun setFontScale(multiplier: Float)
    suspend fun setDarkTheme(enabled: Boolean)
    suspend fun setReducedMotion(enabled: Boolean)
    suspend fun setSampleDataSeeded(seeded: Boolean)
    suspend fun updateProfile(name: String, email: String, phone: String, age: Int?, photoUri: String?)
}

interface AuthRepository {
    suspend fun login(
        identifier: String,
        password: String,
        role: UserRole
    ): NinoraResult<UserProfile>

    suspend fun loginWithVoice(role: UserRole): NinoraResult<UserProfile>
    suspend fun logout()
}

interface FamilyRepository {
    fun observeFamilyMembers(query: String = ""): Flow<List<FamilyMember>>
    fun observeApprovedFamilyMembers(): Flow<List<FamilyMember>>
    suspend fun addFamilyMember(member: FamilyMember)
}

interface MemoryRepository {
    fun observeMemories(query: String = "", category: String? = null): Flow<List<MemoryItem>>
    fun observeApprovedMemories(): Flow<List<MemoryItem>>
    suspend fun addMemory(memory: MemoryItem)
}

interface MedicationRepository {
    fun observeMedications(): Flow<List<Medication>>
    suspend fun markMedicationTaken(medicationId: String, takenAtLabel: String)
    suspend fun snoozeMedication(medicationId: String, minutes: Int)
    suspend fun addMedication(medication: Medication)
}

interface RoutineRepository {
    fun observeRoutines(): Flow<List<RoutineItem>>
    suspend fun toggleRoutineCompleted(routineId: String, completed: Boolean)
    suspend fun addRoutine(routine: RoutineItem)
}

interface EmergencyRepository {
    fun observeContacts(): Flow<List<EmergencyContact>>
}

interface PhotoRepository {
    fun observePhotos(): Flow<List<com.example.ninora.domain.model.PhotoRecord>>
    suspend fun savePhoto(photo: com.example.ninora.domain.model.PhotoRecord)
}

interface ActivityRepository {
    fun observeRecommendations(): Flow<List<com.example.ninora.domain.model.ActivityRecommendation>>
}
