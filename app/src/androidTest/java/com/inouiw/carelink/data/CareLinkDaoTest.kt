package com.inouiw.carelink.data

// What it does: tests the database queries on a real (in-memory) Room database. Runs on an emulator.

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.inouiw.carelink.data.local.CareLinkDao
import com.inouiw.carelink.data.local.CareLinkDatabase
import com.inouiw.carelink.data.local.PrescriptionOrderEntity
import com.inouiw.carelink.data.seed.PatientSeed
import com.inouiw.carelink.data.security.PasswordHasher
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

// Checks the database: seeding does not duplicate data, the password is hashed,
// appointments are sorted, cancelling and biometric settings are saved.
/** Room integration test: real SQLite, in memory, thrown away after each test. */
@RunWith(AndroidJUnit4::class)
class CareLinkDaoTest {

    private lateinit var db: CareLinkDatabase
    private lateinit var dao: CareLinkDao

    @Before
    fun setUp() = runTest {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            CareLinkDatabase::class.java
        ).build()
        dao = db.dao()
        PatientSeed.seedIfEmpty(db)
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun seedCreatesOnePatientAndTheDemoUser() = runTest {
        assertEquals(1, dao.patientCount())
        val user = dao.findUser(PatientSeed.DEMO_EMAIL)
        assertNotNull(user)
        assertFalse(user!!.biometricEnabled)
    }

    @Test
    fun seedingTwiceDoesNotDuplicateData() = runTest {
        PatientSeed.seedIfEmpty(db)

        assertEquals(1, dao.patientCount())
        assertEquals(5, dao.observeAppointments(PatientSeed.PATIENT_ID).first().size)
    }

    @Test
    fun storedPasswordIsHashedAndVerifies() = runTest {
        val user = dao.findUser(PatientSeed.DEMO_EMAIL)!!

        assertTrue(user.passwordHash != PatientSeed.DEMO_PASSWORD)
        assertTrue(PasswordHasher.verify(PatientSeed.DEMO_PASSWORD, user.passwordSalt, user.passwordHash))
    }

    @Test
    fun unknownEmailReturnsNoUser() = runTest {
        assertNull(dao.findUser("someone@example.com"))
    }

    @Test
    fun appointmentsAreOrderedByStartTime() = runTest {
        val starts = dao.observeAppointments(PatientSeed.PATIENT_ID).first().map { it.startsAt }

        assertEquals(starts.sorted(), starts)
    }

    @Test
    fun cancellingAnAppointmentUpdatesItsStatus() = runTest {
        dao.updateAppointmentStatus(1, "CANCELLED")

        assertEquals("CANCELLED", dao.observeAppointment(1).first()?.status)
    }

    @Test
    fun repeatMedicationsAreSortedByName() = runTest {
        val names = dao.observeRepeatMedications(PatientSeed.PATIENT_ID).first().map { it.name }

        assertEquals(4, names.size)
        assertEquals(names.sorted(), names)
    }

    @Test
    fun turningOnBiometricIsSavedAndFindable() = runTest {
        assertNull(dao.findBiometricUser())

        dao.setBiometricEnabled(PatientSeed.DEMO_EMAIL, true)

        assertEquals(PatientSeed.DEMO_EMAIL, dao.findBiometricUser()?.email)
    }

    @Test
    fun unreadMessageCountIsOne() = runTest {
        assertEquals(1, dao.observeUnreadCount(PatientSeed.PATIENT_ID).first())
    }

    @Test
    fun insertingAnOrderReturnsAGeneratedId() = runTest {
        val id = dao.insertOrder(
            PrescriptionOrderEntity(
                patientId = PatientSeed.PATIENT_ID,
                medicationIds = "1,3",
                pharmacy = "Boots Pharmacy, High Street, Maidstone",
                status = "REQUESTED",
                requestedAt = "2026-12-02T10:00"
            )
        )

        assertTrue(id > 0)
    }
}
