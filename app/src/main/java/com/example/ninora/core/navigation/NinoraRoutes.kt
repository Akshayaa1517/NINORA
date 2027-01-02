package com.example.ninora.core.navigation

import kotlinx.serialization.Serializable

sealed interface NinoraRoute {
    // Phase 1 Routes (Screens 01–06)
    @Serializable data object Splash : NinoraRoute
    @Serializable data object Login : NinoraRoute
    @Serializable data object Home : NinoraRoute
    @Serializable data object MemoryAssistant : NinoraRoute
    @Serializable data object FamilyMemoryBook : NinoraRoute
    @Serializable data object MemoryJournal : NinoraRoute
    @Serializable data object MedicationReminders : NinoraRoute

    // Phase 2 Routes (Screens 07–12)
    @Serializable data object PersonalJournal : NinoraRoute
    @Serializable data object PhotoUnderstanding : NinoraRoute
    @Serializable data object DailyRoutine : NinoraRoute
    @Serializable data object ActivityRecommendations : NinoraRoute
    @Serializable data object VoiceAssistant : NinoraRoute
    @Serializable data object EmergencyAssistance : NinoraRoute

    // Phase 3 Routes (Screens 13–20)
    @Serializable data object PictureMatchingGame : NinoraRoute
    @Serializable data object MissingObjectGame : NinoraRoute
    @Serializable data object RoutineOrderingGame : NinoraRoute
    @Serializable data object ObjectCategorizationGame : NinoraRoute
    @Serializable data object CaregiverAccess : NinoraRoute
    @Serializable data object UserProfile : NinoraRoute
    @Serializable data object PicturePuzzleGame : NinoraRoute
    @Serializable data object GameCompletion : NinoraRoute

    // Phase 4 Routes (Caregiver Hub + Screens 21–30)
    @Serializable data object CaregiverDashboard : NinoraRoute
    @Serializable data object AddMedication : NinoraRoute
    @Serializable data object ManageRoutine : NinoraRoute
    @Serializable data object EmergencyContactSetup : NinoraRoute
    @Serializable data object EngagementReports : NinoraRoute
    @Serializable data object AddFamilyMember : NinoraRoute
    @Serializable data object MemorySearch : NinoraRoute
    @Serializable data object RoutineNotification : NinoraRoute
    @Serializable data object MedicationNotification : NinoraRoute
    @Serializable data object LanguageAudioSettings : NinoraRoute
    @Serializable data object CaregiverActivityLog : NinoraRoute

    // Phase 5 Routes (Screens 31–36)
    @Serializable data object ManageMemoriesTags : NinoraRoute
    @Serializable data object LinkedAccountsSharing : NinoraRoute
    @Serializable data object MemoryQuizGame : NinoraRoute
    @Serializable data object TamilInterface : NinoraRoute
    @Serializable data object HelpAccessibilityGuide : NinoraRoute
    @Serializable data object BackupSyncSettings : NinoraRoute
    @Serializable data object Settings : NinoraRoute

    // Personalized Music Feature Routes
    @Serializable data object MusicHome : NinoraRoute
    @Serializable data object MusicPreferences : NinoraRoute
    @Serializable data object MusicPlayer : NinoraRoute
}
