package com.inouiw.carelink.ui.viewmodel

// What it does: builds the Home screen from the patient, appointments and messages.
// It updates itself whenever the database changes.

import androidx.lifecycle.viewModelScope
import com.inouiw.carelink.data.CareLinkRepository
import com.inouiw.carelink.ui.mvi.MviViewModel
import com.inouiw.carelink.ui.mvi.UiEffect
import com.inouiw.carelink.ui.mvi.UiState
import com.inouiw.carelink.ui.model.AppointmentUi
import com.inouiw.carelink.ui.model.toUi
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.time.LocalTime

// What Home shows: greeting, next appointment, count of upcoming, unread messages.
data class HomeUiState(
    val greeting: String = "Hello",
    val firstName: String = "",
    val practice: String = "",
    val nextAppointment: AppointmentUi? = null,
    val upcomingCount: Int = 0,
    val unreadMessages: Int = 0,
) : UiState

// Combines three database streams into one Home state.
/** Home only shows data and forwards taps as navigation callbacks, so it has no intents or effects. */
class HomeViewModel(repository: CareLinkRepository) :
    MviViewModel<HomeUiState, Nothing, UiEffect>(HomeUiState()) {

    init {
        viewModelScope.launch {
            combine(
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
            }.collect { loaded -> reduce { loaded } }
        }
    }

    override fun handle(intent: Nothing) = Unit

    // Chooses 'Good morning', 'Good afternoon' or 'Good evening' from the clock.
    private fun greetingFor(time: LocalTime) = when (time.hour) {
        in 5..11 -> "Good morning"
        in 12..17 -> "Good afternoon"
        else -> "Good evening"
    }
}
