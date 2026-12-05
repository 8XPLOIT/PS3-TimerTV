package com.ps3timer.nemo.model

import java.text.NumberFormat
import java.util.Locale

data class RentalPackage(
    val title: String,
    val nominalRupiah: Long,
    val durationSeconds: Long
)

object RentalPricingCalculator {

    const val MIN_CUSTOM_NOMINAL = 12_000L
    private const val BASE_HOURLY_RATE = 6_000L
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

    fun isValidCustomNominal(nominalRupiah: Long): Boolean {
        return nominalRupiah >= MIN_CUSTOM_NOMINAL
    }

    /**
     * Proportional rate based on Rp 6.000/hour (Rp 100/minute, 0.6s per Rp 1).
     * Rejects any amount below Rp 12.000 by returning 0.
     */
    fun calculateCustomDurationSeconds(nominalRupiah: Long): Long {
        if (!isValidCustomNominal(nominalRupiah)) return 0L
        return (nominalRupiah * SECONDS_PER_HOUR) / BASE_HOURLY_RATE
    }

    fun buildCustomPackage(nominalRupiah: Long): RentalPackage? {
        val seconds = calculateCustomDurationSeconds(nominalRupiah)
        if (seconds <= 0L) return null
        return RentalPackage(
            title = "Custom - ${formatRupiah(nominalRupiah)}",
            nominalRupiah = nominalRupiah,
            durationSeconds = seconds
        )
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

        val humanText = parts.joinToString(" ")
        return "$humanText ($totalMinutes Menit)"
    }

    fun formatClockHMS(totalSeconds: Long): String {
        val safeSeconds = totalSeconds.coerceAtLeast(0L)
        val hours = safeSeconds / 3600L
        val minutes = (safeSeconds % 3600L) / 60L
        val seconds = safeSeconds % 60L
        return String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
    }

    fun formatRupiah(amount: Long): String {
        val formatter = NumberFormat.getInstance(Locale("in", "ID"))
        return "Rp ${formatter.format(amount)},-"
    }
}
