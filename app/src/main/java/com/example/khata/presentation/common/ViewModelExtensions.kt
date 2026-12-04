package com.example.khata.presentation.common

import android.app.Activity
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.khata.KhataApp

fun Fragment.khataFactory(): ViewModelProvider.Factory {
    val app = requireActivity().application as KhataApp
    return KhataViewModelFactory(app.container)
}

fun Activity.khataFactory(): ViewModelProvider.Factory {
    val app = application as KhataApp
    return KhataViewModelFactory(app.container)
}
