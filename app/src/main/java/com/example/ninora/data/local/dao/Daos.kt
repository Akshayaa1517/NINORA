package com.example.ninora.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.ninora.data.local.entity.ActivityEntity
import com.example.ninora.data.local.entity.EmergencyContactEntity
import com.example.ninora.data.local.entity.FamilyMemberEntity
import com.example.ninora.data.local.entity.MedicationEntity
import com.example.ninora.data.local.entity.MedicationLogEntity
import com.example.ninora.data.local.entity.MemoryEntity
import com.example.ninora.data.local.entity.PhotoEntity
import com.example.ninora.data.local.entity.RoutineEntity
import com.example.ninora.data.local.entity.RoutineLogEntity
import com.example.ninora.data.local.entity.UserEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE emailOrPhone = :identifier LIMIT 1")
    suspend fun findByIdentifier(identifier: String): UserEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(user: UserEntity)

    @Query("DELETE FROM users")
    suspend fun clearAll()
}

@Dao
interface FamilyMemberDao {
    @Query("SELECT * FROM family_members ORDER BY name ASC")
    fun observeAll(): Flow<List<FamilyMemberEntity>>

    @Query("SELECT * FROM family_members WHERE isCaregiverApproved = 1 ORDER BY name ASC")
    fun observeApproved(): Flow<List<FamilyMemberEntity>>

    @Query(
        """
        SELECT * FROM family_members
        WHERE name LIKE '%' || :query || '%'
           OR relationship LIKE '%' || :query || '%'
           OR description LIKE '%' || :query || '%'
        ORDER BY name ASC
        """
    )
    fun search(query: String): Flow<List<FamilyMemberEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(members: List<FamilyMemberEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(member: FamilyMemberEntity)

    @Query("DELETE FROM family_members WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM family_members")
    suspend fun clearAll()

    @Query("SELECT COUNT(*) FROM family_members")
    suspend fun count(): Int
}

@Dao
interface MemoryDao {
    @Query("SELECT * FROM memories ORDER BY timestampMillis DESC")
    fun observeAll(): Flow<List<MemoryEntity>>

    @Query("SELECT * FROM memories WHERE isCaregiverApproved = 1 ORDER BY timestampMillis DESC")
    fun observeApproved(): Flow<List<MemoryEntity>>

    @Query(
        """
        SELECT * FROM memories
        WHERE (:category IS NULL OR category = :category)
          AND (
              :query = ''
              OR title LIKE '%' || :query || '%'
              OR description LIKE '%' || :query || '%'
              OR tagsCsv LIKE '%' || :query || '%'
          )
        ORDER BY timestampMillis DESC
        """
    )
    fun filter(query: String, category: String?): Flow<List<MemoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(memories: List<MemoryEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(memory: MemoryEntity)

    @Query("UPDATE memories SET tagsCsv = :tagsCsv, isCaregiverApproved = :approved WHERE id = :id")
    suspend fun updateTagsAndApproval(id: String, tagsCsv: String, approved: Boolean)

    @Query("DELETE FROM memories WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM memories")
    suspend fun clearAll()

    @Query("SELECT COUNT(*) FROM memories")
    suspend fun count(): Int
}

@Dao
interface MedicationDao {
    @Query("SELECT * FROM medications ORDER BY scheduledTime ASC")
    fun observeAll(): Flow<List<MedicationEntity>>

    @Query("SELECT * FROM medication_logs ORDER BY timestampMillis DESC LIMIT 50")
    fun observeLogs(): Flow<List<MedicationLogEntity>>

    @Query("UPDATE medications SET status = :status, lastTakenAtLabel = :takenAtLabel WHERE id = :id")
    suspend fun updateStatus(id: String, status: String, takenAtLabel: String?)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(medications: List<MedicationEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(medication: MedicationEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: MedicationLogEntity)

    @Query("DELETE FROM medications WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM medications")
    suspend fun clearAll()

    @Query("DELETE FROM medication_logs")
    suspend fun clearLogs()

    @Query("SELECT COUNT(*) FROM medications")
    suspend fun count(): Int
}

@Dao
interface RoutineDao {
    @Query("SELECT * FROM routines ORDER BY timeText ASC")
    fun observeAll(): Flow<List<RoutineEntity>>

    @Query("SELECT * FROM routine_logs ORDER BY timestampMillis DESC LIMIT 50")
    fun observeLogs(): Flow<List<RoutineLogEntity>>

    @Query("UPDATE routines SET isCompleted = :completed WHERE id = :id")
    suspend fun updateCompleted(id: String, completed: Boolean)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(routines: List<RoutineEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(routine: RoutineEntity)

    @Query("DELETE FROM routines WHERE id = :id")
    suspend fun deleteById(id: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: RoutineLogEntity)

    @Query("DELETE FROM routines")
    suspend fun deleteAll()

    @Query("DELETE FROM routine_logs")
    suspend fun clearLogs()

    @Query("SELECT COUNT(*) FROM routines")
    suspend fun count(): Int
}

@Dao
interface EmergencyContactDao {
    @Query("SELECT * FROM emergency_contacts ORDER BY isPrimary DESC, name ASC")
    fun observeAll(): Flow<List<EmergencyContactEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(contacts: List<EmergencyContactEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(contact: EmergencyContactEntity)

    @Query("UPDATE emergency_contacts SET isPrimary = 0")
    suspend fun clearPrimary()

    @Query("DELETE FROM emergency_contacts WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM emergency_contacts")
    suspend fun clearAll()

    @Query("SELECT COUNT(*) FROM emergency_contacts")
    suspend fun count(): Int
}

@Dao
interface PhotoDao {
    @Query("SELECT * FROM photos ORDER BY createdAtMillis DESC")
    fun observeAll(): Flow<List<PhotoEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(photo: PhotoEntity)

    @Query("UPDATE photos SET detectedObjectsCsv = :objectsCsv, description = :description, isCaregiverApproved = :approved WHERE id = :id")
    suspend fun updateMetadata(id: String, objectsCsv: String, description: String, approved: Boolean)

    @Query("DELETE FROM photos WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM photos")
    suspend fun clearAll()

    @Query("SELECT COUNT(*) FROM photos")
    suspend fun count(): Int
}

@Dao
interface ActivityDao {
    @Query("SELECT * FROM activities ORDER BY isTopRecommendation DESC, title ASC")
    fun observeAll(): Flow<List<ActivityEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(activities: List<ActivityEntity>)

    @Query("SELECT COUNT(*) FROM activities")
    suspend fun count(): Int
}
