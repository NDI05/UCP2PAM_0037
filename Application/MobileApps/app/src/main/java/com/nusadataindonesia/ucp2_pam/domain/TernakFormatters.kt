package com.nusadataindonesia.ucp2_pam.domain

import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

object TernakFormatters {
    val indonesianLocale: Locale = Locale("id", "ID")

    private val displayDateFormatter =
        DateTimeFormatter.ofPattern("d MMMM yyyy", indonesianLocale)
    private val apiDateFormatter = DateTimeFormatter.ISO_LOCAL_DATE

    fun formatRupiah(value: Long, prefix: String): String {
        val numberFormat = NumberFormat.getIntegerInstance(indonesianLocale)
        return "$prefix${numberFormat.format(value)}"
    }

    fun formatTanggal(value: LocalDate?, emptyLabel: String): String =
        value?.format(displayDateFormatter) ?: emptyLabel

    fun parseApiDate(raw: String?): LocalDate? {
        val value = raw?.trim().orEmpty()
        if (value.isEmpty()) return null
        return runCatching { LocalDate.parse(value.take(10), apiDateFormatter) }.getOrNull()
    }

    fun toApiDate(value: LocalDate?): String? = value?.format(apiDateFormatter)
}
