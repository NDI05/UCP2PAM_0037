package com.nusadataindonesia.ucp2_pam.domain

import com.nusadataindonesia.ucp2_pam.data.model.StatusTernak
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HewanFormValidatorTest {

    @Test
    fun `complete form is valid`() {
        val result = HewanFormValidator.validate(
            nama = "Sapi Lembu",
            jenisPilihan = JenisPilihan.SAPI,
            jenisLainnya = "",
            hargaRaw = "18500000",
        )
        assertTrue(result.isValid)
        assertNull(result.nameError)
        assertNull(result.typeError)
        assertNull(result.priceError)
        assertEquals(18_500_000L, result.price)
    }

    @Test
    fun `blank name is rejected`() {
        val result = HewanFormValidator.validate("   ", JenisPilihan.SAPI, "", "1000")
        assertFalse(result.isValid)
        assertEquals(FormFieldError.NAME_REQUIRED, result.nameError)
    }

    @Test
    fun `type is required`() {
        val result = HewanFormValidator.validate("Sapi", null, "", "1000")
        assertEquals(FormFieldError.TYPE_REQUIRED, result.typeError)
    }

    @Test
    fun `custom type is required when lainnya is selected`() {
        val blank = HewanFormValidator.validate("Kuda", JenisPilihan.LAINNYA, "  ", "1000")
        assertEquals(FormFieldError.CUSTOM_TYPE_REQUIRED, blank.typeError)

        val filled = HewanFormValidator.validate("Kuda", JenisPilihan.LAINNYA, " Kuda Rasa Sapi ", "1000")
        assertTrue(filled.isValid)
    }

    @Test
    fun `trimmed animal fields follow the backend character limit`() {
        val maximum = "a".repeat(HewanFormValidator.MAX_TEXT_LENGTH)
        val tooLong = maximum + "a"
        assertTrue(
            HewanFormValidator.validate(" $maximum ", JenisPilihan.LAINNYA, maximum, "1000").isValid,
        )
        val invalid = HewanFormValidator.validate(tooLong, JenisPilihan.LAINNYA, tooLong, "1000")
        assertEquals(FormFieldError.NAME_TOO_LONG, invalid.nameError)
        assertEquals(FormFieldError.CUSTOM_TYPE_TOO_LONG, invalid.typeError)
    }

    @Test
    fun `price errors map to form fields`() {
        assertEquals(
            FormFieldError.PRICE_EMPTY,
            HewanFormValidator.validate("Sapi", JenisPilihan.SAPI, "", "").priceError,
        )
        assertEquals(
            FormFieldError.PRICE_INVALID,
            HewanFormValidator.validate("Sapi", JenisPilihan.SAPI, "", "abc").priceError,
        )
        assertEquals(
            FormFieldError.PRICE_NOT_POSITIVE,
            HewanFormValidator.validate("Sapi", JenisPilihan.SAPI, "", "0").priceError,
        )
        assertEquals(
            FormFieldError.PRICE_TOO_LARGE,
            HewanFormValidator.validate("Sapi", JenisPilihan.SAPI, "", "2147483648").priceError,
        )
    }

    @Test
    fun `resolve jenis uses wire value for presets and trimmed text for lainnya`() {
        assertEquals("Sapi", HewanFormValidator.resolveJenis(JenisPilihan.SAPI, "ignored"))
        assertEquals("Kuda", HewanFormValidator.resolveJenis(JenisPilihan.LAINNYA, "  Kuda  "))
    }

    @Test
    fun `to input trims text and keeps status and date`() {
        val date = LocalDate.of(2024, 8, 12)
        val input = HewanFormValidator.toInput(
            nama = "  Sapi Lembu  ",
            jenisPilihan = JenisPilihan.LAINNYA,
            jenisLainnya = "  Sapi Bali  ",
            hargaRaw = " 18500000 ",
            status = StatusTernak.TERJUAL,
            tanggalLahir = date,
        )
        requireNotNull(input)
        assertEquals("Sapi Lembu", input.nama)
        assertEquals("Sapi Bali", input.jenis)
        assertEquals(18_500_000L, input.harga)
        assertEquals(StatusTernak.TERJUAL, input.status)
        assertEquals(date, input.tanggalLahir)
    }

    @Test
    fun `to input returns null when invalid`() {
        assertNull(
            HewanFormValidator.toInput("", null, "", "", StatusTernak.TERSEDIA, null),
        )
    }
}
