package com.example.ninora.data.mapper

import com.example.ninora.data.local.entity.ActivityEntity
import com.example.ninora.data.local.entity.EmergencyContactEntity
import com.example.ninora.data.local.entity.FamilyMemberEntity
import com.example.ninora.data.local.entity.MedicationEntity
import com.example.ninora.data.local.entity.MemoryEntity
import com.example.ninora.data.local.entity.PhotoEntity
import com.example.ninora.data.local.entity.RoutineEntity
import com.example.ninora.data.local.entity.UserEntity
import com.example.ninora.domain.model.ActivityRecommendation
import com.example.ninora.domain.model.EmergencyContact
import com.example.ninora.domain.model.FamilyMember
import com.example.ninora.domain.model.Medication
import com.example.ninora.domain.model.MedicationStatus
import com.example.ninora.domain.model.MemoryCategory
import com.example.ninora.domain.model.MemoryItem
import com.example.ninora.domain.model.PhotoRecord
import com.example.ninora.domain.model.RoutineItem
import com.example.ninora.domain.model.UserProfile
import com.example.ninora.domain.model.UserRole

fun UserEntity.toDomain(): UserProfile = UserProfile(
    id = id,
    displayName = displayName,
    emailOrPhone = emailOrPhone,
    role = runCatching { UserRole.valueOf(role) }.getOrDefault(UserRole.ELDERLY),
    preferredLanguage = preferredLanguage,
    age = age
)

fun FamilyMemberEntity.toDomain(): FamilyMember = FamilyMember(
    id = id,
    name = name,
    relationship = relationship,
    description = description,
    phoneNumber = phoneNumber,
    location = location,
    photoUri = photoUri,
    isCaregiverApproved = isCaregiverApproved
)

fun FamilyMember.toEntity(): FamilyMemberEntity = FamilyMemberEntity(
    id = id,
    name = name,
    relationship = relationship,
    description = description,
    phoneNumber = phoneNumber,
    location = location,
    photoUri = photoUri,
    isCaregiverApproved = isCaregiverApproved
)

fun MemoryEntity.toDomain(): MemoryItem = MemoryItem(
    id = id,
    title = title,
    description = description,
    dateLabel = dateLabel,
    timestampMillis = timestampMillis,
    category = runCatching { MemoryCategory.valueOf(category) }.getOrDefault(MemoryCategory.FAMILY_EVENTS),
    tags = tagsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() },
    photoUri = photoUri,
    audioUri = audioUri,
    isCaregiverApproved = isCaregiverApproved
)

fun MemoryItem.toEntity(): MemoryEntity = MemoryEntity(
    id = id,
    title = title,
    description = description,
    dateLabel = dateLabel,
    timestampMillis = timestampMillis,
    category = category.name,
    tagsCsv = tags.joinToString(","),
    photoUri = photoUri,
    audioUri = audioUri,
    isCaregiverApproved = isCaregiverApproved
)

fun MedicationEntity.toDomain(): Medication = Medication(
    id = id,
    name = name,
    dosage = dosage,
    scheduledTime = scheduledTime,
    instructions = instructions,
    caregiverNote = caregiverNote,
    status = runCatching { MedicationStatus.valueOf(status) }.getOrDefault(MedicationStatus.UPCOMING),
    lastTakenAtLabel = lastTakenAtLabel
)

fun Medication.toEntity(): MedicationEntity = MedicationEntity(
    id = id,
    name = name,
    dosage = dosage,
    scheduledTime = scheduledTime,
    instructions = instructions,
    caregiverNote = caregiverNote,
    status = status.name,
    lastTakenAtLabel = lastTakenAtLabel
)

fun RoutineEntity.toDomain(): RoutineItem = RoutineItem(
    id = id,
    timeText = timeText,
    title = title,
    description = description,
    period = period,
    isCompleted = isCompleted
)

fun RoutineItem.toEntity(): RoutineEntity = RoutineEntity(
    id = id,
    timeText = timeText,
    title = title,
    description = description,
    period = period,
    isCompleted = isCompleted
)

fun EmergencyContactEntity.toDomain(): EmergencyContact = EmergencyContact(
    id = id,
    name = name,
    relationship = relationship,
    phoneNumber = phoneNumber,
    isPrimary = isPrimary
)

fun PhotoEntity.toDomain(): PhotoRecord = PhotoRecord(
    id = id,
    uri = uri,
    title = title,
    sceneLabel = sceneLabel,
    detectedObjects = detectedObjectsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() },
    description = description,
    linkedMemoryId = linkedMemoryId,
    createdAtMillis = createdAtMillis,
    isCaregiverApproved = isCaregiverApproved
)

fun PhotoRecord.toEntity(): PhotoEntity = PhotoEntity(
    id = id,
    uri = uri,
    title = title,
    sceneLabel = sceneLabel,
    detectedObjectsCsv = detectedObjects.joinToString(","),
    description = description,
    linkedMemoryId = linkedMemoryId,
    createdAtMillis = createdAtMillis,
    isCaregiverApproved = isCaregiverApproved
)

fun ActivityEntity.toDomain(): ActivityRecommendation = ActivityRecommendation(
    id = id,
    title = title,
    description = description,
    category = category,
    difficulty = difficulty,
    encouragement = encouragement,
    interestTag = interestTag,
    isTopRecommendation = isTopRecommendation
)
