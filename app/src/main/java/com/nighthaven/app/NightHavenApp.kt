package com.nighthaven.app

import android.app.Application
import com.nighthaven.app.data.NightHavenRepository

class NightHavenApp : Application() {
    override fun onCreate() {
        super.onCreate()
        NightHavenRepository.init(this)
    }
}
