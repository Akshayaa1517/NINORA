package com.example.ninora

import com.example.ninora.data.sync.BackupJsonCodec
import com.example.ninora.domain.model.BackupEmergencyContact
import com.example.ninora.domain.model.BackupFamilyMember
import com.example.ninora.domain.model.BackupMedication
import com.example.ninora.domain.model.BackupMemory
import com.example.ninora.domain.model.BackupPayload
import com.example.ninora.domain.model.BackupRoutine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Phase5BackupAndSyncTest {

    @Test
    fun `backup json codec round-trips payload cleanly`() {
        val original = BackupPayload(
            schemaVersion = 1,
            exportedAtMillis = 1791763200000L,
            isDemoDataIncluded = true,
            familyMembers = listOf(
                BackupFamilyMember("f1", "Ananya", "Daughter", "Visits Sunday", "+919840123456", "Chennai", true)
            ),
            memories = listOf(
                BackupMemory("m1", "Birthday", "Fun cake", "Sep 8, 2026", 1788825600000L, "BIRTHDAYS", "Family,Cake", true)
            ),
            medications = listOf(
                BackupMedication("med1", "Morning Vitamin", "1 tablet", "08:00 AM", "After breakfast", "Sample note", "UPCOMING", null)
            ),
            routines = listOf(
                BackupRoutine("r1", "09:30 AM", "Garden Walk", "Gentle walk", "Morning", false)
            ),
            emergencyContacts = listOf(
                BackupEmergencyContact("e1", "Ananya", "Daughter", "+919840123456", true)
            )
        )

        val encoded = BackupJsonCodec.encode(original)
        assertTrue(encoded.contains("Ananya"))
        assertTrue(encoded.contains("Morning Vitamin"))

        val decoded = BackupJsonCodec.decode(encoded)
        assertEquals(original, decoded)
    }
}
