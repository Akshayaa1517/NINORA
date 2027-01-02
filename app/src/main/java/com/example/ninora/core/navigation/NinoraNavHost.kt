package com.example.ninora.core.navigation

import android.content.Intent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Label
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.net.toUri
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ninora.R
import com.example.ninora.core.components.BottomNavItem
import com.example.ninora.core.components.BottomNavigationBar
import com.example.ninora.domain.model.AppPreferences
import com.example.ninora.domain.model.GameType
import com.example.ninora.domain.model.MedicationStatus
import com.example.ninora.domain.model.UserRole
import com.example.ninora.feature.activity.ActivityRecommendationScreen
import com.example.ninora.feature.activity.ActivityRecommendationViewModel
import com.example.ninora.feature.authentication.LoginScreen
import com.example.ninora.feature.authentication.LoginViewModel
import com.example.ninora.feature.braingames.BrainGamesViewModel
import com.example.ninora.feature.braingames.CategorizationScreen
import com.example.ninora.feature.braingames.GameCompletionScreen
import com.example.ninora.feature.braingames.MemoryQuizScreen
import com.example.ninora.feature.braingames.MemoryQuizViewModel
import com.example.ninora.feature.braingames.MissingObjectScreen
import com.example.ninora.feature.braingames.PictureMatchingScreen
import com.example.ninora.feature.braingames.PicturePuzzleScreen
import com.example.ninora.feature.braingames.RoutineOrderingScreen
import com.example.ninora.feature.caregiver.AddFamilyMemberScreen
import com.example.ninora.feature.caregiver.CaregiverAccessScreen
import com.example.ninora.feature.caregiver.CaregiverAccessViewModel
import com.example.ninora.feature.caregiver.CaregiverActivityLogScreen
import com.example.ninora.feature.caregiver.CaregiverDashboardScreen
import com.example.ninora.feature.caregiver.CaregiverOpsViewModel
import com.example.ninora.feature.emergency.EmergencyAssistanceScreen
import com.example.ninora.feature.emergency.EmergencyAssistanceViewModel
import com.example.ninora.feature.emergency.EmergencyContactSetupScreen
import com.example.ninora.feature.family.FamilyMemoryBookScreen
import com.example.ninora.feature.family.FamilyMemoryBookViewModel
import com.example.ninora.feature.home.HomeScreen
import com.example.ninora.feature.home.HomeViewModel
import com.example.ninora.feature.journal.MemoryJournalScreen
import com.example.ninora.feature.journal.MemoryJournalViewModel
import com.example.ninora.feature.journal.MemorySearchScreen
import com.example.ninora.feature.journal.PersonalJournalScreen
import com.example.ninora.feature.medication.AddMedicationScreen
import com.example.ninora.feature.medication.MedicationRemindersScreen
import com.example.ninora.feature.medication.MedicationRemindersViewModel
import com.example.ninora.feature.memories.ManageMemoriesTagsScreen
import com.example.ninora.feature.memories.ManageMemoriesViewModel
import com.example.ninora.feature.memoryassistant.MemoryAssistantScreen
import com.example.ninora.feature.memoryassistant.MemoryAssistantViewModel
import com.example.ninora.feature.music.MusicHomeScreen
import com.example.ninora.feature.music.MusicPlayerScreen
import com.example.ninora.feature.music.MusicPreferencesScreen
import com.example.ninora.feature.music.MusicViewModel
import com.example.ninora.feature.notifications.MedicationNotificationScreen
import com.example.ninora.feature.notifications.RoutineNotificationScreen
import com.example.ninora.feature.photomemory.PhotoUnderstandingScreen
import com.example.ninora.feature.photomemory.PhotoUnderstandingViewModel
import com.example.ninora.feature.profile.SettingsScreen
import com.example.ninora.feature.profile.UserProfileScreen
import com.example.ninora.feature.splash.SplashScreen
import com.example.ninora.feature.reports.EngagementReportsScreen
import com.example.ninora.feature.routine.DailyRoutineScreen
import com.example.ninora.feature.routine.DailyRoutineViewModel
import com.example.ninora.feature.routine.ManageRoutineScreen
import com.example.ninora.feature.settings.BackupSyncSettingsScreen
import com.example.ninora.feature.settings.BackupSyncViewModel
import com.example.ninora.feature.settings.HelpAccessibilityGuideScreen
import com.example.ninora.feature.settings.LanguageAudioSettingsScreen
import com.example.ninora.feature.settings.LanguageAudioSettingsViewModel
import com.example.ninora.feature.settings.LinkedAccountsSharingScreen
import com.example.ninora.feature.settings.LinkedAccountsViewModel
import com.example.ninora.feature.settings.TamilInterfaceScreen
import com.example.ninora.feature.voiceassistant.VoiceAssistantScreen
import com.example.ninora.feature.voiceassistant.VoiceAssistantViewModel

