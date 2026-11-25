package com.medget.app

import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.medget.AndroidPlatform
import com.medget.Notifier
import com.medget.NotifyChannel
import com.medget.PushTokens

/**
 * Receives FCM pushes. The backend sends a data message with `title`, `body`, optional `orderId`
 * and `channel` ("orders" or "offers"); see docs/API.md.
 */
class MedgetMessagingService : FirebaseMessagingService() {

    @Suppress("OVERRIDE_DEPRECATION")
    override fun onNewToken(token: String) {
        PushTokens.token.value = token
    }

    override fun onMessageReceived(message: RemoteMessage) {
        AndroidPlatform.init(applicationContext)
        Notifier.smallIcon = R.drawable.ic_stat_medget
        val data = message.data
        val title = data["title"] ?: message.notification?.title ?: return
        val body = data["body"] ?: message.notification?.body.orEmpty()
        val orderId = data["orderId"]
        val channel = if (data["channel"] == "offers") NotifyChannel.Offers else NotifyChannel.Orders
        Notifier.show((orderId ?: message.messageId ?: title).hashCode(), title, body, channel, orderId)
        // Lets an open app refresh orders and notifications right away.
        PushTokens.messages.tryEmit(Unit)
    }
}
