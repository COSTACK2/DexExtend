package com.dexextend.app

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build

class DexExtendApp : Application() {

    companion object {
        const val ACTION_STATE_CHANGED = "com.dexextend.app.STATE_CHANGED"
        const val ACTION_DISPLAY_CHANGED = "com.dexextend.app.DISPLAY_CHANGED"
        const val EXTRA_ACTIVE = "extra_active"
        const val EXTRA_DISPLAY_NAME = "extra_display_name"
        const val EXTRA_DISPLAY_CONNECTED = "extra_display_connected"

        const val NOTIFICATION_CHANNEL_ID = "dexextend_status"
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                NOTIFICATION_CHANNEL_ID,
                getString(R.string.notif_channel_name),
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(channel)
        }
    }
}
