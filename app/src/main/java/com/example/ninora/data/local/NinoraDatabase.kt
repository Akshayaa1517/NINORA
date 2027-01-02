package com.example.ninora.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.ninora.data.local.dao.ActivityDao
import com.example.ninora.data.local.dao.CaregiverPermissionDao
import com.example.ninora.data.local.dao.EmergencyContactDao
import com.example.ninora.data.local.dao.FamilyMemberDao
import com.example.ninora.data.local.dao.GameSessionDao
import com.example.ninora.data.local.dao.MedicationDao
import com.example.ninora.data.local.dao.MemoryDao
import com.example.ninora.data.local.dao.MusicDao
import com.example.ninora.data.local.dao.NotificationDao
import com.example.ninora.data.local.dao.PhotoDao
import com.example.ninora.data.local.dao.RoutineDao
import com.example.ninora.data.local.dao.UserDao
import com.example.ninora.data.local.entity.ActivityEntity
import com.example.ninora.data.local.entity.CaregiverPermissionEntity
import com.example.ninora.data.local.entity.EmergencyContactEntity
import com.example.ninora.data.local.entity.FamilyMemberEntity
import com.example.ninora.data.local.entity.GameSessionEntity
import com.example.ninora.data.local.entity.ListeningHistoryEntity
import com.example.ninora.data.local.entity.MedicationEntity
import com.example.ninora.data.local.entity.MedicationLogEntity
import com.example.ninora.data.local.entity.MemoryEntity
import com.example.ninora.data.local.entity.MusicPreferenceEntity
import com.example.ninora.data.local.entity.MusicSongEntity
import com.example.ninora.data.local.entity.NotificationEntity
import com.example.ninora.data.local.entity.PhotoEntity
import com.example.ninora.data.local.entity.RoutineEntity
import com.example.ninora.data.local.entity.RoutineLogEntity
import com.example.ninora.data.local.entity.UserEntity

@Database(
    entities = [
        UserEntity::class,
        FamilyMemberEntity::class,
        MemoryEntity::class,
        MedicationEntity::class,
        MedicationLogEntity::class,
        RoutineEntity::class,
        RoutineLogEntity::class,
        EmergencyContactEntity::class,
        PhotoEntity::class,
        ActivityEntity::class,
        GameSessionEntity::class,
        CaregiverPermissionEntity::class,
        NotificationEntity::class,
        MusicSongEntity::class,
        MusicPreferenceEntity::class,
        ListeningHistoryEntity::class
    ],
    version = 5,
    exportSchema = true
)
abstract class NinoraDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun familyMemberDao(): FamilyMemberDao
    abstract fun memoryDao(): MemoryDao
    abstract fun medicationDao(): MedicationDao
    abstract fun routineDao(): RoutineDao
    abstract fun emergencyContactDao(): EmergencyContactDao
    abstract fun photoDao(): PhotoDao
    abstract fun activityDao(): ActivityDao
    abstract fun gameSessionDao(): GameSessionDao
    abstract fun caregiverPermissionDao(): CaregiverPermissionDao
    abstract fun notificationDao(): NotificationDao
    abstract fun musicDao(): MusicDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `photos` (
                        `id` TEXT NOT NULL,
                        `uri` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `sceneLabel` TEXT NOT NULL,
                        `detectedObjectsCsv` TEXT NOT NULL,
                        `description` TEXT NOT NULL,
                        `linkedMemoryId` TEXT,
                        `createdAtMillis` INTEGER NOT NULL,
                        `isCaregiverApproved` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `routine_logs` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `routineId` TEXT NOT NULL,
                        `completed` INTEGER NOT NULL,
                        `timestampMillis` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `activities` (
                        `id` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `description` TEXT NOT NULL,
                        `category` TEXT NOT NULL,
                        `difficulty` TEXT NOT NULL,
                        `encouragement` TEXT NOT NULL,
                        `interestTag` TEXT NOT NULL,
                        `isTopRecommendation` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `game_sessions` (
                        `id` TEXT NOT NULL,
                        `gameType` TEXT NOT NULL,
                        `gameTitle` TEXT NOT NULL,
                        `scorePercent` INTEGER NOT NULL,
                        `itemsCompleted` INTEGER NOT NULL,
                        `totalItems` INTEGER NOT NULL,
                        `moodFeedback` TEXT,
                        `completedAtMillis` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `caregiver_permissions` (
                        `id` TEXT NOT NULL,
                        `caregiverName` TEXT NOT NULL,
                        `caregiverRelation` TEXT NOT NULL,
                        `isVerified` INTEGER NOT NULL,
                        `canViewRoutineLogs` INTEGER NOT NULL,
                        `canEditMedications` INTEGER NOT NULL,
                        `canEditMemories` INTEGER NOT NULL,
                        `receiveMissedAlerts` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `notifications` (
                        `id` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `message` TEXT NOT NULL,
                        `category` TEXT NOT NULL,
                        `timestampMillis` INTEGER NOT NULL,
                        `isRead` INTEGER NOT NULL,
                        `actionRoute` TEXT,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `music_songs` (
                        `songId` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `artist` TEXT NOT NULL,
                        `language` TEXT NOT NULL,
                        `genre` TEXT NOT NULL,
                        `category` TEXT NOT NULL,
                        `albumArtwork` TEXT,
                        `authorisedAudioUrl` TEXT NOT NULL,
                        `isFavourite` INTEGER NOT NULL,
                        `playCount` INTEGER NOT NULL,
                        `durationSeconds` INTEGER NOT NULL,
                        `isDemoData` INTEGER NOT NULL,
                        `audioSourceLabel` TEXT NOT NULL,
                        PRIMARY KEY(`songId`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `music_preferences` (
                        `userId` TEXT NOT NULL,
                        `preferredLanguagesCsv` TEXT NOT NULL,
                        `favouriteGenresCsv` TEXT NOT NULL,
                        `favouriteArtistsCsv` TEXT NOT NULL,
                        `favouriteSongsCsv` TEXT NOT NULL,
                        `devotionalPreferencesCsv` TEXT NOT NULL,
                        `hasCompletedSetup` INTEGER NOT NULL,
                        `consentToTrackHistory` INTEGER NOT NULL,
                        `updatedAtMillis` INTEGER NOT NULL,
                        PRIMARY KEY(`userId`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `music_listening_history` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `userId` TEXT NOT NULL,
                        `songId` TEXT NOT NULL,
                        `actionType` TEXT NOT NULL,
                        `timestampMillis` INTEGER NOT NULL,
                        `listeningDurationMillis` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }
    }
}
