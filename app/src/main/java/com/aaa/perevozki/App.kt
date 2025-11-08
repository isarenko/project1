package com.aaa.perevozki

import android.app.Application
import com.yandex.mapkit.MapKitFactory

class App : Application() {

    override fun onCreate() {
        super.onCreate()
        MapKitFactory.setApiKey("21c424d4-1c0f-47fb-beca-dade75ab3e5f")
        MapKitFactory.initialize(this)
    }
}