package com.ps3timer.nemo

import com.ps3timer.nemo.model.RentalPricingCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RentalPricingCalculatorTest {

    @Test
    fun rejectsNominalBelowMinimum12000() {
        assertFalse(RentalPricingCalculator.isValidCustomNominal(0L))
        assertFalse(RentalPricingCalculator.isValidCustomNominal(6_000L))
        assertFalse(RentalPricingCalculator.isValidCustomNominal(11_999L))
        assertEquals(0L, RentalPricingCalculator.calculateCustomDurationSeconds(11_999L))
        assertNull(RentalPricingCalculator.buildCustomPackage(11_999L))
    }

    @Test
    fun acceptsNominal12000AndAboveWithProportionalTime() {
        assertTrue(RentalPricingCalculator.isValidCustomNominal(12_000L))
        // Rp 12.000 -> 2 hours (7200 seconds)
        assertEquals(7_200L, RentalPricingCalculator.calculateCustomDurationSeconds(12_000L))

        // Rp 17.000 -> 2 hours 50 minutes (170 minutes = 10200 seconds)
        assertEquals(10_200L, RentalPricingCalculator.calculateCustomDurationSeconds(17_000L))
        assertEquals(
            "2 Jam 50 Menit (170 Menit)",
            RentalPricingCalculator.formatDurationReadable(10_200L)
        )

        // Rp 24.000 -> 4 hours (14400 seconds)
        assertEquals(14_400L, RentalPricingCalculator.calculateCustomDurationSeconds(24_000L))
    }

    @Test
    fun formatsClockHMSAccurately() {
        assertEquals("01:00:00", RentalPricingCalculator.formatClockHMS(3_600L))
        assertEquals("02:50:00", RentalPricingCalculator.formatClockHMS(10_200L))
        assertEquals("00:00:15", RentalPricingCalculator.formatClockHMS(15L))
        assertEquals("00:00:00", RentalPricingCalculator.formatClockHMS(0L))
    }
}
