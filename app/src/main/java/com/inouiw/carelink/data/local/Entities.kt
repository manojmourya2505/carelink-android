package com.inouiw.carelink.data.local

// What it does: defines each database table as a Kotlin class.
// Each class with @Entity becomes one table, and each property becomes one column.

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

// The patients table: name, NHS number, GP, pharmacy.
@Entity(tableName = "patients")
data class PatientEntity(
    @PrimaryKey val id: Long,
    val fullName: String,
    val preferredName: String,
    val nhsNumber: String,
    val dateOfBirth: String,      // ISO date, e.g. 1995-06-14
    val sex: String,
    val phone: String,
    val address: String,
    val gpPractice: String,
    val gpPracticeAddress: String,
    val nominatedPharmacy: String,
)

/** Login account. Password is never stored, only a salted PBKDF2 hash. */
@Entity(
    tableName = "users",
    foreignKeys = [ForeignKey(entity = PatientEntity::class, parentColumns = ["id"], childColumns = ["patientId"])],
    indices = [Index("patientId")]
)
// The login table. The password is never stored: only a PBKDF2 hash and the salt
// (random text mixed in before hashing).
data class UserEntity(
    @PrimaryKey val email: String,
    val patientId: Long,
    val passwordHash: String,
    val passwordSalt: String,
    val biometricEnabled: Boolean,
)

// The appointments table. Times are stored as text so they are easy to read and sort.
@Entity(tableName = "appointments", indices = [Index("patientId")])
data class AppointmentEntity(
    @PrimaryKey val id: Long,
    val patientId: Long,
    val title: String,
    val clinician: String,
    val location: String,
    val locationAddress: String,
    val startsAt: String,         // ISO local date-time, e.g. 2026-12-08T10:30
    val durationMinutes: Int,
    val type: String,             // IN_PERSON | PHONE | VIDEO
    val status: String,           // BOOKED | CANCELLED | ATTENDED
    val notes: String,
)

// Medicines. isRepeat decides whether it appears in repeat prescriptions.
@Entity(tableName = "medications", indices = [Index("patientId")])
data class MedicationEntity(
    @PrimaryKey val id: Long,
    val patientId: Long,
    val name: String,
    val instructions: String,
    val quantity: String,
    val isRepeat: Boolean,
    val lastIssued: String,       // ISO date
)

// Orders the patient sent. The ID goes up by one each time and is used as the reference.
@Entity(tableName = "prescription_orders", indices = [Index("patientId")])
data class PrescriptionOrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val patientId: Long,
    val medicationIds: String,    // comma separated ids
    val pharmacy: String,
    val status: String,           // REQUESTED | APPROVED | READY
    val requestedAt: String,      // ISO date-time
)

@Entity(tableName = "allergies", indices = [Index("patientId")])
data class AllergyEntity(
    @PrimaryKey val id: Long,
    val patientId: Long,
    val substance: String,
    val reaction: String,
    val recorded: String,
)

@Entity(tableName = "immunisations", indices = [Index("patientId")])
data class ImmunisationEntity(
    @PrimaryKey val id: Long,
    val patientId: Long,
    val vaccine: String,
    val givenOn: String,
)

// Blood test results. 'flag' is NORMAL, HIGH or LOW, used for the colours.
@Entity(tableName = "test_results", indices = [Index("patientId")])
data class TestResultEntity(
    @PrimaryKey val id: Long,
    val patientId: Long,
    val panel: String,
    val name: String,
    val value: String,
    val unit: String,
    val referenceRange: String,
    val flag: String,             // NORMAL | HIGH | LOW
    val takenOn: String,
)

// Messages from the GP or hospital. isRead decides the unread badge.
@Entity(tableName = "messages", indices = [Index("patientId")])
data class MessageEntity(
    @PrimaryKey val id: Long,
    val patientId: Long,
    val sender: String,
    val subject: String,
    val body: String,
    val receivedAt: String,
    val isRead: Boolean,
)
