
package com.tg.devicemanager

import android.os.Handler
import android.os.Looper
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

class TelegramBot {

    private val client = OkHttpClient.Builder()
        .callTimeout(20, TimeUnit.SECONDS)
        .build()

    fun isConfigured(): Boolean {
        return TelegramConfig.isConfigured()
    }

    // Sends a fixed application status message.
    fun sendStatus(
        callback: (Boolean, String) -> Unit
    ) {
        if (!isConfigured()) {
            callback(false, "Telegram configuration missing.")
            return
        }

        val body = FormBody.Builder()
            .add("chat_id", TelegramConfig.CHAT_ID)
            .add("text", "Device Manager: Application status check.")
            .build()

        val request = Request.Builder()
            .url(
                "https://api.telegram.org/bot" +
                TelegramConfig.BOT_TOKEN +
                "/sendMessage"
            )
            .post(body)
            .build()

        client.newCall(request).enqueue(object :
            okhttp3.Callback {

            override fun onFailure(
                call: okhttp3.Call,
                e: java.io.IOException
            ) {
                Handler(Looper.getMainLooper()).post {
                    callback(false, "Network request failed.")
                }
            }

            override fun onResponse(
                call: okhttp3.Call,
                response: okhttp3.Response
            ) {
                response.use {
                    val success = it.isSuccessful

                    Handler(Looper.getMainLooper()).post {
                        callback(
                            success,
                            if (success) {
                                "Status message sent."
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
