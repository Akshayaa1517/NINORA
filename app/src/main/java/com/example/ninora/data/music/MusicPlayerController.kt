package com.example.ninora.data.music

import android.content.Context
import androidx.core.net.toUri
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.example.ninora.domain.model.Song
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.time.Duration.Companion.milliseconds

data class MusicPlayerState(
    val queue: List<Song> = emptyList(),
    val currentIndex: Int = -1,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val positionMillis: Long = 0L,
    val durationMillis: Long = 0L,
    val repeatCurrentSong: Boolean = false,
    val errorMessage: String? = null
) {
    val currentSong: Song?
        get() = queue.getOrNull(currentIndex)

    val canSkipNext: Boolean
        get() = queue.size > 1 && currentIndex in queue.indices

    val canSkipPrevious: Boolean
        get() = queue.size > 1 && currentIndex in queue.indices
}

/**
 * Manages a single Media3 [ExoPlayer] instance shared across Music Home and Full Player screens.
 * Handles audio focus, becoming-noisy events, buffering/error states, progress updates, and queue navigation.
 */
@Singleton
class MusicPlayerController @Inject constructor(
    @param:ApplicationContext private val context: Context
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var progressJob: Job? = null
    private var exoPlayer: ExoPlayer? = null

    private val _playerState = MutableStateFlow(MusicPlayerState())
    val playerState: StateFlow<MusicPlayerState> = _playerState.asStateFlow()

    private val playerListener = object : Player.Listener {
        override fun onPlaybackStateChanged(playbackState: Int) {
            val player = exoPlayer ?: return
            _playerState.update { state ->
                val rawDuration = player.duration
                val fallbackDuration = (state.currentSong?.durationSeconds ?: 0) * 1000L
                state.copy(
                    isBuffering = playbackState == Player.STATE_BUFFERING,
                    durationMillis = if (rawDuration != C.TIME_UNSET && rawDuration > 0L) rawDuration else fallbackDuration,
                    positionMillis = player.currentPosition.coerceAtLeast(0L),
                    errorMessage = if (playbackState == Player.STATE_READY) null else state.errorMessage
                )
            }
            if (playbackState == Player.STATE_ENDED && !_playerState.value.repeatCurrentSong) {
                if (_playerState.value.canSkipNext) {
                    playNext()
                } else {
                    _playerState.update { it.copy(isPlaying = false, positionMillis = it.durationMillis) }
                    stopProgressPolling()
                }
            }
        }

        override fun onIsPlayingChanged(isPlaying: Boolean) {
            _playerState.update { it.copy(isPlaying = isPlaying) }
            if (isPlaying) {
                startProgressPolling()
            } else {
                stopProgressPolling()
            }
        }

        override fun onPlayerError(error: PlaybackException) {
            stopProgressPolling()
            _playerState.update {
                it.copy(
                    isPlaying = false,
                    isBuffering = false,
                    errorMessage = "Unable to play this audio right now. Please check your internet connection and tap Retry."
                )
            }
        }
    }

    private fun getOrCreatePlayer(): ExoPlayer {
        exoPlayer?.let { return it }
        val audioAttributes = AudioAttributes.Builder()
            .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
            .setUsage(C.USAGE_MEDIA)
            .build()
        return ExoPlayer.Builder(context)
            .setAudioAttributes(audioAttributes, /* handleAudioFocus = */ true)
            .setHandleAudioBecomingNoisy(true)
            .build()
            .also { player ->
                player.addListener(playerListener)
                exoPlayer = player
            }
    }

    fun playSongInQueue(songs: List<Song>, startSongId: String) {
        if (songs.isEmpty()) return
        val index = songs.indexOfFirst { it.songId == startSongId }.coerceAtLeast(0)
        val song = songs[index]

        _playerState.update {
            it.copy(
                queue = songs,
                currentIndex = index,
                positionMillis = 0L,
                durationMillis = song.durationSeconds * 1000L,
                errorMessage = null,
                isBuffering = true
            )
        }
        loadAndPlay(song)
    }

    fun updateQueueSongsMetadata(updatedSongs: List<Song>) {
        val byId = updatedSongs.associateBy { it.songId }
        _playerState.update { state ->
            if (state.queue.isEmpty()) state
            else state.copy(queue = state.queue.map { byId[it.songId] ?: it })
        }
    }

    fun togglePlayPause() {
        val player = exoPlayer
        val current = _playerState.value.currentSong ?: return
        if (player == null) {
            loadAndPlay(current)
            return
        }
        if (_playerState.value.errorMessage != null) {
            retryCurrent()
            return
        }
        if (player.isPlaying) {
            player.pause()
        } else {
            if (player.playbackState == Player.STATE_ENDED) {
                player.seekTo(0L)
            }
            player.play()
        }
    }

    fun pause() {
        exoPlayer?.pause()
    }

    fun seekTo(positionMillis: Long) {
        val player = exoPlayer ?: return
        val duration = _playerState.value.durationMillis
        val clamped = if (duration > 0L) positionMillis.coerceIn(0L, duration) else positionMillis.coerceAtLeast(0L)
        player.seekTo(clamped)
        _playerState.update { it.copy(positionMillis = clamped) }
    }

    fun replayCurrent() {
        val song = _playerState.value.currentSong ?: return
        val player = exoPlayer
        if (player == null || _playerState.value.errorMessage != null) {
            loadAndPlay(song)
            return
        }
        player.seekTo(0L)
        _playerState.update { it.copy(positionMillis = 0L, errorMessage = null) }
        player.play()
    }

    fun retryCurrent() {
        val song = _playerState.value.currentSong ?: return
        loadAndPlay(song)
    }

    /**
     * Advances to the next track and returns the previous song + listened duration for optional neutral logging.
     */
    fun playNext(): Pair<Song, Long>? {
        val state = _playerState.value
        if (state.queue.isEmpty() || state.currentIndex !in state.queue.indices) return null
        val previousSong = state.queue[state.currentIndex]
        val listenedMillis = state.positionMillis
        val nextIndex = (state.currentIndex + 1) % state.queue.size
        val nextSong = state.queue[nextIndex]

        _playerState.update {
            it.copy(
                currentIndex = nextIndex,
                positionMillis = 0L,
                durationMillis = nextSong.durationSeconds * 1000L,
                errorMessage = null,
                isBuffering = true
            )
        }
        loadAndPlay(nextSong)
        return previousSong to listenedMillis
    }

    fun playPrevious(): Pair<Song, Long>? {
        val state = _playerState.value
        if (state.queue.isEmpty() || state.currentIndex !in state.queue.indices) return null
        val currentSong = state.queue[state.currentIndex]
        val listenedMillis = state.positionMillis
        if (listenedMillis > 4_000L) {
            replayCurrent()
            return null
        }
        val prevIndex = if (state.currentIndex - 1 < 0) state.queue.lastIndex else state.currentIndex - 1
        val prevSong = state.queue[prevIndex]

        _playerState.update {
            it.copy(
                currentIndex = prevIndex,
                positionMillis = 0L,
                durationMillis = prevSong.durationSeconds * 1000L,
                errorMessage = null,
                isBuffering = true
            )
        }
        loadAndPlay(prevSong)
        return currentSong to listenedMillis
    }

    fun toggleRepeatCurrentSong() {
        val newRepeat = !_playerState.value.repeatCurrentSong
        exoPlayer?.repeatMode = if (newRepeat) Player.REPEAT_MODE_ONE else Player.REPEAT_MODE_OFF
        _playerState.update { it.copy(repeatCurrentSong = newRepeat) }
    }

    private fun loadAndPlay(song: Song) {
        val url = song.authorisedAudioUrl.trim()
        if (url.isEmpty()) {
            _playerState.update {
                it.copy(
                    isPlaying = false,
                    isBuffering = false,
                    errorMessage = "No authorised audio source is configured for this song yet."
                )
            }
            return
        }

        val player = getOrCreatePlayer()
        val metadata = MediaMetadata.Builder()
            .setTitle(song.title)
            .setArtist(song.artist)
            .build()
        val mediaItem = MediaItem.Builder()
            .setMediaId(song.songId)
            .setUri(url.toUri())
            .setMediaMetadata(metadata)
            .build()

        player.repeatMode = if (_playerState.value.repeatCurrentSong) Player.REPEAT_MODE_ONE else Player.REPEAT_MODE_OFF
        player.setMediaItem(mediaItem)
        player.prepare()
        player.playWhenReady = true
    }

    private fun startProgressPolling() {
        if (progressJob?.isActive == true) return
        progressJob = scope.launch {
            while (isActive) {
                val player = exoPlayer
                if (player != null) {
                    val rawDuration = player.duration
                    _playerState.update { state ->
                        val fallback = (state.currentSong?.durationSeconds ?: 0) * 1000L
                        state.copy(
                            positionMillis = player.currentPosition.coerceAtLeast(0L),
                            durationMillis = if (rawDuration != C.TIME_UNSET && rawDuration > 0L) rawDuration else fallback
                        )
                    }
                }
                delay(500.milliseconds)
            }
        }
    }

    private fun stopProgressPolling() {
        progressJob?.cancel()
        progressJob = null
    }

    fun release() {
        stopProgressPolling()
        exoPlayer?.removeListener(playerListener)
        exoPlayer?.release()
        exoPlayer = null
        _playerState.value = MusicPlayerState()
    }
}
