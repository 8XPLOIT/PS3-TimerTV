package com.ps3timertv.nemo.model

import java.text.NumberFormat
import java.util.Locale

data class RentalPackage(
    val title: String,
    val nominalRupiah: Long,
    val durationSeconds: Long,
    val isPayAsYouGo: Boolean = false
)

object RentalPricingCalculator {

    const val MIN_CUSTOM_HOURS = 1L
    const val COST_PER_HOUR_RUPIAH = 6_000L
    const val COST_PER_MINUTE_RUPIAH = 100L
    const val MIN_PAYG_TOTAL_RUPIAH = 6_000L
    private const val SECONDS_PER_HOUR = 3_600L

    val PRESET_1_HOUR = RentalPackage(
        title = "1 Jam - Rp6000,-",
        nominalRupiah = 6_000L,
        durationSeconds = 1 * SECONDS_PER_HOUR
    )

    val PRESET_2_HOUR = RentalPackage(
        title = "2 Jam - Rp12.000,-",
        nominalRupiah = 12_000L,
        durationSeconds = 2 * SECONDS_PER_HOUR
    )

    val PRESET_3_HOUR = RentalPackage(
        title = "3 Jam - Rp15.000,-",
        nominalRupiah = 15_000L,
        durationSeconds = 3 * SECONDS_PER_HOUR
    )

    val PRESET_4_HOUR = RentalPackage(
        title = "4 Jam - Rp24.000,-",
        nominalRupiah = 24_000L,
        durationSeconds = 4 * SECONDS_PER_HOUR
    )

    val PRESET_5_HOUR = RentalPackage(
        title = "5 Jam - Rp30.000,-",
        nominalRupiah = 30_000L,
        durationSeconds = 5 * SECONDS_PER_HOUR
    )

    val UP_TO_YOU_PACKAGE = RentalPackage(
        title = "Up To You",
        nominalRupiah = 0L,
        durationSeconds = 0L,
        isPayAsYouGo = true
    )

    fun isValidCustomHours(hours: Long): Boolean {
        return hours >= MIN_CUSTOM_HOURS
    }

    fun calculateCustomHoursCostRupiah(hours: Long): Long {
        if (!isValidCustomHours(hours)) return 0L
        return hours * COST_PER_HOUR_RUPIAH
    }

    fun calculateCustomHoursDurationSeconds(hours: Long): Long {
        if (!isValidCustomHours(hours)) return 0L
        return hours * SECONDS_PER_HOUR
    }

    fun buildCustomHoursPackage(hours: Long): RentalPackage? {
        if (!isValidCustomHours(hours)) return null
        val cost = calculateCustomHoursCostRupiah(hours)
        return RentalPackage(
            title = "Custom $hours Jam - ${formatTotalCostRupiah(cost)}",
            nominalRupiah = cost,
            durationSeconds = calculateCustomHoursDurationSeconds(hours)
        )
    }

    fun calculatePayAsYouGoRunningCost(elapsedSeconds: Long): Long {
        val safeSec = elapsedSeconds.coerceAtLeast(0L)
        return (safeSec / 60L) * COST_PER_MINUTE_RUPIAH
    }

    fun calculatePayAsYouGoFinalCost(elapsedSeconds: Long): Long {
        return calculatePayAsYouGoRunningCost(elapsedSeconds).coerceAtLeast(MIN_PAYG_TOTAL_RUPIAH)
    }

    fun formatDurationReadable(totalSeconds: Long): String {
        if (totalSeconds <= 0L) return "0 Menit"
        val hours = totalSeconds / 3600L
        val minutes = (totalSeconds % 3600L) / 60L
        val seconds = totalSeconds % 60L
        val totalMinutes = totalSeconds / 60L

        val parts = mutableListOf<String>()
        if (hours > 0L) parts.add("$hours Jam")
        if (minutes > 0L) parts.add("$minutes Menit")
        if (seconds > 0L) parts.add("$seconds Detik")

        return "${parts.joinToString(" ")} ($totalMinutes Menit)"
    }

    fun formatClockHMS(totalSeconds: Long): String {
        val safeSeconds = totalSeconds.coerceAtLeast(0L)
        val hours = safeSeconds / 3600L
        val minutes = (safeSeconds % 3600L) / 60L
        val seconds = safeSeconds % 60L
        return String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
    }

    fun formatTotalCostRupiah(amount: Long): String {
        val formatter = NumberFormat.getInstance(Locale("in", "ID"))
        return "Rp${formatter.format(amount)},-"
    }
}
