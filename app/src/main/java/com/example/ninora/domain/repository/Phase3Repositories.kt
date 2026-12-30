package com.example.ninora.domain.repository

import com.example.ninora.domain.model.CaregiverPermissions
import com.example.ninora.domain.model.GameSession
import kotlinx.coroutines.flow.Flow

interface GameSessionRepository {
    fun observeSessions(): Flow<List<GameSession>>
    suspend fun recordSession(session: GameSession)
    suspend fun updateMood(sessionId: String, mood: String)
}

interface CaregiverPermissionRepository {
    fun observePermissions(): Flow<CaregiverPermissions>
    suspend fun savePermissions(permissions: CaregiverPermissions)
    suspend fun revokeAccess()
}
