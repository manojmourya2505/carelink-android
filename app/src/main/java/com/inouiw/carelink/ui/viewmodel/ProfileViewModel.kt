package com.inouiw.carelink.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.inouiw.carelink.data.CareLinkRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

data class ProfileUiState(
    val fullName: String = "",
    val initials: String = "",
    val nhsNumber: String = "",
    val dateOfBirth: String = "",
    val practice: String = "",
    val email: String = "",
    val biometricEnabled: Boolean = false,
)

class ProfileViewModel(private val repository: CareLinkRepository) : ViewModel() {

    val state: StateFlow<ProfileUiState> = combine(repository.patient(), repository.currentUser()) { patient, user ->
        ProfileUiState(
            fullName = patient?.fullName.orEmpty(),
            initials = patient?.fullName.orEmpty().split(" ").filter { it.isNotBlank() }
                .let { parts -> listOfNotNull(parts.firstOrNull(), parts.lastOrNull()).joinToString("") { it.take(1) } },
            nhsNumber = patient?.nhsNumber.orEmpty(),
            dateOfBirth = patient?.dateOfBirth?.let {
                LocalDate.parse(it).format(DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.UK))
            }.orEmpty(),
            practice = patient?.gpPractice.orEmpty(),
            email = user?.email.orEmpty(),
            biometricEnabled = user?.biometricEnabled == true,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProfileUiState())

    fun setBiometric(enabled: Boolean) {
        viewModelScope.launch { repository.setBiometricEnabled(enabled) }
    }

    fun logout() = repository.logout()
}
