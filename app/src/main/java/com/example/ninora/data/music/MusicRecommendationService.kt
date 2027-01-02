package com.example.ninora.data.music

import com.example.ninora.BuildConfig
import com.example.ninora.domain.model.ListeningHistory
import com.example.ninora.domain.model.MusicActionType
import com.example.ninora.domain.model.RecommendationResult
import com.example.ninora.domain.model.RecommendationSource
import com.example.ninora.domain.model.RecommendedSong
import com.example.ninora.domain.model.Song
import com.example.ninora.domain.model.UserMusicPreference
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.min

/**
 * Clean abstraction for personalized music recommendation.
 *
 * Implementations:
 * - [FastApiNcfRecommendationService]: calls an external Python FastAPI service hosting a
 *   trained TensorFlow/Keras Neural Collaborative Filtering (NCF) model.
 * - [PreferenceFallbackRecommendationEngine]: transparent, deterministic fallback based on
 *   user-selected preferences, explicit likes, positive play counts, and catalog popularity.
 * - [HybridMusicRecommendationService]: uses the NCF backend when configured and reachable,
 *   otherwise clearly reports fallback recommendations.
 */
interface MusicRecommendationService {
    suspend fun getRecommendations(
        userId: String,
        preferences: UserMusicPreference,
        history: List<ListeningHistory>,
        catalog: List<Song>
    ): RecommendationResult
}

/**
 * Ethical, transparent fallback recommender used when no trained NCF model/backend is connected.
 *
 * Design guarantees:
 * - Never treats SKIP or unplayed songs as dislikes (zero negative weight for skips/unplayed tracks).
 * - Never infers mood, emotion, mental condition, or medical status from listening behaviour.
 * - Explicitly reports [RecommendationSource.PREFERENCE_FALLBACK] so the UI never fakes AI claims.
 */
@Singleton
class PreferenceFallbackRecommendationEngine @Inject constructor() : MusicRecommendationService {

    override suspend fun getRecommendations(
        userId: String,
        preferences: UserMusicPreference,
        history: List<ListeningHistory>,
        catalog: List<Song>
    ): RecommendationResult {
        if (catalog.isEmpty()) {
            return RecommendationResult(
                recommendations = emptyList(),
                source = RecommendationSource.PREFERENCE_FALLBACK,
                statusMessage = "Using preference-based suggestions (no songs loaded yet).",
                backendConfigured = false
            )
        }

        val langSet = preferences.preferredLanguages.map { it.lowercase() }.toSet()
        val genreSet = preferences.favouriteGenres.map { it.lowercase() }.toSet()
        val artistSet = preferences.favouriteArtists.map { it.lowercase() }.toSet()
        val favSongIds = preferences.favouriteSongs.toSet()
        val devotionalSet = preferences.devotionalPreferences.map { it.lowercase() }.toSet()

        // Count only positive engagement signals. SKIP and unplayed songs carry zero penalty.
        val positiveHistoryBySong = history
            .filter {
                it.actionType == MusicActionType.PLAY ||
                    it.actionType == MusicActionType.REPLAY ||
                    it.actionType == MusicActionType.LIKE
            }
            .groupBy { it.songId }

        val ranked = catalog.map { song ->
            var score = 0f
            val reasons = mutableListOf<String>()

            if (langSet.any { song.language.lowercase().contains(it) }) {
                score += WEIGHT_LANGUAGE
                reasons += song.language
            }
            if (genreSet.any { song.genre.lowercase().contains(it) }) {
                score += WEIGHT_GENRE
                reasons += song.genre
            }
            if (artistSet.any { song.artist.lowercase().contains(it) }) {
                score += WEIGHT_ARTIST
                reasons += "Favourite artist"
            }
            if (devotionalSet.any { song.category.lowercase().contains(it) }) {
                score += WEIGHT_DEVOTIONAL
                reasons += song.category
            }
            if (song.isFavourite || song.songId in favSongIds) {
                score += WEIGHT_FAVOURITE
                reasons += "Saved favourite"
            }

            val events = positiveHistoryBySong[song.songId].orEmpty()
            val replayCount = events.count { it.actionType == MusicActionType.REPLAY }
            val playEvents = events.count { it.actionType == MusicActionType.PLAY }
            val historyBoost = min(MAX_HISTORY_BOOST, (playEvents * 0.4f) + (replayCount * 0.8f))
            if (historyBoost > 0f) {
                score += historyBoost
                if (replayCount > 0) reasons += "Replayed"
            }

            // Gentle popularity tie-breaker based on play count (never penalises unplayed songs).
            score += min(MAX_POPULARITY_BOOST, song.playCount * 0.15f)

            val reasonText = when {
                reasons.isNotEmpty() -> "Matches ${reasons.distinct().take(2).joinToString(" • ")}"
                else -> "Popular in ${song.language}"
            }

            RecommendedSong(
                song = song,
                score = score,
                reason = reasonText
            )
        }.sortedWith(
            compareByDescending<RecommendedSong> { it.score }
                .thenByDescending { it.song.isFavourite }
                .thenByDescending { it.song.playCount }
                .thenBy { it.song.title }
        )

        return RecommendationResult(
            recommendations = ranked,
            source = RecommendationSource.PREFERENCE_FALLBACK,
            statusMessage = "Showing preference-based suggestions (NCF model backend not connected yet).",
            backendConfigured = false
        )
    }

