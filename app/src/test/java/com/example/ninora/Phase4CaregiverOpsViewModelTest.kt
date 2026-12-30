package com.example.ninora

import com.example.ninora.core.constants.NinoraConstants
import com.example.ninora.data.local.dao.EmergencyContactDao
import com.example.ninora.data.local.dao.MedicationDao
import com.example.ninora.data.local.dao.NotificationDao
import com.example.ninora.data.local.dao.RoutineDao
import com.example.ninora.data.local.entity.MedicationLogEntity
import com.example.ninora.data.local.entity.NotificationEntity
import com.example.ninora.data.local.entity.RoutineLogEntity
import com.example.ninora.domain.model.GameSession
import com.example.ninora.domain.model.GameType
import com.example.ninora.domain.model.Medication
import com.example.ninora.domain.model.MedicationStatus
import com.example.ninora.domain.model.RoutineItem
import com.example.ninora.domain.repository.FamilyRepository
import com.example.ninora.domain.repository.GameSessionRepository
import com.example.ninora.domain.repository.MedicationRepository
import com.example.ninora.domain.repository.RoutineRepository
import com.example.ninora.feature.caregiver.CaregiverOpsViewModel
import com.example.ninora.feature.notifications.NinoraReminderScheduler
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class Phase4CaregiverOpsViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `caregiver ops computes metrics, unread alerts, and schedules medication reminder`() = runTest {
        val medRepo: MedicationRepository = mockk(relaxed = true)
        val routineRepo: RoutineRepository = mockk(relaxed = true)
        val familyRepo: FamilyRepository = mockk(relaxed = true)
        val routineDao: RoutineDao = mockk(relaxed = true)
        val medDao: MedicationDao = mockk(relaxed = true)
        val contactDao: EmergencyContactDao = mockk(relaxed = true)
        val notificationDao: NotificationDao = mockk(relaxed = true)
        val gameRepo: GameSessionRepository = mockk(relaxed = true)
        val scheduler: NinoraReminderScheduler = mockk(relaxed = true)

        every { medRepo.observeMedications() } returns flowOf(
            listOf(Medication("m1", "Morning Vitamin", "1 tab", "08:00 AM", "After food", status = MedicationStatus.PENDING))
        )
        every { routineRepo.observeRoutines() } returns flowOf(
            listOf(
                RoutineItem("r1", "07:00 AM", "Water", "Drink", "Morning", isCompleted = true),
                RoutineItem("r2", "09:00 AM", "Walk", "Garden", "Morning", isCompleted = false)
            )
        )
        every { contactDao.observeAll() } returns flowOf(emptyList())
        every { gameRepo.observeSessions() } returns flowOf(
            listOf(GameSession("g1", GameType.PICTURE_MATCHING, "Match", 80, 3, 3))
        )
        every { medDao.observeLogs() } returns flowOf(
            listOf(MedicationLogEntity(1, "m1", "TAKEN", 1000L, "Confirmed"))
        )
        every { routineDao.observeLogs() } returns flowOf(
            listOf(RoutineLogEntity(1, "r1", true, 2000L))
        )
        every { notificationDao.observeAll() } returns flowOf(
            listOf(
                NotificationEntity("n1", "Alert 1", "Body", "MEDICATION", 3000L, isRead = false),
                NotificationEntity("n2", "Alert 2", "Body", "ROUTINE", 4000L, isRead = true)
            )
        )

        val vm = CaregiverOpsViewModel(
            medRepo, routineRepo, familyRepo,
            routineDao, medDao, contactDao, notificationDao,
            gameRepo, scheduler
        )
        advanceUntilIdle()

        assertEquals(50, vm.uiState.value.routineCompletionPercent)
        assertEquals(80, vm.uiState.value.averageGameScore)
        assertEquals(1, vm.uiState.value.gamesPlayedCount)
        assertEquals(1, vm.uiState.value.unreadAlertsCount)
        assertEquals(3, vm.uiState.value.activityLogs.size)

        vm.addMedication("Evening Tablet", "1 tab", "08:30 PM", "After dinner")
        advanceUntilIdle()

        coVerify(exactly = 1) { medRepo.addMedication(match { it.name == "Evening Tablet" }) }
        coVerify(exactly = 1) { notificationDao.insert(match { it.title.contains("Evening Tablet") }) }
        verify(exactly = 1) {
            scheduler.scheduleReminder(
                title = match { it.contains("Evening Tablet") },
                message = any(),
                channelId = NinoraConstants.NOTIFICATION_CHANNEL_MEDICATION,
                delayMinutes = 1
            )
        }

        vm.markAllNotificationsRead()
        advanceUntilIdle()
        coVerify(exactly = 1) { notificationDao.markAllRead() }
    }
}
