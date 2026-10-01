package com.mmushtaq04.coupoop.data.firebase

import android.util.Log
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.mmushtaq04.coupoop.data.notification.NotificationHelper

class CoupoopMessagingService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d("CoupoopMessagingService", "FCM token refreshed")
        FcmManager.registerTokenForCurrentUser()
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        Log.d("CoupoopMessagingService", "Message received from: ${message.from}")

        val title = message.notification?.title
            ?: message.data["title"]
            ?: "Coupoop"

        val body = message.notification?.body
            ?: message.data["body"]
            ?: "New partner activity!"

        val notificationId = (System.currentTimeMillis() % 100000).toInt()

        NotificationHelper.showNotification(
            context = applicationContext,
            channelId = NotificationHelper.CHANNEL_PARTNER_ACTIVITY,
            notificationId = notificationId,
            title = title,
            body = body
        )
    }
}
