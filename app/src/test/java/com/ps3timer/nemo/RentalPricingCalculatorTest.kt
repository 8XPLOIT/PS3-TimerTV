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
    fun rejectsNominalBelowMinimum6000() {
        assertFalse(RentalPricingCalculator.isValidCustomNominal(5_900L))
        assertEquals(0L, RentalPricingCalculator.calculateCustomDurationSeconds(5_900L))
        assertNull(RentalPricingCalculator.buildCustomPackage(5_900L))
    }

    @Test
    fun calculatesOddCustomNominal6100As61Minutes() {
        assertTrue(RentalPricingCalculator.isValidCustomNominal(6_100L))
        assertEquals(61L * 60L, RentalPricingCalculator.calculateCustomDurationSeconds(6_100L))
        val pkg = RentalPricingCalculator.buildCustomPackage(6_100L)
        assertNotNull(pkg)
        assertEquals(6_100L, pkg!!.nominalRupiah)
        assertEquals(3_660L, pkg.durationSeconds)
    }

    @Test
    fun calculatesCustomTimeBlocks() {
        assertFalse(RentalPricingCalculator.isValidCustomMinutes(5L))
        assertEquals(1_000L, RentalPricingCalculator.calculateCustomTimeCostRupiah(10L))
        assertEquals(2_000L, RentalPricingCalculator.calculateCustomTimeCostRupiah(15L))
        assertEquals(3_000L, RentalPricingCalculator.calculateCustomTimeCostRupiah(30L))
    }

    @Test
    fun calculatesPayAsYouGoRunningCostPerMinuteAndFinalMinimum6000() {
        assertEquals(0L, RentalPricingCalculator.calculatePayAsYouGoRunningCost(59L))
        assertEquals(100L, RentalPricingCalculator.calculatePayAsYouGoRunningCost(60L))
        assertEquals(200L, RentalPricingCalculator.calculatePayAsYouGoRunningCost(125L))

        assertEquals(6_000L, RentalPricingCalculator.calculatePayAsYouGoFinalCost(60L))
        assertEquals(6_000L, RentalPricingCalculator.calculatePayAsYouGoFinalCost(3_600L))
        assertEquals(6_500L, RentalPricingCalculator.calculatePayAsYouGoFinalCost(3_900L))
    }
}
