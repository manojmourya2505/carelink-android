package com.inouiw.carelink.ui

// What it does: unit tests for turning database appointments into screen appointments.

import com.inouiw.carelink.data.local.AppointmentEntity
import com.inouiw.carelink.ui.model.AppointmentStatus
import com.inouiw.carelink.ui.model.AppointmentType
import com.inouiw.carelink.ui.model.toUi
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDateTime

// Checks upcoming vs past, cancelled appointments, and UK date formatting.
class AppointmentMapperTest {

    private val now = LocalDateTime.of(2026, 12, 2, 9, 0)

    private fun appointment(
        startsAt: String = "2026-12-08T10:30",
        type: String = "IN_PERSON",
        status: String = "BOOKED",
        duration: Int = 15,
    ) = AppointmentEntity(
        id = 1, patientId = 1, title = "Blood pressure review", clinician = "Dr Sarah Patel (GP)",
        location = "Riverside Medical Centre", locationAddress = "12 Station Road",
        startsAt = startsAt, durationMinutes = duration, type = type, status = status, notes = ""
    )

    @Test
    fun `booked appointment in the future is upcoming`() {
        assertTrue(appointment().toUi(now).isUpcoming)
    }

    @Test
    fun `appointment in the past is not upcoming`() {
        assertFalse(appointment(startsAt = "2026-11-24T08:20", status = "ATTENDED").toUi(now).isUpcoming)
    }

    @Test
    fun `cancelled appointment in the future is not upcoming`() {
        val ui = appointment(status = "CANCELLED").toUi(now)

        assertFalse(ui.isUpcoming)
        assertEquals(AppointmentStatus.Cancelled, ui.status)
    }

    @Test
    fun `appointment starting right now is not upcoming`() {
        assertFalse(appointment(startsAt = "2026-12-02T09:00").toUi(now).isUpcoming)
    }

    @Test
    fun `dates and times are formatted for UK users`() {
        val ui = appointment().toUi(now)

        assertEquals("Tue 8 Dec 2026 · 10:30", ui.dateTime)
        assertEquals("Tuesday 8 December 2026", ui.longDate)
        assertEquals("10:30 to 10:45 (15 minutes)", ui.timeRange)
        assertEquals("08", ui.dayOfMonth)
        assertEquals("DEC", ui.monthShort)
    }

    @Test
    fun `appointment type is mapped from the database value`() {
        assertEquals(AppointmentType.Phone, appointment(type = "PHONE").toUi(now).type)
        assertEquals(AppointmentType.Video, appointment(type = "VIDEO").toUi(now).type)
        assertEquals(AppointmentType.InPerson, appointment(type = "IN_PERSON").toUi(now).type)
    }
}
