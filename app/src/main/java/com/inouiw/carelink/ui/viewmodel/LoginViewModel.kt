package com.inouiw.carelink.ui.viewmodel

// What it does: the login logic. Checks the email and password, asks the repository to log in,
// and decides where the user goes next (biometric setup or Home).

import androidx.lifecycle.viewModelScope
import com.inouiw.carelink.data.AuthDataSource
import com.inouiw.carelink.data.LoginResult
import com.inouiw.carelink.data.local.UserEntity
import com.inouiw.carelink.ui.mvi.MviViewModel
import com.inouiw.carelink.ui.mvi.UiEffect
import com.inouiw.carelink.ui.mvi.UiIntent
import com.inouiw.carelink.ui.mvi.UiState
import kotlinx.coroutines.launch

// Everything the login screen shows: typed text, loading, any error,
// and the user who has fingerprint unlock on this phone (if any).
data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val biometricUserEmail: String? = null,   // shows "Unlock with fingerprint" when set
) : UiState

// Actions on the login screen: typing, pressing Continue, and the fingerprint result.
sealed interface LoginIntent : UiIntent {
    data class EmailChanged(val value: String) : LoginIntent
    data class PasswordChanged(val value: String) : LoginIntent
    data object Submit : LoginIntent
    /** BiometricPrompt reported success. */
    data object BiometricSucceeded : LoginIntent
    data class BiometricFailed(val message: String) : LoginIntent
}

// One-time results: go to biometric setup, or go to Home.
sealed interface LoginEffect : UiEffect {
    data object GoToBiometricSetup : LoginEffect
    data object GoToHome : LoginEffect
}

// Login logic for the login screen.
class LoginViewModel(private val repository: AuthDataSource) :
    MviViewModel<LoginUiState, LoginIntent, LoginEffect>(LoginUiState()) {

    // Remembers the user who turned on fingerprint unlock on this phone.
    private var biometricUser: UserEntity? = null

    init {
        viewModelScope.launch {
            biometricUser = repository.biometricUser()
            reduce { copy(biometricUserEmail = biometricUser?.email) }
        }
    }

    override fun handle(intent: LoginIntent) {
        when (intent) {
            is LoginIntent.EmailChanged -> reduce { copy(email = intent.value, error = null) }
            is LoginIntent.PasswordChanged -> reduce { copy(password = intent.value, error = null) }
            LoginIntent.Submit -> submit()
            LoginIntent.BiometricSucceeded -> biometricSucceeded()
            is LoginIntent.BiometricFailed -> reduce { copy(error = intent.message) }
        }
    }

    // Checks the form first. If it's invalid, shows an error and does not call the repository.
    // If it's valid, logs in. A correct login goes to biometric setup,
    // or straight to Home if fingerprint is already on.
    private fun submit() {
        val s = currentState
        val validationError = when {
            s.email.isBlank() -> "Enter your email address"
            !s.email.contains('@') -> "Enter an email address in the correct format, like name@example.com"
            s.password.isBlank() -> "Enter your password"
            else -> null
        }
        if (validationError != null) {
            reduce { copy(error = validationError) }
            return
        }
        reduce { copy(isLoading = true, error = null) }
        viewModelScope.launch {
            when (val result = repository.login(s.email, s.password)) {
                is LoginResult.Success -> {
                    reduce { copy(isLoading = false, password = "") }
                    sendEffect(
                        if (result.biometricEnabled) LoginEffect.GoToHome else LoginEffect.GoToBiometricSetup
                    )
                }
                LoginResult.InvalidCredentials ->
                    reduce { copy(isLoading = false, error = "Email or password is not correct") }
            }
        }
    }

    // The fingerprint worked: start the session for the saved user and go to Home.
    private fun biometricSucceeded() {
        val user = biometricUser ?: return
        repository.startBiometricSession(user)
        sendEffect(LoginEffect.GoToHome)
    }
}
