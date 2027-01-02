package com.example.ninora.di

import android.content.Context
import androidx.room.Room
import com.example.ninora.core.constants.NinoraConstants
import com.example.ninora.data.ai.ActivityRecommendationEngine
import com.example.ninora.data.ai.AndroidSpeechToTextService
import com.example.ninora.data.ai.AndroidTextToSpeechService
import com.example.ninora.data.ai.LocalGenericPhotoUnderstandingService
import com.example.ninora.data.ai.PhotoUnderstandingService
import com.example.ninora.data.ai.RetrievalMemoryAssistantEngine
import com.example.ninora.data.ai.RuleBasedActivityRecommendationEngine
import com.example.ninora.data.ai.SpeechToTextService
import com.example.ninora.data.ai.TextToSpeechService
import com.example.ninora.data.local.NinoraDatabase
import com.example.ninora.data.local.NinoraPreferencesDataStore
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
import com.example.ninora.data.music.HybridMusicRecommendationService
import com.example.ninora.data.music.LocalOnlyMusicCloudSyncService
import com.example.ninora.data.music.MusicCloudSyncService
import com.example.ninora.data.music.MusicRecommendationService
import com.example.ninora.data.sync.CloudSyncService
import com.example.ninora.data.sync.LocalOnlyCloudSyncService
import com.example.ninora.data.repository.LocalAuthRepository
import com.example.ninora.data.repository.OfflineActivityRepository
import com.example.ninora.data.repository.OfflineCaregiverPermissionRepository
import com.example.ninora.data.repository.OfflineEmergencyRepository
import com.example.ninora.data.repository.OfflineFamilyRepository
import com.example.ninora.data.repository.OfflineGameSessionRepository
import com.example.ninora.data.repository.OfflineMedicationRepository
import com.example.ninora.data.repository.OfflineMemoryRepository
import com.example.ninora.data.repository.OfflinePhotoRepository
import com.example.ninora.data.repository.OfflineRoutineRepository
import com.example.ninora.domain.repository.ActivityRepository
import com.example.ninora.domain.repository.AuthRepository
import com.example.ninora.domain.repository.CaregiverPermissionRepository
import com.example.ninora.domain.repository.EmergencyRepository
import com.example.ninora.domain.repository.FamilyRepository
import com.example.ninora.domain.repository.GameSessionRepository
import com.example.ninora.domain.repository.MedicationRepository
import com.example.ninora.domain.repository.MemoryRepository
import com.example.ninora.domain.repository.PhotoRepository
import com.example.ninora.domain.repository.PreferencesRepository
import com.example.ninora.domain.repository.RoutineRepository
import com.example.ninora.domain.usecase.MemoryAssistantEngine
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): NinoraDatabase =
        Room.databaseBuilder(
            context,
            NinoraDatabase::class.java,
            NinoraConstants.DATABASE_NAME
        )
            .addMigrations(
                NinoraDatabase.MIGRATION_1_2,
                NinoraDatabase.MIGRATION_2_3,
                NinoraDatabase.MIGRATION_3_4,
                NinoraDatabase.MIGRATION_4_5
            )
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()

    @Provides fun provideUserDao(db: NinoraDatabase): UserDao = db.userDao()
    @Provides fun provideFamilyMemberDao(db: NinoraDatabase): FamilyMemberDao = db.familyMemberDao()
    @Provides fun provideMemoryDao(db: NinoraDatabase): MemoryDao = db.memoryDao()
    @Provides fun provideMedicationDao(db: NinoraDatabase): MedicationDao = db.medicationDao()
    @Provides fun provideRoutineDao(db: NinoraDatabase): RoutineDao = db.routineDao()
    @Provides fun provideEmergencyContactDao(db: NinoraDatabase): EmergencyContactDao = db.emergencyContactDao()
    @Provides fun providePhotoDao(db: NinoraDatabase): PhotoDao = db.photoDao()
    @Provides fun provideActivityDao(db: NinoraDatabase): ActivityDao = db.activityDao()
    @Provides fun provideGameSessionDao(db: NinoraDatabase): GameSessionDao = db.gameSessionDao()
    @Provides fun provideCaregiverPermissionDao(db: NinoraDatabase): CaregiverPermissionDao = db.caregiverPermissionDao()
    @Provides fun provideNotificationDao(db: NinoraDatabase): NotificationDao = db.notificationDao()
    @Provides fun provideMusicDao(db: NinoraDatabase): MusicDao = db.musicDao()
}

@Module
@InstallIn(SingletonComponent::class)
abstract class BindingsModule {

    @Binds @Singleton
    abstract fun bindPreferencesRepository(impl: NinoraPreferencesDataStore): PreferencesRepository

    @Binds @Singleton
    abstract fun bindAuthRepository(impl: LocalAuthRepository): AuthRepository

    @Binds @Singleton
    abstract fun bindFamilyRepository(impl: OfflineFamilyRepository): FamilyRepository

    @Binds @Singleton
    abstract fun bindMemoryRepository(impl: OfflineMemoryRepository): MemoryRepository

    @Binds @Singleton
    abstract fun bindMedicationRepository(impl: OfflineMedicationRepository): MedicationRepository

    @Binds @Singleton
    abstract fun bindRoutineRepository(impl: OfflineRoutineRepository): RoutineRepository

    @Binds @Singleton
    abstract fun bindEmergencyRepository(impl: OfflineEmergencyRepository): EmergencyRepository

    @Binds @Singleton
    abstract fun bindPhotoRepository(impl: OfflinePhotoRepository): PhotoRepository

    @Binds @Singleton
    abstract fun bindActivityRepository(impl: OfflineActivityRepository): ActivityRepository

    @Binds @Singleton
    abstract fun bindGameSessionRepository(impl: OfflineGameSessionRepository): GameSessionRepository

    @Binds @Singleton
    abstract fun bindCaregiverPermissionRepository(impl: OfflineCaregiverPermissionRepository): CaregiverPermissionRepository

    @Binds @Singleton
    abstract fun bindMemoryAssistantEngine(impl: RetrievalMemoryAssistantEngine): MemoryAssistantEngine

    @Binds @Singleton
    abstract fun bindPhotoUnderstandingService(impl: LocalGenericPhotoUnderstandingService): PhotoUnderstandingService

    @Binds @Singleton
    abstract fun bindActivityRecommendationEngine(impl: RuleBasedActivityRecommendationEngine): ActivityRecommendationEngine

    @Binds @Singleton
    abstract fun bindSpeechToTextService(impl: AndroidSpeechToTextService): SpeechToTextService

    @Binds @Singleton
    abstract fun bindTextToSpeechService(impl: AndroidTextToSpeechService): TextToSpeechService

    @Binds @Singleton
    abstract fun bindCloudSyncService(impl: LocalOnlyCloudSyncService): CloudSyncService

    @Binds @Singleton
    abstract fun bindMusicCloudSyncService(impl: LocalOnlyMusicCloudSyncService): MusicCloudSyncService

    @Binds @Singleton
    abstract fun bindMusicRecommendationService(impl: HybridMusicRecommendationService): MusicRecommendationService
}
