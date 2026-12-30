# NINORA — AI-Based Intelligent Memory Assistance & Elderly Care App

NINORA is an accessible, offline-first Jetpack Compose Android application designed for elderly memory support and caregiver coordination, built with **MVVM + Clean Architecture**, **Hilt**, **Room (v4)**, **DataStore**, **WorkManager**, and **type-safe Navigation Compose**.

> **Important Disclaimer:** NINORA is a memory and daily routine support companion. It is **not** a medical diagnosis tool, cognitive assessment test, or automated emergency monitoring service. Missing a tap in the app does not confirm a skipped medication or emergency.

---

## Project Status — Phases 1 through 6 Complete (All 36 Screens)

- **Centralized Design System:** Figma-matched purple palette (`#5B2D91`), high-contrast light/dark themes, adjustable font scaling (`Normal / Large / XL`), reduced-motion toggle, and runtime **English / தமிழ்** localization.
- **Reusable Accessible UI Library (`core/components`):** Buttons, cards, text fields, dialogs, bottom bar (separate **Elderly** and **Caregiver** navigation experiences), status badges, loading/error/empty states.
- **Offline-First Persistence (`Room v4` + `DataStore`):** 13 tables, 11 DAOs with explicit migrations (`MIGRATION_1_2`, `MIGRATION_2_3`, `MIGRATION_3_4`), CRUD delete/update support, local JSON backup/restore via Kotlinx Serialization, and confirmed **Delete All Local Data**.
- **Replaceable AI & Cloud Modules:**
  - `RetrievalMemoryAssistantEngine` — strictly answers personal questions from caregiver-approved memories (EN/TA fallback; never hallucinates personal facts).
  - `LocalGenericPhotoUnderstandingService` — generic objects/scenes only (**face identification intentionally disabled**).
  - `RuleBasedActivityRecommendationEngine` — transparent, non-medical rules.
  - `SpeechToTextService` & `TextToSpeechService` — Android SpeechRecognizer & TTS (EN/TA).
  - `CloudSyncService` — replaceable cloud adapter (`LocalOnlyCloudSyncService` reports honest offline-first status until `google-services.json` is configured).
- **Notifications & Background Work:** WorkManager `NinoraReminderWorker` + Android notification channels (`medication`, `routine`, `caregiver`) + runtime `POST_NOTIFICATIONS` permission flow.
- **Security & Firebase Readiness:** Role-based security rule templates in `firebase/firestore.rules` and `firebase/storage.rules`. No API keys or passwords stored in source code.

---

## All 36 Implemented Screens

| Phase | # | Screen | Route |
|-------|---|--------|-------|
| 1 | 01 | Login & Verification (Elderly/Caregiver + Voice Login) | `Login` |
| 1 | 02 | Home Dashboard | `Home` |
| 1 | 03 | AI Smart Memory Assistant | `MemoryAssistant` |
| 1 | 04 | Family Memory Book | `FamilyMemoryBook` |
| 1 | 05 | Memory Journal | `MemoryJournal` |
| 1 | 06 | Medication Reminders | `MedicationReminders` |
| 2 | 07 | Personal Memory Journal | `PersonalJournal` |
| 2 | 08 | AI Photo Understanding (No Face ID) | `PhotoUnderstanding` |
| 2 | 09 | Daily Routine Manager | `DailyRoutine` |
| 2 | 10 | AI Activity Recommendations & Games Hub | `ActivityRecommendations` |
| 2 | 11 | Full-Screen Voice Assistant (EN/TA) | `VoiceAssistant` |
| 2 | 12 | Emergency Assistance | `EmergencyAssistance` |
| 3 | 13 | Picture Matching Game | `PictureMatchingGame` |
| 3 | 14 | Find the Missing Object Game | `MissingObjectGame` |
| 3 | 15 | Daily Routine Ordering Game | `RoutineOrderingGame` |
| 3 | 16 | Object Categorization Game | `ObjectCategorizationGame` |
| 3 | 17 | Caregiver Profile & Permissions | `CaregiverAccess` |
| 3 | 18 | User Profile & Accessibility Settings | `UserProfile` |
| 3 | 19 | Picture Puzzle Game | `PicturePuzzleGame` |
| 3 | 20 | Game Completion & Progress | `GameCompletion` |
| 4 | — | Caregiver Management Hub (Separate Nav Bar) | `CaregiverDashboard` |
| 4 | 21 | Caregiver – Add Medication | `AddMedication` |
| 4 | 22 | Caregiver – Manage Daily Routine | `ManageRoutine` |
| 4 | 23 | Emergency Contact Setup | `EmergencyContactSetup` |
| 4 | 24 | Cognitive Engagement Reports (+ Share) | `EngagementReports` |
| 4 | 25 | Add Family Member & Memory | `AddFamilyMember` |
| 4 | 26 | Memory Search & Exploration | `MemorySearch` |
| 4 | 27 | Daily Routine Notification | `RoutineNotification` |
| 4 | 28 | Medication Reminder Notification | `MedicationNotification` |
| 4 | 29 | Language & Audio Settings (+ TTS Test) | `LanguageAudioSettings` |
| 4 | 30 | Caregiver Activity Log & Alerts | `CaregiverActivityLog` |
| 5 | 31 | Manage Memories & Photo Tags | `ManageMemoriesTags` |
| 5 | 32 | Linked Accounts & Sharing (+ Invite Code) | `LinkedAccountsSharing` |
| 5 | 33 | Personal Memory Quiz & Engagement | `MemoryQuizGame` |
| 5 | 34 | Complete Tamil Language Interface (தமிழ்) | `TamilInterface` |
| 5 | 35 | Help & Accessibility Guide (+ Read Aloud) | `HelpAccessibilityGuide` |
| 5 | 36 | Backup, Sync & Settings (+ JSON Export & Wipe) | `BackupSyncSettings` |

