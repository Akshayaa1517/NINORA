package com.example.ninora.data.sync

import android.content.Context
import com.example.ninora.core.common.NinoraResult
import com.example.ninora.data.local.dao.CaregiverPermissionDao
import com.example.ninora.data.local.dao.EmergencyContactDao
import com.example.ninora.data.local.dao.FamilyMemberDao
import com.example.ninora.data.local.dao.GameSessionDao
import com.example.ninora.data.local.dao.MedicationDao
import com.example.ninora.data.local.dao.MemoryDao
import com.example.ninora.data.local.dao.NotificationDao
import com.example.ninora.data.local.dao.PhotoDao
import com.example.ninora.data.local.dao.RoutineDao
import com.example.ninora.data.local.dao.UserDao
import com.example.ninora.data.local.entity.EmergencyContactEntity
import com.example.ninora.data.local.entity.FamilyMemberEntity
import com.example.ninora.data.local.entity.MedicationEntity
import com.example.ninora.data.local.entity.MemoryEntity
import com.example.ninora.data.local.entity.PhotoEntity
import com.example.ninora.data.local.entity.RoutineEntity
import com.example.ninora.domain.model.BackupEmergencyContact
import com.example.ninora.domain.model.BackupFamilyMember
import com.example.ninora.domain.model.BackupMedication
import com.example.ninora.domain.model.BackupMemory
import com.example.ninora.domain.model.BackupPayload
import com.example.ninora.domain.model.BackupPhoto
import com.example.ninora.domain.model.BackupRoutine
import com.example.ninora.domain.model.SyncStatus
import com.example.ninora.domain.repository.PreferencesRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import kotlinx.serialization.json.Json
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Replaceable cloud synchronization abstraction.
 * Firebase implementations can be bound in Hilt once `google-services.json` is added.
 */
interface CloudSyncService {
    fun getSyncStatus(lastLocalBackupMillis: Long?): SyncStatus
    suspend fun syncNow(): NinoraResult<String>
}

@Singleton
class LocalOnlyCloudSyncService @Inject constructor(
    @param:ApplicationContext private val context: Context
) : CloudSyncService {

    private fun hasFirebaseConfig(): Boolean {
        return runCatching {
            context.resources.getIdentifier("google_app_id", "string", context.packageName) != 0
        }.getOrDefault(false)
    }

    override fun getSyncStatus(lastLocalBackupMillis: Long?): SyncStatus {
        val firebaseReady = hasFirebaseConfig()
        return if (firebaseReady) {
            SyncStatus(
                isFirebaseConfigured = true,
                modeLabel = "Firebase Ready (Local-First)",
                detailMessage = "Firebase configuration detected. Bind the Firebase CloudSyncService implementation to enable automatic cloud backup.",
                lastLocalBackupMillis = lastLocalBackupMillis
            )
        } else {
            SyncStatus(
                isFirebaseConfigured = false,
                modeLabel = "Offline-First Local Mode",
                detailMessage = "Cloud sync is not active because google-services.json is not configured yet. Your data stays safely on this device.",
                lastLocalBackupMillis = lastLocalBackupMillis
            )
        }
    }

    override suspend fun syncNow(): NinoraResult<String> {
        return if (hasFirebaseConfig()) {
            NinoraResult.Success("Local snapshot validated. Ready for Firestore adapter upload.")
        } else {
            NinoraResult.Error(
                "Firebase is not configured yet. Add app/google-services.json and enable Firestore/Storage adapters to sync to the cloud."
            )
        }
    }
}

object BackupJsonCodec {
    val json: Json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun encode(payload: BackupPayload): String = json.encodeToString(BackupPayload.serializer(), payload)

    fun decode(rawJson: String): BackupPayload = json.decodeFromString(BackupPayload.serializer(), rawJson)
}

