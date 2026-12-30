package com.example.ninora

import android.app.Application
import com.example.ninora.feature.notifications.NinoraNotificationChannels
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class NinoraApp : Application() {
    override fun onCreate() {
        super.onCreate()
        NinoraNotificationChannels.ensureCreated(this)
    }
}
