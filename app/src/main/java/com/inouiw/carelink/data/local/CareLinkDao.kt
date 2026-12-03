package com.inouiw.carelink.data.local

// What it does: lists every database query the app uses.
// Room writes the code behind these queries at build time (that's what KSP does).

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

// Database queries. A 'suspend' function runs in the background.
// A 'Flow' function keeps the screen updated whenever the data changes.
@Dao
interface CareLinkDao {

    // ---- Seed / setup
    @Query("SELECT COUNT(*) FROM patients")
    suspend fun patientCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertPatient(patient: PatientEntity)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertUser(user: UserEntity)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertAppointments(items: List<AppointmentEntity>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertMedications(items: List<MedicationEntity>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertAllergies(items: List<AllergyEntity>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertImmunisations(items: List<ImmunisationEntity>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertTestResults(items: List<TestResultEntity>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertMessages(items: List<MessageEntity>)

    // Finds one user by email. Used at login.
    // ---- Users
    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun findUser(email: String): UserEntity?

    // Finds the user who turned on fingerprint unlock.
    @Query("SELECT * FROM users WHERE biometricEnabled = 1 LIMIT 1")
    suspend fun findBiometricUser(): UserEntity?

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    fun observeUser(email: String): Flow<UserEntity?>

    @Query("UPDATE users SET biometricEnabled = :enabled WHERE email = :email")
    suspend fun setBiometricEnabled(email: String, enabled: Boolean)

    // ---- Patient
    @Query("SELECT * FROM patients WHERE id = :patientId")
    fun observePatient(patientId: Long): Flow<PatientEntity?>

    // Appointments for this patient, earliest first.
    // ---- Appointments
    @Query("SELECT * FROM appointments WHERE patientId = :patientId ORDER BY startsAt ASC")
    fun observeAppointments(patientId: Long): Flow<List<AppointmentEntity>>

    @Query("SELECT * FROM appointments WHERE id = :id")
    fun observeAppointment(id: Long): Flow<AppointmentEntity?>

    // Changes an appointment's status, e.g. to CANCELLED.
    @Query("UPDATE appointments SET status = :status WHERE id = :id")
    suspend fun updateAppointmentStatus(id: Long, status: String)

    // ---- Medicines & orders
    @Query("SELECT * FROM medications WHERE patientId = :patientId AND isRepeat = 1 ORDER BY name")
    fun observeRepeatMedications(patientId: Long): Flow<List<MedicationEntity>>

    // Saves a new prescription order and returns its ID.
    @Insert
    suspend fun insertOrder(order: PrescriptionOrderEntity): Long

    // Counts unread messages, for the Home banner.
    // ---- Messages
    @Query("SELECT COUNT(*) FROM messages WHERE patientId = :patientId AND isRead = 0")
    fun observeUnreadCount(patientId: Long): Flow<Int>
}
