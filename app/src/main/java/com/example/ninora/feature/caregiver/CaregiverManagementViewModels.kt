package com.example.ninora.feature.caregiver

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ninora.core.constants.NinoraConstants
import com.example.ninora.data.local.dao.EmergencyContactDao
import com.example.ninora.data.local.dao.MedicationDao
import com.example.ninora.data.local.dao.NotificationDao
import com.example.ninora.data.local.dao.RoutineDao
import com.example.ninora.data.local.entity.EmergencyContactEntity
import com.example.ninora.data.local.entity.NotificationEntity
import com.example.ninora.data.mapper.toDomain
import com.example.ninora.domain.model.AppNotification
import com.example.ninora.domain.model.EmergencyContact
import com.example.ninora.domain.model.FamilyMember
import com.example.ninora.domain.model.Medication
import com.example.ninora.domain.model.MedicationStatus
import com.example.ninora.domain.model.NotificationCategory
import com.example.ninora.domain.model.RoutineItem
import com.example.ninora.domain.repository.FamilyRepository
import com.example.ninora.domain.repository.GameSessionRepository
import com.example.ninora.domain.repository.MedicationRepository
import com.example.ninora.domain.repository.RoutineRepository
import com.example.ninora.feature.notifications.NinoraReminderScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import javax.inject.Inject

data class ActivityLogEntry(
    val id: String,
    val timeLabel: String,
    val title: String,
    val subtitle: String,
    val timestampMillis: Long
)

data class CaregiverOpsUiState(
    val routines: List<RoutineItem> = emptyList(),
    val contacts: List<EmergencyContact> = emptyList(),
    val medications: List<Medication> = emptyList(),
    val activityLogs: List<ActivityLogEntry> = emptyList(),
    val notifications: List<AppNotification> = emptyList(),
    val unreadAlertsCount: Int = 0,
    val gamesPlayedCount: Int = 0,
    val averageGameScore: Int = 0,
    val routineCompletionPercent: Int = 0,
    val feedbackBanner: String? = null
)