---

## Architecture Diagram

```mermaid
flowchart TD
    UI["Presentation Layer\n(Jetpack Compose Screens + StateFlow ViewModels)"]
    Domain["Domain Layer\n(Models, Use Cases, Repository Interfaces)"]
    Data["Data Layer\n(Repositories, Mappers, Room v4, DataStore)"]
    AI["AI & Speech Modules\n(Retrieval Engine, Generic Photo AI, STT/TTS)"]
    Sync["Sync & Backup\n(CloudSyncService, LocalBackupManager)"]
    Worker["Background Work\n(WorkManager Reminder Workers & Channels)"]

    UI --> Domain
    Domain --> Data
    Data --> AI
    Data --> Sync
    UI --> Worker
```

---

## Folder Structure

```text
app/src/main/java/com/example/ninora
├── core/         # common, constants, designsystem, components, navigation
├── data/         # local (Room v4 + DataStore), mapper, repository, ai, sync, seed
├── domain/       # model, repository interfaces, use cases
├── di/           # Hilt modules
└── feature/      # authentication, home, memoryassistant, family, journal,
                  # medication, photomemory, routine, activity, voiceassistant,
                  # emergency, braingames, caregiver, profile, reports,
                  # notifications, memories, settings
firebase/
├── firestore.rules
└── storage.rules
```

---

## Tech Stack
- Kotlin `2.2.10` • AGP `9.5.3` • Compose BOM `2026.02.01` • Material 3
- Navigation Compose `2.10.2` • Kotlinx Serialization `1.9.0`
- Hilt `2.61` • KSP `2.3.16` • Room `2.8.5` • DataStore `1.3.0`
- WorkManager `2.12.0` • Coil 3 `3.2.0` • JUnit 4 • MockK `1.14.13`

---

## Build & Run
1. Open the project in Android Studio (JDK 17+).
2. Sync Gradle and run the `app` configuration (`minSdk = 24`, `targetSdk = 37`).
3. Run unit tests:
   ```bash
   ./gradlew testDebugUnitTest
   ```
4. Build debug APK:
   ```bash
   ./gradlew assembleDebug
   ```

---

## Firebase Setup (Optional Post-Local Integration)
`google-services.json` is excluded via `.gitignore` (never commit real secrets or personal data).
1. Copy `app/google-services.json.example` as a reference and download your real `google-services.json` from Firebase Console into `app/google-services.json`.
2. Deploy the provided role-based rules:
   - `firebase/firestore.rules`
   - `firebase/storage.rules`
3. Bind a Firebase implementation of `CloudSyncService` inside `di/AppModules.kt` to replace `LocalOnlyCloudSyncService`.
4. Note: Until `google-services.json` is configured, NINORA transparently runs in **Offline-First Local Mode** and never fakes cloud sync.

---

## Testing
Unit test suites in `app/src/test/java/com/example/ninora/`:
- `ValidateAndLoginUseCaseTest.kt`
- `RetrievalMemoryAssistantEngineTest.kt`
- `Phase2AiServicesTest.kt`
- `Phase3ViewModelTest.kt`
- `Phase4CaregiverOpsViewModelTest.kt`
- `Phase5BackupAndSyncTest.kt`
- `Phase5MemoryQuizViewModelTest.kt`

## Screenshots
_Add device/emulator screenshots here after running the app._

## Future Enhancements
- Bind live Firebase Authentication, Firestore, and Storage adapters behind existing interfaces.
- Integrate on-device MobileNet / EfficientNet Lite TFLite model for richer generic object detection.
- Add OCR handwriting verification screen backed by ML Kit Text Recognition.
- Expand instrumented Compose UI tests and Room migration tests on emulator.
#   N I N O R A .  
 