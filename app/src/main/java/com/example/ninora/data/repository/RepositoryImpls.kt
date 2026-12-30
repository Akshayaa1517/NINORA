package com.example.ninora.data.repository

import com.example.ninora.core.common.NinoraResult
import com.example.ninora.data.local.dao.ActivityDao
import com.example.ninora.data.local.dao.EmergencyContactDao
import com.example.ninora.data.local.dao.FamilyMemberDao
import com.example.ninora.data.local.dao.MedicationDao
import com.example.ninora.data.local.dao.MemoryDao
import com.example.ninora.data.local.dao.PhotoDao
import com.example.ninora.data.local.dao.RoutineDao
import com.example.ninora.data.local.dao.UserDao
import com.example.ninora.data.local.entity.MedicationLogEntity
import com.example.ninora.data.local.entity.RoutineLogEntity
import com.example.ninora.data.local.entity.UserEntity
import com.example.ninora.data.mapper.toDomain
import com.example.ninora.data.mapper.toEntity
import com.example.ninora.data.seed.SampleDataSeeder
import com.example.ninora.domain.model.ActivityRecommendation
import com.example.ninora.domain.model.EmergencyContact
import com.example.ninora.domain.model.FamilyMember
import com.example.ninora.domain.model.Medication
import com.example.ninora.domain.model.MedicationStatus
import com.example.ninora.domain.model.MemoryItem
import com.example.ninora.domain.model.PhotoRecord
import com.example.ninora.domain.model.RoutineItem
import com.example.ninora.domain.model.UserProfile
import com.example.ninora.domain.model.UserRole
import com.example.ninora.domain.repository.ActivityRepository
import com.example.ninora.domain.repository.AuthRepository
import com.example.ninora.domain.repository.EmergencyRepository
import com.example.ninora.domain.repository.FamilyRepository
import com.example.ninora.domain.repository.MedicationRepository
import com.example.ninora.domain.repository.MemoryRepository
import com.example.ninora.domain.repository.PhotoRepository
import com.example.ninora.domain.repository.PreferencesRepository
import com.example.ninora.domain.repository.RoutineRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Offline-first local auth repository.
 * NOTE: Does NOT persist passwords. Replace/extend with Firebase Auth after google-services.json is configured.
 */
@Singleton
class LocalAuthRepository @Inject constructor(
    private val userDao: UserDao,
    private val preferencesRepository: PreferencesRepository,
    private val seeder: SampleDataSeeder
) : AuthRepository {

    override suspend fun login(
        identifier: String,
        password: String,
        role: UserRole
    ): NinoraResult<UserProfile> {
        return try {
            seeder.seedIfEmpty()
            val existing = userDao.findByIdentifier(identifier)
            val profile = existing?.toDomain()?.copy(role = role) ?: UserProfile(
                id = UUID.randomUUID().toString(),
                displayName = if (role == UserRole.CAREGIVER) "Ananya" else "Rajesh",
                emailOrPhone = identifier,
                role = role,
                preferredLanguage = "en",
                age = if (role == UserRole.ELDERLY) 72 else null
            )
            userDao.upsert(
                UserEntity(
                    id = profile.id,
                    displayName = profile.displayName,
                    emailOrPhone = profile.emailOrPhone,
                    role = profile.role.name,
                    preferredLanguage = profile.preferredLanguage,
                    age = profile.age
                )
            )
            preferencesRepository.setSession(profile.id, profile.displayName, profile.role)
            preferencesRepository.setSampleDataSeeded(true)
            NinoraResult.Success(profile)
        } catch (e: Exception) {
            NinoraResult.Error("Unable to sign in right now. Please try again.", e)
        }
    }

    override suspend fun loginWithVoice(role: UserRole): NinoraResult<UserProfile> {
        val label = if (role == UserRole.CAREGIVER) "voice.caregiver@ninora.local" else "voice.user@ninora.local"
        return login(identifier = label, password = "voice-verified-session", role = role)
    }

    override suspend fun logout() {
        preferencesRepository.clearSession()
    }
}

@Singleton
class OfflineFamilyRepository @Inject constructor(
    private val dao: FamilyMemberDao
) : FamilyRepository {
    override fun observeFamilyMembers(query: String): Flow<List<FamilyMember>> {
        val flow = if (query.isBlank()) dao.observeAll() else dao.search(query.trim())
        return flow.map { list -> list.map { it.toDomain() } }
    }

    override fun observeApprovedFamilyMembers(): Flow<List<FamilyMember>> =
        dao.observeApproved().map { list -> list.map { it.toDomain() } }

    override suspend fun addFamilyMember(member: FamilyMember) {
        dao.upsert(member.toEntity())
    }
}

@Singleton
class OfflineMemoryRepository @Inject constructor(
    private val dao: MemoryDao
) : MemoryRepository {
    override fun observeMemories(query: String, category: String?): Flow<List<MemoryItem>> =
        dao.filter(query.trim(), category).map { list -> list.map { it.toDomain() } }

    override fun observeApprovedMemories(): Flow<List<MemoryItem>> =
        dao.observeApproved().map { list -> list.map { it.toDomain() } }

    override suspend fun addMemory(memory: MemoryItem) {
        dao.upsert(memory.toEntity())
    }
}

@Singleton
class OfflineMedicationRepository @Inject constructor(
    private val dao: MedicationDao
) : MedicationRepository {
    override fun observeMedications(): Flow<List<Medication>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun markMedicationTaken(medicationId: String, takenAtLabel: String) {
        dao.updateStatus(
            id = medicationId,
            status = MedicationStatus.COMPLETED.name,
            takenAtLabel = takenAtLabel
        )
        dao.insertLog(
            MedicationLogEntity(
                medicationId = medicationId,
                action = "TAKEN",
                timestampMillis = System.currentTimeMillis(),
                note = "Confirmed at $takenAtLabel"
            )
        )
    }

    override suspend fun snoozeMedication(medicationId: String, minutes: Int) {
        dao.insertLog(
            MedicationLogEntity(
                medicationId = medicationId,
                action = "SNOOZED",
                timestampMillis = System.currentTimeMillis(),
                note = "Snoozed for $minutes minutes"
            )
        )
    }

    override suspend fun addMedication(medication: Medication) {
        dao.upsert(medication.toEntity())
    }
}

@Singleton
class OfflineRoutineRepository @Inject constructor(
    private val dao: RoutineDao
) : RoutineRepository {
    override fun observeRoutines(): Flow<List<RoutineItem>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun toggleRoutineCompleted(routineId: String, completed: Boolean) {
        dao.updateCompleted(routineId, completed)
        dao.insertLog(
            RoutineLogEntity(
                routineId = routineId,
                completed = completed,
                timestampMillis = System.currentTimeMillis()
            )
        )
    }

    override suspend fun addRoutine(routine: RoutineItem) {
        dao.upsert(routine.toEntity())
    }
}

@Singleton
class OfflineEmergencyRepository @Inject constructor(
    private val dao: EmergencyContactDao
) : EmergencyRepository {
    override fun observeContacts(): Flow<List<EmergencyContact>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }
}

@Singleton
class OfflinePhotoRepository @Inject constructor(
    private val dao: PhotoDao
) : PhotoRepository {
    override fun observePhotos(): Flow<List<PhotoRecord>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun savePhoto(photo: PhotoRecord) {
        dao.upsert(photo.toEntity())
    }
}

@Singleton
class OfflineActivityRepository @Inject constructor(
    private val dao: ActivityDao
) : ActivityRepository {
    override fun observeRecommendations(): Flow<List<ActivityRecommendation>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }
}
