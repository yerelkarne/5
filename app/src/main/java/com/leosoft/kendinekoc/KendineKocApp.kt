package com.leosoft.kendinekoc

import android.app.Application
import com.google.android.gms.ads.MobileAds
import dagger.hilt.android.HiltAndroidApp
import com.leosoft.kendinekoc.worker.ReminderScheduler

@HiltAndroidApp
class KendineKocApp : Application() {
    override fun onCreate() {
        super.onCreate()
        MobileAds.initialize(this)
        ReminderScheduler.schedule(this)
    }
}
