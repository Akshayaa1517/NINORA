package com.example.ninora.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.audioDataStore by preferencesDataStore(name = "ninora_audio_settings")

data class AudioSettings(
    val voiceGuideEnabled: Boolean = true,
    val speechSpeed: Float = 0.9f,
    val volumeLevel: Float = 0.85f,
    val voiceAccent: String = "Female Calm",
    val autoCloudBackup: Boolean = false,
    val offlineSyncEnabled: Boolean = true,
    val guidedTooltipsEnabled: Boolean = true,
    val lastLocalBackupMillis: Long = 0L,
    val shareCode: String = "NIN-4829"
)

@Singleton
class AudioSettingsStore @Inject constructor(
    @param:ApplicationContext private val context: Context
) {
    private object Keys {
        val VOICE_GUIDE = booleanPreferencesKey("voice_guide")
        val SPEED = floatPreferencesKey("speech_speed")
        val VOLUME = floatPreferencesKey("volume_level")
        val ACCENT = stringPreferencesKey("voice_accent")
        val AUTO_BACKUP = booleanPreferencesKey("auto_cloud_backup")
        val OFFLINE_SYNC = booleanPreferencesKey("offline_sync")
        val TOOLTIPS = booleanPreferencesKey("guided_tooltips")
        val LAST_BACKUP = androidx.datastore.preferences.core.longPreferencesKey("last_local_backup")
        val SHARE_CODE = stringPreferencesKey("share_code")
    }

    val settings: Flow<AudioSettings> = context.audioDataStore.data.map { p ->
        AudioSettings(
            voiceGuideEnabled = p[Keys.VOICE_GUIDE] ?: true,
            speechSpeed = p[Keys.SPEED] ?: 0.9f,
            volumeLevel = p[Keys.VOLUME] ?: 0.85f,
            voiceAccent = p[Keys.ACCENT] ?: "Female Calm",
            autoCloudBackup = p[Keys.AUTO_BACKUP] ?: false,
            offlineSyncEnabled = p[Keys.OFFLINE_SYNC] ?: true,
            guidedTooltipsEnabled = p[Keys.TOOLTIPS] ?: true,
            lastLocalBackupMillis = p[Keys.LAST_BACKUP] ?: 0L,
            shareCode = p[Keys.SHARE_CODE] ?: "NIN-4829"
        )
    }

    suspend fun save(settings: AudioSettings) {
        context.audioDataStore.edit { p ->
            p[Keys.VOICE_GUIDE] = settings.voiceGuideEnabled
            p[Keys.SPEED] = settings.speechSpeed
            p[Keys.VOLUME] = settings.volumeLevel
            p[Keys.ACCENT] = settings.voiceAccent
            p[Keys.AUTO_BACKUP] = settings.autoCloudBackup
            p[Keys.OFFLINE_SYNC] = settings.offlineSyncEnabled
            p[Keys.TOOLTIPS] = settings.guidedTooltipsEnabled
            p[Keys.LAST_BACKUP] = settings.lastLocalBackupMillis
            p[Keys.SHARE_CODE] = settings.shareCode
        }
    }
}
