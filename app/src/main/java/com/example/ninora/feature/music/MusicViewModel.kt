package com.example.ninora.feature.music

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ninora.data.music.MusicPlayerController
import com.example.ninora.data.music.MusicPlayerState
import com.example.ninora.data.music.MusicRepository
import com.example.ninora.domain.model.ListeningHistory
import com.example.ninora.domain.model.MusicActionType
import com.example.ninora.domain.model.RecommendationSource
import com.example.ninora.domain.model.RecommendedSong
import com.example.ninora.domain.model.Song
import com.example.ninora.domain.model.UserMusicPreference
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MusicUiState(
    val isLoading: Boolean = true,
    val preferences: UserMusicPreference = UserMusicPreference(),
    val songs: List<Song> = emptyList(),
    val filteredSongs: List<Song> = emptyList(),
    val recommendedSongs: List<RecommendedSong> = emptyList(),
    val favouriteSongs: List<Song> = emptyList(),
    val recentlyPlayedSongs: List<Song> = emptyList(),
    val listeningHistory: List<ListeningHistory> = emptyList(),
    val availableArtists: List<String> = emptyList(),
    val recommendationSource: RecommendationSource = RecommendationSource.PREFERENCE_FALLBACK,
    val recommendationStatusMessage: String = "Preparing suggestions...",
    val backendConfigured: Boolean = false,
    val cloudSyncConfigured: Boolean = false,
    val searchQuery: String = "",
    val selectedLanguageFilter: String = "All",
    val selectedCategoryFilter: String = "All",
    val playerState: MusicPlayerState = MusicPlayerState(),
    val statusMessage: String? = null
) {
    val hasActiveFilter: Boolean
        get() = searchQuery.isNotBlank() ||
            selectedLanguageFilter != "All" ||
            selectedCategoryFilter != "All"

    val hasDemoSongs: Boolean
        get() = songs.any { it.isDemoData }
}

private data class MusicFilterState(
    val searchQuery: String = "",
    val selectedLanguage: String = "All",
    val selectedCategory: String = "All",
    val isLoading: Boolean = true,
    val statusMessage: String? = null
)

private data class MusicRecommendationSnapshot(
    val items: List<RecommendedSong> = emptyList(),
    val source: RecommendationSource = RecommendationSource.PREFERENCE_FALLBACK,
    val statusMessage: String = "Showing preference-based suggestions (NCF model backend not connected yet).",
    val backendConfigured: Boolean = false
)

