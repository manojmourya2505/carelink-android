package com.inouiw.carelink.ui.model

// What it does: turns database rows into objects the screens can show directly.
// Dates are already formatted here (UK style), so screens don't do date maths.

import com.inouiw.carelink.data.local.AppointmentEntity
import com.inouiw.carelink.data.local.MedicationEntity
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

// ---------- UI models (what screens draw). Mapped from Room entities below.

// Kinds of appointment: in person, phone or video.
enum class AppointmentType(val label: String) { InPerson("In person"), Phone("Phone call"), Video("Video call") }
// States of an appointment shown on screen.
enum class AppointmentStatus(val label: String) { Booked("Confirmed"), Cancelled("Cancelled"), Attended("Attended") }

// An appointment ready for the screen: text already formatted.
data class AppointmentUi(
    val id: Long,
    val title: String,
    val clinician: String,
    val place: String,
    val placeDetail: String,
    val dateTime: String,       // "Tue 8 Dec 2026 · 10:30"
    val longDate: String,       // "Tuesday 8 December 2026"
    val timeRange: String,      // "10:30 to 10:45 (15 minutes)"
    val dayOfMonth: String,     // "08"
    val monthShort: String,     // "DEC"
    val type: AppointmentType,
    val status: AppointmentStatus,
    val notes: String,
    val isUpcoming: Boolean,
    val startsAt: LocalDateTime,
)

data class MedicineUi(val id: Long, val name: String, val dose: String)

private val shortFormat = DateTimeFormatter.ofPattern("EEE d MMM yyyy '·' HH:mm", Locale.UK)
private val longFormat = DateTimeFormatter.ofPattern("EEEE d MMMM yyyy", Locale.UK)
private val timeFormat = DateTimeFormatter.ofPattern("HH:mm", Locale.UK)
private val dayFormat = DateTimeFormatter.ofPattern("dd", Locale.UK)
private val monthFormat = DateTimeFormatter.ofPattern("MMM", Locale.UK)

// Converts a database appointment to the screen version.
// Also works out whether it is still upcoming.
fun AppointmentEntity.toUi(now: LocalDateTime = LocalDateTime.now()): AppointmentUi {
    val start = LocalDateTime.parse(startsAt)
    val end = start.plusMinutes(durationMinutes.toLong())
    val status = when (status) {
        "CANCELLED" -> AppointmentStatus.Cancelled
        "ATTENDED" -> AppointmentStatus.Attended
        else -> AppointmentStatus.Booked
    }
    return AppointmentUi(
        id = id,
        title = title,
        clinician = clinician,
        place = location,
        placeDetail = locationAddress,
        dateTime = start.format(shortFormat),
        longDate = start.format(longFormat),
        timeRange = "${start.format(timeFormat)} to ${end.format(timeFormat)} ($durationMinutes minutes)",
        dayOfMonth = start.format(dayFormat),
        monthShort = start.format(monthFormat).uppercase(Locale.UK),
        type = when (type) {
            "PHONE" -> AppointmentType.Phone
            "VIDEO" -> AppointmentType.Video
            else -> AppointmentType.InPerson
        },
        status = status,
        notes = notes,
        isUpcoming = start.isAfter(now) && status == AppointmentStatus.Booked,
        startsAt = start,
    )
}

// Converts a medicine row to the small object the order screen shows.
fun MedicationEntity.toUi() = MedicineUi(id, name, "$instructions · $quantity")

// ---------- Preview data only

object SampleData {
    val upcoming = listOf(
        AppointmentEntity(1, 1, "Blood pressure review", "Dr Sarah Patel (GP)", "Riverside Medical Centre", "12 Station Road, Maidstone ME14 1AB", "2026-12-08T10:30", 15, "IN_PERSON", "BOOKED", "Bring your home blood pressure readings."),
        AppointmentEntity(2, 1, "Blood test results call", "James Okafor (Practice Nurse)", "Telephone appointment", "We will call 07700 900123", "2026-12-18T14:15", 10, "PHONE", "BOOKED", "The nurse will call about your results."),
    ).map { it.toUi(LocalDateTime.of(2026, 12, 2, 9, 0)) }

    val repeatMedicines = listOf(
        MedicineUi(1, "Amlodipine 5mg tablets", "Take ONE tablet once a day · 28 tablets"),
        MedicineUi(2, "Clenil Modulite 100micrograms/dose inhaler", "Inhale TWO puffs twice a day · 1 x 200 dose inhaler"),
        MedicineUi(3, "Salbutamol 100micrograms/dose inhaler", "Inhale ONE or TWO puffs when needed · 1 x 200 dose inhaler"),
    )
}
