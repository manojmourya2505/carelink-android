package com.inouiw.carelink.data

import com.inouiw.carelink.data.local.AppointmentEntity
import com.inouiw.carelink.data.local.CareLinkDatabase
import com.inouiw.carelink.data.local.MedicationEntity
import com.inouiw.carelink.data.local.PatientEntity
import com.inouiw.carelink.data.local.PrescriptionOrderEntity
import com.inouiw.carelink.data.local.UserEntity
import com.inouiw.carelink.data.security.PasswordHasher
import com.inouiw.carelink.data.seed.PatientSeed
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.time.LocalDateTime

sealed interface LoginResult {
    data class Success(val biometricEnabled: Boolean) : LoginResult
    data object InvalidCredentials : LoginResult
}

/** What the login screen needs. An interface so tests can swap in a fake. */
interface AuthDataSource {
    suspend fun login(email: String, password: String): LoginResult
    suspend fun biometricUser(): UserEntity?
    fun startBiometricSession(user: UserEntity)
}

/** What the prescription flow needs. */
interface PrescriptionDataSource {
    fun repeatMedications(): Flow<List<MedicationEntity>>
    fun patient(): Flow<PatientEntity?>
    suspend fun requestRepeatPrescription(medicationIds: List<Long>, pharmacy: String): Long
}

/** Single source of truth for the app. Screens read Flows from Room and never touch the DAO directly. */
@OptIn(ExperimentalCoroutinesApi::class)
class CareLinkRepository(
    private val db: CareLinkDatabase,
    private val io: CoroutineDispatcher = Dispatchers.IO,
    private val cpu: CoroutineDispatcher = Dispatchers.Default,
) : AuthDataSource, PrescriptionDataSource {
    private val dao = db.dao()
    private val seedLock = Mutex()
    @Volatile private var seeded = false

    private val _session = MutableStateFlow<UserEntity?>(null)
    val session: StateFlow<UserEntity?> = _session.asStateFlow()

    suspend fun ensureSeeded() {
        if (seeded) return
        seedLock.withLock {
            if (!seeded) {
                withContext(cpu) { PatientSeed.seedIfEmpty(db) }
                seeded = true
            }
        }
    }

    // ---- Auth
    override suspend fun login(email: String, password: String): LoginResult {
        ensureSeeded()
        val user = withContext(io) { dao.findUser(email.trim().lowercase()) }
            ?: return LoginResult.InvalidCredentials
        val ok = withContext(cpu) { PasswordHasher.verify(password, user.passwordSalt, user.passwordHash) }
        if (!ok) return LoginResult.InvalidCredentials
        _session.value = user
        return LoginResult.Success(user.biometricEnabled)
    }

    /** User who turned on biometric unlock on this phone, if any. */
    override suspend fun biometricUser(): UserEntity? {
        ensureSeeded()
        return withContext(io) { dao.findBiometricUser() }
    }

    /** Called only after BiometricPrompt succeeds. */
    override fun startBiometricSession(user: UserEntity) {
        _session.value = user
    }

    suspend fun setBiometricEnabled(enabled: Boolean) {
        val user = _session.value ?: return
        withContext(io) { dao.setBiometricEnabled(user.email, enabled) }
        _session.value = user.copy(biometricEnabled = enabled)
    }

    fun logout() {
        _session.value = null
    }

    // ---- Reads (follow the logged-in patient)
    private fun <T> forPatient(block: (Long) -> Flow<T>, empty: T): Flow<T> =
        session.flatMapLatest { user -> if (user == null) flowOf(empty) else block(user.patientId) }

    override fun patient(): Flow<PatientEntity?> = forPatient({ dao.observePatient(it) }, null)
    fun appointments(): Flow<List<AppointmentEntity>> = forPatient({ dao.observeAppointments(it) }, emptyList())
    fun appointment(id: Long): Flow<AppointmentEntity?> = dao.observeAppointment(id)
    override fun repeatMedications(): Flow<List<MedicationEntity>> = forPatient({ dao.observeRepeatMedications(it) }, emptyList())
    fun unreadMessages(): Flow<Int> = forPatient({ dao.observeUnreadCount(it) }, 0)
    fun currentUser(): Flow<UserEntity?> = session

    // ---- Writes
    suspend fun cancelAppointment(id: Long) = withContext(io) {
        dao.updateAppointmentStatus(id, "CANCELLED")
    }

    override suspend fun requestRepeatPrescription(medicationIds: List<Long>, pharmacy: String): Long {
        val user = _session.value ?: error("Not logged in")
        return withContext(io) {
            dao.insertOrder(
                PrescriptionOrderEntity(
                    patientId = user.patientId,
                    medicationIds = medicationIds.joinToString(","),
                    pharmacy = pharmacy,
                    status = "REQUESTED",
                    requestedAt = LocalDateTime.now().withNano(0).toString()
                )
            )
        }
    }
}
