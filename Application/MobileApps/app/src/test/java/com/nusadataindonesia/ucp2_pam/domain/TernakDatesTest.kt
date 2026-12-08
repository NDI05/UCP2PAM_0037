package com.nusadataindonesia.ucp2_pam.domain

import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Test

class TernakDatesTest {

    @Test
    fun `today follows Asia Jakarta across the UTC boundary`() {
        val clock = Clock.fixed(
            Instant.parse("2026-12-08T17:30:00Z"),
            ZoneId.of("Asia/Jakarta"),
        )

        assertEquals(LocalDate.of(2026, 12, 9), TernakDates.today(clock))
    }

    @Test
    fun `date picker millis round trip keeps the same calendar day`() {
        val dates = listOf(
            LocalDate.of(2024, 2, 29),
            LocalDate.of(2026, 1, 1),
            LocalDate.of(2026, 12, 31),
        )

        dates.forEach { date ->
            assertEquals(date, TernakDates.fromUtcMillis(TernakDates.toUtcMillis(date)))
        }
    }

    @Test
    fun `future check only rejects dates after today`() {
        val today = LocalDate.of(2026, 12, 8)

        assertEquals(false, TernakDates.isAfterToday(today.minusDays(1), today))
        assertEquals(false, TernakDates.isAfterToday(today, today))
        assertEquals(true, TernakDates.isAfterToday(today.plusDays(1), today))
    }
}
