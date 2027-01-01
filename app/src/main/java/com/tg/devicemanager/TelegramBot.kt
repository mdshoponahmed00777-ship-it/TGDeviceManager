
package com.tg.devicemanager

import android.os.Handler
import android.os.Looper
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.util.concurrent.TimeUnit

class TelegramBot(
    private val store: SecureStore
) {

    private val client = OkHttpClient.Builder()
        .callTimeout(20, TimeUnit.SECONDS)
        .build()

    fun isConfigured(): Boolean {
        val token = store.get("bot_token").orEmpty()
        val chatId = store.get("chat_id").orEmpty()

        return token.isNotBlank() && chatId.isNotBlank()
    }

    // Explicitly requested application test message only.
    fun sendTestMessage(
        callback: (Boolean, String) -> Unit
    ) {
        val token = store.get("bot_token").orEmpty()
        val chatId = store.get("chat_id").orEmpty()

        if (token.isBlank() || chatId.isBlank()) {
            callback(false, "Telegram credentials are missing.")
            return
        }

        val body = FormBody.Builder()
            .add("chat_id", chatId)
            .add("text", "TG Device Manager: Test connection successful.")
            .build()

        val request = Request.Builder()
            .url("https://api.telegram.org/bot$token/sendMessage")
            .post(body)
            .build()

        client.newCall(request).enqueue(object : okhttp3.Callback {

            private val mainHandler = Handler(Looper.getMainLooper())

            override fun onFailure(
                call: okhttp3.Call,
                e: IOException
            ) {
                mainHandler.post {
                    callback(false, "Network connection failed.")
                }
            }

            override fun onResponse(
                call: okhttp3.Call,
                response: okhttp3.Response
            ) {
                response.use {
                    val success = it.isSuccessful
                    val result = if (success) {
                        "Telegram test message sent."
                    } else {
                        "Telegram API error: HTTP ${it.code}"
                    }

                    mainHandler.post {
                        callback(success, result)
                    }
                }
            }
        })
    }
}
