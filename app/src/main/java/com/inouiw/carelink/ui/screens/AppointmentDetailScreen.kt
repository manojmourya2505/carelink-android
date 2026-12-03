package com.inouiw.carelink.ui.screens

// What it does: one appointment's details, Add to calendar, and Cancel with a confirm dialog.

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.provider.CalendarContract
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.inouiw.carelink.R
import com.inouiw.carelink.ui.components.BottomActionArea
import com.inouiw.carelink.ui.components.CareCard
import com.inouiw.carelink.ui.components.CareTopBar
import com.inouiw.carelink.ui.components.DangerButton
import com.inouiw.carelink.ui.components.IconLine
import com.inouiw.carelink.ui.components.SecondaryButton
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
import com.inouiw.carelink.ui.theme.Purple
import com.inouiw.carelink.ui.theme.SurfaceWhite
import com.inouiw.carelink.ui.viewmodel.AppViewModels
import com.inouiw.carelink.ui.viewmodel.AppointmentDetailEffect
import com.inouiw.carelink.ui.viewmodel.AppointmentDetailIntent
import com.inouiw.carelink.ui.viewmodel.AppointmentDetailViewModel
import java.time.ZoneId

// Connects the detail page to its ViewModel. Shows a spinner until the appointment loads.
@Composable
fun AppointmentDetailRoute(appointmentId: Long, onBack: () -> Unit) {
    val viewModel: AppointmentDetailViewModel = viewModel(
        key = "appointment-$appointmentId",
        factory = AppViewModels.appointmentDetail(appointmentId)
    )
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                AppointmentDetailEffect.Cancelled -> {
                    Toast.makeText(context, "Appointment cancelled", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    val appt = state.appointment
    if (appt == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            if (state.isLoading) CircularProgressIndicator(color = Purple) else Text("Appointment not found")
        }
        return
    }
    AppointmentDetailScreen(
        appt = appt,
        onBack = onBack,
        onAddToCalendar = { addToCalendar(context, appt) },
        onConfirmCancel = { viewModel.onIntent(AppointmentDetailIntent.CancelConfirmed) }
    )
}

// Draws the details. Cancelling asks 'Are you sure?' first.
@Composable
fun AppointmentDetailScreen(
    appt: AppointmentUi,
    onBack: () -> Unit,
    onAddToCalendar: () -> Unit,
    onConfirmCancel: () -> Unit,
) {
    StatusBarIcons(lightIcons = false)
    var showCancelDialog by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        containerColor = Ground,
        topBar = { CareTopBar("Appointment", onBack = onBack) },
        bottomBar = {
            if (appt.isUpcoming) {
                BottomActionArea {
                    SecondaryButton("Add to calendar", onClick = onAddToCalendar, leadingIcon = R.drawable.ic_calendar_add)
                    DangerButton("Cancel appointment", onClick = { showCancelDialog = true })
                }
            }
        }
    ) { inner ->
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(inner)
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            CareCard(modifier = Modifier.fillMaxWidth(), contentPadding = 20.dp) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TypePill(appt.type)
                    StatusPill(appt.status)
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        appt.title,
                        style = MaterialTheme.typography.headlineSmall,
                        color = Ink,
                        modifier = Modifier.semantics { heading() }
                    )
                    Text("with ${appt.clinician}", style = MaterialTheme.typography.bodyLarge, color = Body)
                }
                HorizontalDivider(color = Border)
                IconLine(R.drawable.ic_calendar, appt.longDate, appt.timeRange)
                IconLine(
                    when (appt.type) {
                        AppointmentType.InPerson -> R.drawable.ic_location
                        else -> R.drawable.ic_message
                    },
                    appt.place,
                    appt.placeDetail
                )
            }
            CareCard(modifier = Modifier.fillMaxWidth(), contentPadding = 20.dp) {
                Text(
                    if (appt.isUpcoming) "Before your appointment" else "Notes",
                    style = MaterialTheme.typography.titleSmall,
                    color = Ink
                )
                Text(appt.notes, style = MaterialTheme.typography.bodyMedium, color = Body)
            }
        }
    }

    if (showCancelDialog) {
        // Confirm before an action that can't be undone.
        AlertDialog(
            onDismissRequest = { showCancelDialog = false },
            containerColor = SurfaceWhite,
            title = { Text("Cancel this appointment?", style = MaterialTheme.typography.titleLarge, color = Ink) },
            text = {
                Text(
                    "${appt.title} on ${appt.dateTime}. Your surgery will be told and the slot given to someone else. You can't undo this.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Body
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showCancelDialog = false
                    onConfirmCancel()
                }) {
                    Text("Yes, cancel it", color = Danger, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCancelDialog = false }) {
                    Text("Keep appointment", color = Purple, fontWeight = FontWeight.SemiBold)
                }
            }
        )
    }
}

// Opens the phone's calendar app with the appointment already filled in.
// It needs no calendar permission, because the calendar app does the saving.
private fun addToCalendar(context: Context, appt: AppointmentUi) {
    val start = appt.startsAt.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
    val minutes = Regex("\\((\\d+) minutes\\)").find(appt.timeRange)?.groupValues?.get(1)?.toLongOrNull() ?: 15L
    val intent = Intent(Intent.ACTION_INSERT)
        .setData(CalendarContract.Events.CONTENT_URI)
        .putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, start)
        .putExtra(CalendarContract.EXTRA_EVENT_END_TIME, start + minutes * 60_000)
        .putExtra(CalendarContract.Events.TITLE, appt.title)
        .putExtra(CalendarContract.Events.EVENT_LOCATION, "${appt.place}, ${appt.placeDetail}")
        .putExtra(CalendarContract.Events.DESCRIPTION, "With ${appt.clinician}")
    try {
        context.startActivity(intent)
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(context, "No calendar app found", Toast.LENGTH_SHORT).show()
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun AppointmentDetailPreview() {
    CareLinkTheme { AppointmentDetailScreen(SampleData.upcoming.first(), {}, {}, {}) }
}
