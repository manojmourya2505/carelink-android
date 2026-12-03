package com.inouiw.carelink.ui.screens

// What it does: the three-step repeat prescription order.

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.inouiw.carelink.R
import com.inouiw.carelink.ui.components.BottomActionArea
import com.inouiw.carelink.ui.components.CareCard
import com.inouiw.carelink.ui.components.CareIcon
import com.inouiw.carelink.ui.components.CareTopBar
import com.inouiw.carelink.ui.components.PrimaryButton
import com.inouiw.carelink.ui.components.ScreenTitle
import com.inouiw.carelink.ui.components.SecondaryButton
import com.inouiw.carelink.ui.components.StatusBarIcons
import com.inouiw.carelink.ui.model.MedicineUi
import com.inouiw.carelink.ui.model.SampleData
import com.inouiw.carelink.ui.theme.Body
import com.inouiw.carelink.ui.theme.Border
import com.inouiw.carelink.ui.theme.BorderStrong
import com.inouiw.carelink.ui.theme.CareLinkTheme
import com.inouiw.carelink.ui.theme.FieldBorder
import com.inouiw.carelink.ui.theme.Ground
import com.inouiw.carelink.ui.theme.Ink
import com.inouiw.carelink.ui.theme.Muted
import com.inouiw.carelink.ui.theme.Purple
import com.inouiw.carelink.ui.theme.Success
import com.inouiw.carelink.ui.theme.SurfaceWhite
import com.inouiw.carelink.ui.viewmodel.AppViewModels
import com.inouiw.carelink.ui.viewmodel.OrderStep
import com.inouiw.carelink.ui.viewmodel.PrescriptionIntent
import com.inouiw.carelink.ui.viewmodel.PrescriptionUiState
import com.inouiw.carelink.ui.viewmodel.PrescriptionViewModel

// Connects the order screen to its ViewModel. Resets the form each time it opens or closes.
@Composable
fun OrderPrescriptionRoute(
    onBack: () -> Unit,
    onFinished: () -> Unit,
    viewModel: PrescriptionViewModel = viewModel(factory = AppViewModels.Factory),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    // Fresh form each time the screen opens.
    DisposableEffect(viewModel) {
        viewModel.onIntent(PrescriptionIntent.Reset)
        onDispose { viewModel.onIntent(PrescriptionIntent.Reset) }
    }
    BackHandler(enabled = state.step == OrderStep.Review) {
        viewModel.onIntent(PrescriptionIntent.BackToChoose)
    }

    OrderPrescriptionScreen(
        state = state,
        onBack = {
            if (state.step == OrderStep.Review) viewModel.onIntent(PrescriptionIntent.BackToChoose) else onBack()
        },
        onToggle = { viewModel.onIntent(PrescriptionIntent.ToggleMedicine(it)) },
        onReview = { viewModel.onIntent(PrescriptionIntent.Review) },
        onSubmit = { viewModel.onIntent(PrescriptionIntent.Submit) },
        onDone = onFinished,
    )
}

// Draws the three steps: choose, review and sent.
@Composable
fun OrderPrescriptionScreen(
    state: PrescriptionUiState,
    onBack: () -> Unit,
    onToggle: (Long) -> Unit,
    onReview: () -> Unit,
    onSubmit: () -> Unit,
    onDone: () -> Unit,
) {
    StatusBarIcons(lightIcons = false)
    val count = state.selectedIds.size
    val stepNumber = when (state.step) { OrderStep.Choose -> 1; OrderStep.Review -> 2; OrderStep.Sent -> 3 }

    Scaffold(
        containerColor = Ground,
        topBar = {
            Column(Modifier.background(SurfaceWhite)) {
                CareTopBar("Order a prescription", onBack = onBack)
                StepIndicator(current = stepNumber, modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 14.dp))
                HorizontalDivider(color = Border)
            }
        },
        bottomBar = {
            BottomActionArea {
                when (state.step) {
                    OrderStep.Choose -> PrimaryButton(
                        text = if (count == 0) "Choose at least one medicine" else "Review order ($count)",
                        onClick = onReview,
                        enabled = count > 0
                    )
                    OrderStep.Review -> {
                        PrimaryButton(
                            text = if (state.isSubmitting) "Sending…" else "Send request to GP",
                            onClick = onSubmit,
                            enabled = !state.isSubmitting
                        )
                        SecondaryButton("Change medicines", onClick = onBack)
                    }
                    OrderStep.Sent -> PrimaryButton("Back to home", onClick = onDone)
                }
            }
        }
    ) { inner ->
        Column(
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(inner)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp)
        ) {
            when (state.step) {
                OrderStep.Choose -> ChooseStep(state, onToggle)
                OrderStep.Review -> ReviewStep(state)
                OrderStep.Sent -> SentStep(state)
            }
        }
    }
}

