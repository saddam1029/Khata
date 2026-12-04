package com.example.khata.util

import java.text.NumberFormat
import java.util.Locale

object MoneyFormat {
    private val numberFormat: NumberFormat = NumberFormat.getNumberInstance(Locale.US).apply {
        maximumFractionDigits = 0
        minimumFractionDigits = 0
    }

    fun rs(amount: Long): String = "Rs. ${numberFormat.format(amount)}"

    fun parseLong(input: String): Long? {
        val cleaned = input.replace(",", "").replace("Rs.", "", ignoreCase = true).trim()
        if (cleaned.isEmpty()) return null
        return cleaned.toLongOrNull()
    }
}
