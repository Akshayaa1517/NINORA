package com.example.ninora.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.ninora.data.local.entity.CaregiverPermissionEntity
import com.example.ninora.data.local.entity.GameSessionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface GameSessionDao {
    @Query("SELECT * FROM game_sessions ORDER BY completedAtMillis DESC")
    fun observeAll(): Flow<List<GameSessionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(session: GameSessionEntity)

    @Query("UPDATE game_sessions SET moodFeedback = :mood WHERE id = :id")
    suspend fun updateMood(id: String, mood: String)

    @Query("DELETE FROM game_sessions")
    suspend fun clearAll()

    @Query("SELECT COUNT(*) FROM game_sessions")
    suspend fun count(): Int
}

@Dao
interface CaregiverPermissionDao {
    @Query("SELECT * FROM caregiver_permissions WHERE id = 'primary' LIMIT 1")
    fun observePrimary(): Flow<CaregiverPermissionEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(permission: CaregiverPermissionEntity)

    @Query("DELETE FROM caregiver_permissions")
    suspend fun clearAll()
}
