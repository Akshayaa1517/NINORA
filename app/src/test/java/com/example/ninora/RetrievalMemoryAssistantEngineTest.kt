package com.example.ninora

import com.example.ninora.data.ai.RetrievalMemoryAssistantEngine
import com.example.ninora.domain.model.FamilyMember
import com.example.ninora.domain.model.Medication
import com.example.ninora.domain.model.MedicationStatus
import com.example.ninora.domain.model.MemoryCategory
import com.example.ninora.domain.model.MemoryItem
import com.example.ninora.domain.model.RoutineItem
import com.example.ninora.domain.repository.FamilyRepository
import com.example.ninora.domain.repository.MedicationRepository
import com.example.ninora.domain.repository.MemoryRepository
import com.example.ninora.domain.repository.RoutineRepository
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RetrievalMemoryAssistantEngineTest {

    private val familyRepo: FamilyRepository = mockk()
    private val memoryRepo: MemoryRepository = mockk()
    private val medRepo: MedicationRepository = mockk()
    private val routineRepo: RoutineRepository = mockk()

    private val engine = RetrievalMemoryAssistantEngine(
        familyRepository = familyRepo,
        memoryRepository = memoryRepo,
        medicationRepository = medRepo,
        routineRepository = routineRepo
    )

    @Test
    fun `answers daughter question from verified family member`() = runTest {
        every { familyRepo.observeApprovedFamilyMembers() } returns flowOf(
            listOf(
                FamilyMember(
                    id = "1",
                    name = "Ananya",
                    relationship = "Daughter",
                    description = "Ananya visits every Sunday.",
                    isCaregiverApproved = true
                )
            )
        )
        every { memoryRepo.observeApprovedMemories() } returns flowOf(emptyList())

        val reply = engine.answerQuestion("Who is my daughter?", "en")

        assertTrue(reply.isVerified)
        assertTrue(reply.text.contains("Ananya"))
    }

    @Test
    fun `answers next medication from scheduled pending reminder`() = runTest {
        every { medRepo.observeMedications() } returns flowOf(
            listOf(
                Medication(
                    id = "m1",
                    name = "Lunch Medicine",
                    dosage = "500 mg",
                    scheduledTime = "01:30 PM",
                    instructions = "Take after lunch",
                    status = MedicationStatus.PENDING
                )
            )
        )

        val reply = engine.answerQuestion("When is my next medicine?", "en")

        assertTrue(reply.isVerified)
        assertTrue(reply.text.contains("Lunch Medicine"))
    }

    @Test
    fun `refuses to invent missing personal information`() = runTest {
        every { familyRepo.observeApprovedFamilyMembers() } returns flowOf(emptyList())
        every { memoryRepo.observeApprovedMemories() } returns flowOf(
            listOf(
                MemoryItem(
                    id = "mem1",
                    title = "Birthday",
                    description = "Family cake celebration",
                    dateLabel = "Sep 8",
                    timestampMillis = 1L,
                    category = MemoryCategory.BIRTHDAYS,
                    tags = listOf("cake"),
                    isCaregiverApproved = true
                )
            )
        )
        every { medRepo.observeMedications() } returns flowOf(emptyList())
        every { routineRepo.observeRoutines() } returns flowOf(emptyList<RoutineItem>())

        val reply = engine.answerQuestion("Where did I park my blue yacht in Paris?", "en")

        assertFalse(reply.isVerified)
        assertTrue(reply.text.contains("caregiver", ignoreCase = true))
    }

    @Test
    fun `returns Tamil fallback when record is missing`() = runTest {
        every { familyRepo.observeApprovedFamilyMembers() } returns flowOf(emptyList())
        every { memoryRepo.observeApprovedMemories() } returns flowOf(emptyList())

        val reply = engine.answerQuestion("தெரியாத கேள்வி", "ta")

        assertFalse(reply.isVerified)
        assertTrue(reply.text.contains("பராமரிப்பாளரிடம்"))
    }
}
