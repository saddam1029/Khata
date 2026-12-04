package com.example.khata

import android.app.Application
import com.example.khata.di.AppContainer

class KhataApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
