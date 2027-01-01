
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
        return store.get("bot_token").orEmpty().isNotBlank() &&
               store.get("chat_id").orEmpty().isNotBlank()
    }

    fun sendTestMessage(
        callback: (Boolean, String) -> Unit
    ) {
        val token = store.get("bot_token").orEmpty()
        val chatId = store.get("chat_id").orEmpty()

        if (token.isBlank() || chatId.isBlank()) {
            callback(false, "Bot Token অথবা Chat ID পাওয়া যায়নি।")
            return
        }

        val body = FormBody.Builder()
            .add("chat_id", chatId)
            .add(
                "text",
                "TG Device Manager: Telegram connection test successful."
            )
            .build()

        val request = Request.Builder()
            .url("https://api.telegram.org/bot$token/sendMessage")
            .post(body)
            .build()

        client.newCall(request).enqueue(object : okhttp3.Callback {

            private val handler = Handler(Looper.getMainLooper())

            override fun onFailure(
                call: okhttp3.Call,
                e: IOException
            ) {
                handler.post {
                    callback(false, "Network connection failed.")
                }
            }

            override fun onResponse(
                call: okhttp3.Call,
                response: okhttp3.Response
            ) {
                response.use {
                    val success = it.isSuccessful

                    handler.post {
                        callback(
                            success,
                            if (success) {
                                "Telegram message successfully sent."
                            } else {
                                "Telegram API error: HTTP ${it.code}"
                            }
                        )
                    }
                }
            }
        })
    }
}
