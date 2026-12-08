package com.smartautoreply.app.service

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log
import com.smartautoreply.app.SmartAutoReplyApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Receives notifications after the user grants "Notification access".
 * Only WhatsApp / WhatsApp Business notifications are inspected; everything else is ignored immediately.
 */
class AutoReplyNotificationListener : NotificationListenerService() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onListenerConnected() {
        connected = true
    }

    override fun onListenerDisconnected() {
        connected = false
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        if (sbn.packageName !in WhatsAppNotificationParser.PACKAGES) return
        val event = try {
            WhatsAppNotificationParser.parse(sbn)
        } catch (t: Throwable) {
            Log.w("AutoReplyListener", "Could not parse notification", t)
            null
        } ?: return
        val engine = (application as SmartAutoReplyApp).container.replyEngine
        val notifier = (application as SmartAutoReplyApp).container.notifier
        scope.launch {
            val done = engine.handle(event) ?: return@launch
            if (!done.hideEcho) return@launch
            // WhatsApp re-posts the chat notification with our reply in it. Give it a moment, then
            // remove it and show a quiet summary with the sender's message instead.
            delay(1_500)
            try {
                cancelNotification(done.notificationKey)
            } catch (t: Throwable) {
                Log.w("AutoReplyListener", "Could not dismiss WhatsApp notification", t)
            }
            notifier.autoRepliedMessage(done.conversationKey, done.sender, done.messageText, done.contentIntent, done.modeName)
        }
    }

    override fun onDestroy() {
        connected = false
        scope.cancel()
        super.onDestroy()
    }

    companion object {
        @Volatile
        var connected: Boolean = false
            private set
    }
}
