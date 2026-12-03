package com.inouiw.carelink.ui

// What it does: unit tests for the order flow: choose, review, send, back and reset.

import com.inouiw.carelink.MainDispatcherRule
import com.inouiw.carelink.data.PrescriptionDataSource
import com.inouiw.carelink.data.local.MedicationEntity
import com.inouiw.carelink.data.local.PatientEntity
import com.inouiw.carelink.ui.viewmodel.OrderStep
import com.inouiw.carelink.ui.viewmodel.PrescriptionIntent
import com.inouiw.carelink.ui.viewmodel.PrescriptionViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

// A fake data source with two demo medicines and a fixed order ID (42).
private class FakePrescriptions : PrescriptionDataSource {
    var requested: Pair<List<Long>, String>? = null

    override fun repeatMedications(): Flow<List<MedicationEntity>> = flowOf(
        listOf(
            MedicationEntity(1, 1, "Amlodipine 5mg tablets", "Take ONE tablet once a day", "28 tablets", true, "2026-11-10"),
            MedicationEntity(3, 1, "Salbutamol 100micrograms/dose inhaler", "Inhale ONE or TWO puffs when needed", "1 x 200 dose inhaler", true, "2026-09-15"),
        )
    )

    override fun patient(): Flow<PatientEntity?> = flowOf(
        PatientEntity(
            1, "Manoj Mourya Neeli", "Manoj", "943 476 5919", "1995-06-14", "Male", "07700 900123",
            "Maidstone", "Riverside Medical Centre", "12 Station Road", "Boots Pharmacy, High Street, Maidstone"
        )
    )

    override suspend fun requestRepeatPrescription(medicationIds: List<Long>, pharmacy: String): Long {
        requested = medicationIds to pharmacy
        return 42
    }
}

// Each test checks one step of the order flow.
class PrescriptionViewModelTest {

    @get:Rule val mainRule = MainDispatcherRule()

    @Test
    fun `loads repeat medicines and nominated pharmacy`() {
        val vm = PrescriptionViewModel(FakePrescriptions())

        assertEquals(2, vm.state.value.medicines.size)
        assertEquals("Boots Pharmacy, High Street, Maidstone", vm.state.value.pharmacy)
        assertEquals(OrderStep.Choose, vm.state.value.step)
    }

    @Test
    fun `cannot review an order with nothing selected`() {
        val vm = PrescriptionViewModel(FakePrescriptions())

        vm.onIntent(PrescriptionIntent.Review)

        assertEquals(OrderStep.Choose, vm.state.value.step)
    }

    @Test
    fun `toggling a medicine twice unselects it`() {
        val vm = PrescriptionViewModel(FakePrescriptions())

        vm.onIntent(PrescriptionIntent.ToggleMedicine(1))
        assertEquals(setOf(1L), vm.state.value.selectedIds)

        vm.onIntent(PrescriptionIntent.ToggleMedicine(1))
        assertTrue(vm.state.value.selectedIds.isEmpty())
    }

    @Test
    fun `choose, review and send saves the order and shows a reference`() {
        val source = FakePrescriptions()
        val vm = PrescriptionViewModel(source)

        vm.onIntent(PrescriptionIntent.ToggleMedicine(1))
        vm.onIntent(PrescriptionIntent.ToggleMedicine(3))
        vm.onIntent(PrescriptionIntent.Review)
        assertEquals(OrderStep.Review, vm.state.value.step)
        assertEquals(listOf("Amlodipine 5mg tablets", "Salbutamol 100micrograms/dose inhaler"), vm.state.value.selected.map { it.name })

        vm.onIntent(PrescriptionIntent.Submit)

        assertEquals(OrderStep.Sent, vm.state.value.step)
        assertEquals("RX-00042", vm.state.value.orderReference)
        assertEquals(setOf(1L, 3L), source.requested?.first?.toSet())
        assertEquals("Boots Pharmacy, High Street, Maidstone", source.requested?.second)
    }

    @Test
    fun `back from review returns to choose and keeps the selection`() {
        val vm = PrescriptionViewModel(FakePrescriptions())
        vm.onIntent(PrescriptionIntent.ToggleMedicine(1))
        vm.onIntent(PrescriptionIntent.Review)

        vm.onIntent(PrescriptionIntent.BackToChoose)

        assertEquals(OrderStep.Choose, vm.state.value.step)
        assertEquals(setOf(1L), vm.state.value.selectedIds)
    }

    @Test
    fun `reset clears the form for the next order`() {
        val vm = PrescriptionViewModel(FakePrescriptions())
        vm.onIntent(PrescriptionIntent.ToggleMedicine(1))
        vm.onIntent(PrescriptionIntent.Review)
        vm.onIntent(PrescriptionIntent.Submit)

        vm.onIntent(PrescriptionIntent.Reset)

        assertEquals(OrderStep.Choose, vm.state.value.step)
        assertTrue(vm.state.value.selectedIds.isEmpty())
        assertNull(vm.state.value.orderReference)
        assertEquals(2, vm.state.value.medicines.size) // medicines stay loaded
    }
}
