package com.example.ui.components

import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

private val idLocale = Locale("in", "ID")

fun formatRupiah(amount: Long): String {
    val formatter = NumberFormat.getNumberInstance(idLocale)
    val prefix = if (amount < 0) "-Rp " else "Rp "
    return prefix + formatter.format(abs(amount))
}

fun formatRupiahCompact(amount: Long): String {
    val absVal = abs(amount).toDouble()
    val sign = if (amount < 0) "-" else ""
    return when {
        absVal >= 1_000_000_000 -> String.format(idLocale, "%sRp %.2fM", sign, absVal / 1_000_000_000.0)
        absVal >= 1_000_000 -> String.format(idLocale, "%sRp %.1fjt", sign, absVal / 1_000_000.0)
        absVal >= 1_000 -> String.format(idLocale, "%sRp %.0frb", sign, absVal / 1_000.0)
        else -> "${sign}Rp ${abs(amount)}"
    }
}

fun formatKm(km: Int): String {
    val formatter = NumberFormat.getNumberInstance(idLocale)
    return "${formatter.format(km)} km"
}

fun formatTon(ton: Double): String {
    return if (ton % 1.0 == 0.0) "${ton.roundToInt()}T" else String.format(idLocale, "%.1fT", ton)
}
