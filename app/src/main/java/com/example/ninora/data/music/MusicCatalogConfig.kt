package com.example.ninora.data.music

import com.example.ninora.domain.model.Song

/**
 * Provides configurable demo song entries when no licensed music catalogue is connected.
 *
 * IMPORTANT LICENSING NOTICE:
 * - No copyrighted commercial tracks are bundled or scraped.
 * - Audio streams below point to publicly available SoundHelix royalty-free demo MP3 files
 *   solely for playback testing inside NINORA.
 * - Every record is clearly flagged with [Song.isDemoData] = true and should be replaced
 *   by licensed catalogue records from your authorised provider or Firestore `/songs` collection.
 */
object DemoMusicCatalog {
    const val DEMO_AUDIO_SOURCE_LABEL = "Demo Sample Audio (SoundHelix)"

    val sampleSongs: List<Song> = listOf(
        Song(
            songId = "demo_ta_devotional_1",
            title = "Morning Temple Chimes (Demo)",
            artist = "NINORA Demo Ensemble — Tamil",
            language = "Tamil",
            genre = "Devotional",
            category = "Hindu Devotional",
            albumArtwork = null,
            authorisedAudioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3",
            durationSeconds = 372,
            isDemoData = true,
            audioSourceLabel = DEMO_AUDIO_SOURCE_LABEL
        ),
        Song(
            songId = "demo_ta_classical_2",
            title = "Evening Veena Breeze (Demo)",
            artist = "NINORA Classical Demo — Tamil",
            language = "Tamil",
            genre = "Classical",
            category = "Classical Melodies",
            albumArtwork = null,
            authorisedAudioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-2.mp3",
            durationSeconds = 425,
            isDemoData = true,
            audioSourceLabel = DEMO_AUDIO_SOURCE_LABEL
        ),
        Song(
            songId = "demo_en_christian_3",
            title = "Peaceful Hymn Reflection (Demo)",
            artist = "NINORA Demo Choir — English",
            language = "English",
            genre = "Devotional",
            category = "Christian Devotional",
            albumArtwork = null,
            authorisedAudioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-3.mp3",
            durationSeconds = 344,
            isDemoData = true,
            audioSourceLabel = DEMO_AUDIO_SOURCE_LABEL
        ),
        Song(
            songId = "demo_hi_hindu_4",
            title = "Calm Dawn Bhajan Instrumental (Demo)",
            artist = "NINORA Demo Ensemble — Hindi",
            language = "Hindi",
            genre = "Devotional",
            category = "Hindu Devotional",
            albumArtwork = null,
            authorisedAudioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-4.mp3",
            durationSeconds = 302,
            isDemoData = true,
            audioSourceLabel = DEMO_AUDIO_SOURCE_LABEL
        ),
        Song(
            songId = "demo_ur_islamic_5",
            title = "Tranquil Evening Nasheed Tone (Demo)",
            artist = "NINORA Demo Ensemble — Urdu",
            language = "Urdu",
            genre = "Devotional",
            category = "Islamic Devotional",
            albumArtwork = null,
            authorisedAudioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-5.mp3",
            durationSeconds = 353,
            isDemoData = true,
            audioSourceLabel = DEMO_AUDIO_SOURCE_LABEL
        ),
        Song(
            songId = "demo_te_regional_6",
            title = "Warm River Folk Melody (Demo)",
            artist = "NINORA Folk Demo — Telugu",
            language = "Telugu",
            genre = "Folk",
            category = "Regional Devotional",
            albumArtwork = null,
            authorisedAudioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-6.mp3",
            durationSeconds = 279,
            isDemoData = true,
            audioSourceLabel = DEMO_AUDIO_SOURCE_LABEL
        ),
        Song(
            songId = "demo_ml_classical_7",
            title = "Backwater Sunrise Flute (Demo)",
            artist = "NINORA Classical Demo — Malayalam",
            language = "Malayalam",
            genre = "Classical",
            category = "Classical Melodies",
            albumArtwork = null,
            authorisedAudioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-7.mp3",
            durationSeconds = 420,
            isDemoData = true,
            audioSourceLabel = DEMO_AUDIO_SOURCE_LABEL
        ),
        Song(
            songId = "demo_kn_regional_8",
            title = "Gentle Hills Devotional Theme (Demo)",
            artist = "NINORA Demo Ensemble — Kannada",
            language = "Kannada",
            genre = "Devotional",
            category = "Regional Devotional",
            albumArtwork = null,
            authorisedAudioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-8.mp3",
            durationSeconds = 325,
            isDemoData = true,
            audioSourceLabel = DEMO_AUDIO_SOURCE_LABEL
        ),
        Song(
            songId = "demo_en_oldies_9",
            title = "Golden Nostalgia Waltz (Demo)",
            artist = "NINORA Vintage Orchestra — English",
            language = "English",
            genre = "Oldies",
            category = "Nostalgic Classics",
            albumArtwork = null,
            authorisedAudioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-9.mp3",
            durationSeconds = 388,
            isDemoData = true,
            audioSourceLabel = DEMO_AUDIO_SOURCE_LABEL
        ),
        Song(
            songId = "demo_hi_oldies_10",
            title = "Classic Courtyard Strings (Demo)",
            artist = "NINORA Vintage Orchestra — Hindi",
            language = "Hindi",
            genre = "Film Classics",
            category = "Nostalgic Classics",
            albumArtwork = null,
            authorisedAudioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-10.mp3",
            durationSeconds = 527,
            isDemoData = true,
            audioSourceLabel = DEMO_AUDIO_SOURCE_LABEL
        ),
        Song(
            songId = "demo_sa_instrumental_11",
            title = "Quiet Chant Harmony (Demo)",
            artist = "NINORA Instrumental Demo — Sanskrit",
            language = "Sanskrit",
            genre = "Instrumental",
            category = "Calm Instrumental",
            albumArtwork = null,
            authorisedAudioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-11.mp3",
            durationSeconds = 491,
            isDemoData = true,
            audioSourceLabel = DEMO_AUDIO_SOURCE_LABEL
        ),
        Song(
            songId = "demo_ta_instrumental_12",
            title = "Afternoon Garden Piano (Demo)",
            artist = "NINORA Instrumental Demo — Tamil",
            language = "Tamil",
            genre = "Instrumental",
            category = "Calm Instrumental",
            albumArtwork = null,
            authorisedAudioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-12.mp3",
            durationSeconds = 365,
            isDemoData = true,
            audioSourceLabel = DEMO_AUDIO_SOURCE_LABEL
        )
    )
}
