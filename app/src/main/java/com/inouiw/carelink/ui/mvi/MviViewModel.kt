package com.inouiw.carelink.ui.mvi

// What it does: the shared base class for every ViewModel (MVI pattern).
// Each screen has one state, sends intents (actions), and receives effects (one-time results).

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

// Marker for a screen's state. Every state class implements it.
/** Everything the screen shows. One immutable object, rebuilt by [MviViewModel.reduce]. */
interface UiState

// Marker for an action: something the user or system asked for.
/** Everything the user (or the system) asks the screen to do. */
interface UiIntent

// Marker for a one-time result, like a toast or a navigation. It is sent once and never replayed.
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

    // The state that can be changed. Only this class changes it.
    private val _state = MutableStateFlow(initialState)
    // The read-only state the screen listens to. Every change updates the screen.
    val state: StateFlow<S> = _state.asStateFlow()

    // Queue for one-time effects. It holds an effect until the screen collects it.
    private val _effects = Channel<E>(Channel.BUFFERED)
    val effects: Flow<E> = _effects.receiveAsFlow()

    protected val currentState: S get() = _state.value

    // The screen calls this with an action. It passes the action to handle().
    fun onIntent(intent: I) = handle(intent)

    // Each ViewModel writes this: what to do for each action.
    protected abstract fun handle(intent: I)

    // Builds a new state from the old one and saves it. This is the only way the state changes.
    protected fun reduce(transform: S.() -> S) {
        _state.update { it.transform() }
    }

    // Sends a one-time effect to the screen.
    protected fun sendEffect(effect: E) {
        viewModelScope.launch { _effects.send(effect) }
    }
}
