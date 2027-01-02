package com.example.ninora.domain.model

enum class UserRole {
    ELDERLY,
    CAREGIVER
}

enum class MedicationStatus {
    COMPLETED,
    PENDING,
    UPCOMING
}

enum class MemoryCategory(val label: String, val tamilLabel: String) {
    ALL("All Memories", "அனைத்தும்"),
    FAMILY_EVENTS("Family Events", "குடும்ப நிகழ்வுகள்"),
    BIRTHDAYS("Birthdays", "பிறந்தநாட்கள்"),
    MY_LIFE("My Life", "என் வாழ்க்கை")
}

data class UserProfile(
    val id: String,
    val displayName: String,
    val emailOrPhone: String,
    val role: UserRole,
    val preferredLanguage: String = "en",
    val age: Int? = null
)

data class FamilyMember(
    val id: String,
    val name: String,
    val relationship: String,
    val description: String,
    val phoneNumber: String = "",
    val location: String = "",
    val photoUri: String? = null,
    val isCaregiverApproved: Boolean = true
)

data class MemoryItem(
    val id: String,
    val title: String,
    val description: String,
    val dateLabel: String,
    val timestampMillis: Long,
    val category: MemoryCategory,
    val tags: List<String>,
    val photoUri: String? = null,
    val audioUri: String? = null,
    val isCaregiverApproved: Boolean = true
)

data class Medication(
    val id: String,
    val name: String,
    val dosage: String,
    val scheduledTime: String,
    val instructions: String,
    val caregiverNote: String = "",
    val status: MedicationStatus = MedicationStatus.UPCOMING,
    val lastTakenAtLabel: String? = null
)

data class RoutineItem(
    val id: String,
    val timeText: String,
    val title: String,
    val description: String,
    val period: String,
    val isCompleted: Boolean = false
)

data class EmergencyContact(
    val id: String,
    val name: String,
    val relationship: String,
    val phoneNumber: String,
    val isPrimary: Boolean = false
)

data class AssistantMessage(
    val id: String,
    val text: String,
    val isFromUser: Boolean,
    val isVerified: Boolean = false,
    val relatedPhotoUri: String? = null,
    val relatedTitle: String? = null,
    val timestampMillis: Long = System.currentTimeMillis()
)

data class AppPreferences(
    val isLoggedIn: Boolean = false,
    val userId: String = "",
    val userName: String = "",
    val userRole: UserRole = UserRole.ELDERLY,
    val languageCode: String = "en",
    val fontScaleMultiplier: Float = 1.0f,
    val darkThemeEnabled: Boolean = false,
    val reducedMotion: Boolean = false,
    val voiceGuidanceEnabled: Boolean = true,
    val sampleDataSeeded: Boolean = false,
    val userEmail: String = "rajesh.kumar@family.com",
    val userPhone: String = "+91 98765 43210",
    val userAge: Int? = 72,
    val userPhotoUri: String? = null
)