@HiltViewModel
class MusicViewModel @Inject constructor(
    private val musicRepository: MusicRepository,
    private val playerController: MusicPlayerController
) : ViewModel() {

    private val filterState = MutableStateFlow(MusicFilterState())
    private val recommendationSnapshot = MutableStateFlow(MusicRecommendationSnapshot())

    /**
     * Ensures the first-visit preference setup screen opens automatically once per session
     * if the user has never completed setup before.
     */
    private var hasPromptedSetupThisSession = false

    val uiState: StateFlow<MusicUiState> = combine(
        musicRepository.preferences,
        musicRepository.songs,
        musicRepository.listeningHistory,
        filterState,
        combine(recommendationSnapshot, playerController.playerState) { rec, player -> rec to player }
    ) { prefs, songs, history, filters, (rec, player) ->
        val filtered = filterSongs(
            songs = songs,
            query = filters.searchQuery,
            language = filters.selectedLanguage,
            category = filters.selectedCategory
        )
        val filteredIds = filtered.mapTo(hashSetOf()) { it.songId }
        val filteredRecommendations = rec.items.filter { it.song.songId in filteredIds }
        val songsById = songs.associateBy { it.songId }

        val recentlyPlayed = history
            .asSequence()
            .filter { it.actionType == MusicActionType.PLAY || it.actionType == MusicActionType.REPLAY }
            .mapNotNull { songsById[it.songId] }
            .distinctBy { it.songId }
            .take(10)
            .toList()

        MusicUiState(
            isLoading = filters.isLoading,
            preferences = prefs,
            songs = songs,
            filteredSongs = filtered,
            recommendedSongs = filteredRecommendations,
            favouriteSongs = songs.filter { it.isFavourite },
            recentlyPlayedSongs = recentlyPlayed,
            listeningHistory = history,
            availableArtists = songs.map { it.artist }.distinct().sorted(),
            recommendationSource = rec.source,
            recommendationStatusMessage = rec.statusMessage,
            backendConfigured = rec.backendConfigured,
            cloudSyncConfigured = musicRepository.isCloudSyncConfigured(),
            searchQuery = filters.searchQuery,
            selectedLanguageFilter = filters.selectedLanguage,
            selectedCategoryFilter = filters.selectedCategory,
            playerState = player,
            statusMessage = filters.statusMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MusicUiState()
    )

    init {
        viewModelScope.launch {
            musicRepository.ensureSeeded()
            filterState.update { it.copy(isLoading = false) }
        }
        viewModelScope.launch {
            combine(
                musicRepository.preferences,
                musicRepository.songs,
                musicRepository.listeningHistory
            ) { prefs, songs, history -> Triple(prefs, songs, history) }
                .collect { (prefs, songs, history) ->
                    playerController.updateQueueSongsMetadata(songs)
                    if (songs.isNotEmpty()) {
                        val result = musicRepository.getRecommendations(prefs, history, songs)
                        recommendationSnapshot.value = MusicRecommendationSnapshot(
                            items = result.recommendations,
                            source = result.source,
                            statusMessage = result.statusMessage,
                            backendConfigured = result.backendConfigured
                        )
                    }
                }
        }
    }

    fun shouldAutoOpenPreferences(preferences: UserMusicPreference): Boolean {
        if (!uiState.value.isLoading && !preferences.hasCompletedSetup && !hasPromptedSetupThisSession) {
            hasPromptedSetupThisSession = true
            return true
        }
        return false
    }

    fun onSearchQueryChange(query: String) {
        filterState.update { it.copy(searchQuery = query) }
    }

    fun onLanguageFilterSelected(language: String) {
        filterState.update { it.copy(selectedLanguage = language) }
    }

    fun onCategoryFilterSelected(category: String) {
        filterState.update { it.copy(selectedCategory = category) }
    }

    fun clearFilters() {
        filterState.update {
            it.copy(searchQuery = "", selectedLanguage = "All", selectedCategory = "All")
        }
    }

    fun updatePreferences(newPrefs: UserMusicPreference, onSaved: (() -> Unit)? = null) {
        viewModelScope.launch {
            hasPromptedSetupThisSession = true
            musicRepository.updatePreferences(newPrefs)
            filterState.update {
                it.copy(statusMessage = "Music preferences saved. Your suggestions have been updated.")
            }
            onSaved?.invoke()
        }
    }

    fun dismissStatusMessage() {
        filterState.update { it.copy(statusMessage = null) }
    }

    fun toggleFavourite(songId: String) {
        viewModelScope.launch {
            val isNowFav = musicRepository.toggleFavourite(songId)
            filterState.update {
                it.copy(
                    statusMessage = if (isNowFav) "Added to Favourite Songs." else "Removed from Favourite Songs."
                )
            }
        }
    }

    fun playSong(song: Song, queueContext: List<Song> = emptyList()) {
        val queue = when {
            queueContext.isNotEmpty() -> queueContext
            uiState.value.filteredSongs.isNotEmpty() -> uiState.value.filteredSongs
            else -> uiState.value.songs
        }
        playerController.playSongInQueue(queue, song.songId)
        viewModelScope.launch {
            musicRepository.recordInteraction(song.songId, MusicActionType.PLAY)
        }
    }

    fun togglePlayPause() {
        playerController.togglePlayPause()
    }

    fun seekTo(positionMillis: Long) {
        playerController.seekTo(positionMillis)
    }

    fun replayCurrentSong() {
        val current = playerController.playerState.value.currentSong ?: return
        playerController.replayCurrent()
        viewModelScope.launch {
            musicRepository.recordInteraction(
                songId = current.songId,
                action = MusicActionType.REPLAY,
                listeningDurationMillis = 0L
            )
        }
    }

    fun retryCurrentSong() {
        playerController.retryCurrent()
    }

    fun playNextSong() {
        val previous = playerController.playNext()
        val nextSong = playerController.playerState.value.currentSong
        viewModelScope.launch {
            // SKIP is recorded strictly as a neutral interaction — never as a dislike.
            if (previous != null) {
                musicRepository.recordInteraction(
                    songId = previous.first.songId,
                    action = MusicActionType.SKIP,
                    listeningDurationMillis = previous.second
                )
            }
            if (nextSong != null) {
                musicRepository.recordInteraction(nextSong.songId, MusicActionType.PLAY)
            }
        }
    }

    fun playPreviousSong() {
        val previous = playerController.playPrevious()
        val newCurrent = playerController.playerState.value.currentSong
        viewModelScope.launch {
            if (previous != null && newCurrent != null) {
                musicRepository.recordInteraction(newCurrent.songId, MusicActionType.PLAY)
            } else if (newCurrent != null) {
                musicRepository.recordInteraction(newCurrent.songId, MusicActionType.REPLAY)
            }
        }
    }

    fun toggleRepeatCurrentSong() {
        playerController.toggleRepeatCurrentSong()
    }

    fun clearListeningHistory() {
        viewModelScope.launch {
            musicRepository.clearListeningHistory()
            filterState.update { it.copy(statusMessage = "Listening history cleared.") }
        }
    }

    fun refreshRecommendations() {
        viewModelScope.launch {
            val state = uiState.value
            if (state.songs.isNotEmpty()) {
                val result = musicRepository.getRecommendations(
                    preferences = state.preferences,
                    history = state.listeningHistory,
                    catalog = state.songs
                )
                recommendationSnapshot.value = MusicRecommendationSnapshot(
                    items = result.recommendations,
                    source = result.source,
                    statusMessage = result.statusMessage,
                    backendConfigured = result.backendConfigured
                )
            }
        }
    }

    companion object {
        fun filterSongs(
            songs: List<Song>,
            query: String,
            language: String,
            category: String
        ): List<Song> {
            val trimmed = query.trim()
            return songs.filter { song ->
                val matchesSearch = trimmed.isEmpty() ||
                    song.title.contains(trimmed, ignoreCase = true) ||
                    song.artist.contains(trimmed, ignoreCase = true) ||
                    song.genre.contains(trimmed, ignoreCase = true) ||
                    song.category.contains(trimmed, ignoreCase = true) ||
                    song.language.contains(trimmed, ignoreCase = true)
                val matchesLang = language == "All" ||
                    song.language.contains(language, ignoreCase = true)
                val matchesCat = category == "All" ||
                    song.category.contains(category, ignoreCase = true)
                matchesSearch && matchesLang && matchesCat
            }
        }
    }
}
