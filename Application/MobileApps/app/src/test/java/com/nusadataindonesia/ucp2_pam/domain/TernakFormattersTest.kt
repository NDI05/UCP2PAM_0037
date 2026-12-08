package com.nusadataindonesia.ucp2_pam.domain

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TernakFormattersTest {

    @Test
    fun `rupiah uses indonesian grouping`() {
        assertEquals("Rp18.500.000", TernakFormatters.formatRupiah(18_500_000L, "Rp"))
        assertEquals("Rp0", TernakFormatters.formatRupiah(0L, "Rp"))
        assertEquals("Rp2.147.483.647", TernakFormatters.formatRupiah(Int.MAX_VALUE.toLong(), "Rp"))
    }

    @Test
    fun `date is displayed in indonesian long format`() {
        assertEquals(
            "12 Agustus 2024",
            TernakFormatters.formatTanggal(LocalDate.of(2024, 8, 12), "Belum dicatat"),
        )
        assertEquals(
            "Belum dicatat",
            TernakFormatters.formatTanggal(null, "Belum dicatat"),
        )
    }

    @Test
    fun `api date accepts plain and timestamp values`() {
        assertEquals(
            LocalDate.of(2024, 8, 12),
            TernakFormatters.parseApiDate("2024-08-12"),
        )
        assertEquals(
            LocalDate.of(2024, 8, 12),
            TernakFormatters.parseApiDate("2024-08-12T10:30:00.000Z"),
        )
        assertNull(TernakFormatters.parseApiDate("12/08/2024"))
        assertNull(TernakFormatters.parseApiDate(""))
        assertNull(TernakFormatters.parseApiDate(null))
    }

    @Test
    fun `date is serialized as iso date`() {
        assertEquals("2024-08-12", TernakFormatters.toApiDate(LocalDate.of(2024, 8, 12)))
        assertNull(TernakFormatters.toApiDate(null))
    }
}
