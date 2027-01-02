package com.example.ninora.data.music

import android.content.Context
import com.example.ninora.domain.model.ListeningHistory
import com.example.ninora.domain.model.Song
import com.example.ninora.domain.model.UserMusicPreference
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Abstraction for syncing music preferences, listening history, and licensed song catalogues
 * with Firebase Firestore once `google-services.json` and Firebase SDK dependencies are added.
 */
interface MusicCloudSyncService {
    fun isCloudSyncConfigured(): Boolean
    suspend fun pushPreferences(preference: UserMusicPreference)
    suspend fun pushListeningEvent(event: ListeningHistory)
    suspend fun fetchAuthorisedCatalog(): List<Song>
}

@Singleton
class LocalOnlyMusicCloudSyncService @Inject constructor(
    @param:ApplicationContext private val context: Context
) : MusicCloudSyncService {

    override fun isCloudSyncConfigured(): Boolean {
        return runCatching {
            context.resources.getIdentifier("google_app_id", "string", context.packageName) != 0
        }.getOrDefault(false)
    }

    override suspend fun pushPreferences(preference: UserMusicPreference) {
        // Local-first no-op until a Firebase Firestore adapter is bound in Hilt.
    }

    override suspend fun pushListeningEvent(event: ListeningHistory) {
        // Local-first no-op until a Firebase Firestore adapter is bound in Hilt.
    }

    override suspend fun fetchAuthorisedCatalog(): List<Song> {
        // Returns empty so the repository uses the local cached / demo catalogue.
        return emptyList()
    }
}
