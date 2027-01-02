package com.example.ninora.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "music_songs")
data class MusicSongEntity(
    @PrimaryKey val songId: String,
    val title: String,
    val artist: String,
    val language: String,
    val genre: String,
    val category: String,
    val albumArtwork: String?,
    val authorisedAudioUrl: String,
    val isFavourite: Boolean,
    val playCount: Int,
    val durationSeconds: Int,
    val isDemoData: Boolean,
    val audioSourceLabel: String
)

@Entity(tableName = "music_preferences")
data class MusicPreferenceEntity(
    @PrimaryKey val userId: String,
    val preferredLanguagesCsv: String,
    val favouriteGenresCsv: String,
    val favouriteArtistsCsv: String,
    val favouriteSongsCsv: String,
    val devotionalPreferencesCsv: String,
    val hasCompletedSetup: Boolean,
    val consentToTrackHistory: Boolean,
    val updatedAtMillis: Long
)

@Entity(tableName = "music_listening_history")
data class ListeningHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val userId: String,
    val songId: String,
    val actionType: String,
    val timestampMillis: Long,
    val listeningDurationMillis: Long
)
