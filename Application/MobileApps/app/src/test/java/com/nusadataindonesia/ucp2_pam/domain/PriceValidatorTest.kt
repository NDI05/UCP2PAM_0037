package com.nusadataindonesia.ucp2_pam.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class PriceValidatorTest {

    @Test
    fun `empty input is rejected as empty`() {
        assertEquals(PriceResult.Empty, PriceValidator.validate(""))
        assertEquals(PriceResult.Empty, PriceValidator.validate("   "))
    }

    @Test
    fun `non digit input is invalid`() {
        assertEquals(PriceResult.InvalidFormat, PriceValidator.validate("abc"))
        assertEquals(PriceResult.InvalidFormat, PriceValidator.validate("12.500"))
        assertEquals(PriceResult.InvalidFormat, PriceValidator.validate("-5"))
        assertEquals(PriceResult.InvalidFormat, PriceValidator.validate("1 000"))
    }

    @Test
    fun `zero is not positive`() {
        assertEquals(PriceResult.NotPositive, PriceValidator.validate("0"))
        assertEquals(PriceResult.NotPositive, PriceValidator.validate("0000"))
    }

    @Test
    fun `valid price ignores surrounding whitespace and leading zeroes`() {
        assertEquals(PriceResult.Valid(1_000L), PriceValidator.validate(" 01000 "))
        assertEquals(PriceResult.Valid(18_500_000L), PriceValidator.validate("18500000"))
    }

    @Test
    fun `backend integer limit is enforced`() {
        assertEquals(PriceResult.Valid(Int.MAX_VALUE.toLong()), PriceValidator.validate("2147483647"))
        assertEquals(PriceResult.TooLarge, PriceValidator.validate("2147483648"))
        assertEquals(PriceResult.TooLarge, PriceValidator.validate("99999999999999999999"))
    }
}
