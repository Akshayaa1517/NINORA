package com.example.ninora.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String,
    val displayName: String,
    val emailOrPhone: String,
    val role: String,
    val preferredLanguage: String,
    val age: Int?
)

@Entity(tableName = "family_members")
data class FamilyMemberEntity(
    @PrimaryKey val id: String,
    val name: String,
    val relationship: String,
    val description: String,
    val phoneNumber: String,
    val location: String,
    val photoUri: String?,
    val isCaregiverApproved: Boolean
)

@Entity(tableName = "memories")
data class MemoryEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val dateLabel: String,
    val timestampMillis: Long,
    val category: String,
    val tagsCsv: String,
    val photoUri: String?,
    val audioUri: String?,
    val isCaregiverApproved: Boolean
)

@Entity(tableName = "medications")
data class MedicationEntity(
    @PrimaryKey val id: String,
    val name: String,
    val dosage: String,
    val scheduledTime: String,
    val instructions: String,
    val caregiverNote: String,
    val status: String,
    val lastTakenAtLabel: String?
)

@Entity(tableName = "medication_logs")
data class MedicationLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val medicationId: String,
    val action: String,
    val timestampMillis: Long,
    val note: String?
)

@Entity(tableName = "routines")
data class RoutineEntity(
    @PrimaryKey val id: String,
    val timeText: String,
    val title: String,
    val description: String,
    val period: String,
    val isCompleted: Boolean
)

@Entity(tableName = "emergency_contacts")
data class EmergencyContactEntity(
    @PrimaryKey val id: String,
    val name: String,
    val relationship: String,
    val phoneNumber: String,
    val isPrimary: Boolean
)

@Entity(tableName = "photos")
data class PhotoEntity(
    @PrimaryKey val id: String,
    val uri: String,
    val title: String,
    val sceneLabel: String,
    val detectedObjectsCsv: String,
    val description: String,
    val linkedMemoryId: String?,
    val createdAtMillis: Long,
    val isCaregiverApproved: Boolean
)

@Entity(tableName = "routine_logs")
data class RoutineLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val routineId: String,
    val completed: Boolean,
    val timestampMillis: Long
)

@Entity(tableName = "activities")
data class ActivityEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val category: String,
    val difficulty: String,
    val encouragement: String,
    val interestTag: String,
    val isTopRecommendation: Boolean
)

@Entity(tableName = "game_sessions")
data class GameSessionEntity(
    @PrimaryKey val id: String,
    val gameType: String,
    val gameTitle: String,
    val scorePercent: Int,
    val itemsCompleted: Int,
    val totalItems: Int,
    val moodFeedback: String?,
    val completedAtMillis: Long
)

@Entity(tableName = "caregiver_permissions")
data class CaregiverPermissionEntity(
    @PrimaryKey val id: String = "primary",
    val caregiverName: String,
    val caregiverRelation: String,
    val isVerified: Boolean,
    val canViewRoutineLogs: Boolean,
    val canEditMedications: Boolean,
    val canEditMemories: Boolean,
    val receiveMissedAlerts: Boolean
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey val id: String,
    val title: String,
    val message: String,
    val category: String,
    val timestampMillis: Long,
    val isRead: Boolean = false,
    val actionRoute: String? = null
)
