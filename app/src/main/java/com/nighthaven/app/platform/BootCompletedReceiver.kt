package com.nighthaven.app.platform

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.nighthaven.app.data.NightHavenRepository

class BootCompletedReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action == Intent.ACTION_BOOT_COMPLETED ||
            intent?.action == Intent.ACTION_MY_PACKAGE_REPLACED
        ) {
            NightHavenRepository.init(context)
            if (NightHavenRepository.state.value.settings.keepAliveNotification) {
                NightKeepAliveService.start(context)
            }
        }
    }
}
