package com.example.ninora

import com.example.ninora.data.ai.TextToSpeechService
import com.example.ninora.domain.model.AppPreferences
import com.example.ninora.domain.model.CaregiverPermissions
import com.example.ninora.domain.model.GameSession
import com.example.ninora.domain.model.GameType
import com.example.ninora.domain.repository.CaregiverPermissionRepository
import com.example.ninora.domain.repository.GameSessionRepository
import com.example.ninora.domain.repository.PreferencesRepository
import com.example.ninora.feature.braingames.BrainGamesViewModel
import com.example.ninora.feature.caregiver.CaregiverAccessViewModel
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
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
class Phase3ViewModelTest {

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
    fun `brain games viewmodel records session and computes average score`() = runTest {
        val repo: GameSessionRepository = mockk(relaxed = true)
        val prefsRepo: PreferencesRepository = mockk()
        val tts: TextToSpeechService = mockk(relaxed = true)
        every { repo.observeSessions() } returns flowOf(
            listOf(
                GameSession("1", GameType.PICTURE_MATCHING, "Match", 100, 3, 3),
                GameSession("2", GameType.MISSING_OBJECT, "Missing", 80, 2, 2)
            )
        )
        every { prefsRepo.preferences } returns flowOf(AppPreferences(userName = "Rajesh"))

        val vm = BrainGamesViewModel(repo, prefsRepo, tts)
        advanceUntilIdle()

        assertEquals(2, vm.progressState.value.totalSessions)
        assertEquals(90, vm.progressState.value.averageScore)

        vm.recordCompletedGame(GameType.PICTURE_PUZZLE, 100, 4, 4)
        advanceUntilIdle()

        coVerify(exactly = 1) { repo.recordSession(match { it.gameType == GameType.PICTURE_PUZZLE }) }
    }

    @Test
    fun `caregiver access viewmodel persists permission toggle and revoke`() = runTest {
        val repo: CaregiverPermissionRepository = mockk(relaxed = true)
        every { repo.observePermissions() } returns flowOf(CaregiverPermissions(canEditMedications = true))

        val vm = CaregiverAccessViewModel(repo)
        advanceUntilIdle()

        vm.updatePermissions { it.copy(canEditMedications = false) }
        advanceUntilIdle()
        coVerify(exactly = 1) { repo.savePermissions(match { !it.canEditMedications }) }

        vm.confirmRevoke()
        advanceUntilIdle()
        coVerify(exactly = 1) { repo.revokeAccess() }
    }
}
