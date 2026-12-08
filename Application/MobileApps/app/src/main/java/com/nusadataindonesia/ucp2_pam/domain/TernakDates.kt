package com.nusadataindonesia.ucp2_pam.domain

import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset

/**
 * Batas tanggal ternak mengikuti kalender Asia/Jakarta, bukan zona waktu perangkat.
 *
 * Material3 DatePicker memakai UTC-midnight untuk merepresentasikan satu tanggal.
 * Konversi di bawah menjaga tanggal tetap sama (tidak bergeser satu hari) dan
 * tidak pernah mengubah LocalDate menjadi timestamp untuk payload API.
 */
object TernakDates {
    val jakartaZone: ZoneId = ZoneId.of("Asia/Jakarta")

    fun today(clock: Clock = Clock.system(jakartaZone)): LocalDate = LocalDate.now(clock)

    fun isAfterToday(date: LocalDate, today: LocalDate): Boolean = date.isAfter(today)

    fun toUtcMillis(date: LocalDate): Long =
        date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

    fun fromUtcMillis(millis: Long): LocalDate =
        Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
}
