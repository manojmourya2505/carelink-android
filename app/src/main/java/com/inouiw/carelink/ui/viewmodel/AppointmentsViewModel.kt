package com.inouiw.carelink.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.inouiw.carelink.data.CareLinkRepository
import com.inouiw.carelink.ui.model.AppointmentUi
import com.inouiw.carelink.ui.model.toUi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AppointmentsUiState(
    val selectedTab: Int = 0,          // 0 upcoming, 1 past
    val upcoming: List<AppointmentUi> = emptyList(),
    val past: List<AppointmentUi> = emptyList(),
    val isLoading: Boolean = true,
)

class AppointmentsViewModel(repository: CareLinkRepository) : ViewModel() {
    private val tab = MutableStateFlow(0)

    val state: StateFlow<AppointmentsUiState> = combine(repository.appointments(), tab) { entities, selected ->
        val all = entities.map { it.toUi() }
        AppointmentsUiState(
            selectedTab = selected,
            upcoming = all.filter { it.isUpcoming }.sortedBy { it.startsAt },
            past = all.filterNot { it.isUpcoming }.sortedByDescending { it.startsAt },
            isLoading = false,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AppointmentsUiState())

    fun selectTab(index: Int) {
        tab.value = index
    }
}

data class AppointmentDetailUiState(
    val appointment: AppointmentUi? = null,
    val isLoading: Boolean = true,
)

class AppointmentDetailViewModel(
    private val repository: CareLinkRepository,
    private val appointmentId: Long,
) : ViewModel() {

    val state: StateFlow<AppointmentDetailUiState> = repository.appointment(appointmentId)
        .map { entity -> AppointmentDetailUiState(appointment = entity?.toUi(), isLoading = false) }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AppointmentDetailUiState())

    fun cancel(onDone: () -> Unit) {
        viewModelScope.launch {
            repository.cancelAppointment(appointmentId)
            onDone()
        }
    }

    /** Snapshot for the calendar intent. */
    suspend fun current(): AppointmentUi? = repository.appointment(appointmentId).first()?.toUi()
}
