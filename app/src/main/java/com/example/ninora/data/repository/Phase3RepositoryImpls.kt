package com.example.ninora.data.repository

import com.example.ninora.data.local.dao.CaregiverPermissionDao
import com.example.ninora.data.local.dao.GameSessionDao
import com.example.ninora.data.local.entity.CaregiverPermissionEntity
import com.example.ninora.data.local.entity.GameSessionEntity
import com.example.ninora.domain.model.CaregiverPermissions
import com.example.ninora.domain.model.GameSession
import com.example.ninora.domain.model.GameType
import com.example.ninora.domain.repository.CaregiverPermissionRepository
import com.example.ninora.domain.repository.GameSessionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OfflineGameSessionRepository @Inject constructor(
    private val dao: GameSessionDao
) : GameSessionRepository {
    override fun observeSessions(): Flow<List<GameSession>> =
        dao.observeAll().map { rows ->
            rows.map { e ->
                GameSession(
                    id = e.id,
                    gameType = runCatching { GameType.valueOf(e.gameType) }.getOrDefault(GameType.PICTURE_MATCHING),
                    gameTitle = e.gameTitle,
                    scorePercent = e.scorePercent,
                    itemsCompleted = e.itemsCompleted,
                    totalItems = e.totalItems,
                    moodFeedback = e.moodFeedback,
                    completedAtMillis = e.completedAtMillis
                )
            }
        }

    override suspend fun recordSession(session: GameSession) {
        dao.insert(
            GameSessionEntity(
                id = session.id,
                gameType = session.gameType.name,
                gameTitle = session.gameTitle,
                scorePercent = session.scorePercent,
                itemsCompleted = session.itemsCompleted,
                totalItems = session.totalItems,
                moodFeedback = session.moodFeedback,
                completedAtMillis = session.completedAtMillis
            )
        )
    }

    override suspend fun updateMood(sessionId: String, mood: String) {
        dao.updateMood(sessionId, mood)
    }
}

@Singleton
class OfflineCaregiverPermissionRepository @Inject constructor(
    private val dao: CaregiverPermissionDao
) : CaregiverPermissionRepository {
    override fun observePermissions(): Flow<CaregiverPermissions> =
        dao.observePrimary().map { e ->
            if (e == null) CaregiverPermissions()
            else CaregiverPermissions(
                id = e.id,
                caregiverName = e.caregiverName,
                caregiverRelation = e.caregiverRelation,
                isVerified = e.isVerified,
                canViewRoutineLogs = e.canViewRoutineLogs,
                canEditMedications = e.canEditMedications,
                canEditMemories = e.canEditMemories,
                receiveMissedAlerts = e.receiveMissedAlerts
            )
        }

    override suspend fun savePermissions(permissions: CaregiverPermissions) {
        dao.upsert(
            CaregiverPermissionEntity(
                id = permissions.id,
                caregiverName = permissions.caregiverName,
                caregiverRelation = permissions.caregiverRelation,
                isVerified = permissions.isVerified,
                canViewRoutineLogs = permissions.canViewRoutineLogs,
                canEditMedications = permissions.canEditMedications,
                canEditMemories = permissions.canEditMemories,
                receiveMissedAlerts = permissions.receiveMissedAlerts
            )
        )
    }

    override suspend fun revokeAccess() {
        dao.clearAll()
    }
}
