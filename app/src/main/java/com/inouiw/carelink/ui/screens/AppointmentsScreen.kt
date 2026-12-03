package com.inouiw.carelink.ui.screens

// What it does: the appointments list with Upcoming and Past tabs.

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.inouiw.carelink.R
import com.inouiw.carelink.ui.components.BottomActionArea
import com.inouiw.carelink.ui.components.CareCard
import com.inouiw.carelink.ui.components.CareIcon
import com.inouiw.carelink.ui.components.CareTopBar
import com.inouiw.carelink.ui.components.Pill
import com.inouiw.carelink.ui.components.PrimaryButton
import com.inouiw.carelink.ui.components.StatusBarIcons
import com.inouiw.carelink.ui.model.AppointmentStatus
import com.inouiw.carelink.ui.model.AppointmentType
import com.inouiw.carelink.ui.model.AppointmentUi
import com.inouiw.carelink.ui.model.SampleData
import com.inouiw.carelink.ui.theme.Body
import com.inouiw.carelink.ui.theme.Border
import com.inouiw.carelink.ui.theme.CareLinkTheme
import com.inouiw.carelink.ui.theme.Danger
import com.inouiw.carelink.ui.theme.Ground
import com.inouiw.carelink.ui.theme.Ink
import com.inouiw.carelink.ui.theme.MagentaDeep
import com.inouiw.carelink.ui.theme.MagentaTint
import com.inouiw.carelink.ui.theme.Muted
import com.inouiw.carelink.ui.theme.OfflineBg
import com.inouiw.carelink.ui.theme.Purple
import com.inouiw.carelink.ui.theme.PurpleTint
import com.inouiw.carelink.ui.theme.SurfaceWhite
import com.inouiw.carelink.ui.viewmodel.AppViewModels
import com.inouiw.carelink.ui.viewmodel.AppointmentsIntent
import com.inouiw.carelink.ui.viewmodel.AppointmentsUiState
import com.inouiw.carelink.ui.viewmodel.AppointmentsViewModel
import kotlinx.coroutines.launch

// Connects the list to its ViewModel.
@Composable
fun AppointmentsRoute(
    onBack: () -> Unit,
    onOpen: (Long) -> Unit,
    viewModel: AppointmentsViewModel = viewModel(factory = AppViewModels.Factory),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    AppointmentsScreen(
        state = state,
        onBack = onBack,
        onOpen = onOpen,
        onSelectTab = { viewModel.onIntent(AppointmentsIntent.SelectTab(it)) },
    )
}

// Draws the tabs, the offline banner and the list of cards.
@Composable
fun AppointmentsScreen(
    state: AppointmentsUiState,
    onBack: () -> Unit,
    onOpen: (Long) -> Unit,
    onSelectTab: (Int) -> Unit,
) {
    StatusBarIcons(lightIcons = false)
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val list = if (state.selectedTab == 0) state.upcoming else state.past

    Scaffold(
        containerColor = Ground,
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            Column(Modifier.background(SurfaceWhite)) {
                CareTopBar("Appointments", onBack = onBack)
                Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp).selectableGroup()) {
                    TabItem("Upcoming (${state.upcoming.size})", state.selectedTab == 0, { onSelectTab(0) }, Modifier.weight(1f))
                    TabItem("Past (${state.past.size})", state.selectedTab == 1, { onSelectTab(1) }, Modifier.weight(1f))
                }
                HorizontalDivider(color = Border)
            }
        },
        bottomBar = {
            BottomActionArea {
                PrimaryButton(
                    "Book an appointment",
                    onClick = { scope.launch { snackbar.showSnackbar("Booking is handled by your GP surgery's system in this demo") } },
                    leadingIcon = R.drawable.ic_plus
                )
            }
        }
    ) { inner ->
        LazyColumn(
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = inner.calculateTopPadding() + 16.dp, bottom = inner.calculateBottomPadding() + 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            if (!state.isLoading && list.isEmpty()) {
                item {
                    Text(
                        if (state.selectedTab == 0) "You have no upcoming appointments." else "No past appointments.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Muted,
                        modifier = Modifier.padding(top = 24.dp)
                    )
                }
            }
            items(list, key = { it.id }) { appt ->
                AppointmentCard(appt, onClick = { onOpen(appt.id) })
            }
        }
    }
}

@Composable
private fun TabItem(text: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .height(48.dp)
            .selectable(selected = selected, onClick = onClick, role = Role.Tab)
    ) {
        Text(
            text,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = if (selected) Purple else Muted
        )
        Box(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(3.dp)
                .background(if (selected) Purple else Color.Transparent)
        )
    }
}

// One appointment in the list. Shows its date, clinician and type.
@Composable
fun AppointmentCard(appt: AppointmentUi, onClick: () -> Unit) {
    CareCard(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TypePill(appt.type)
            if (appt.status != AppointmentStatus.Booked) StatusPill(appt.status)
            Box(Modifier.weight(1f))
            CareIcon(R.drawable.ic_chevron_right, null, Muted, size = 20.dp)
        }
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(appt.title, style = MaterialTheme.typography.titleMedium, color = Ink)
            Text("${appt.clinician} · ${appt.place}", style = MaterialTheme.typography.bodyMedium, color = Body)
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CareIcon(R.drawable.ic_clock, null, Ink, size = 18.dp)
            Text(appt.dateTime, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, color = Ink)
        }
    }
}

@Composable
fun TypePill(type: AppointmentType) {
    when (type) {
        AppointmentType.InPerson -> Pill(type.label, PurpleTint, Purple)
        AppointmentType.Phone -> Pill(type.label, MagentaTint, MagentaDeep)
        AppointmentType.Video -> Pill(type.label, OfflineBg, Body)
    }
}

@Composable
fun StatusPill(status: AppointmentStatus) {
    when (status) {
        AppointmentStatus.Cancelled -> Pill(status.label, Color(0xFFFDECEA), Danger)
        AppointmentStatus.Attended -> Pill(status.label, OfflineBg, Body)
        AppointmentStatus.Booked -> Pill(status.label, PurpleTint, Purple)
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun AppointmentsPreview() {
    CareLinkTheme { AppointmentsScreen(AppointmentsUiState(upcoming = SampleData.upcoming, isLoading = false), {}, {}, {}) }
}
