package com.example.mapsproxy

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.drawable.Icon
import android.os.Build
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log
import androidx.core.app.NotificationCompat

class MapNotificationListener : NotificationListenerService() {

    private val TAG = "MapsProxyListener"
    private val CHANNEL_ID = "maps_proxy_channel"
    private val NOTIFICATION_ID = 9999

    // 🌟 Keeps track of the last instruction to prevent continuous spamming
    private var lastNotificationText = ""

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        super.onNotificationPosted(sbn)

        if (sbn == null) return

        if (sbn.packageName == "com.google.android.apps.maps") {
            val extras = sbn.notification.extras ?: return

            val titleCharSequence = extras.getCharSequence("android.title")
            val subTextCharSequence = extras.getCharSequence("android.subText")

            val finalTitle = titleCharSequence?.toString()?.trim() ?: ""
            val finalETA = subTextCharSequence?.toString()?.trim() ?: ""

            if (finalTitle.isBlank()) return

            // 🌟 FILTER: If the turn instruction is exactly the same as before, skip it!
            if (finalTitle == lastNotificationText) {
                // Log.d(TAG, "Suppressed duplicate notification update: $finalTitle")
                return
            }

            // Update our tracker with the new instruction text
            lastNotificationText = finalTitle

            // Extract the direction layout arrow icons
            var navigationIcon: Icon? = null
            var navigationBitmap: Bitmap? = null

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                navigationIcon = extras.getParcelable("android.largeIcon", Icon::class.java)
            } else {
                navigationBitmap = extras.get("android.largeIcon") as? Bitmap
            }

            Log.d(TAG, "🌟 New unique direction captured: $finalTitle")

            // Trigger the local notification pass-through package
            postLocalNotification(finalTitle, finalETA, navigationIcon, navigationBitmap)
        }
    }

    private fun postLocalNotification(title: String, eta: String, routeIcon: Icon?, routeBitmap: Bitmap?) {
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val builder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_menu_compass)
            .setContentTitle("$title")
            .setContentText("$title")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && routeIcon != null) {
            builder.setLargeIcon(routeIcon)
        } else if (routeBitmap != null) {
            builder.setLargeIcon(routeBitmap)
        }

        notificationManager.notify(NOTIFICATION_ID, builder.build())
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "Maps Proxy Stream"
            val descriptionText = "Displays forwarded real-time Google Maps directions"
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(CHANNEL_ID, name, importance).apply {
                description = descriptionText
            }

            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }
}