    private companion object {
        const val WEIGHT_LANGUAGE = 3.0f
        const val WEIGHT_GENRE = 2.0f
        const val WEIGHT_ARTIST = 2.5f
        const val WEIGHT_DEVOTIONAL = 2.5f
        const val WEIGHT_FAVOURITE = 4.0f
        const val MAX_HISTORY_BOOST = 3.0f
        const val MAX_POPULARITY_BOOST = 1.5f
    }
}

@Serializable
data class NcfRecommendationRequest(
    @SerialName("user_id") val userId: String,
    @SerialName("preferred_languages") val preferredLanguages: List<String>,
    @SerialName("favourite_genres") val favouriteGenres: List<String>,
    @SerialName("favourite_artists") val favouriteArtists: List<String>,
    @SerialName("favourite_songs") val favouriteSongs: List<String>,
    @SerialName("devotional_preferences") val devotionalPreferences: List<String>,
    @SerialName("listening_history") val listeningHistory: List<NcfInteractionPayload>,
    @SerialName("candidate_song_ids") val candidateSongIds: List<String>,
    @SerialName("top_k") val topK: Int = 20
)

@Serializable
data class NcfInteractionPayload(
    @SerialName("song_id") val songId: String,
    @SerialName("action_type") val actionType: String,
    @SerialName("timestamp") val timestamp: Long,
    @SerialName("listening_duration_ms") val listeningDurationMs: Long
)

@Serializable
data class NcfRecommendationResponse(
    @SerialName("model_name") val modelName: String = "ncf",
    @SerialName("source") val source: String = "ncf_backend",
    @SerialName("items") val items: List<NcfScoredItem> = emptyList()
)

@Serializable
data class NcfScoredItem(
    @SerialName("song_id") val songId: String,
    @SerialName("score") val score: Float,
    @SerialName("reason") val reason: String? = null
)

/**
 * HTTP client for the Python FastAPI + TensorFlow/Keras NCF recommendation backend.
 *
 * Endpoint contract:
 *   POST {baseUrl}/v1/recommendations
 *
 * Security:
 * - Base URL is supplied via Gradle property `ninora.musicRecommenderBaseUrl` (empty by default).
 * - Never embeds API keys or private credentials in the Android client.
 */
