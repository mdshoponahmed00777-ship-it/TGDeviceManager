package com.tg.devicemanager

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log

/**
 * Runs only after the user manually enables Android Notification Access
 * and explicitly enables sharing inside this app.
 */
class NotificationMonitorService : NotificationListenerService() {
    override fun onNotificationPosted(sbn: StatusBarNotification) {
        super.onNotificationPosted(sbn)

        val appContext = applicationContext
        val consent = ConsentManager(appContext)
        if (!consent.consentAccepted || !consent.sharingEnabled) return
        if (sbn.packageName == appContext.packageName) return

        val store = SecureStore(appContext)
        val bot = TelegramBot(store)
        if (!bot.isConfigured()) return

        val appName = try {
            packageManager.getApplicationLabel(
                packageManager.getApplicationInfo(sbn.packageName, 0)
            ).toString()
        } catch (_: Exception) {
            sbn.packageName
        }

        val extras = sbn.notification.extras
        val sender = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()
            ?.take(160).orEmpty()
        val contentAllowed = consent.contentSharingEnabled
        val rawContent = if (contentAllowed) {
            extras.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty()
        } else ""

        // Reduce accidental exposure of common one-time codes.
        val safeContent = redactLikelyOtp(rawContent).take(500)

        val message = buildString {
            appendLine("TG Device Manager notification")
            appendLine("Device: ${android.os.Build.MODEL}")
            appendLine("App: ${appName.take(100)}")
            if (sender.isNotBlank()) appendLine("Sender: $sender")
            if (contentAllowed && safeContent.isNotBlank()) appendLine("Content: $safeContent")
            append("Content sharing: ${if (contentAllowed) "ON" else "OFF"}")
        }

        bot.send(message) { success, status ->
            if (!success) Log.w("TGDeviceManager", status)
        }
    }

    private fun redactLikelyOtp(text: String): String {
        return text.replace(Regex("(?<!\\d)\\d{4,8}(?!\\d)"), "[number hidden]")
    }
}
