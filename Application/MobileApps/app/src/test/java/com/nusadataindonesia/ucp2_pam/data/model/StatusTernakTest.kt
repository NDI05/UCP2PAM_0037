package com.nusadataindonesia.ucp2_pam.data.model

import org.junit.Assert.assertEquals
import org.junit.Test

class StatusTernakTest {

    @Test
    fun `wire values map to enum`() {
        assertEquals(StatusTernak.TERSEDIA, StatusTernak.fromWire("tersedia"))
        assertEquals(StatusTernak.TERJUAL, StatusTernak.fromWire("terjual"))
        assertEquals(StatusTernak.TERJUAL, StatusTernak.fromWire("  TERJUAL  "))
    }

    @Test
    fun `unknown or missing values fall back to tersedia`() {
        assertEquals(StatusTernak.TERSEDIA, StatusTernak.fromWire("dijual"))
        assertEquals(StatusTernak.TERSEDIA, StatusTernak.fromWire(null))
        assertEquals(StatusTernak.TERSEDIA, StatusTernak.fromWire(""))
    }

    @Test
    fun `wire value is lowercase contract value`() {
        assertEquals("tersedia", StatusTernak.TERSEDIA.wireValue)
        assertEquals("terjual", StatusTernak.TERJUAL.wireValue)
    }
}
