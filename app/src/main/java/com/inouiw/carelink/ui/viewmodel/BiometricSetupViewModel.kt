package com.inouiw.carelink.ui.viewmodel

// What it does: the 'Log in faster next time' step. Saves the fingerprint setting when the user agrees.

import androidx.lifecycle.viewModelScope
import com.inouiw.carelink.data.CareLinkRepository
import com.inouiw.carelink.ui.mvi.MviViewModel
import com.inouiw.carelink.ui.mvi.UiEffect
import com.inouiw.carelink.ui.mvi.UiIntent
import com.inouiw.carelink.ui.mvi.UiState
import kotlinx.coroutines.launch

// What the setup screen shows: only an error message if the prompt failed.
data class BiometricSetupUiState(
    val error: String? = null,
) : UiState

// Actions: confirm turning on fingerprint, the prompt failed, or 'Not now'.
sealed interface BiometricSetupIntent : UiIntent {
    /** The prompt confirmed the user's identity, so save the setting. */
    data object TurnOn : BiometricSetupIntent
    data class PromptFailed(val message: String) : BiometricSetupIntent
    data object NotNow : BiometricSetupIntent
}

sealed interface BiometricSetupEffect : UiEffect {
    data object Done : BiometricSetupEffect
}

// Saves the fingerprint setting in the database when the user confirms.
class BiometricSetupViewModel(private val repository: CareLinkRepository) :
    MviViewModel<BiometricSetupUiState, BiometricSetupIntent, BiometricSetupEffect>(BiometricSetupUiState()) {

    override fun handle(intent: BiometricSetupIntent) {
        when (intent) {
            BiometricSetupIntent.TurnOn -> viewModelScope.launch {
                repository.setBiometricEnabled(true)
                sendEffect(BiometricSetupEffect.Done)
            }
            is BiometricSetupIntent.PromptFailed -> reduce { copy(error = intent.message) }
            BiometricSetupIntent.NotNow -> sendEffect(BiometricSetupEffect.Done)
        }
    }
}