open class FastApiNcfRecommendationService(
    private val baseUrl: String = BuildConfig.MUSIC_RECOMMENDER_BASE_URL,
    private val connectTimeoutMs: Int = 4_000,
    private val readTimeoutMs: Int = 6_000
) {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    open fun isConfigured(): Boolean = baseUrl.isNotBlank()

    open suspend fun fetchRankedSongs(
        userId: String,
        preferences: UserMusicPreference,
        history: List<ListeningHistory>,
        catalog: List<Song>
    ): RecommendationResult? = withContext(Dispatchers.IO) {
        if (!isConfigured() || catalog.isEmpty()) return@withContext null

        val endpoint = "${baseUrl.trimEnd('/')}/v1/recommendations"
        // Do not send SKIP as a dislike; backend also receives neutral action types for transparency.
        val requestPayload = NcfRecommendationRequest(
            userId = userId,
            preferredLanguages = preferences.preferredLanguages,
            favouriteGenres = preferences.favouriteGenres,
            favouriteArtists = preferences.favouriteArtists,
            favouriteSongs = preferences.favouriteSongs,
            devotionalPreferences = preferences.devotionalPreferences,
            listeningHistory = history.take(100).map {
                NcfInteractionPayload(
                    songId = it.songId,
                    actionType = it.actionType.name,
                    timestamp = it.timestamp,
                    listeningDurationMs = it.listeningDurationMillis
                )
            },
            candidateSongIds = catalog.map { it.songId },
            topK = catalog.size
        )

        val connection = (URL(endpoint).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = connectTimeoutMs
            readTimeout = readTimeoutMs
            doOutput = true
            setRequestProperty("Content-Type", "application/json; charset=UTF-8")
            setRequestProperty("Accept", "application/json")
        }

        try {
            OutputStreamWriter(connection.outputStream, Charsets.UTF_8).use { writer ->
                writer.write(json.encodeToString(requestPayload))
                writer.flush()
            }

            if (connection.responseCode !in 200..299) {
                return@withContext null
            }

            val body = BufferedReader(InputStreamReader(connection.inputStream, Charsets.UTF_8))
                .use { it.readText() }
            val parsed = json.decodeFromString<NcfRecommendationResponse>(body)
            val catalogById = catalog.associateBy { it.songId }

            val ranked = parsed.items.mapNotNull { item ->
                val song = catalogById[item.songId] ?: return@mapNotNull null
                RecommendedSong(
                    song = song,
                    score = item.score,
                    reason = item.reason?.takeIf { it.isNotBlank() } ?: "Ranked by NCF model"
                )
            }

            if (ranked.isEmpty()) return@withContext null

            val isTrueNcf = parsed.source.equals("ncf_backend", ignoreCase = true)
            RecommendationResult(
                recommendations = ranked,
                source = if (isTrueNcf) RecommendationSource.NCF_BACKEND else RecommendationSource.PREFERENCE_FALLBACK,
                statusMessage = if (isTrueNcf) {
                    "Personalized by NCF model (${parsed.modelName})."
                } else {
                    "Backend returned preference-based fallback rankings."
                },
                backendConfigured = true
            )
        } finally {
            connection.disconnect()
        }
    }
}

/**
 * Coordinates the optional FastAPI NCF backend with the transparent local fallback engine.
 */
@Singleton
class HybridMusicRecommendationService @Inject constructor(
    private val fallbackEngine: PreferenceFallbackRecommendationEngine
) : MusicRecommendationService {

    private val remoteService = FastApiNcfRecommendationService()

    override suspend fun getRecommendations(
        userId: String,
        preferences: UserMusicPreference,
        history: List<ListeningHistory>,
        catalog: List<Song>
    ): RecommendationResult {
        if (!remoteService.isConfigured()) {
            return fallbackEngine.getRecommendations(userId, preferences, history, catalog)
        }

        val remoteResult = runCatching {
            remoteService.fetchRankedSongs(userId, preferences, history, catalog)
        }.getOrNull()

        return remoteResult ?: fallbackEngine.getRecommendations(userId, preferences, history, catalog).copy(
            statusMessage = "Using preference-based fallback (NCF backend currently unreachable).",
            backendConfigured = true
        )
    }
}
