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
    fun customTimeMinimum5MinutesCosts1000() {
        assertFalse(RentalPricingCalculator.isValidCustomMinutes(0L))
        assertFalse(RentalPricingCalculator.isValidCustomMinutes(4L))
        assertNull(RentalPricingCalculator.buildCustomTimePackage(4L))

        assertTrue(RentalPricingCalculator.isValidCustomMinutes(5L))
        assertEquals(1_000L, RentalPricingCalculator.calculateCustomTimeCostRupiah(5L))
        assertEquals(2_000L, RentalPricingCalculator.calculateCustomTimeCostRupiah(10L))
        assertEquals(3_000L, RentalPricingCalculator.calculateCustomTimeCostRupiah(15L))

        val pkg = RentalPricingCalculator.buildCustomTimePackage(5L)
        assertNotNull(pkg)
        assertEquals(300L, pkg!!.durationSeconds)
        assertEquals(1_000L, pkg.nominalRupiah)
    }

    @Test
    fun formatsClockHMSAccurately() {
        assertEquals("01:00:00", RentalPricingCalculator.formatClockHMS(3_600L))
        assertEquals("02:50:00", RentalPricingCalculator.formatClockHMS(10_200L))
        assertEquals("00:00:15", RentalPricingCalculator.formatClockHMS(15L))
        assertEquals("00:00:00", RentalPricingCalculator.formatClockHMS(0L))
    }
}
