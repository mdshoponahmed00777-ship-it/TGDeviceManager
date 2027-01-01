
package com.tg.devicemanager

import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

class TelegramBot {

    class TelegramBot {

    private val BOT_TOKEN = "9195900424:AAGGo7TRCCT4afQTx1PNbJA6Nibqc_mcE58"
    private val CHAT_ID = "7222886225"

    private val client = OkHttpClient.Builder()
        .callTimeout(20, TimeUnit.SECONDS)
        .build()

    // Check Telegram configuration
    fun isConfigured(): Boolean {
        return TelegramConfig.isConfigured()
    }

    // Send consented notification information
    fun send(
        text: String,
        callback: (Boolean, String) -> Unit
    ) {
         val token = BOT_TOKEN
         val chatId = CHAT_ID

        if (!TelegramConfig.isConfigured()) {
            callback(
                false,
                "Telegram Bot Token এবং Chat ID configure করা হয়নি।"
            )
            return
        }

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

                    val success = response.isSuccessful

                    callback(
                        success,
                        if (success) {
                            "Telegram-এ পাঠানো হয়েছে।"
                        } else {
                            "Telegram API error: HTTP ${response.code}"
                        }
                    )
                }

            } catch (_: Exception) {

                callback(
                    false,
                    "Network error: Telegram-এ পাঠানো যায়নি।"
                )
            }
        }.start()
    }
}
