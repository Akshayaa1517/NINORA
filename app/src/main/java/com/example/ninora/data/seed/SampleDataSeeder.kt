package com.example.ninora.data.seed

import com.example.ninora.data.local.dao.ActivityDao
import com.example.ninora.data.local.dao.EmergencyContactDao
import com.example.ninora.data.local.dao.FamilyMemberDao
import com.example.ninora.data.local.dao.MedicationDao
import com.example.ninora.data.local.dao.MemoryDao
import com.example.ninora.data.local.dao.NotificationDao
import com.example.ninora.data.local.dao.RoutineDao
import com.example.ninora.data.local.entity.ActivityEntity
import com.example.ninora.data.local.entity.EmergencyContactEntity
import com.example.ninora.data.local.entity.FamilyMemberEntity
import com.example.ninora.data.local.entity.MedicationEntity
import com.example.ninora.data.local.entity.MemoryEntity
import com.example.ninora.data.local.entity.NotificationEntity
import com.example.ninora.data.local.entity.RoutineEntity
import com.example.ninora.domain.model.MedicationStatus
import com.example.ninora.domain.model.MemoryCategory
import com.example.ninora.domain.model.NotificationCategory
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Clearly separated demonstration data for local preview & offline-first testing.
 * Real user records stored in Room/Firebase remain isolated from these sample rows.
 */
