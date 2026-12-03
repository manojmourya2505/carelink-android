package com.inouiw.carelink.ui.viewmodel

// What it does: tracks the state of the web page (loading, failed, retry).

import com.inouiw.carelink.ui.mvi.MviViewModel
import com.inouiw.carelink.ui.mvi.UiEffect
import com.inouiw.carelink.ui.mvi.UiIntent
import com.inouiw.carelink.ui.mvi.UiState

data class HealthRecordUiState(
    val progress: Float = 0f,
    val loadFailed: Boolean = false,
    /** Bumped on retry so the WebView reloads even when the URL is the same. */
    val reloadKey: Int = 0,
) : UiState

sealed interface HealthRecordIntent : UiIntent {
    data class PageProgress(val fraction: Float) : HealthRecordIntent
    data object PageFailed : HealthRecordIntent
    data object TryAgain : HealthRecordIntent
}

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
