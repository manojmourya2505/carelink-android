package com.inouiw.carelink.ui.viewmodel

// What it does: the repeat prescription order. Choose medicines, review them, then send.

import androidx.lifecycle.viewModelScope
import com.inouiw.carelink.data.PrescriptionDataSource
import com.inouiw.carelink.ui.mvi.MviViewModel
import com.inouiw.carelink.ui.mvi.UiEffect
import com.inouiw.carelink.ui.mvi.UiIntent
import com.inouiw.carelink.ui.mvi.UiState
import com.inouiw.carelink.ui.model.MedicineUi
import com.inouiw.carelink.ui.model.toUi
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

// The three steps: choose medicines, review, then sent.
enum class OrderStep { Choose, Review, Sent }

// What the order screen shows: medicines, what is ticked, the pharmacy,
// the current step, and the order reference after sending.
data class PrescriptionUiState(
    val medicines: List<MedicineUi> = emptyList(),
    val selectedIds: Set<Long> = emptySet(),
    val pharmacy: String = "",
    val step: OrderStep = OrderStep.Choose,
    val isSubmitting: Boolean = false,
    val orderReference: String? = null,
) : UiState {
    val selected: List<MedicineUi> get() = medicines.filter { it.id in selectedIds }
}

// Actions: tick a medicine, review, go back, send, or reset the form.
sealed interface PrescriptionIntent : UiIntent {
    data class ToggleMedicine(val id: Long) : PrescriptionIntent
    data object Review : PrescriptionIntent
    data object BackToChoose : PrescriptionIntent
    data object Submit : PrescriptionIntent
    /** Start a fresh order when the screen opens or closes. */
    data object Reset : PrescriptionIntent
}

// Loads the medicines and pharmacy, tracks ticks and steps, and saves the order.
class PrescriptionViewModel(private val repository: PrescriptionDataSource) :
    MviViewModel<PrescriptionUiState, PrescriptionIntent, UiEffect>(PrescriptionUiState()) {

    init {
        viewModelScope.launch {
            combine(repository.repeatMedications(), repository.patient()) { meds, patient ->
                meds.map { it.toUi() } to patient?.nominatedPharmacy.orEmpty()
            }.collect { (medicines, pharmacy) ->
                reduce { copy(medicines = medicines, pharmacy = pharmacy) }
            }
        }
    }

    override fun handle(intent: PrescriptionIntent) {
        when (intent) {
            is PrescriptionIntent.ToggleMedicine -> reduce {
                copy(selectedIds = if (intent.id in selectedIds) selectedIds - intent.id else selectedIds + intent.id)
            }
            PrescriptionIntent.Review -> reduce {
                if (selectedIds.isEmpty()) this else copy(step = OrderStep.Review)
            }
            PrescriptionIntent.BackToChoose -> reduce { copy(step = OrderStep.Choose) }
            PrescriptionIntent.Submit -> submit()
            PrescriptionIntent.Reset -> reduce {
                copy(selectedIds = emptySet(), step = OrderStep.Choose, isSubmitting = false, orderReference = null)
            }
        }
    }

    // Saves the order in the database. The reference (like RX-00001) is the database ID,
    // padded to five digits.
    private fun submit() {
        val state = currentState
        if (state.selectedIds.isEmpty() || state.isSubmitting) return
        reduce { copy(isSubmitting = true) }
        viewModelScope.launch {
            val id = repository.requestRepeatPrescription(state.selectedIds.toList(), state.pharmacy)
            reduce {
                copy(isSubmitting = false, step = OrderStep.Sent, orderReference = "RX-%05d".format(id))
            }
        }
    }
}
