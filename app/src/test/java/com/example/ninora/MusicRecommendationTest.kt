package com.example.ninora

import com.example.ninora.data.music.DemoMusicCatalog
import com.example.ninora.data.music.HybridMusicRecommendationService
import com.example.ninora.data.music.PreferenceFallbackRecommendationEngine
import com.example.ninora.domain.model.ListeningHistory
import com.example.ninora.domain.model.MusicActionType
import com.example.ninora.domain.model.RecommendationSource
import com.example.ninora.domain.model.Song
import com.example.ninora.domain.model.UserMusicPreference
import com.example.ninora.feature.music.MusicViewModel
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MusicRecommendationTest {

    private val engine = PreferenceFallbackRecommendationEngine()

    private val sampleCatalog = listOf(
        Song(
            songId = "s_ta_dev",
            title = "Tamil Devotional",
            artist = "Artist A",
            language = "Tamil",
            genre = "Devotional",
            category = "Hindu Devotional",
            authorisedAudioUrl = "https://example.com/a.mp3",
            isDemoData = true
        ),
        Song(
            songId = "s_en_old",
            title = "English Oldies",
            artist = "Artist B",
            language = "English",
            genre = "Oldies",
            category = "Nostalgic Classics",
            authorisedAudioUrl = "https://example.com/b.mp3",
            isDemoData = true
        ),
        Song(
            songId = "s_ur_isl",
            title = "Urdu Devotional",
            artist = "Artist C",
            language = "Urdu",
            genre = "Devotional",
            category = "Islamic Devotional",
            authorisedAudioUrl = "https://example.com/c.mp3",
            isDemoData = true
        )
    )

    @Test
    fun `fallback honestly reports PREFERENCE_FALLBACK source`() = runTest {
        val result = engine.getRecommendations(
            userId = "u1",
            preferences = UserMusicPreference(preferredLanguages = listOf("Tamil")),
            history = emptyList(),
            catalog = sampleCatalog
        )

        assertEquals(RecommendationSource.PREFERENCE_FALLBACK, result.source)
        assertFalse(result.backendConfigured)
        assertEquals("s_ta_dev", result.recommendations.first().song.songId)
    }

    @Test
    fun `preferences rank matching language genre artist and devotional first`() = runTest {
        val prefs = UserMusicPreference(
            preferredLanguages = listOf("Urdu"),
            favouriteGenres = listOf("Devotional"),
            favouriteArtists = listOf("Artist C"),
            devotionalPreferences = listOf("Islamic Devotional")
        )

        val result = engine.getRecommendations("u1", prefs, emptyList(), sampleCatalog)
        assertEquals("s_ur_isl", result.recommendations.first().song.songId)
        assertTrue(result.recommendations.first().reason.contains("Urdu"))
    }

    @Test
    fun `skipped and unplayed songs are never penalized as dislikes`() = runTest {
        val baseline = engine.getRecommendations(
            userId = "u1",
            preferences = UserMusicPreference(),
            history = emptyList(),
            catalog = sampleCatalog
        )
        val withSkips = engine.getRecommendations(
            userId = "u1",
            preferences = UserMusicPreference(),
            history = listOf(
                ListeningHistory(songId = "s_en_old", actionType = MusicActionType.SKIP),
                ListeningHistory(songId = "s_en_old", actionType = MusicActionType.SKIP)
            ),
            catalog = sampleCatalog
        )

        val baselineScore = baseline.recommendations.first { it.song.songId == "s_en_old" }.score
        val afterSkipsScore = withSkips.recommendations.first { it.song.songId == "s_en_old" }.score
        assertEquals(baselineScore, afterSkipsScore, 0.0001f)
    }

    @Test
    fun `replays and favourites boost recommendation ranking`() = runTest {
        val history = listOf(
            ListeningHistory(songId = "s_en_old", actionType = MusicActionType.REPLAY),
            ListeningHistory(songId = "s_en_old", actionType = MusicActionType.REPLAY),
            ListeningHistory(songId = "s_en_old", actionType = MusicActionType.PLAY)
        )
        val result = engine.getRecommendations(
            userId = "u1",
            preferences = UserMusicPreference(favouriteSongs = listOf("s_en_old")),
            history = history,
            catalog = sampleCatalog
        )

        assertEquals("s_en_old", result.recommendations.first().song.songId)
    }

    @Test
    fun `hybrid service falls back cleanly when backend URL is not configured`() = runTest {
        val hybrid = HybridMusicRecommendationService(fallbackEngine = engine)
        val result = hybrid.getRecommendations(
            userId = "u1",
            preferences = UserMusicPreference(preferredLanguages = listOf("English")),
            history = emptyList(),
            catalog = sampleCatalog
        )

        assertEquals(RecommendationSource.PREFERENCE_FALLBACK, result.source)
        assertEquals("s_en_old", result.recommendations.first().song.songId)
    }

    @Test
    fun `demo catalog marks every sample song as demo data with https audio url`() {
        assertTrue(DemoMusicCatalog.sampleSongs.isNotEmpty())
        assertTrue(DemoMusicCatalog.sampleSongs.all { it.isDemoData })
        assertTrue(DemoMusicCatalog.sampleSongs.all { it.authorisedAudioUrl.startsWith("https://") })
    }

    @Test
    fun `filterSongs supports language category and search query`() {
        val byLanguage = MusicViewModel.filterSongs(sampleCatalog, "", "Tamil", "All")
        assertEquals(listOf("s_ta_dev"), byLanguage.map { it.songId })

        val byCategory = MusicViewModel.filterSongs(sampleCatalog, "", "All", "Islamic Devotional")
        assertEquals(listOf("s_ur_isl"), byCategory.map { it.songId })

        val byQuery = MusicViewModel.filterSongs(sampleCatalog, "oldies", "All", "All")
        assertEquals(listOf("s_en_old"), byQuery.map { it.songId })
    }
}
