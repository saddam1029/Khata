package com.example.khata.util

import android.view.View
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import com.example.khata.R

fun View.applyScreenInsets(padBottom: Boolean, includeIme: Boolean = false) {
    ViewCompat.setOnApplyWindowInsetsListener(this) { view, insets ->
        val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
        val imeBottom = insets.getInsets(WindowInsetsCompat.Type.ime()).bottom
        val topGap = resources.getDimensionPixelSize(R.dimen.screen_top_gap)
        val bottom = when {
            !padBottom -> 0
            includeIme -> maxOf(bars.bottom, imeBottom)
            else -> bars.bottom
        }
        view.updatePadding(top = bars.top + topGap, bottom = bottom)
        insets
    }
    ViewCompat.requestApplyInsets(this)
}