@Singleton
class SampleDataSeeder @Inject constructor(
    private val familyMemberDao: FamilyMemberDao,
    private val memoryDao: MemoryDao,
    private val medicationDao: MedicationDao,
    private val routineDao: RoutineDao,
    private val emergencyContactDao: EmergencyContactDao,
    private val activityDao: ActivityDao,
    private val notificationDao: NotificationDao
) {
    suspend fun seedIfEmpty() {
        if (familyMemberDao.count() == 0) {
            familyMemberDao.upsertAll(demoFamilyMembers)
        }
        if (memoryDao.count() == 0) {
            memoryDao.upsertAll(demoMemories)
        }
        if (medicationDao.count() == 0) {
            medicationDao.upsertAll(demoMedications)
        }
        if (routineDao.count() == 0) {
            routineDao.upsertAll(demoRoutines)
        }
        if (emergencyContactDao.count() == 0) {
            emergencyContactDao.upsertAll(demoEmergencyContacts)
        }
        if (activityDao.count() == 0) {
            activityDao.upsertAll(demoActivities)
        }
        if (notificationDao.count() == 0) {
            notificationDao.insertAll(demoNotifications)
        }
    }

    private val demoFamilyMembers = listOf(
        FamilyMemberEntity(
            id = "fam_demo_1",
            name = "Ananya",
            relationship = "Daughter",
            description = "Ananya is your daughter. She is an engineer living in Chennai and visits every Sunday with your grandson Aarav.",
            phoneNumber = "+919840123456",
            location = "Chennai, India",
            photoUri = null,
            isCaregiverApproved = true
        ),
        FamilyMemberEntity(
            id = "fam_demo_2",
            name = "Sita",
            relationship = "Wife",
            description = "Sita is your wife of 45 years. She loves gardening and preparing morning filter coffee with you.",
            phoneNumber = "+919840111222",
            location = "Chennai, India",
            photoUri = null,
            isCaregiverApproved = true
        ),
        FamilyMemberEntity(
            id = "fam_demo_3",
            name = "Aarav",
            relationship = "Grandson",
            description = "Aarav is your 8-year-old grandson. He loves playing toy trains with you on weekends.",
            phoneNumber = "",
            location = "Chennai, India",
            photoUri = null,
            isCaregiverApproved = true
        ),
        FamilyMemberEntity(
            id = "fam_demo_4",
            name = "Vikram",
            relationship = "Son",
            description = "Vikram is your son who lives in Bengaluru. He calls every evening at 7:00 PM.",
            phoneNumber = "+919840333444",
            location = "Bengaluru, India",
            photoUri = null,
            isCaregiverApproved = true
        )
    )

    private val demoMemories = listOf(
        MemoryEntity(
            id = "mem_demo_1",
            title = "Playing Trains with Aarav",
            description = "A joyful Sunday afternoon building the wooden train track together in the living room while Ananya shared tea.",
            dateLabel = "Oct 12, 2026",
            timestampMillis = 1791763200000L,
            category = MemoryCategory.FAMILY_EVENTS.name,
            tagsCsv = "Grandson,Aarav,Home",
            photoUri = null,
            audioUri = "demo://audio_trains",
            isCaregiverApproved = true
        ),
        MemoryEntity(
            id = "mem_demo_2",
            title = "My 72nd Birthday Celebration",
            description = "Celebrated with cake, flowers, and laughter alongside Sita, Ananya, Vikram, and Aarav.",
            dateLabel = "Sep 8, 2026",
            timestampMillis = 1788825600000L,
            category = MemoryCategory.BIRTHDAYS.name,
            tagsCsv = "Birthday,Family,Celebration",
            photoUri = null,
            audioUri = "demo://audio_birthday",
            isCaregiverApproved = true
        ),
        MemoryEntity(
            id = "mem_demo_3",
            title = "Morning Walk in Semmozhi Poonga",
            description = "A peaceful morning stroll through the green garden paths with Sita followed by fresh filter coffee.",
            dateLabel = "Aug 21, 2026",
            timestampMillis = 1787270400000L,
            category = MemoryCategory.MY_LIFE.name,
            tagsCsv = "Garden,Walk,Nature",
            photoUri = null,
            audioUri = "demo://audio_walk",
            isCaregiverApproved = true
        )
    )

    private val demoMedications = listOf(
        MedicationEntity(
            id = "med_demo_1",
            name = "Morning Tablet",
            dosage = "Demo: 75 mg • 1 tablet",
            scheduledTime = "08:00 AM",
            instructions = "Take after breakfast with water",
            caregiverNote = "Sample caregiver note: confirm with your family or doctor for real prescriptions.",
            status = MedicationStatus.COMPLETED.name,
            lastTakenAtLabel = "08:12 AM"
        ),
        MedicationEntity(
            id = "med_demo_2",
            name = "Lunch Medicine",
            dosage = "Demo: 500 mg • 1 tablet",
            scheduledTime = "01:30 PM",
            instructions = "Take with or after lunch",
            caregiverNote = "Sample reminder only. Missing a tap does not confirm a missed dose.",
            status = MedicationStatus.PENDING.name,
            lastTakenAtLabel = null
        ),
        MedicationEntity(
            id = "med_demo_3",
            name = "Evening Capsule",
            dosage = "Demo: 20 mg • 1 capsule",
            scheduledTime = "08:30 PM",
            instructions = "Take after dinner",
            caregiverNote = "Caregiver can update the schedule in Phase 4.",
            status = MedicationStatus.UPCOMING.name,
            lastTakenAtLabel = null
        )
    )

    private val demoRoutines = listOf(
        RoutineEntity(
            id = "rt_demo_1",
            timeText = "07:00 AM",
            title = "Wake Up & Drink Water",
            description = "Start the day refreshed with a glass of warm water.",
            period = "Morning",
            isCompleted = true
        ),
        RoutineEntity(
            id = "rt_demo_2",
            timeText = "09:30 AM",
            title = "Walk in the Garden",
            description = "Gentle 20-minute morning walk.",
            period = "Morning",
            isCompleted = false
        ),
        RoutineEntity(
            id = "rt_demo_3",
            timeText = "01:00 PM",
            title = "Lunch with Family",
            description = "Afternoon meal and rest.",
            period = "Afternoon",
            isCompleted = false
        ),
        RoutineEntity(
            id = "rt_demo_4",
            timeText = "05:00 PM",
            title = "Brain Game Session",
            description = "Relaxing picture matching activity.",
            period = "Evening",
            isCompleted = false
        )
    )

    private val demoEmergencyContacts = listOf(
        EmergencyContactEntity(
            id = "em_demo_1",
            name = "Ananya",
            relationship = "Daughter (Primary Caregiver)",
            phoneNumber = "+919840123456",
            isPrimary = true
        ),
        EmergencyContactEntity(
            id = "em_demo_2",
            name = "Vikram",
            relationship = "Son",
            phoneNumber = "+919840333444",
            isPrimary = false
        )
    )

    private val demoActivities = listOf(
        ActivityEntity(
            id = "act_demo_1",
            title = "Picture Matching (Family Faces)",
            description = "Match gentle caregiver-added memory cards at your own relaxed pace.",
            category = "Visual Matching",
            difficulty = "Easy",
            encouragement = "Great way to enjoy familiar photos without any timer.",
            interestTag = "Family",
            isTopRecommendation = true
        ),
        ActivityEntity(
            id = "act_demo_2",
            title = "Object Categorization: Fruits & Kitchen",
            description = "Sort colorful everyday items into two simple baskets.",
            category = "Sorting",
            difficulty = "Easy",
            encouragement = "Take your time and use hints whenever you like.",
            interestTag = "Kitchen",
            isTopRecommendation = false
        ),
        ActivityEntity(
            id = "act_demo_3",
            title = "Daily Routine Ordering",
            description = "Arrange calm morning-to-evening steps in a comfortable sequence.",
            category = "Ordering",
            difficulty = "Gentle",
            encouragement = "Helpful practice for familiar everyday sequences.",
            interestTag = "Routine",
            isTopRecommendation = false
        )
    )

    private val demoNotifications = listOf(
        NotificationEntity(
            id = "ntf_demo_1",
            title = "Morning Tablet Reminder",
            message = "Sample reminder: 08:00 AM — take after breakfast with water.",
            category = NotificationCategory.MEDICATION.name,
            timestampMillis = 1791766800000L,
            isRead = true,
            actionRoute = "medication_notification"
        ),
        NotificationEntity(
            id = "ntf_demo_2",
            title = "Gentle Garden Walk",
            message = "09:30 AM routine activity is ready whenever you feel comfortable.",
            category = NotificationCategory.ROUTINE.name,
            timestampMillis = 1791770400000L,
            isRead = false,
            actionRoute = "routine_notification"
        ),
        NotificationEntity(
            id = "ntf_demo_3",
            title = "Caregiver Update",
            message = "Ananya approved 4 family profiles in the Family Memory Book.",
            category = NotificationCategory.CAREGIVER.name,
            timestampMillis = 1791774000000L,
            isRead = false,
            actionRoute = "caregiver_log"
        )
    )
}
