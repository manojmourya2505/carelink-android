package com.inouiw.carelink.ui.mvi

// What it does: the shared base class for every ViewModel (MVI pattern).

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Everything the screen shows. One immutable object, rebuilt by [MviViewModel.reduce]. */
interface UiState

/** Everything the user (or the system) asks the screen to do. */
interface UiIntent

/** One-off things the screen must do once: navigate, show a toast. Never replayed. */
interface UiEffect

/**
 * Model-View-Intent base class.
 *
 * - The UI reads [state] and renders it. It never mutates state directly.
 * - The UI sends [UiIntent]s through [onIntent].
 * - Only [handle] changes state, through [reduce]. Side effects (database, prompts) run in [handle].
 * - One-off results (navigation, toasts) go out as [effects], not as state, so they are never replayed
 *   when the screen is recreated.
 */
abstract class MviViewModel<S : UiState, I : UiIntent, E : UiEffect>(initialState: S) : ViewModel() {

    private val _state = MutableStateFlow(initialState)
    val state: StateFlow<S> = _state.asStateFlow()

    private val _effects = Channel<E>(Channel.BUFFERED)
    val effects: Flow<E> = _effects.receiveAsFlow()

    protected val currentState: S get() = _state.value

    fun onIntent(intent: I) = handle(intent)

    protected abstract fun handle(intent: I)

    protected fun reduce(transform: S.() -> S) {
        _state.update { it.transform() }
    }

    protected fun sendEffect(effect: E) {
        viewModelScope.launch { _effects.send(effect) }
    }
}
