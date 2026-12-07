package com.ps3timertv.nemo

import com.ps3timertv.nemo.model.RentalPricingCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RentalPricingCalculatorTest {

    @Test
    fun calculatesPresetAndCustomHoursPricing() {
        assertEquals(6_000L, RentalPricingCalculator.PRESET_1_HOUR.nominalRupiah)
        assertEquals(24_000L, RentalPricingCalculator.PRESET_4_HOUR.nominalRupiah)
        assertEquals(30_000L, RentalPricingCalculator.PRESET_5_HOUR.nominalRupiah)

        assertFalse(RentalPricingCalculator.isValidCustomHours(0L))
        assertNull(RentalPricingCalculator.buildCustomHoursPackage(0L))

        assertTrue(RentalPricingCalculator.isValidCustomHours(12L))
        assertEquals(72_000L, RentalPricingCalculator.calculateCustomHoursCostRupiah(12L))
        val pkg12 = RentalPricingCalculator.buildCustomHoursPackage(12L)
        assertNotNull(pkg12)
        assertEquals(72_000L, pkg12!!.nominalRupiah)
        assertEquals(43_200L, pkg12.durationSeconds)
    }

    @Test
    fun calculatesPayAsYouGoRunningCostPerMinuteAndFinalMinimum6000() {
        assertEquals(0L, RentalPricingCalculator.calculatePayAsYouGoRunningCost(59L))
        assertEquals(100L, RentalPricingCalculator.calculatePayAsYouGoRunningCost(60L))
        assertEquals(200L, RentalPricingCalculator.calculatePayAsYouGoRunningCost(125L))

        assertEquals(6_000L, RentalPricingCalculator.calculatePayAsYouGoFinalCost(60L))
        assertEquals(6_500L, RentalPricingCalculator.calculatePayAsYouGoFinalCost(3_900L))
    }
}
