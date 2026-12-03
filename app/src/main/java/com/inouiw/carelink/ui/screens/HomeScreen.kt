package com.inouiw.carelink.ui.screens

// What it does: the Home screen.

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.inouiw.carelink.R
import com.inouiw.carelink.ui.model.AppointmentUi
import com.inouiw.carelink.ui.model.SampleData
import com.inouiw.carelink.ui.viewmodel.AppViewModels
import com.inouiw.carelink.ui.viewmodel.HomeUiState
import com.inouiw.carelink.ui.viewmodel.HomeViewModel
import com.inouiw.carelink.ui.components.CareBottomBar
import com.inouiw.carelink.ui.components.CareCard
import com.inouiw.carelink.ui.components.CareIcon
import com.inouiw.carelink.ui.components.MainTab
import com.inouiw.carelink.ui.components.StatusBarIcons
import com.inouiw.carelink.ui.theme.CareLinkTheme
import com.inouiw.carelink.ui.theme.Ground
import com.inouiw.carelink.ui.theme.Ink
import com.inouiw.carelink.ui.theme.MagentaDeep
import com.inouiw.carelink.ui.theme.MagentaInk
import com.inouiw.carelink.ui.theme.MagentaTint
import com.inouiw.carelink.ui.theme.Muted
import com.inouiw.carelink.ui.theme.OnPurpleMuted
import com.inouiw.carelink.ui.theme.OnPurpleSoft
import com.inouiw.carelink.ui.theme.Purple
import com.inouiw.carelink.ui.theme.SurfaceWhite

// Connects Home to its ViewModel.
@Composable
fun HomeRoute(
    onAppointments: () -> Unit,
    onOpenAppointment: (Long) -> Unit,
    onPrescriptions: () -> Unit,
    onTestResults: () -> Unit,
    onHealthRecord: () -> Unit,
    onProfile: () -> Unit,
    viewModel: HomeViewModel = viewModel(factory = AppViewModels.Factory),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    HomeScreen(state, onAppointments, onOpenAppointment, onPrescriptions, onTestResults, onHealthRecord, onProfile)
}

// Draws the greeting, next appointment, service tiles and the message banner.
@Composable
fun HomeScreen(
    state: HomeUiState,
    onAppointments: () -> Unit,
    onOpenAppointment: (Long) -> Unit,
    onPrescriptions: () -> Unit,
    onTestResults: () -> Unit,
    onHealthRecord: () -> Unit,
    onProfile: () -> Unit,
) {
    StatusBarIcons(lightIcons = true)
    Scaffold(
        containerColor = Ground,
        bottomBar = {
            CareBottomBar(selected = MainTab.Home, onHome = {}, onMessages = {}, onProfile = onProfile)
        }
    ) { inner ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = inner.calculateBottomPadding())
                .verticalScroll(rememberScrollState())
        ) {
            // Purple header
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Purple)
                    .statusBarsPadding()
                    .padding(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 64.dp)
            ) {
                Text(state.greeting, style = MaterialTheme.typography.bodyMedium, color = OnPurpleSoft)
                Text(
                    state.firstName,
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    modifier = Modifier.semantics { heading() }
                )
                Text(state.practice, style = MaterialTheme.typography.bodySmall, color = OnPurpleMuted)
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(20.dp),
                modifier = Modifier
                    .offset(y = (-44).dp)
                    .padding(horizontal = 20.dp)
            ) {
                val next = state.nextAppointment
                if (next != null) {
                    NextAppointmentCard(next, onClick = { onOpenAppointment(next.id) })
                } else {
                    CareCard(modifier = Modifier.fillMaxWidth()) {
                        Text("No upcoming appointments", style = MaterialTheme.typography.titleSmall, color = Ink)
                    }
                }

                Text(
                    "Services",
                    style = MaterialTheme.typography.titleMedium,
                    color = Ink,
                    modifier = Modifier.semantics { heading() }
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ServiceTile(R.drawable.ic_calendar, "Appointments", if (state.upcomingCount == 1) "1 upcoming" else "${state.upcomingCount} upcoming", onAppointments, Modifier.weight(1f))
                    ServiceTile(R.drawable.ic_pill, "Prescriptions", "Order a repeat", onPrescriptions, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ServiceTile(R.drawable.ic_flask, "Test results", "Blood tests 24 Nov", onTestResults, Modifier.weight(1f))
                    ServiceTile(R.drawable.ic_record, "Health record", "From your GP", onHealthRecord, Modifier.weight(1f))
                }

                if (state.unreadMessages > 0) MessageBanner(state.unreadMessages)
            }
        }
    }
}

@Composable
private fun NextAppointmentCard(appt: AppointmentUi, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = SurfaceWhite,
        shadowElevation = 6.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.padding(18.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .size(width = 56.dp, height = 60.dp)
                    .background(MagentaTint, RoundedCornerShape(12.dp))
            ) {
                Text(appt.monthShort, style = MaterialTheme.typography.labelMedium, color = MagentaDeep)
                Text(appt.dayOfMonth, style = MaterialTheme.typography.titleLarge, color = MagentaInk)
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("NEXT APPOINTMENT", style = MaterialTheme.typography.labelMedium, color = Purple)
                Text("${appt.title} · ${appt.clinician}", style = MaterialTheme.typography.titleSmall, color = Ink)
                Text("${appt.dateTime} · ${appt.type.label}", style = MaterialTheme.typography.bodyMedium, color = Muted)
            }
            CareIcon(R.drawable.ic_chevron_right, null, Muted, size = 20.dp)
        }
    }
}

@Composable
private fun ServiceTile(
    @DrawableRes icon: Int,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    CareCard(onClick = onClick, modifier = modifier.heightIn(min = 108.dp)) {
        CareIcon(icon, null, Purple, size = 28.dp)
        Text(title, style = MaterialTheme.typography.titleSmall, color = Ink)
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Muted)
    }
}

@Composable
private fun MessageBanner(count: Int) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .background(MagentaTint, RoundedCornerShape(14.dp))
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        CareIcon(R.drawable.ic_message, null, MagentaDeep, size = 22.dp)
        Text(
            buildAnnotatedString {
                append("You have ")
                withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(if (count == 1) "1 new message" else "$count new messages") }
                append(" from your GP surgery")
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MagentaInk
        )
    }
    Spacer(Modifier.height(8.dp))
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun HomePreview() {
    CareLinkTheme { HomeScreen(HomeUiState("Good morning", "Manoj", "Riverside Medical Centre", SampleData.upcoming.first(), 2, 1), {}, {}, {}, {}, {}, {}) }
}
