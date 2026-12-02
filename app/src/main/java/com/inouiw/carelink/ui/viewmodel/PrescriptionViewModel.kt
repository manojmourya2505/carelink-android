package com.inouiw.carelink.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.inouiw.carelink.data.PrescriptionDataSource
import com.inouiw.carelink.ui.model.MedicineUi
import com.inouiw.carelink.ui.model.toUi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class OrderStep { Choose, Review, Sent }

data class PrescriptionUiState(
    val medicines: List<MedicineUi> = emptyList(),
    val selectedIds: Set<Long> = emptySet(),
    val pharmacy: String = "",
    val step: OrderStep = OrderStep.Choose,
    val isSubmitting: Boolean = false,
    val orderReference: String? = null,
) {
    val selected: List<MedicineUi> get() = medicines.filter { it.id in selectedIds }
}

private data class OrderForm(
    val selectedIds: Set<Long> = emptySet(),
    val step: OrderStep = OrderStep.Choose,
    val isSubmitting: Boolean = false,
    val orderReference: String? = null,
)

class PrescriptionViewModel(private val repository: PrescriptionDataSource) : ViewModel() {
    private val form = MutableStateFlow(OrderForm())

    val state: StateFlow<PrescriptionUiState> = combine(
        repository.repeatMedications(),
        repository.patient(),
        form
    ) { meds, patient, f ->
        PrescriptionUiState(
            medicines = meds.map { it.toUi() },
            selectedIds = f.selectedIds,
            pharmacy = patient?.nominatedPharmacy.orEmpty(),
            step = f.step,
            isSubmitting = f.isSubmitting,
            orderReference = f.orderReference,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PrescriptionUiState())

    fun toggle(id: Long) = form.update {
        it.copy(selectedIds = if (id in it.selectedIds) it.selectedIds - id else it.selectedIds + id)
    }

    fun review() = form.update { if (it.selectedIds.isEmpty()) it else it.copy(step = OrderStep.Review) }

    fun backToChoose() = form.update { it.copy(step = OrderStep.Choose) }

    fun submit() {
        val ids = form.value.selectedIds.toList()
        if (ids.isEmpty() || form.value.isSubmitting) return
        form.update { it.copy(isSubmitting = true) }
        viewModelScope.launch {
            val id = repository.requestRepeatPrescription(ids, state.value.pharmacy)
            form.update { it.copy(isSubmitting = false, step = OrderStep.Sent, orderReference = "RX-%05d".format(id)) }
        }
    }

    fun reset() {
        form.value = OrderForm()
    }
}
