package com.example.ninora

import com.example.ninora.data.ai.TextToSpeechService
import com.example.ninora.domain.model.FamilyMember
import com.example.ninora.domain.model.MemoryCategory
import com.example.ninora.domain.model.MemoryItem
import com.example.ninora.domain.repository.FamilyRepository
import com.example.ninora.domain.repository.MemoryRepository
import com.example.ninora.feature.braingames.MemoryQuizViewModel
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
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class Phase5MemoryQuizViewModelTest {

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
    fun `memory quiz generates questions strictly from caregiver-approved records`() = runTest {
        val familyRepo: FamilyRepository = mockk()
        val memoryRepo: MemoryRepository = mockk()
        val tts: TextToSpeechService = mockk(relaxed = true)

        every { familyRepo.observeApprovedFamilyMembers() } returns flowOf(
            listOf(
                FamilyMember("1", "Ananya", "Daughter", "Lives in Chennai", isCaregiverApproved = true),
                FamilyMember("2", "Vikram", "Son", "Lives in Bengaluru", isCaregiverApproved = true)
            )
        )
        every { memoryRepo.observeApprovedMemories() } returns flowOf(
            listOf(
                MemoryItem("m1", "Birthday", "Cake with family", "Sep 8, 2026", 1L, MemoryCategory.BIRTHDAYS, listOf("Family")),
                MemoryItem("m2", "Garden Walk", "Morning stroll", "Aug 21, 2026", 2L, MemoryCategory.MY_LIFE, listOf("Walk"))
            )
        )

        val vm = MemoryQuizViewModel(familyRepo, memoryRepo, tts)
        advanceUntilIdle()

        val questions = vm.questions.value
        assertEquals(4, questions.size)
        assertTrue(questions.any { it.prompt.contains("daughter") && it.correctAnswer == "Ananya" })
        assertTrue(questions.all { it.options.contains(it.correctAnswer) })

        vm.speakText(questions.first().prompt, "en")
        verify(exactly = 1) { tts.speak(questions.first().prompt, "en") }
    }
}