@HiltViewModel
class CaregiverOpsViewModel @Inject constructor(
    private val medicationRepository: MedicationRepository,
    private val routineRepository: RoutineRepository,
    private val familyRepository: FamilyRepository,
    private val routineDao: RoutineDao,
    private val medicationDao: MedicationDao,
    private val contactDao: EmergencyContactDao,
    private val notificationDao: NotificationDao,
    gameSessionRepository: GameSessionRepository,
    private val reminderScheduler: NinoraReminderScheduler
) : ViewModel() {

    private val _uiState = MutableStateFlow(CaregiverOpsUiState())
    val uiState: StateFlow<CaregiverOpsUiState> = _uiState.asStateFlow()

    init {
        val timeFmt = SimpleDateFormat("hh:mm a", Locale.getDefault())
        viewModelScope.launch {
            combine(
                medicationRepository.observeMedications(),
                routineRepository.observeRoutines(),
                contactDao.observeAll(),
                gameSessionRepository.observeSessions(),
                combine(
                    medicationDao.observeLogs(),
                    routineDao.observeLogs(),
                    notificationDao.observeAll()
                ) { m, r, n -> Triple(m, r, n) }
            ) { meds, routines, contacts, sessions, logsTriple ->
                val (medLogs, routineLogs, notificationRows) = logsTriple
                val notifications = notificationRows.map { e ->
                    AppNotification(
                        id = e.id,
                        title = e.title,
                        message = e.message,
                        category = runCatching { NotificationCategory.valueOf(e.category) }
                            .getOrDefault(NotificationCategory.CAREGIVER),
                        timestampMillis = e.timestampMillis,
                        isRead = e.isRead,
                        actionRoute = e.actionRoute
                    )
                }
                val routinePct = if (routines.isEmpty()) 0 else (routines.count { it.isCompleted } * 100) / routines.size
                val avgScore = if (sessions.isEmpty()) 0 else sessions.map { it.scorePercent }.average().toInt()
                val entries = buildList {
                    medLogs.forEach { log ->
                        add(
                            ActivityLogEntry(
                                id = "ml_${log.id}",
                                timeLabel = timeFmt.format(Date(log.timestampMillis)),
                                title = "Medication ${log.action.lowercase().replaceFirstChar { it.uppercase() }}",
                                subtitle = log.note ?: "Recorded in local log",
                                timestampMillis = log.timestampMillis
                            )
                        )
                    }
                    routineLogs.forEach { log ->
                        add(
                            ActivityLogEntry(
                                id = "rl_${log.id}",
                                timeLabel = timeFmt.format(Date(log.timestampMillis)),
                                title = if (log.completed) "Routine Activity Completed" else "Routine Activity Updated",
                                subtitle = "Status saved locally",
                                timestampMillis = log.timestampMillis
                            )
                        )
                    }
                    sessions.forEach { s ->
                        add(
                            ActivityLogEntry(
                                id = "gs_${s.id}",
                                timeLabel = timeFmt.format(Date(s.completedAtMillis)),
                                title = "Game Played: ${s.gameTitle}",
                                subtitle = "Engagement score: ${s.scorePercent}%",
                                timestampMillis = s.completedAtMillis
                            )
                        )
                    }
                }.sortedByDescending { it.timestampMillis }

                CaregiverOpsUiState(
                    routines = routines,
                    contacts = contacts.map { it.toDomain() },
                    medications = meds,
                    activityLogs = entries,
                    notifications = notifications,
                    unreadAlertsCount = notifications.count { !it.isRead },
                    gamesPlayedCount = sessions.size,
                    averageGameScore = avgScore,
                    routineCompletionPercent = routinePct,
                    feedbackBanner = _uiState.value.feedbackBanner
                )
            }.collect { updated ->
                _uiState.value = updated
            }
        }
    }

    fun addMedication(name: String, dosage: String, time: String, instructions: String) {
        viewModelScope.launch {
            medicationRepository.addMedication(
                Medication(
                    id = "med_${UUID.randomUUID()}",
                    name = name.trim(),
                    dosage = dosage.trim(),
                    scheduledTime = time.trim(),
                    instructions = instructions.trim(),
                    caregiverNote = "Added by caregiver.",
                    status = MedicationStatus.UPCOMING
                )
            )
            reminderScheduler.scheduleReminder(
                title = "Medication Reminder: ${name.trim()}",
                message = "${dosage.trim()} • ${instructions.trim()}",
                channelId = NinoraConstants.NOTIFICATION_CHANNEL_MEDICATION,
                delayMinutes = 1
            )
            notificationDao.insert(
                NotificationEntity(
                    id = "ntf_${UUID.randomUUID()}",
                    title = "Medication Scheduled: ${name.trim()}",
                    message = "${time.trim()} • ${dosage.trim()}",
                    category = NotificationCategory.MEDICATION.name,
                    timestampMillis = System.currentTimeMillis(),
                    isRead = false,
                    actionRoute = "medication_notification"
                )
            )
            _uiState.update { it.copy(feedbackBanner = "Saved \"$name\" and scheduled reminder.") }
        }
    }

    fun addRoutineItem(time: String, title: String, period: String, description: String) {
        viewModelScope.launch {
            routineRepository.addRoutine(
                RoutineItem(
                    id = "rt_${UUID.randomUUID()}",
                    timeText = time.trim(),
                    title = title.trim(),
                    description = description.trim().ifBlank { "Scheduled by caregiver." },
                    period = period,
                    isCompleted = false
                )
            )
            notificationDao.insert(
                NotificationEntity(
                    id = "ntf_${UUID.randomUUID()}",
                    title = "Routine Added: ${title.trim()}",
                    message = "${time.trim()} (${period})",
                    category = NotificationCategory.ROUTINE.name,
                    timestampMillis = System.currentTimeMillis(),
                    isRead = false,
                    actionRoute = "routine_notification"
                )
            )
            _uiState.update { it.copy(feedbackBanner = "Added \"$title\" to daily routine.") }
        }
    }

    fun deleteRoutineItem(id: String) {
        viewModelScope.launch { routineDao.deleteById(id) }
    }

    fun addEmergencyContact(name: String, relation: String, phone: String, isPrimary: Boolean) {
        viewModelScope.launch {
            if (isPrimary) contactDao.clearPrimary()
            contactDao.upsert(
                EmergencyContactEntity(
                    id = "em_${UUID.randomUUID()}",
                    name = name.trim(),
                    relationship = relation.trim(),
                    phoneNumber = phone.trim(),
                    isPrimary = isPrimary
                )
            )
            _uiState.update { it.copy(feedbackBanner = "Saved emergency contact \"$name\".") }
        }
    }

    fun setPrimaryContact(id: String) {
        viewModelScope.launch {
            val existing = _uiState.value.contacts.firstOrNull { it.id == id } ?: return@launch
            contactDao.clearPrimary()
            contactDao.upsert(
                EmergencyContactEntity(
                    id = existing.id,
                    name = existing.name,
                    relationship = existing.relationship,
                    phoneNumber = existing.phoneNumber,
                    isPrimary = true
                )
            )
        }
    }

    fun deleteEmergencyContact(id: String) {
        viewModelScope.launch { contactDao.deleteById(id) }
    }

    fun addFamilyMember(name: String, relationship: String, phone: String, location: String, bio: String, photoUri: String?) {
        viewModelScope.launch {
            familyRepository.addFamilyMember(
                FamilyMember(
                    id = "fam_${UUID.randomUUID()}",
                    name = name.trim(),
                    relationship = relationship.trim(),
                    phoneNumber = phone.trim(),
                    location = location.trim(),
                    description = bio.trim().ifBlank { "Caregiver-approved family profile." },
                    photoUri = photoUri,
                    isCaregiverApproved = true
                )
            )
            notificationDao.insert(
                NotificationEntity(
                    id = "ntf_${UUID.randomUUID()}",
                    title = "Family Profile Added",
                    message = "${name.trim()} (${relationship.trim()}) added to Family Memory Book.",
                    category = NotificationCategory.CAREGIVER.name,
                    timestampMillis = System.currentTimeMillis(),
                    isRead = false
                )
            )
            _uiState.update { it.copy(feedbackBanner = "Added \"$name\" to Family Memory Book.") }
        }
    }

    fun markMedicationTakenNow(medicationId: String, label: String) {
        viewModelScope.launch {
            medicationRepository.markMedicationTaken(medicationId, label)
            _uiState.update { it.copy(feedbackBanner = "Confirmed taken at $label.") }
        }
    }

    fun snoozeReminder(title: String, channelId: String, minutes: Long) {
        reminderScheduler.scheduleReminder(
            title = title,
            message = "Friendly reminder from NINORA.",
            channelId = channelId,
            delayMinutes = minutes
        )
        _uiState.update { it.copy(feedbackBanner = "Reminder snoozed for $minutes minutes.") }
    }

    fun completeRoutineNow(routineId: String) {
        viewModelScope.launch {
            routineRepository.toggleRoutineCompleted(routineId, true)
            _uiState.update { it.copy(feedbackBanner = "Routine activity marked completed.") }
        }
    }

    fun markNotificationRead(id: String) {
        viewModelScope.launch { notificationDao.markRead(id) }
    }

    fun markAllNotificationsRead() {
        viewModelScope.launch { notificationDao.markAllRead() }
    }

    fun clearBanner() {
        _uiState.update { it.copy(feedbackBanner = null) }
    }
}
