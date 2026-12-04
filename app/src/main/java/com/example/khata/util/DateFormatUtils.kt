package com.example.khata.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object DateFormatUtils {
    private val displayFormat = SimpleDateFormat("dd MMM yyyy", Locale.US)

    fun format(millis: Long): String = displayFormat.format(Date(millis))
}
