package com.inouiw.carelink.ui.viewmodel

// What it does: the profile page. Shows the patient's details, the fingerprint switch, and log out.

import androidx.lifecycle.viewModelScope
import com.inouiw.carelink.data.CareLinkRepository
import com.inouiw.carelink.ui.mvi.MviViewModel
import com.inouiw.carelink.ui.mvi.UiEffect
import com.inouiw.carelink.ui.mvi.UiIntent
import com.inouiw.carelink.ui.mvi.UiState
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

// What the profile shows: name, initials, NHS number, date of birth, practice,
// email, and the fingerprint switch.
data class ProfileUiState(
    val fullName: String = "",
    val initials: String = "",
    val nhsNumber: String = "",
    val dateOfBirth: String = "",
    val practice: String = "",
    val email: String = "",
    val biometricEnabled: Boolean = false,
) : UiState

// Actions: change the fingerprint switch, or log out.
sealed interface ProfileIntent : UiIntent {
    /** Biometric switch changed. Turning it on is confirmed by a prompt in the UI first. */
    data class SetBiometric(val enabled: Boolean) : ProfileIntent
    data object Logout : ProfileIntent
}

// One-time result: the user logged out.
sealed interface ProfileEffect : UiEffect {
    data object LoggedOut : ProfileEffect
}

// Shows the profile, saves the fingerprint setting, and logs out.
class ProfileViewModel(private val repository: CareLinkRepository) :
    MviViewModel<ProfileUiState, ProfileIntent, ProfileEffect>(ProfileUiState()) {

    init {
        viewModelScope.launch {
            combine(repository.patient(), repository.currentUser()) { patient, user ->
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
            }.collect { loaded -> reduce { loaded } }
        }
    }

    override fun handle(intent: ProfileIntent) {
        when (intent) {
            is ProfileIntent.SetBiometric -> viewModelScope.launch {
                repository.setBiometricEnabled(intent.enabled)
            }
            ProfileIntent.Logout -> {
                repository.logout()
                sendEffect(ProfileEffect.LoggedOut)
            }
        }
    }
}
