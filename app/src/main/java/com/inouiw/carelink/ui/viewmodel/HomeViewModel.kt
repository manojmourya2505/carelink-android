package com.inouiw.carelink.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.inouiw.carelink.data.CareLinkRepository
import com.inouiw.carelink.ui.model.AppointmentUi
import com.inouiw.carelink.ui.model.toUi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.LocalTime

data class HomeUiState(
    val greeting: String = "Hello",
    val firstName: String = "",
    val practice: String = "",
    val nextAppointment: AppointmentUi? = null,
    val upcomingCount: Int = 0,
    val unreadMessages: Int = 0,
)

class HomeViewModel(repository: CareLinkRepository) : ViewModel() {

    val state: StateFlow<HomeUiState> = combine(
        repository.patient(),
        repository.appointments(),
        repository.unreadMessages(),
    ) { patient, appointments, unread ->
        val upcoming = appointments.map { it.toUi() }.filter { it.isUpcoming }.sortedBy { it.startsAt }
        HomeUiState(
            greeting = greetingFor(LocalTime.now()),
            firstName = patient?.preferredName.orEmpty(),
            practice = patient?.gpPractice.orEmpty(),
            nextAppointment = upcoming.firstOrNull(),
            upcomingCount = upcoming.size,
            unreadMessages = unread,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    private fun greetingFor(time: LocalTime) = when (time.hour) {
        in 5..11 -> "Good morning"
        in 12..17 -> "Good afternoon"
        else -> "Good evening"
    }
}
