package com.tg.devicemanager

import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

class TelegramBot(private val store: SecureStore) {
    private val client = OkHttpClient.Builder()
        .callTimeout(20, TimeUnit.SECONDS)
        .build()

    fun isConfigured(): Boolean =
        !store.get("bot_token").isNullOrBlank() && !store.get("chat_id").isNullOrBlank()

    fun send(text: String, callback: (Boolean, String) -> Unit) {
        val token = store.get("bot_token")
        val chatId = store.get("chat_id")
        if (token.isNullOrBlank() || chatId.isNullOrBlank()) {
            callback(false, "Telegram Bot Token এবং Chat ID সেট করা হয়নি।")
            return
        }

        // Do not log the token or message contents.
        val body = FormBody.Builder()
            .add("chat_id", chatId)
            .add("text", text.take(3900))
            .build()
        val request = Request.Builder()
            .url("https://api.telegram.org/bot$token/sendMessage")
            .post(body)
            .build()

        Thread {
            try {
                client.newCall(request).execute().use { response ->
                    callback(response.isSuccessful, if (response.isSuccessful) {
                        "Telegram-এ পাঠানো হয়েছে।"
                    } else {
                        "Telegram API error: HTTP ${response.code}"
                    })
                }
            } catch (_: Exception) {
                callback(false, "Network error: Telegram-এ পাঠানো যায়নি।")
            }
        }.start()
    }
}
