package com.example.ninora.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.ninora.data.local.entity.ListeningHistoryEntity
import com.example.ninora.data.local.entity.MusicPreferenceEntity
import com.example.ninora.data.local.entity.MusicSongEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MusicDao {
    @Query("SELECT * FROM music_songs ORDER BY title ASC")
    fun observeSongs(): Flow<List<MusicSongEntity>>

    @Query("SELECT * FROM music_songs WHERE songId = :songId LIMIT 1")
    suspend fun getSongById(songId: String): MusicSongEntity?

    @Query("SELECT COUNT(*) FROM music_songs")
    suspend fun countSongs(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSongs(songs: List<MusicSongEntity>)

    @Query("UPDATE music_songs SET isFavourite = :isFavourite WHERE songId = :songId")
    suspend fun updateFavourite(songId: String, isFavourite: Boolean)

    @Query("UPDATE music_songs SET playCount = playCount + 1 WHERE songId = :songId")
    suspend fun incrementPlayCount(songId: String)

    @Query("SELECT * FROM music_preferences WHERE userId = :userId LIMIT 1")
    fun observePreferences(userId: String): Flow<MusicPreferenceEntity?>

    @Query("SELECT * FROM music_preferences WHERE userId = :userId LIMIT 1")
    suspend fun getPreferences(userId: String): MusicPreferenceEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPreferences(preferences: MusicPreferenceEntity)

    @Query("SELECT * FROM music_listening_history WHERE userId = :userId ORDER BY timestampMillis DESC LIMIT :limit")
    fun observeListeningHistory(userId: String, limit: Int = 200): Flow<List<ListeningHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertListeningHistory(event: ListeningHistoryEntity): Long

    @Query("DELETE FROM music_listening_history WHERE userId = :userId")
    suspend fun clearListeningHistory(userId: String)

    @Query("DELETE FROM music_songs")
    suspend fun clearSongs()

    @Query("DELETE FROM music_preferences")
    suspend fun clearPreferences()
}
