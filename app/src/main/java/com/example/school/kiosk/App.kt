package com.example.school.kiosk

import android.app.Application
import android.util.Log

class App : Application() {
    override fun onCreate() {
        super.onCreate()
        FaceSdk.start(this) { ok, message -> Log.i("pickup-point-tablet", "engine ready=$ok ($message)") }
    }
}