@Composable
private fun ChooseStep(state: PrescriptionUiState, onToggle: (Long) -> Unit) {
    Text(
        "Choose the medicines you need. Your GP will check your request within 2 working days.",
        style = MaterialTheme.typography.bodyMedium,
        color = Body
    )
    Text("Your repeat medicines", style = MaterialTheme.typography.titleSmall, color = Ink, modifier = Modifier.semantics { heading() })
    state.medicines.forEach { med ->
        MedicineRow(med, checked = med.id in state.selectedIds, onCheckedChange = { onToggle(med.id) })
    }
    PharmacyCard(state.pharmacy)
}

@Composable
private fun ReviewStep(state: PrescriptionUiState) {
    Text("Check your request", style = MaterialTheme.typography.titleMedium, color = Ink, modifier = Modifier.semantics { heading() })
    CareCard(modifier = Modifier.fillMaxWidth()) {
        state.selected.forEachIndexed { index, med ->
            if (index > 0) HorizontalDivider(color = Border)
            Text(med.name, style = MaterialTheme.typography.titleSmall, color = Ink)
            Text(med.dose, style = MaterialTheme.typography.bodySmall, color = Muted)
        }
    }
    PharmacyCard(state.pharmacy)
    Text(
        "Only order what you need. If your medicines have changed, contact your GP surgery instead.",
        style = MaterialTheme.typography.bodySmall,
        color = Body
    )
}

@Composable
private fun SentStep(state: PrescriptionUiState) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxWidth().padding(top = 24.dp)
    ) {
        Box(Modifier.size(88.dp).background(Success.copy(alpha = 0.12f), CircleShape), contentAlignment = Alignment.Center) {
            CareIcon(R.drawable.ic_check, null, Success, size = 44.dp)
        }
        ScreenTitle("Request sent", textAlign = TextAlign.Center)
        Text(
            "Reference ${state.orderReference.orEmpty()}",
            style = MaterialTheme.typography.titleSmall,
            color = Purple
        )
        Text(
            "Your GP will review it within 2 working days. We'll message you when it's ready to collect from ${state.pharmacy}.",
            style = MaterialTheme.typography.bodyMedium,
            color = Body,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun StepIndicator(current: Int, modifier: Modifier = Modifier) {
    val steps = listOf("Choose", "Review", "Confirm")
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = modifier.fillMaxWidth()) {
        steps.forEachIndexed { index, label ->
            val active = index + 1 <= current
            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f).semantics(mergeDescendants = true) { }
            ) {
                Box(
                    Modifier.fillMaxWidth().height(4.dp)
                        .background(if (active) Purple else BorderStrong, RoundedCornerShape(2.dp))
                )
                Text("${index + 1} $label", style = MaterialTheme.typography.labelMedium, color = if (active) Purple else Muted)
            }
        }
    }
}

@Composable
private fun MedicineRow(medicine: MedicineUi, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    CareCard(
        borderColor = if (checked) Purple else Border,
        borderWidth = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(value = checked, onValueChange = onCheckedChange, role = Role.Checkbox)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.Top) {
            Checkbox(
                checked = checked,
                onCheckedChange = null,
                colors = CheckboxDefaults.colors(checkedColor = Purple, uncheckedColor = FieldBorder)
            )
            Column(verticalArrangement = Arrangement.spacedBy(3.dp), modifier = Modifier.padding(top = 2.dp)) {
                Text(medicine.name, style = MaterialTheme.typography.titleSmall, color = Ink)
                Text(medicine.dose, style = MaterialTheme.typography.bodySmall, color = Muted)
            }
        }
    }
}

@Composable
private fun PharmacyCard(pharmacy: String) {
    CareCard(modifier = Modifier.fillMaxWidth(), contentPadding = 14.dp) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            CareIcon(R.drawable.ic_store, null, Purple, size = 22.dp)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("Collect from", style = MaterialTheme.typography.bodySmall, color = Muted)
                Text(pharmacy, style = MaterialTheme.typography.titleSmall, color = Ink)
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun OrderPrescriptionPreview() {
    CareLinkTheme {
        OrderPrescriptionScreen(
            PrescriptionUiState(SampleData.repeatMedicines, setOf(1L), "Boots Pharmacy, High Street, Maidstone"),
            {}, {}, {}, {}, {}
        )
    }
}
