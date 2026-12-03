package com.inouiw.carelink.ui.viewmodel

// What it does: tells Android how to create each ViewModel, giving each one the repository.

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.inouiw.carelink.CareLinkApplication
import com.inouiw.carelink.data.CareLinkRepository

private fun CreationExtras.repository(): CareLinkRepository =
    (this[APPLICATION_KEY] as CareLinkApplication).container.repository

object AppViewModels {
    val Factory: ViewModelProvider.Factory = viewModelFactory {
        initializer { LoginViewModel(repository()) }
        initializer { BiometricSetupViewModel(repository()) }
        initializer { HomeViewModel(repository()) }
        initializer { AppointmentsViewModel(repository()) }
        initializer { PrescriptionViewModel(repository()) }
        initializer { ProfileViewModel(repository()) }
        initializer { HealthRecordViewModel() }
    }

    fun appointmentDetail(id: Long): ViewModelProvider.Factory = viewModelFactory {
        initializer { AppointmentDetailViewModel(repository(), id) }
    }
}
