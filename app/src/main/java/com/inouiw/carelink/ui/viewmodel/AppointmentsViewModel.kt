package com.inouiw.carelink.ui.viewmodel

// What it does: the appointments list and the appointment detail page (including cancel).

import androidx.lifecycle.viewModelScope
import com.inouiw.carelink.data.CareLinkRepository
import com.inouiw.carelink.ui.mvi.MviViewModel
import com.inouiw.carelink.ui.mvi.UiEffect
import com.inouiw.carelink.ui.mvi.UiIntent
import com.inouiw.carelink.ui.mvi.UiState
import com.inouiw.carelink.ui.model.AppointmentUi
import com.inouiw.carelink.ui.model.toUi
import kotlinx.coroutines.launch

data class AppointmentsUiState(
    val selectedTab: Int = 0,
    val upcoming: List<AppointmentUi> = emptyList(),
    val past: List<AppointmentUi> = emptyList(),
    val isLoading: Boolean = true,
) : UiState

sealed interface AppointmentsIntent : UiIntent {
    data class SelectTab(val index: Int) : AppointmentsIntent
}

class AppointmentsViewModel(repository: CareLinkRepository) :
    MviViewModel<AppointmentsUiState, AppointmentsIntent, UiEffect>(AppointmentsUiState()) {

    init {
        viewModelScope.launch {
            repository.appointments().collect { entities ->
                val all = entities.map { it.toUi() }
                reduce {
                    copy(
                        upcoming = all.filter { it.isUpcoming }.sortedBy { it.startsAt },
                        past = all.filterNot { it.isUpcoming }.sortedByDescending { it.startsAt },
                        isLoading = false,
                    )
                }
            }
        }
    }

    override fun handle(intent: AppointmentsIntent) {
        when (intent) {
            is AppointmentsIntent.SelectTab -> reduce { copy(selectedTab = intent.index) }
        }
    }
}

data class AppointmentDetailUiState(
    val appointment: AppointmentUi? = null,
    val isLoading: Boolean = true,
) : UiState

sealed interface AppointmentDetailIntent : UiIntent {
    data object CancelConfirmed : AppointmentDetailIntent
}

sealed interface AppointmentDetailEffect : UiEffect {
    data object Cancelled : AppointmentDetailEffect
}

class AppointmentDetailViewModel(
    private val repository: CareLinkRepository,
    private val appointmentId: Long,
) : MviViewModel<AppointmentDetailUiState, AppointmentDetailIntent, AppointmentDetailEffect>(AppointmentDetailUiState()) {

    init {
        viewModelScope.launch {
            repository.appointment(appointmentId).collect { entity ->
                reduce { copy(appointment = entity?.toUi(), isLoading = false) }
            }
        }
    }

    override fun handle(intent: AppointmentDetailIntent) {
        when (intent) {
            AppointmentDetailIntent.CancelConfirmed -> viewModelScope.launch {
                repository.cancelAppointment(appointmentId)
                sendEffect(AppointmentDetailEffect.Cancelled)
            }
        }
    }
}
