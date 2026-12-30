package com.example.ninora.domain.model

import kotlinx.serialization.Serializable

enum class NotificationCategory {
    MEDICATION,
    ROUTINE,
    CAREGIVER,
    APPOINTMENT
}

data class AppNotification(
    val id: String,
    val title: String,
    val message: String,
    val category: NotificationCategory,
    val timestampMillis: Long,
    val isRead: Boolean = false,
    val actionRoute: String? = null
)

data class SyncStatus(
    val isFirebaseConfigured: Boolean,
    val modeLabel: String,
    val detailMessage: String,
    val lastLocalBackupMillis: Long? = null
)

@Serializable
data class BackupFamilyMember(
    val id: String,
    val name: String,
    val relationship: String,
    val description: String,
    val phoneNumber: String,
    val location: String,
    val isCaregiverApproved: Boolean
)

@Serializable
data class BackupMemory(
    val id: String,
    val title: String,
    val description: String,
    val dateLabel: String,
    val timestampMillis: Long,
    val category: String,
    val tagsCsv: String,
    val isCaregiverApproved: Boolean
)

@Serializable
data class BackupMedication(
    val id: String,
    val name: String,
    val dosage: String,
    val scheduledTime: String,
    val instructions: String,
    val caregiverNote: String,
    val status: String,
    val lastTakenAtLabel: String? = null
)

@Serializable
data class BackupRoutine(
    val id: String,
    val timeText: String,
    val title: String,
    val description: String,
    val period: String,
    val isCompleted: Boolean
)

@Serializable
data class BackupEmergencyContact(
    val id: String,
    val name: String,
    val relationship: String,
    val phoneNumber: String,
    val isPrimary: Boolean
)

@Serializable
data class BackupPhoto(
    val id: String,
    val uri: String,
    val title: String,
    val sceneLabel: String,
    val detectedObjectsCsv: String,
    val description: String,
    val linkedMemoryId: String? = null,
    val createdAtMillis: Long,
    val isCaregiverApproved: Boolean
)

@Serializable
data class BackupPayload(
    val schemaVersion: Int = 1,
    val exportedAtMillis: Long,
    val isDemoDataIncluded: Boolean = true,
    val familyMembers: List<BackupFamilyMember> = emptyList(),
    val memories: List<BackupMemory> = emptyList(),
    val medications: List<BackupMedication> = emptyList(),
    val routines: List<BackupRoutine> = emptyList(),
    val emergencyContacts: List<BackupEmergencyContact> = emptyList(),
    val photos: List<BackupPhoto> = emptyList()
)
