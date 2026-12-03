package com.inouiw.carelink.ui.viewmodel

// What it does: tracks the state of the web page (loading, failed, retry).
// The WebView loads the page itself; this class only keeps track of what happened.

import com.inouiw.carelink.ui.mvi.MviViewModel
import com.inouiw.carelink.ui.mvi.UiEffect
import com.inouiw.carelink.ui.mvi.UiIntent
import com.inouiw.carelink.ui.mvi.UiState

// What the web page screen shows: loading progress, whether it failed,
// and a counter that forces a reload when the user taps Try again.
data class HealthRecordUiState(
    val progress: Float = 0f,
    val loadFailed: Boolean = false,
    /** Bumped on retry so the WebView reloads even when the URL is the same. */
    val reloadKey: Int = 0,
) : UiState

// Events from the WebView: progress changed, page failed, or Try again.
sealed interface HealthRecordIntent : UiIntent {
    data class PageProgress(val fraction: Float) : HealthRecordIntent
    data object PageFailed : HealthRecordIntent
    data object TryAgain : HealthRecordIntent
}

// The web page screen has no one-time effects, so it only handles progress, errors and retry.
/** The web page itself has no effects: the app only shows progress, errors and retry. */
class HealthRecordViewModel : MviViewModel<HealthRecordUiState, HealthRecordIntent, UiEffect>(HealthRecordUiState()) {

    override fun handle(intent: HealthRecordIntent) {
        when (intent) {
            is HealthRecordIntent.PageProgress -> reduce { copy(progress = intent.fraction) }
            HealthRecordIntent.PageFailed -> reduce { copy(loadFailed = true) }
            HealthRecordIntent.TryAgain -> reduce { copy(loadFailed = false, reloadKey = reloadKey + 1) }
        }
    }
}
