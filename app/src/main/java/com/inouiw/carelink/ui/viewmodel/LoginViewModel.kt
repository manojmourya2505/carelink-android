package com.inouiw.carelink.ui.viewmodel

// What it does: the login logic. Checks the form, logs in, and decides where the user goes next.

import androidx.lifecycle.viewModelScope
import com.inouiw.carelink.data.AuthDataSource
import com.inouiw.carelink.data.LoginResult
import com.inouiw.carelink.data.local.UserEntity
import com.inouiw.carelink.ui.mvi.MviViewModel
import com.inouiw.carelink.ui.mvi.UiEffect
import com.inouiw.carelink.ui.mvi.UiIntent
import com.inouiw.carelink.ui.mvi.UiState
import kotlinx.coroutines.launch

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val biometricUserEmail: String? = null,
) : UiState

sealed interface LoginIntent : UiIntent {
    data class EmailChanged(val value: String) : LoginIntent
    data class PasswordChanged(val value: String) : LoginIntent
    data object Submit : LoginIntent
    /** BiometricPrompt reported success. */
    data object BiometricSucceeded : LoginIntent
    data class BiometricFailed(val message: String) : LoginIntent
}

sealed interface LoginEffect : UiEffect {
    data object GoToBiometricSetup : LoginEffect
    data object GoToHome : LoginEffect
}

class LoginViewModel(private val repository: AuthDataSource) :
    MviViewModel<LoginUiState, LoginIntent, LoginEffect>(LoginUiState()) {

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

    private fun biometricSucceeded() {
        val user = biometricUser ?: return
        repository.startBiometricSession(user)
        sendEffect(LoginEffect.GoToHome)
    }
}
