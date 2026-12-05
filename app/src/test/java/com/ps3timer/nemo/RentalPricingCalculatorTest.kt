package com.ps3timer.nemo

import com.ps3timer.nemo.model.RentalPricingCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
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
        assertEquals(7_200L, RentalPricingCalculator.calculateCustomDurationSeconds(12_000L))
        assertEquals(10_200L, RentalPricingCalculator.calculateCustomDurationSeconds(17_000L))
        assertEquals(
            "2 Jam 50 Menit (170 Menit)",
            RentalPricingCalculator.formatDurationReadable(10_200L)
        )
        assertEquals(14_400L, RentalPricingCalculator.calculateCustomDurationSeconds(24_000L))
    }

    @Test
    fun customTimeMinimum10MinutesCosts1000() {
        assertFalse(RentalPricingCalculator.isValidCustomMinutes(0L))
        assertFalse(RentalPricingCalculator.isValidCustomMinutes(5L))
        assertFalse(RentalPricingCalculator.isValidCustomMinutes(9L))
        assertNull(RentalPricingCalculator.buildCustomTimePackage(9L))

        assertTrue(RentalPricingCalculator.isValidCustomMinutes(10L))
        assertEquals(1_000L, RentalPricingCalculator.calculateCustomTimeCostRupiah(10L))
        assertEquals(2_000L, RentalPricingCalculator.calculateCustomTimeCostRupiah(20L))
        assertEquals(3_000L, RentalPricingCalculator.calculateCustomTimeCostRupiah(30L))

        val pkg = RentalPricingCalculator.buildCustomTimePackage(10L)
        assertNotNull(pkg)
        assertEquals(600L, pkg!!.durationSeconds)
        assertEquals(1_000L, pkg.nominalRupiah)
    }

    @Test
    fun formatsRupiahCleanAndClockHMSAccurately() {
        assertEquals("Rp6.000", RentalPricingCalculator.formatRupiahClean(6_000L))
        assertEquals("Rp15.000", RentalPricingCalculator.formatRupiahClean(15_000L))
        assertEquals("01:00:00", RentalPricingCalculator.formatClockHMS(3_600L))
        assertEquals("00:10:00", RentalPricingCalculator.formatClockHMS(600L))
        assertEquals("00:00:00", RentalPricingCalculator.formatClockHMS(0L))
    }
}
