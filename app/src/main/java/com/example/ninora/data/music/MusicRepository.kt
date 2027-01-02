package com.example.ninora.data.music

import com.example.ninora.data.local.dao.MusicDao
import com.example.ninora.data.local.entity.ListeningHistoryEntity
import com.example.ninora.data.local.entity.MusicPreferenceEntity
import com.example.ninora.data.local.entity.MusicSongEntity
import com.example.ninora.domain.model.ListeningHistory
import com.example.ninora.domain.model.MusicActionType
import com.example.ninora.domain.model.RecommendationResult
import com.example.ninora.domain.model.Song
import com.example.ninora.domain.model.UserMusicPreference
import com.example.ninora.domain.repository.PreferencesRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Offline-first music repository backed by Room (`music_songs`, `music_preferences`,
 * `music_listening_history`) with pluggable Firestore sync and NCF recommendation services.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@Singleton
class MusicRepository @Inject constructor(
    private val musicDao: MusicDao,
    private val appPreferencesRepository: PreferencesRepository,
    private val musicCloudSyncService: MusicCloudSyncService,
    private val recommendationService: MusicRecommendationService
) {

    private suspend fun resolveUserId(): String {
        val id = appPreferencesRepository.preferences.first().userId
        return id.ifBlank { DEFAULT_USER_ID }
    }

    val songs: Flow<List<Song>> = musicDao.observeSongs().map { entities ->
        entities.map { it.toDomain() }
    }

    val preferences: Flow<UserMusicPreference> = appPreferencesRepository.preferences
        .map { it.userId.ifBlank { DEFAULT_USER_ID } }
        .flatMapLatest { userId ->
            musicDao.observePreferences(userId).map { entity ->
                entity?.toDomain() ?: UserMusicPreference(userId = userId)
            }
        }

    val listeningHistory: Flow<List<ListeningHistory>> = appPreferencesRepository.preferences
        .map { it.userId.ifBlank { DEFAULT_USER_ID } }
        .flatMapLatest { userId ->
            musicDao.observeListeningHistory(userId).map { entities ->
                entities.map { it.toDomain() }
            }
        }

    suspend fun ensureSeeded() {
        val remoteCatalog = runCatching { musicCloudSyncService.fetchAuthorisedCatalog() }
            .getOrDefault(emptyList())
        if (remoteCatalog.isNotEmpty()) {
            val existing = musicDao.observeSongs().first().associateBy { it.songId }
            musicDao.upsertSongs(
                remoteCatalog.map { remote ->
                    val cached = existing[remote.songId]
                    remote.copy(
                        isFavourite = cached?.isFavourite ?: remote.isFavourite,
                        playCount = cached?.playCount ?: remote.playCount
                    ).toEntity()
                }
            )
            return
        }
        if (musicDao.countSongs() == 0) {
            musicDao.upsertSongs(DemoMusicCatalog.sampleSongs.map { it.toEntity() })
        }
    }

    suspend fun updatePreferences(newPrefs: UserMusicPreference) {
        val userId = resolveUserId()
        val now = System.currentTimeMillis()
        val normalized = newPrefs.copy(
            userId = userId,
            preferredLanguages = newPrefs.preferredLanguages.distinct(),
            favouriteGenres = newPrefs.favouriteGenres.distinct(),
            favouriteArtists = newPrefs.favouriteArtists.distinct(),
            favouriteSongs = newPrefs.favouriteSongs.distinct(),
            devotionalPreferences = newPrefs.devotionalPreferences.distinct(),
            hasCompletedSetup = true,
            updatedAtMillis = now
        )
        musicDao.upsertPreferences(normalized.toEntity())

        // Keep song-level favourite flags in sync with preference setup choices.
        val currentSongs = musicDao.observeSongs().first()
        val favSet = normalized.favouriteSongs.toSet()
        if (favSet.isNotEmpty()) {
            currentSongs.forEach { entity ->
                if (entity.songId in favSet && !entity.isFavourite) {
                    musicDao.updateFavourite(entity.songId, true)
                }
            }
        }

        musicCloudSyncService.pushPreferences(normalized)
    }

    suspend fun toggleFavourite(songId: String): Boolean {
        val existing = musicDao.getSongById(songId) ?: return false
        val newFavourite = !existing.isFavourite
        musicDao.updateFavourite(songId, newFavourite)

        val userId = resolveUserId()
        val currentPrefs = musicDao.getPreferences(userId)?.toDomain()
            ?: UserMusicPreference(userId = userId)
        val updatedFavSongs = if (newFavourite) {
            (currentPrefs.favouriteSongs + songId).distinct()
        } else {
            currentPrefs.favouriteSongs - songId
        }
        val updatedPrefs = currentPrefs.copy(
            favouriteSongs = updatedFavSongs,
            updatedAtMillis = System.currentTimeMillis()
        )
        musicDao.upsertPreferences(updatedPrefs.toEntity())
        musicCloudSyncService.pushPreferences(updatedPrefs)

        recordInteraction(
            songId = songId,
            action = if (newFavourite) MusicActionType.LIKE else MusicActionType.UNLIKE,
            listeningDurationMillis = 0L
        )
        return newFavourite
    }

    /**
     * Records listening interactions only when the user has consented to tracking.
     * Play counts on the song card are incremented for local playback display.
     */
    suspend fun recordInteraction(
        songId: String,
        action: MusicActionType,
        listeningDurationMillis: Long = 0L
    ) {
        val userId = resolveUserId()
        val prefs = musicDao.getPreferences(userId)?.toDomain()
            ?: UserMusicPreference(userId = userId)

        if (action == MusicActionType.PLAY || action == MusicActionType.REPLAY) {
            musicDao.incrementPlayCount(songId)
        }

        if (!prefs.consentToTrackHistory) return

        val event = ListeningHistory(
            userId = userId,
            songId = songId,
            actionType = action,
            timestamp = System.currentTimeMillis(),
            listeningDurationMillis = listeningDurationMillis.coerceAtLeast(0L)
        )
        musicDao.insertListeningHistory(event.toEntity())
        musicCloudSyncService.pushListeningEvent(event)
    }

    suspend fun clearListeningHistory() {
        val userId = resolveUserId()
        musicDao.clearListeningHistory(userId)
    }

    suspend fun getRecommendations(
        preferences: UserMusicPreference,
        history: List<ListeningHistory>,
        catalog: List<Song>
    ): RecommendationResult {
        val userId = resolveUserId()
        return recommendationService.getRecommendations(
            userId = userId,
            preferences = preferences.copy(userId = userId),
            history = history,
            catalog = catalog
        )
    }

    fun isCloudSyncConfigured(): Boolean = musicCloudSyncService.isCloudSyncConfigured()

    companion object {
        const val DEFAULT_USER_ID = "default_user"
    }
}