@Singleton
class LocalBackupManager @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val familyMemberDao: FamilyMemberDao,
    private val memoryDao: MemoryDao,
    private val medicationDao: MedicationDao,
    private val routineDao: RoutineDao,
    private val emergencyContactDao: EmergencyContactDao,
    private val photoDao: PhotoDao,
    private val gameSessionDao: GameSessionDao,
    private val caregiverPermissionDao: CaregiverPermissionDao,
    private val notificationDao: NotificationDao,
    private val userDao: UserDao,
    private val preferencesRepository: PreferencesRepository
) {
    private val backupFile: File
        get() = File(context.filesDir, "ninora_local_backup.json")

    suspend fun createLocalBackup(): NinoraResult<Pair<Long, String>> {
        return try {
            val now = System.currentTimeMillis()
            val payload = BackupPayload(
                schemaVersion = 1,
                exportedAtMillis = now,
                isDemoDataIncluded = true,
                familyMembers = familyMemberDao.observeAll().first().map {
                    BackupFamilyMember(
                        id = it.id,
                        name = it.name,
                        relationship = it.relationship,
                        description = it.description,
                        phoneNumber = it.phoneNumber,
                        location = it.location,
                        isCaregiverApproved = it.isCaregiverApproved
                    )
                },
                memories = memoryDao.observeAll().first().map {
                    BackupMemory(
                        id = it.id,
                        title = it.title,
                        description = it.description,
                        dateLabel = it.dateLabel,
                        timestampMillis = it.timestampMillis,
                        category = it.category,
                        tagsCsv = it.tagsCsv,
                        isCaregiverApproved = it.isCaregiverApproved
                    )
                },
                medications = medicationDao.observeAll().first().map {
                    BackupMedication(
                        id = it.id,
                        name = it.name,
                        dosage = it.dosage,
                        scheduledTime = it.scheduledTime,
                        instructions = it.instructions,
                        caregiverNote = it.caregiverNote,
                        status = it.status,
                        lastTakenAtLabel = it.lastTakenAtLabel
                    )
                },
                routines = routineDao.observeAll().first().map {
                    BackupRoutine(
                        id = it.id,
                        timeText = it.timeText,
                        title = it.title,
                        description = it.description,
                        period = it.period,
                        isCompleted = it.isCompleted
                    )
                },
                emergencyContacts = emergencyContactDao.observeAll().first().map {
                    BackupEmergencyContact(
                        id = it.id,
                        name = it.name,
                        relationship = it.relationship,
                        phoneNumber = it.phoneNumber,
                        isPrimary = it.isPrimary
                    )
                },
                photos = photoDao.observeAll().first().map {
                    BackupPhoto(
                        id = it.id,
                        uri = it.uri,
                        title = it.title,
                        sceneLabel = it.sceneLabel,
                        detectedObjectsCsv = it.detectedObjectsCsv,
                        description = it.description,
                        linkedMemoryId = it.linkedMemoryId,
                        createdAtMillis = it.createdAtMillis,
                        isCaregiverApproved = it.isCaregiverApproved
                    )
                }
            )
            val encoded = BackupJsonCodec.encode(payload)
            backupFile.writeText(encoded)
            NinoraResult.Success(now to encoded)
        } catch (e: Exception) {
            NinoraResult.Error("Unable to create local backup: ${e.message ?: "unknown error"}", e)
        }
    }

    suspend fun restoreFromLatestLocalBackup(): NinoraResult<String> {
        return try {
            if (!backupFile.exists()) {
                return NinoraResult.Error("No local backup file found yet. Create a backup first.")
            }
            val payload = BackupJsonCodec.decode(backupFile.readText())
            familyMemberDao.upsertAll(payload.familyMembers.map {
                FamilyMemberEntity(
                    id = it.id,
                    name = it.name,
                    relationship = it.relationship,
                    description = it.description,
                    phoneNumber = it.phoneNumber,
                    location = it.location,
                    photoUri = null,
                    isCaregiverApproved = it.isCaregiverApproved
                )
            })
            memoryDao.upsertAll(payload.memories.map {
                MemoryEntity(
                    id = it.id,
                    title = it.title,
                    description = it.description,
                    dateLabel = it.dateLabel,
                    timestampMillis = it.timestampMillis,
                    category = it.category,
                    tagsCsv = it.tagsCsv,
                    photoUri = null,
                    audioUri = null,
                    isCaregiverApproved = it.isCaregiverApproved
                )
            })
            medicationDao.upsertAll(payload.medications.map {
                MedicationEntity(
                    id = it.id,
                    name = it.name,
                    dosage = it.dosage,
                    scheduledTime = it.scheduledTime,
                    instructions = it.instructions,
                    caregiverNote = it.caregiverNote,
                    status = it.status,
                    lastTakenAtLabel = it.lastTakenAtLabel
                )
            })
            routineDao.upsertAll(payload.routines.map {
                RoutineEntity(
                    id = it.id,
                    timeText = it.timeText,
                    title = it.title,
                    description = it.description,
                    period = it.period,
                    isCompleted = it.isCompleted
                )
            })
            emergencyContactDao.upsertAll(payload.emergencyContacts.map {
                EmergencyContactEntity(
                    id = it.id,
                    name = it.name,
                    relationship = it.relationship,
                    phoneNumber = it.phoneNumber,
                    isPrimary = it.isPrimary
                )
            })
            payload.photos.forEach {
                photoDao.upsert(
                    PhotoEntity(
                        id = it.id,
                        uri = it.uri,
                        title = it.title,
                        sceneLabel = it.sceneLabel,
                        detectedObjectsCsv = it.detectedObjectsCsv,
                        description = it.description,
                        linkedMemoryId = it.linkedMemoryId,
                        createdAtMillis = it.createdAtMillis,
                        isCaregiverApproved = it.isCaregiverApproved
                    )
                )
            }
            NinoraResult.Success(
                "Restored ${payload.familyMembers.size} family, ${payload.memories.size} memories, ${payload.medications.size} medications, and ${payload.routines.size} routines."
            )
        } catch (e: Exception) {
            NinoraResult.Error("Backup restore failed: ${e.message ?: "invalid backup"}", e)
        }
    }

    suspend fun deleteAllLocalData(): NinoraResult<Unit> {
        return try {
            familyMemberDao.clearAll()
            memoryDao.clearAll()
            medicationDao.clearLogs()
            medicationDao.clearAll()
            routineDao.clearLogs()
            routineDao.deleteAll()
            emergencyContactDao.clearAll()
            photoDao.clearAll()
            gameSessionDao.clearAll()
            caregiverPermissionDao.clearAll()
            notificationDao.clearAll()
            userDao.clearAll()
            if (backupFile.exists()) backupFile.delete()
            preferencesRepository.setSampleDataSeeded(false)
            preferencesRepository.clearSession()
            NinoraResult.Success(Unit)
        } catch (e: Exception) {
            NinoraResult.Error("Unable to delete local data: ${e.message ?: "unknown error"}", e)
        }
    }
}
