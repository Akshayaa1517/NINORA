package com.example.ninora.data.ai

import com.example.ninora.domain.model.AssistantMessage
import com.example.ninora.domain.model.MedicationStatus
import com.example.ninora.domain.repository.FamilyRepository
import com.example.ninora.domain.repository.MedicationRepository
import com.example.ninora.domain.repository.MemoryRepository
import com.example.ninora.domain.repository.RoutineRepository
import com.example.ninora.domain.usecase.MemoryAssistantEngine
import kotlinx.coroutines.flow.first
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Strictly retrieval-based Memory Assistant.
 * Only answers from saved, caregiver-approved records in the local database.
 * Never fabricates names, relationships, events, or medical information.
 */
@Singleton
class RetrievalMemoryAssistantEngine @Inject constructor(
    private val familyRepository: FamilyRepository,
    private val memoryRepository: MemoryRepository,
    private val medicationRepository: MedicationRepository,
    private val routineRepository: RoutineRepository
) : MemoryAssistantEngine {

    override suspend fun answerQuestion(
        question: String,
        languageCode: String
    ): AssistantMessage {
        val q = question.lowercase()
        val isTamil = languageCode == "ta"

        // 1. Medication / medicine intent
        if (q.containsAny("medicine", "medication", "pill", "tablet", "மாத்திரை", "மருந்து")) {
            val meds = medicationRepository.observeMedications().first()
            val nextMed = meds.firstOrNull { it.status == MedicationStatus.PENDING }
                ?: meds.firstOrNull { it.status == MedicationStatus.UPCOMING }
            return if (nextMed != null) {
                val answer = if (isTamil) {
                    "உங்கள் அடுத்த மாத்திரை: ${nextMed.name} (${nextMed.scheduledTime}). ${nextMed.instructions}."
                } else {
                    "Your next scheduled medication reminder is ${nextMed.name} at ${nextMed.scheduledTime}. ${nextMed.instructions}."
                }
                verifiedMessage(answer, relatedTitle = nextMed.name)
            } else {
                missingInfoMessage(isTamil)
            }
        }

        // 2. Schedule / routine intent
        if (q.containsAny("schedule", "routine", "today", "next", "walk", "அட்டவணை", "இன்று", "நடை")) {
            val routines = routineRepository.observeRoutines().first()
            val pending = routines.filter { !it.isCompleted }
            return if (pending.isNotEmpty()) {
                val summary = pending.take(3).joinToString("; ") { "${it.timeText} - ${it.title}" }
                val answer = if (isTamil) {
                    "இன்றைய மீதமுள்ள அட்டவணை: $summary."
                } else {
                    "Here is what is coming up on your schedule today: $summary."
                }
                verifiedMessage(answer, relatedTitle = "Today's Schedule")
            } else if (routines.isNotEmpty()) {
                val answer = if (isTamil) {
                    "இன்றைய அனைத்து அட்டவணை செயல்பாடுகளும் முடிந்துவிட்டன."
                } else {
                    "All of your saved routine items for today are marked completed."
                }
                verifiedMessage(answer)
            } else {
                missingInfoMessage(isTamil)
            }
        }

        // 3. Family member intent (caregiver-approved only)
        val approvedFamily = familyRepository.observeApprovedFamilyMembers().first()
        val matchedMember = approvedFamily.firstOrNull { member ->
            q.contains(member.name.lowercase()) ||
                q.contains(member.relationship.lowercase()) ||
                (isTamil && q.containsAny("மகள்", "மகன்", "மனைவி", "பேரன்") &&
                    matchesTamilRelation(q, member.relationship))
        }
        if (matchedMember != null) {
            val answer = if (isTamil) {
                "${matchedMember.name} (${matchedMember.relationship}): ${matchedMember.description}"
            } else {
                matchedMember.description
            }
            return verifiedMessage(
                text = answer,
                photoUri = matchedMember.photoUri,
                relatedTitle = "${matchedMember.name} • ${matchedMember.relationship}"
            )
        }

        if (q.containsAny("family", "who", "show my family", "குடும்பம்", "யார்")) {
            return if (approvedFamily.isNotEmpty()) {
                val names = approvedFamily.joinToString(", ") { "${it.name} (${it.relationship})" }
                val answer = if (isTamil) {
                    "உங்கள் சரிபார்க்கப்பட்ட குடும்ப உறுப்பினர்கள்: $names."
                } else {
                    "Here are your caregiver-approved family members: $names."
                }
                verifiedMessage(answer, relatedTitle = "Family Memory Book")
            } else {
                missingInfoMessage(isTamil)
            }
        }

        // 4. Verified personal memories search
        val approvedMemories = memoryRepository.observeApprovedMemories().first()
        val matchedMemory = approvedMemories.firstOrNull { memory ->
            val words = q.split(Regex("\\s+")).filter { it.length > 3 }
            words.any { word ->
                memory.title.lowercase().contains(word) ||
                    memory.description.lowercase().contains(word) ||
                    memory.tags.any { it.lowercase().contains(word) }
            }
        }
        if (matchedMemory != null) {
            val answer = if (isTamil) {
                "${matchedMemory.title} (${matchedMemory.dateLabel}): ${matchedMemory.description}"
            } else {
                "From your memory journal (${matchedMemory.dateLabel}) — ${matchedMemory.title}: ${matchedMemory.description}"
            }
            return verifiedMessage(
                text = answer,
                photoUri = matchedMemory.photoUri,
                relatedTitle = matchedMemory.title
            )
        }

        // Default safe fallback: NEVER hallucinate!
        return missingInfoMessage(isTamil)
    }

    private fun verifiedMessage(
        text: String,
        photoUri: String? = null,
        relatedTitle: String? = null
    ) = AssistantMessage(
        id = UUID.randomUUID().toString(),
        text = text,
        isFromUser = false,
        isVerified = true,
        relatedPhotoUri = photoUri,
        relatedTitle = relatedTitle
    )

    private fun missingInfoMessage(isTamil: Boolean) = AssistantMessage(
        id = UUID.randomUUID().toString(),
        text = if (isTamil) {
            "இதைப் பற்றிய சரிபார்க்கப்பட்ட தகவல் இன்னும் சேர்க்கப்படவில்லை. உங்கள் பராமரிப்பாளரிடம் நினைவுப் புத்தகத்தில் சேர்க்கக் கேளுங்கள்."
        } else {
            "I don't have verified information about that yet. Please ask your caregiver to add it to your memory book."
        },
        isFromUser = false,
        isVerified = false
    )

    private fun String.containsAny(vararg keywords: String): Boolean =
        keywords.any { this.contains(it, ignoreCase = true) }

    private fun matchesTamilRelation(query: String, relationship: String): Boolean {
        val rel = relationship.lowercase()
        return (query.contains("மகள்") && rel.contains("daughter")) ||
            (query.contains("மகன்") && rel.contains("son")) ||
            (query.contains("மனைவி") && rel.contains("wife")) ||
            (query.contains("பேரன்") && rel.contains("grandson"))
    }
}
