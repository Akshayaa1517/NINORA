package com.example.ninora.domain.model

enum class GameType(val displayTitle: String) {
    PICTURE_MATCHING("Picture Matching Game"),
    MISSING_OBJECT("Find the Missing Object"),
    ROUTINE_ORDERING("Daily Routine Ordering"),
    OBJECT_CATEGORIZATION("Object Categorization"),
    PICTURE_PUZZLE("Picture Puzzle"),
    MEMORY_QUIZ("Personal Memory Quiz")
}

data class GameSession(
    val id: String,
    val gameType: GameType,
    val gameTitle: String,
    val scorePercent: Int,
    val itemsCompleted: Int,
    val totalItems: Int,
    val moodFeedback: String? = null,
    val completedAtMillis: Long = System.currentTimeMillis()
)

data class CaregiverPermissions(
    val id: String = "primary",
    val caregiverName: String = "Ananya Kumar",
    val caregiverRelation: String = "Daughter • Primary Caregiver",
    val isVerified: Boolean = true,
    val canViewRoutineLogs: Boolean = true,
    val canEditMedications: Boolean = true,
    val canEditMemories: Boolean = true,
    val receiveMissedAlerts: Boolean = true
)