@Composable
fun NinoraNavHost(
    preferences: AppPreferences,
    onLanguageChange: (String) -> Unit,
    onFontScaleChange: (Float) -> Unit,
    onDarkThemeChange: (Boolean) -> Unit,
    onReducedMotionChange: (Boolean) -> Unit,
    onUpdateProfile: (String, String, String, Int?, String?) -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    val context = LocalContext.current
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val brainGamesVm: BrainGamesViewModel = hiltViewModel()
    val caregiverOpsVm: CaregiverOpsViewModel = hiltViewModel()
    val musicVm: MusicViewModel = hiltViewModel()

    val startDestination: NinoraRoute = NinoraRoute.Splash

    val onCallPhone: (String) -> Unit = { phone ->
        val clean = phone.trim()
        if (clean.isNotEmpty()) {
            val dialIntent = Intent(Intent.ACTION_DIAL, "tel:$clean".toUri())
            runCatching { context.startActivity(dialIntent) }
        }
    }

    val onShareText: (String, String) -> Unit = { subject, body ->
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, body)
        }
        runCatching {
            context.startActivity(Intent.createChooser(shareIntent, subject))
        }
    }

    val isInCaregiverSection = currentDestination?.hasRoute<NinoraRoute.CaregiverDashboard>() == true ||
        currentDestination?.hasRoute<NinoraRoute.AddMedication>() == true ||
        currentDestination?.hasRoute<NinoraRoute.ManageRoutine>() == true ||
        currentDestination?.hasRoute<NinoraRoute.EmergencyContactSetup>() == true ||
        currentDestination?.hasRoute<NinoraRoute.EngagementReports>() == true ||
        currentDestination?.hasRoute<NinoraRoute.AddFamilyMember>() == true ||
        currentDestination?.hasRoute<NinoraRoute.CaregiverActivityLog>() == true ||
        currentDestination?.hasRoute<NinoraRoute.ManageMemoriesTags>() == true ||
        currentDestination?.hasRoute<NinoraRoute.LinkedAccountsSharing>() == true ||
        currentDestination?.hasRoute<NinoraRoute.BackupSyncSettings>() == true

    val useCaregiverBar = isInCaregiverSection || preferences.userRole == UserRole.CAREGIVER

    val elderlyBottomItems = listOf(
        BottomNavItem("home", stringResource(R.string.nav_home), Icons.Rounded.Home),
        BottomNavItem("family", stringResource(R.string.nav_memories), Icons.Rounded.Groups),
        BottomNavItem("assistant", stringResource(R.string.nav_assistant), Icons.Rounded.Mic, isPrimaryCenter = true),
        BottomNavItem("profile", stringResource(R.string.nav_profile), Icons.Rounded.Person),
        BottomNavItem("settings", "Settings", Icons.Rounded.Settings)
    )

    val caregiverBottomItems = listOf(
        BottomNavItem("cg_hub", "Hub", Icons.Rounded.AdminPanelSettings),
        BottomNavItem("cg_reports", "Reports", Icons.Rounded.Assessment),
        BottomNavItem("cg_logs", "Alerts", Icons.Rounded.History),
        BottomNavItem("profile", stringResource(R.string.nav_profile), Icons.Rounded.Person),
        BottomNavItem("settings", "Settings", Icons.Rounded.Settings)
    )

    val selectedTabKey = if (useCaregiverBar) {
        when {
            currentDestination?.hasRoute<NinoraRoute.EngagementReports>() == true -> "cg_reports"
            currentDestination?.hasRoute<NinoraRoute.CaregiverActivityLog>() == true -> "cg_logs"
            currentDestination?.hasRoute<NinoraRoute.ManageMemoriesTags>() == true ||
                currentDestination?.hasRoute<NinoraRoute.MemorySearch>() == true ||
                currentDestination?.hasRoute<NinoraRoute.FamilyMemoryBook>() == true -> "cg_tags"
            currentDestination?.hasRoute<NinoraRoute.Settings>() == true ||
                currentDestination?.hasRoute<NinoraRoute.LanguageAudioSettings>() == true ||
                currentDestination?.hasRoute<NinoraRoute.TamilInterface>() == true ||
                currentDestination?.hasRoute<NinoraRoute.HelpAccessibilityGuide>() == true ||
                currentDestination?.hasRoute<NinoraRoute.BackupSyncSettings>() == true ||
                currentDestination?.hasRoute<NinoraRoute.LinkedAccountsSharing>() == true ||
                currentDestination?.hasRoute<NinoraRoute.EmergencyContactSetup>() == true ||
                currentDestination?.hasRoute<NinoraRoute.CaregiverAccess>() == true -> "settings"
            currentDestination?.hasRoute<NinoraRoute.UserProfile>() == true -> "profile"
            else -> "cg_hub"
        }
    } else {
        when {
            currentDestination?.hasRoute<NinoraRoute.Home>() == true ||
                currentDestination?.hasRoute<NinoraRoute.DailyRoutine>() == true ||
                currentDestination?.hasRoute<NinoraRoute.MedicationReminders>() == true ||
                currentDestination?.hasRoute<NinoraRoute.RoutineNotification>() == true ||
                currentDestination?.hasRoute<NinoraRoute.MedicationNotification>() == true ||
                currentDestination?.hasRoute<NinoraRoute.MusicHome>() == true ||
                currentDestination?.hasRoute<NinoraRoute.MusicPreferences>() == true ||
                currentDestination?.hasRoute<NinoraRoute.MusicPlayer>() == true ||
                currentDestination?.hasRoute<NinoraRoute.EmergencyAssistance>() == true -> "home"
            currentDestination?.hasRoute<NinoraRoute.FamilyMemoryBook>() == true ||
                currentDestination?.hasRoute<NinoraRoute.MemoryJournal>() == true ||
                currentDestination?.hasRoute<NinoraRoute.MemorySearch>() == true ||
                currentDestination?.hasRoute<NinoraRoute.PersonalJournal>() == true ||
                currentDestination?.hasRoute<NinoraRoute.PhotoUnderstanding>() == true -> "family"
            currentDestination?.hasRoute<NinoraRoute.MemoryAssistant>() == true ||
                currentDestination?.hasRoute<NinoraRoute.VoiceAssistant>() == true -> "assistant"
            currentDestination?.hasRoute<NinoraRoute.ActivityRecommendations>() == true ||
                currentDestination?.hasRoute<NinoraRoute.PictureMatchingGame>() == true ||
                currentDestination?.hasRoute<NinoraRoute.MissingObjectGame>() == true ||
                currentDestination?.hasRoute<NinoraRoute.RoutineOrderingGame>() == true ||
                currentDestination?.hasRoute<NinoraRoute.ObjectCategorizationGame>() == true ||
                currentDestination?.hasRoute<NinoraRoute.PicturePuzzleGame>() == true ||
                currentDestination?.hasRoute<NinoraRoute.MemoryQuizGame>() == true ||
                currentDestination?.hasRoute<NinoraRoute.GameCompletion>() == true -> "games"
            currentDestination?.hasRoute<NinoraRoute.Settings>() == true ||
                currentDestination?.hasRoute<NinoraRoute.LanguageAudioSettings>() == true ||
                currentDestination?.hasRoute<NinoraRoute.TamilInterface>() == true ||
                currentDestination?.hasRoute<NinoraRoute.HelpAccessibilityGuide>() == true ||
                currentDestination?.hasRoute<NinoraRoute.BackupSyncSettings>() == true ||
                currentDestination?.hasRoute<NinoraRoute.LinkedAccountsSharing>() == true ||
                currentDestination?.hasRoute<NinoraRoute.EmergencyContactSetup>() == true ||
                currentDestination?.hasRoute<NinoraRoute.CaregiverAccess>() == true -> "settings"
            currentDestination?.hasRoute<NinoraRoute.UserProfile>() == true -> "profile"
            else -> "home"
        }
    }

    val showBottomBar = currentDestination != null &&
        !currentDestination.hasRoute<NinoraRoute.Login>() &&
        !currentDestination.hasRoute<NinoraRoute.VoiceAssistant>() &&
        !currentDestination.hasRoute<NinoraRoute.MusicPlayer>() &&
        !currentDestination.hasRoute<NinoraRoute.Splash>()

    fun navigateTopLevel(route: NinoraRoute) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun launchGame(gameType: GameType) {
        val route = when (gameType) {
            GameType.PICTURE_MATCHING -> NinoraRoute.PictureMatchingGame
            GameType.MISSING_OBJECT -> NinoraRoute.MissingObjectGame
            GameType.ROUTINE_ORDERING -> NinoraRoute.RoutineOrderingGame
            GameType.OBJECT_CATEGORIZATION -> NinoraRoute.ObjectCategorizationGame
            GameType.PICTURE_PUZZLE -> NinoraRoute.PicturePuzzleGame
            GameType.MEMORY_QUIZ -> NinoraRoute.MemoryQuizGame
        }
        navController.navigate(route)
    }

    fun completeGame(type: GameType, scorePercent: Int, completed: Int, total: Int) {
        brainGamesVm.recordCompletedGame(type, scorePercent, completed, total)
        navController.navigate(NinoraRoute.GameCompletion) {
            popUpTo(NinoraRoute.ActivityRecommendations) { inclusive = false }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        bottomBar = {
            if (showBottomBar) {
                BottomNavigationBar(
                    items = if (useCaregiverBar) caregiverBottomItems else elderlyBottomItems,
                    selectedRouteKey = selectedTabKey,
                    onItemClick = { item ->
                        when (item.routeKey) {
                            "home" -> navigateTopLevel(NinoraRoute.Home)
                            "family" -> navigateTopLevel(NinoraRoute.FamilyMemoryBook)
                            "assistant" -> navigateTopLevel(NinoraRoute.MemoryAssistant)
                            "games" -> navigateTopLevel(NinoraRoute.ActivityRecommendations)
                            "cg_hub" -> navigateTopLevel(NinoraRoute.CaregiverDashboard)
                            "cg_reports" -> navigateTopLevel(NinoraRoute.EngagementReports)
                            "cg_logs" -> navigateTopLevel(NinoraRoute.CaregiverActivityLog)
                            "cg_tags" -> navigateTopLevel(NinoraRoute.ManageMemoriesTags)
                            "profile" -> navigateTopLevel(NinoraRoute.UserProfile)
                            "settings" -> navigateTopLevel(NinoraRoute.Settings)
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            // ===== SPLASH SCREEN =====
            composable<NinoraRoute.Splash> {
                SplashScreen(
                    onSplashFinished = {
                        val dest = if (preferences.isLoggedIn) {
                            if (preferences.userRole == UserRole.CAREGIVER) {
                                NinoraRoute.CaregiverDashboard
                            } else {
                                NinoraRoute.Home
                            }
                        } else {
                            NinoraRoute.Login
                        }
                        navController.navigate(dest) {
                            popUpTo<NinoraRoute.Splash> { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                )
            }

            // ===== PHASE 1 (Screens 01–06) =====
            composable<NinoraRoute.Login> {
                val vm: LoginViewModel = hiltViewModel()
                val state by vm.uiState.collectAsStateWithLifecycle()
                LoginScreen(
                    uiState = state,
                    onEvent = vm::onEvent,
                    onLoginSuccess = {
                        val dest = if (state.selectedRole == UserRole.CAREGIVER) {
                            NinoraRoute.CaregiverDashboard
                        } else {
                            NinoraRoute.Home
                        }
                        navController.navigate(dest) {
                            popUpTo<NinoraRoute.Login> { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable<NinoraRoute.Home> {
                val vm: HomeViewModel = hiltViewModel()
                val state by vm.uiState.collectAsStateWithLifecycle()
                HomeScreen(
                    uiState = state,
                    onEvent = vm::onEvent,
                    onNavigateAssistant = { navigateTopLevel(NinoraRoute.MemoryAssistant) },
                    onNavigateVoiceAssistant = { navController.navigate(NinoraRoute.VoiceAssistant) },
                    onNavigateFamily = { navigateTopLevel(NinoraRoute.FamilyMemoryBook) },
                    onNavigateJournal = { navigateTopLevel(NinoraRoute.MemoryJournal) },
                    onNavigatePersonalJournal = { navController.navigate(NinoraRoute.PersonalJournal) },
                    onNavigatePhotoUnderstanding = { navController.navigate(NinoraRoute.PhotoUnderstanding) },
                    onNavigateRoutine = { navController.navigate(NinoraRoute.DailyRoutine) },
                    onNavigateActivities = { navigateTopLevel(NinoraRoute.ActivityRecommendations) },
                    onNavigateMedications = { navController.navigate(NinoraRoute.MedicationReminders) },
                    onNavigateEmergency = { navController.navigate(NinoraRoute.EmergencyAssistance) },
                    onNavigateMusic = { navController.navigate(NinoraRoute.MusicHome) },
                    onNavigateCaregiverHub = { navController.navigate(NinoraRoute.CaregiverDashboard) }
                )
            }

            composable<NinoraRoute.MemoryAssistant> {
                val vm: MemoryAssistantViewModel = hiltViewModel()
                val state by vm.uiState.collectAsStateWithLifecycle()
                MemoryAssistantScreen(
                    uiState = state,
                    onEvent = vm::onEvent,
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable<NinoraRoute.FamilyMemoryBook> {
                val vm: FamilyMemoryBookViewModel = hiltViewModel()
                val state by vm.uiState.collectAsStateWithLifecycle()
                FamilyMemoryBookScreen(
                    uiState = state,
                    onEvent = vm::onEvent,
                    onBackClick = { navController.popBackStack() },
                    onCallPhone = onCallPhone
                )
            }

            composable<NinoraRoute.MemoryJournal> {
                val vm: MemoryJournalViewModel = hiltViewModel()
                val state by vm.uiState.collectAsStateWithLifecycle()
                MemoryJournalScreen(
                    uiState = state,
                    onEvent = vm::onEvent,
                    onBackClick = { navController.popBackStack() },
                    onOpenSearch = { navController.navigate(NinoraRoute.MemorySearch) },
                    onOpenManageTags = { navController.navigate(NinoraRoute.ManageMemoriesTags) }
                )
            }

            composable<NinoraRoute.MedicationReminders> {
                val vm: MedicationRemindersViewModel = hiltViewModel()
                val state by vm.uiState.collectAsStateWithLifecycle()
                MedicationRemindersScreen(
                    uiState = state,
                    onEvent = vm::onEvent,
                    onBackClick = { navController.popBackStack() },
                    onCallPhone = onCallPhone
                )
            }

            // ===== PHASE 2 (Screens 07–12) =====
            composable<NinoraRoute.PersonalJournal> {
                val vm: MemoryJournalViewModel = hiltViewModel()
                val state by vm.uiState.collectAsStateWithLifecycle()
                PersonalJournalScreen(
                    uiState = state,
                    onEvent = vm::onEvent,
                    onBackClick = { navController.popBackStack() },
                    onOpenPhotoUnderstanding = { navController.navigate(NinoraRoute.PhotoUnderstanding) }
                )
            }

            composable<NinoraRoute.PhotoUnderstanding> {
                val vm: PhotoUnderstandingViewModel = hiltViewModel()
                val state by vm.uiState.collectAsStateWithLifecycle()
                PhotoUnderstandingScreen(
                    uiState = state,
                    onEvent = vm::onEvent,
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable<NinoraRoute.DailyRoutine> {
                val vm: DailyRoutineViewModel = hiltViewModel()
                val state by vm.uiState.collectAsStateWithLifecycle()
                DailyRoutineScreen(
                    uiState = state,
                    onEvent = vm::onEvent,
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable<NinoraRoute.ActivityRecommendations> {
                val vm: ActivityRecommendationViewModel = hiltViewModel()
                val state by vm.uiState.collectAsStateWithLifecycle()
                ActivityRecommendationScreen(
                    uiState = state,
                    onEvent = vm::onEvent,
                    onStartGame = ::launchGame,
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable<NinoraRoute.VoiceAssistant> {
                val vm: VoiceAssistantViewModel = hiltViewModel()
                val state by vm.uiState.collectAsStateWithLifecycle()
                VoiceAssistantScreen(
                    uiState = state,
                    onEvent = vm::onEvent,
                    onBackClick = { navController.popBackStack() },
                    onOpenEmergency = { navController.navigate(NinoraRoute.EmergencyAssistance) },
                    onOpenFamily = { navigateTopLevel(NinoraRoute.FamilyMemoryBook) }
                )
            }

            composable<NinoraRoute.EmergencyAssistance> {
                val vm: EmergencyAssistanceViewModel = hiltViewModel()
                val state by vm.uiState.collectAsStateWithLifecycle()
                EmergencyAssistanceScreen(
                    uiState = state,
                    onEvent = vm::onEvent,
                    onBackClick = { navController.popBackStack() },
                    onCallPhone = onCallPhone
                )
            }

            // ===== PHASE 3 (Screens 13–20) =====
            composable<NinoraRoute.PictureMatchingGame> {
                PictureMatchingScreen(
                    onHintClick = brainGamesVm::speakHint,
                    onCompleted = { score, done, total ->
                        completeGame(GameType.PICTURE_MATCHING, score, done, total)
                    },
                    onExit = { navController.popBackStack() }
                )
            }

            composable<NinoraRoute.MissingObjectGame> {
                MissingObjectScreen(
                    onHintClick = brainGamesVm::speakHint,
                    onCompleted = { score, done, total ->
                        completeGame(GameType.MISSING_OBJECT, score, done, total)
                    },
                    onExit = { navController.popBackStack() }
                )
            }

            composable<NinoraRoute.RoutineOrderingGame> {
                RoutineOrderingScreen(
                    onHintClick = brainGamesVm::speakHint,
                    onCompleted = { score, done, total ->
                        completeGame(GameType.ROUTINE_ORDERING, score, done, total)
                    },
                    onExit = { navController.popBackStack() }
                )
            }

            composable<NinoraRoute.ObjectCategorizationGame> {
                CategorizationScreen(
                    onHintClick = brainGamesVm::speakHint,
                    onCompleted = { score, done, total ->
                        completeGame(GameType.OBJECT_CATEGORIZATION, score, done, total)
                    },
                    onExit = { navController.popBackStack() }
                )
            }

            composable<NinoraRoute.CaregiverAccess> {
                val vm: CaregiverAccessViewModel = hiltViewModel()
                val state by vm.uiState.collectAsStateWithLifecycle()
                CaregiverAccessScreen(
                    uiState = state,
                    viewModel = vm,
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable<NinoraRoute.UserProfile> {
                UserProfileScreen(
                    preferences = preferences,
                    onUpdateProfile = onUpdateProfile,
                    onOpenSettings = { navigateTopLevel(NinoraRoute.Settings) },
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable<NinoraRoute.Settings> {
                SettingsScreen(
                    preferences = preferences,
                    onLanguageChange = onLanguageChange,
                    onFontScaleChange = onFontScaleChange,
                    onDarkThemeChange = onDarkThemeChange,
                    onReducedMotionChange = onReducedMotionChange,
                    onOpenEmergencyContacts = { navController.navigate(NinoraRoute.EmergencyContactSetup) },
                    onOpenCaregiverLinks = { navController.navigate(NinoraRoute.CaregiverAccess) },
                    onOpenCaregiverHub = { navController.navigate(NinoraRoute.CaregiverDashboard) },
                    onOpenLanguageAudio = { navController.navigate(NinoraRoute.LanguageAudioSettings) },
                    onOpenTamilInterface = { navController.navigate(NinoraRoute.TamilInterface) },
                    onOpenLinkedAccounts = { navController.navigate(NinoraRoute.LinkedAccountsSharing) },
                    onOpenHelpGuide = { navController.navigate(NinoraRoute.HelpAccessibilityGuide) },
                    onOpenBackupSync = { navController.navigate(NinoraRoute.BackupSyncSettings) },
                    onLogout = {
                        onLogout()
                        navController.navigate(NinoraRoute.Login) {
                            popUpTo(0) { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable<NinoraRoute.PicturePuzzleGame> {
                PicturePuzzleScreen(
                    onHintClick = brainGamesVm::speakHint,
                    onCompleted = { score, done, total ->
                        completeGame(GameType.PICTURE_PUZZLE, score, done, total)
                    },
                    onExit = { navController.popBackStack() }
                )
            }

            composable<NinoraRoute.GameCompletion> {
                val progress by brainGamesVm.progressState.collectAsStateWithLifecycle()
                GameCompletionScreen(
                    uiState = progress,
                    onMoodSelected = brainGamesVm::saveMoodFeedback,
                    onPlayAudioPraise = brainGamesVm::speakHint,
                    onPlayNextGame = {
                        val lastType = progress.latestSession?.gameType ?: GameType.PICTURE_MATCHING
                        val next = GameType.entries[(lastType.ordinal + 1) % GameType.entries.size]
                        launchGame(next)
                    },
                    onBackToHub = { navigateTopLevel(NinoraRoute.ActivityRecommendations) }
                )
            }

            // ===== PHASE 4 (Caregiver Hub + Screens 21–30) =====
            composable<NinoraRoute.CaregiverDashboard> {
                val opsState by caregiverOpsVm.uiState.collectAsStateWithLifecycle()
                CaregiverDashboardScreen(
                    uiState = opsState,
                    unreadAlertsCount = opsState.unreadAlertsCount,
                    onOpenAddMedication = { navController.navigate(NinoraRoute.AddMedication) },
                    onOpenManageRoutine = { navController.navigate(NinoraRoute.ManageRoutine) },
                    onOpenEmergencySetup = { navController.navigate(NinoraRoute.EmergencyContactSetup) },
                    onOpenReports = { navController.navigate(NinoraRoute.EngagementReports) },
                    onOpenAddFamily = { navController.navigate(NinoraRoute.AddFamilyMember) },
                    onOpenMemorySearch = { navController.navigate(NinoraRoute.MemorySearch) },
                    onOpenRoutineNotification = { navController.navigate(NinoraRoute.RoutineNotification) },
                    onOpenMedicationNotification = { navController.navigate(NinoraRoute.MedicationNotification) },
                    onOpenLanguageAudio = { navController.navigate(NinoraRoute.LanguageAudioSettings) },
                    onOpenActivityLog = { navController.navigate(NinoraRoute.CaregiverActivityLog) },
                    onOpenManageTags = { navController.navigate(NinoraRoute.ManageMemoriesTags) },
                    onOpenLinkedAccounts = { navController.navigate(NinoraRoute.LinkedAccountsSharing) },
                    onOpenHelpGuide = { navController.navigate(NinoraRoute.HelpAccessibilityGuide) },
                    onOpenBackupSync = { navController.navigate(NinoraRoute.BackupSyncSettings) },
                    onBackClick = {
                        if (!navController.popBackStack()) {
                            navigateTopLevel(NinoraRoute.Home)
                        }
                    }
                )
            }

            // Screen 21: Caregiver – Add Medication
            composable<NinoraRoute.AddMedication> {
                AddMedicationScreen(
                    onSave = caregiverOpsVm::addMedication,
                    onCancel = { navController.popBackStack() }
                )
            }

            // Screen 22: Caregiver – Manage Daily Routine
            composable<NinoraRoute.ManageRoutine> {
                val opsState by caregiverOpsVm.uiState.collectAsStateWithLifecycle()
                ManageRoutineScreen(
                    routines = opsState.routines,
                    onAddRoutine = caregiverOpsVm::addRoutineItem,
                    onDeleteRoutine = caregiverOpsVm::deleteRoutineItem,
                    onDone = { navController.popBackStack() }
                )
            }

            // Screen 23: Emergency Contact Setup
            composable<NinoraRoute.EmergencyContactSetup> {
                val opsState by caregiverOpsVm.uiState.collectAsStateWithLifecycle()
                EmergencyContactSetupScreen(
                    contacts = opsState.contacts,
                    onAddContact = caregiverOpsVm::addEmergencyContact,
                    onSetPrimary = caregiverOpsVm::setPrimaryContact,
                    onDeleteContact = caregiverOpsVm::deleteEmergencyContact,
                    onDone = { navController.popBackStack() }
                )
            }

            // Screen 24: Cognitive Engagement Reports
            composable<NinoraRoute.EngagementReports> {
                val opsState by caregiverOpsVm.uiState.collectAsStateWithLifecycle()
                EngagementReportsScreen(
                    gamesPlayed = opsState.gamesPlayedCount,
                    averageScore = opsState.averageGameScore,
                    routineCompletionPercent = opsState.routineCompletionPercent,
                    onShareReport = { summary -> onShareText("NINORA Engagement Report", summary) },
                    onBackClick = { navController.popBackStack() }
                )
            }

            // Screen 25: Add Family Member and Memory
            composable<NinoraRoute.AddFamilyMember> {
                AddFamilyMemberScreen(
                    onSave = caregiverOpsVm::addFamilyMember,
                    onCancel = { navController.popBackStack() }
                )
            }

            // Screen 26: Memory Search and Exploration
            composable<NinoraRoute.MemorySearch> {
                val journalVm: MemoryJournalViewModel = hiltViewModel()
                val journalState by journalVm.uiState.collectAsStateWithLifecycle()
                val familyVm: FamilyMemoryBookViewModel = hiltViewModel()
                val familyState by familyVm.uiState.collectAsStateWithLifecycle()
                MemorySearchScreen(
                    uiState = journalState,
                    familyMembers = familyState.members,
                    onEvent = journalVm::onEvent,
                    onAskAssistant = { navigateTopLevel(NinoraRoute.MemoryAssistant) },
                    onBackClick = { navController.popBackStack() }
                )
            }

            // Screen 27: Daily Routine Notification
            composable<NinoraRoute.RoutineNotification> {
                val opsState by caregiverOpsVm.uiState.collectAsStateWithLifecycle()
                val nextRoutine = opsState.routines.firstOrNull { !it.isCompleted } ?: opsState.routines.firstOrNull()
                RoutineNotificationScreen(
                    nextRoutine = nextRoutine,
                    feedbackBanner = opsState.feedbackBanner,
                    onCompleteNow = caregiverOpsVm::completeRoutineNow,
                    onSnooze = caregiverOpsVm::snoozeReminder,
                    onOpenFullRoutine = { navController.navigate(NinoraRoute.DailyRoutine) },
                    onBackClick = { navController.popBackStack() }
                )
            }

            // Screen 28: Medication Reminder Notification
            composable<NinoraRoute.MedicationNotification> {
                val opsState by caregiverOpsVm.uiState.collectAsStateWithLifecycle()
                val pendingMed = opsState.medications.firstOrNull { it.status == MedicationStatus.PENDING }
                    ?: opsState.medications.firstOrNull { it.status == MedicationStatus.UPCOMING }
                val primaryContact = opsState.contacts.firstOrNull { it.isPrimary } ?: opsState.contacts.firstOrNull()
                MedicationNotificationScreen(
                    pendingMedication = pendingMed,
                    primaryCaregiver = primaryContact,
                    feedbackBanner = opsState.feedbackBanner,
                    onMarkTakenNow = caregiverOpsVm::markMedicationTakenNow,
                    onSnooze = caregiverOpsVm::snoozeReminder,
                    onCallCaregiver = onCallPhone,
                    onOpenMedicationList = { navController.navigate(NinoraRoute.MedicationReminders) },
                    onBackClick = { navController.popBackStack() }
                )
            }

            // Screen 29: Language and Audio Settings
            composable<NinoraRoute.LanguageAudioSettings> {
                val vm: LanguageAudioSettingsViewModel = hiltViewModel()
                val audioSettings by vm.audioSettings.collectAsStateWithLifecycle()
                LanguageAudioSettingsScreen(
                    languageCode = preferences.languageCode,
                    audioSettings = audioSettings,
                    onLanguageChange = onLanguageChange,
                    onUpdateAudio = vm::updateSettings,
                    onTestVoice = { vm.testVoice(preferences.languageCode) },
                    onOpenTamilInterface = { navController.navigate(NinoraRoute.TamilInterface) },
                    onBackClick = { navController.popBackStack() }
                )
            }

            // Screen 30: Caregiver Activity Log and Alerts
            composable<NinoraRoute.CaregiverActivityLog> {
                val opsState by caregiverOpsVm.uiState.collectAsStateWithLifecycle()
                CaregiverActivityLogScreen(
                    activityLogs = opsState.activityLogs,
                    notifications = opsState.notifications,
                    onMarkNotificationRead = caregiverOpsVm::markNotificationRead,
                    onMarkAllRead = caregiverOpsVm::markAllNotificationsRead,
                    onBackClick = { navController.popBackStack() }
                )
            }

            // ===== PHASE 5 (Screens 31–36) =====
            // Screen 31: Manage Memories and Photo Tags
            composable<NinoraRoute.ManageMemoriesTags> {
                val vm: ManageMemoriesViewModel = hiltViewModel()
                val state by vm.uiState.collectAsStateWithLifecycle()
                ManageMemoriesTagsScreen(
                    uiState = state,
                    onUpdateMemory = vm::updateMemoryTags,
                    onDeleteMemory = vm::deleteMemory,
                    onUpdatePhoto = vm::updatePhotoMetadata,
                    onDeletePhoto = vm::deletePhoto,
                    onBackClick = { navController.popBackStack() }
                )
            }

            // Screen 32: Linked Accounts and Sharing
            composable<NinoraRoute.LinkedAccountsSharing> {
                val vm: LinkedAccountsViewModel = hiltViewModel()
                val state by vm.uiState.collectAsStateWithLifecycle()
                LinkedAccountsSharingScreen(
                    uiState = state,
                    onRegenerateCode = vm::regenerateCode,
                    onShareCode = { msg -> onShareText("NINORA Caregiver Invite", msg) },
                    onUpdatePermissions = vm::updatePermissions,
                    onOpenCaregiverPermissions = { navController.navigate(NinoraRoute.CaregiverAccess) },
                    onBackClick = { navController.popBackStack() }
                )
            }

            // Screen 33: Memory Quiz and Engagement
            composable<NinoraRoute.MemoryQuizGame> {
                val vm: MemoryQuizViewModel = hiltViewModel()
                val questions by vm.questions.collectAsStateWithLifecycle()
                MemoryQuizScreen(
                    questions = questions,
                    languageCode = preferences.languageCode,
                    onSpeak = vm::speakText,
                    onCompleted = { score, done, total ->
                        completeGame(GameType.MEMORY_QUIZ, score, done, total)
                    },
                    onExit = { navController.popBackStack() }
                )
            }

            // Screen 34: Complete Tamil Language Interface
            composable<NinoraRoute.TamilInterface> {
                val vm: LanguageAudioSettingsViewModel = hiltViewModel()
                TamilInterfaceScreen(
                    languageCode = preferences.languageCode,
                    onLanguageChange = onLanguageChange,
                    onSpeakTamilSample = { vm.testVoice("ta") },
                    onOpenAssistant = { navigateTopLevel(NinoraRoute.MemoryAssistant) },
                    onOpenFamily = { navigateTopLevel(NinoraRoute.FamilyMemoryBook) },
                    onOpenMedications = { navController.navigate(NinoraRoute.MedicationReminders) },
                    onOpenRoutine = { navController.navigate(NinoraRoute.DailyRoutine) },
                    onOpenGames = { navigateTopLevel(NinoraRoute.ActivityRecommendations) },
                    onOpenEmergency = { navController.navigate(NinoraRoute.EmergencyAssistance) },
                    onBackClick = { navController.popBackStack() }
                )
            }

            // Screen 35: Help and Accessibility Guide
            composable<NinoraRoute.HelpAccessibilityGuide> {
                HelpAccessibilityGuideScreen(
                    onReadGuideAloud = { text -> brainGamesVm.speakHint(text) },
                    onOpenLanguageAudio = { navController.navigate(NinoraRoute.LanguageAudioSettings) },
                    onOpenEmergency = { navController.navigate(NinoraRoute.EmergencyAssistance) },
                    onBackClick = { navController.popBackStack() }
                )
            }

            // Screen 36: Backup, Sync and Settings
            composable<NinoraRoute.BackupSyncSettings> {
                val vm: BackupSyncViewModel = hiltViewModel()
                val state by vm.uiState.collectAsStateWithLifecycle()
                LaunchedEffect(state.dataWiped) {
                    if (state.dataWiped) {
                        vm.consumeDataWiped()
                        navController.navigate(NinoraRoute.Login) {
                            popUpTo(0) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                }
                BackupSyncSettingsScreen(
                    uiState = state,
                    onUpdateSettings = vm::updateSettings,
                    onCreateBackup = vm::createBackup,
                    onRestoreBackup = vm::restoreBackup,
                    onShareBackupJson = { json -> onShareText("NINORA Local Backup JSON", json) },
                    onCloudSync = vm::triggerCloudSync,
                    onDeleteAllData = vm::deleteAllData,
                    onBackClick = { navController.popBackStack() }
                )
            }

            // ===== PERSONALIZED MUSIC FEATURE =====
            composable<NinoraRoute.MusicHome> {
                val musicState by musicVm.uiState.collectAsStateWithLifecycle()
                LaunchedEffect(musicState.isLoading, musicState.preferences.hasCompletedSetup) {
                    if (musicVm.shouldAutoOpenPreferences(musicState.preferences)) {
                        navController.navigate(NinoraRoute.MusicPreferences)
                    }
                }
                MusicHomeScreen(
                    uiState = musicState,
                    onSearchQueryChange = musicVm::onSearchQueryChange,
                    onLanguageSelected = musicVm::onLanguageFilterSelected,
                    onCategorySelected = musicVm::onCategoryFilterSelected,
                    onClearFilters = musicVm::clearFilters,
                    onSongClick = { song, queue ->
                        musicVm.playSong(song, queue)
                        navController.navigate(NinoraRoute.MusicPlayer)
                    },
                    onToggleFavourite = musicVm::toggleFavourite,
                    onOpenPreferences = { navController.navigate(NinoraRoute.MusicPreferences) },
                    onOpenPlayer = { navController.navigate(NinoraRoute.MusicPlayer) },
                    onMiniPlayPause = musicVm::togglePlayPause,
                    onMiniNext = musicVm::playNextSong,
                    onDismissStatus = musicVm::dismissStatusMessage,
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable<NinoraRoute.MusicPreferences> {
                val musicState by musicVm.uiState.collectAsStateWithLifecycle()
                MusicPreferencesScreen(
                    preferences = musicState.preferences,
                    availableArtists = musicState.availableArtists,
                    availableSongs = musicState.songs,
                    onSavePreferences = { updated ->
                        musicVm.updatePreferences(updated) {
                            navController.popBackStack()
                        }
                    },
                    onClearHistory = musicVm::clearListeningHistory,
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable<NinoraRoute.MusicPlayer> {
                val musicState by musicVm.uiState.collectAsStateWithLifecycle()
                MusicPlayerScreen(
                    playerState = musicState.playerState,
                    onTogglePlayPause = musicVm::togglePlayPause,
                    onNextSong = musicVm::playNextSong,
                    onPreviousSong = musicVm::playPreviousSong,
                    onReplaySong = musicVm::replayCurrentSong,
                    onSeekTo = musicVm::seekTo,
                    onToggleRepeat = musicVm::toggleRepeatCurrentSong,
                    onToggleFavourite = musicVm::toggleFavourite,
                    onRetry = musicVm::retryCurrentSong,
                    onBackClick = { navController.popBackStack() }
                )
            }
        }
    }
}
