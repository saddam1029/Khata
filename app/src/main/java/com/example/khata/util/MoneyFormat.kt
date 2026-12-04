package com.example.khata.util

import java.text.NumberFormat
import java.util.Locale

object MoneyFormat {
    private val numberFormat: NumberFormat = NumberFormat.getNumberInstance(Locale.US).apply {
        maximumFractionDigits = 0
        minimumFractionDigits = 0
    }

    fun rs(amount: Double): String = "Rs. ${numberFormat.format(amount)}"

    fun parse(input: String): Double {
        val cleaned = input.replace(",", "").replace("Rs.", "", ignoreCase = true).trim()
        return cleaned.toDoubleOrNull() ?: 0.0
    }
}
