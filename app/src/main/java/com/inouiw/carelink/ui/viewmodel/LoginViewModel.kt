package com.inouiw.carelink.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.inouiw.carelink.data.AuthDataSource
import com.inouiw.carelink.data.LoginResult
import com.inouiw.carelink.data.local.UserEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val biometricUserEmail: String? = null,   // shows "Unlock with fingerprint" when set
)

sealed interface LoginEvent {
    data object GoToBiometricSetup : LoginEvent
    data object GoToHome : LoginEvent
}

class LoginViewModel(private val repository: AuthDataSource) : ViewModel() {

    private val _state = MutableStateFlow(LoginUiState())
    val state: StateFlow<LoginUiState> = _state.asStateFlow()

    private val _events = MutableStateFlow<LoginEvent?>(null)
    val events: StateFlow<LoginEvent?> = _events.asStateFlow()

    private var biometricUser: UserEntity? = null

    init {
        refreshBiometricUser()
    }

    fun refreshBiometricUser() {
        viewModelScope.launch {
            biometricUser = repository.biometricUser()
            _state.update { it.copy(biometricUserEmail = biometricUser?.email) }
        }
    }

    fun onEmailChange(value: String) = _state.update { it.copy(email = value, error = null) }
    fun onPasswordChange(value: String) = _state.update { it.copy(password = value, error = null) }

    fun submit() {
        val s = _state.value
        when {
            s.email.isBlank() -> return _state.update { it.copy(error = "Enter your email address") }
            !s.email.contains('@') -> return _state.update { it.copy(error = "Enter an email address in the correct format, like name@example.com") }
            s.password.isBlank() -> return _state.update { it.copy(error = "Enter your password") }
        }
        _state.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            when (val result = repository.login(s.email, s.password)) {
                is LoginResult.Success -> {
                    _state.update { it.copy(isLoading = false, password = "") }
                    _events.value = if (result.biometricEnabled) LoginEvent.GoToHome else LoginEvent.GoToBiometricSetup
                }
                LoginResult.InvalidCredentials ->
                    _state.update { it.copy(isLoading = false, error = "Email or password is not correct") }
            }
        }
    }

    /** Call after BiometricPrompt reports success. */
    fun onBiometricSuccess() {
        val user = biometricUser ?: return
        repository.startBiometricSession(user)
        _events.value = LoginEvent.GoToHome
    }

    fun onBiometricError(message: String) = _state.update { it.copy(error = message) }

    fun eventHandled() {
        _events.value = null
    }
}
