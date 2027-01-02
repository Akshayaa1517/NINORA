package com.example.ninora.domain.model

import kotlinx.serialization.Serializable

/**
 * Represents a playable music track inside NINORA.
 * Tracks without an authorised commercial catalogue are explicitly marked with [isDemoData] = true.
 */
@Serializable
data class Song(
    val songId: String,
    val title: String,
    val artist: String,
    val language: String,
    val genre: String,
    val category: String,
    val albumArtwork: String? = null,
    val authorisedAudioUrl: String,
    val isFavourite: Boolean = false,
    val playCount: Int = 0,
    val durationSeconds: Int = 0,
    val isDemoData: Boolean = false,
    val audioSourceLabel: String = ""
)

/**
 * User-selected music preferences used for personalized recommendations.
 * Stored locally in Room and structured for Firebase Firestore sync.
 */
@Serializable
data class UserMusicPreference(
    val userId: String = "default_user",
    val preferredLanguages: List<String> = emptyList(),
    val favouriteGenres: List<String> = emptyList(),
    val favouriteArtists: List<String> = emptyList(),
    val favouriteSongs: List<String> = emptyList(),
    val devotionalPreferences: List<String> = emptyList(),
    val hasCompletedSetup: Boolean = false,
    val consentToTrackHistory: Boolean = true,
    val updatedAtMillis: Long = 0L
)

/**
 * Consented listening interaction event.
 *
 * Ethical guardrail:
 * - [MusicActionType.SKIP] is logged neutrally and must NOT be treated as a dislike.
 * - Listening behaviour is never used to infer emotion, mood, mental condition, or medical status.
 */
@Serializable
data class ListeningHistory(
    val id: Long = 0L,
    val userId: String = "default_user",
    val songId: String,
    val actionType: MusicActionType,
    val timestamp: Long = System.currentTimeMillis(),
    val listeningDurationMillis: Long = 0L
)

@Serializable
enum class MusicActionType {
    PLAY,
    LIKE,
    UNLIKE,
    REPLAY,
    SKIP
}

/**
 * Clearly identifies whether recommendations came from a live NCF backend or the local fallback.
 */
enum class RecommendationSource {
    NCF_BACKEND,
    PREFERENCE_FALLBACK
}

data class RecommendedSong(
    val song: Song,
    val score: Float,
    val reason: String
)

data class RecommendationResult(
    val recommendations: List<RecommendedSong>,
    val source: RecommendationSource,
    val statusMessage: String,
    val backendConfigured: Boolean
)

/**
 * Supported language and category presets for elderly-friendly discovery and preference setup.
 */
object MusicOptions {
    val languages = listOf(
        "Tamil",
        "English",
        "Hindi",
        "Telugu",
        "Malayalam",
        "Kannada",
        "Sanskrit",
        "Urdu"
    )

    val genres = listOf(
        "Devotional",
        "Classical",
        "Oldies",
        "Folk",
        "Instrumental",
        "Film Classics"
    )

    val devotionalCategories = listOf(
        "Hindu Devotional",
        "Christian Devotional",
        "Islamic Devotional",
        "Regional Devotional"
    )

    val browseCategories = listOf(
        "All",
        "Hindu Devotional",
        "Christian Devotional",
        "Islamic Devotional",
        "Regional Devotional",
        "Classical Melodies",
        "Nostalgic Classics",
        "Calm Instrumental"
    )
}