private fun MusicSongEntity.toDomain(): Song = Song(
    songId = songId,
    title = title,
    artist = artist,
    language = language,
    genre = genre,
    category = category,
    albumArtwork = albumArtwork,
    authorisedAudioUrl = authorisedAudioUrl,
    isFavourite = isFavourite,
    playCount = playCount,
    durationSeconds = durationSeconds,
    isDemoData = isDemoData,
    audioSourceLabel = audioSourceLabel
)

private fun Song.toEntity(): MusicSongEntity = MusicSongEntity(
    songId = songId,
    title = title,
    artist = artist,
    language = language,
    genre = genre,
    category = category,
    albumArtwork = albumArtwork,
    authorisedAudioUrl = authorisedAudioUrl,
    isFavourite = isFavourite,
    playCount = playCount,
    durationSeconds = durationSeconds,
    isDemoData = isDemoData,
    audioSourceLabel = audioSourceLabel
)

private fun MusicPreferenceEntity.toDomain(): UserMusicPreference = UserMusicPreference(
    userId = userId,
    preferredLanguages = preferredLanguagesCsv.toListFromCsv(),
    favouriteGenres = favouriteGenresCsv.toListFromCsv(),
    favouriteArtists = favouriteArtistsCsv.toListFromCsv(),
    favouriteSongs = favouriteSongsCsv.toListFromCsv(),
    devotionalPreferences = devotionalPreferencesCsv.toListFromCsv(),
    hasCompletedSetup = hasCompletedSetup,
    consentToTrackHistory = consentToTrackHistory,
    updatedAtMillis = updatedAtMillis
)

private fun UserMusicPreference.toEntity(): MusicPreferenceEntity = MusicPreferenceEntity(
    userId = userId,
    preferredLanguagesCsv = preferredLanguages.toCsv(),
    favouriteGenresCsv = favouriteGenres.toCsv(),
    favouriteArtistsCsv = favouriteArtists.toCsv(),
    favouriteSongsCsv = favouriteSongs.toCsv(),
    devotionalPreferencesCsv = devotionalPreferences.toCsv(),
    hasCompletedSetup = hasCompletedSetup,
    consentToTrackHistory = consentToTrackHistory,
    updatedAtMillis = updatedAtMillis
)

private fun ListeningHistoryEntity.toDomain(): ListeningHistory = ListeningHistory(
    id = id,
    userId = userId,
    songId = songId,
    actionType = runCatching { MusicActionType.valueOf(actionType) }.getOrDefault(MusicActionType.PLAY),
    timestamp = timestampMillis,
    listeningDurationMillis = listeningDurationMillis
)

private fun ListeningHistory.toEntity(): ListeningHistoryEntity = ListeningHistoryEntity(
    id = id,
    userId = userId,
    songId = songId,
    actionType = actionType.name,
    timestampMillis = timestamp,
    listeningDurationMillis = listeningDurationMillis
)

private const val CSV_SEPARATOR = "||"

private fun List<String>.toCsv(): String =
    filter { it.isNotBlank() }.distinct().joinToString(CSV_SEPARATOR)

private fun String.toListFromCsv(): List<String> =
    if (isBlank()) emptyList() else split(CSV_SEPARATOR).map { it.trim() }.filter { it.isNotBlank() }
