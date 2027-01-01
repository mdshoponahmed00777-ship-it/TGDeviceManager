
package com.tg.devicemanager

import android.os.Bundle
import android.text.InputType
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import android.graphics.Color
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText

class MainActivity : AppCompatActivity() {

    private lateinit var store: SecureStore
    private lateinit var bot: TelegramBot
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        store = SecureStore(this)
        bot = TelegramBot(store)

        buildUi()
    }

    private fun buildUi() {

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 40, 32, 32)
            setBackgroundColor(Color.rgb(7, 19, 13))
        }

        val scroll = ScrollView(this)

        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        fun label(
            text: String,
            size: Float = 16f
        ): TextView {
            return TextView(this).apply {
                this.text = text
                textSize = size
                setTextColor(Color.rgb(220, 245, 225))
                setPadding(0, 12, 0, 12)
            }
        }

        fun button(
            text: String,
            action: () -> Unit
        ) {
            val b = MaterialButton(this).apply {
                this.text = text
                setOnClickListener { action() }
            }

            panel.addView(
                b,
                LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply {
                    bottomMargin = 12
                }
            )
        }

        panel.addView(
            label("TG DEVICE MANAGER", 26f)
        )

        panel.addView(
            label("Android • Telegram Integration")
        )

        status = label("", 14f)
        panel.addView(status)

        button("Configure Telegram Bot") {
            showCredentialsDialog()
        }

        button("Send Telegram Test Message") {

            if (!bot.isConfigured()) {
                Toast.makeText(
                    this,
                    "আগে Bot Token এবং Chat ID সেট করুন।",
                    Toast.LENGTH_LONG
                ).show()

                return@button
            }

            bot.sendTestMessage { success, message ->

                Toast.makeText(
                    this@MainActivity,
                    message,
                    Toast.LENGTH_LONG
                ).show()

                updateStatus()
            }
        }

        button("Clear Telegram Credentials") {

            store.removeCredentials()

            updateStatus()

            Toast.makeText(
                this,
                "Telegram credentials cleared.",
                Toast.LENGTH_LONG
            ).show()
        }

        panel.addView(
            label(
                "Privacy: This application sends only an explicitly " +
                "requested test message. It does not collect keyboard " +
                "input or forward private notifications.",
                12f
            )
        )

        scroll.addView(panel)
        root.addView(scroll)

        setContentView(root)

        updateStatus()
    }

    private fun updateStatus() {

        status.text =
            "Device: ${android.os.Build.MODEL}\n" +
            "Telegram configured: ${
                if (bot.isConfigured()) "Yes" else "No"
            }\n" +
            "Connection: Test when requested"
    }

    private fun showCredentialsDialog() {

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 8, 24, 0)
        }

        val token = TextInputEditText(this).apply {
            hint = "Telegram Bot Token"
            inputType =
                InputType.TYPE_CLASS_TEXT or
                InputType.TYPE_TEXT_VARIATION_PASSWORD

            setText(store.get("bot_token").orEmpty())
        }

        val chat = TextInputEditText(this).apply {
            hint = "Telegram Chat ID"
            inputType = InputType.TYPE_CLASS_TEXT

            setText(store.get("chat_id").orEmpty())
        }

        container.addView(token)
        container.addView(chat)

        AlertDialog.Builder(this)
            .setTitle("Telegram Configuration")
            .setMessage(
                "Enter your Telegram Bot Token and Chat ID."
            )
            .setView(container)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Save") { _, _ ->

                val t = token.text
                    ?.toString()
                    ?.trim()
                    .orEmpty()

                val c = chat.text
                    ?.toString()
                    ?.trim()
                    .orEmpty()

                if (t.isBlank() || c.isBlank()) {

                    Toast.makeText(
                        this,
                        "দুটো তথ্যই দিতে হবে।",
                        Toast.LENGTH_LONG
                    ).show()

                } else {

                    store.put("bot_token", t)
                    store.put("chat_id", c)

                    updateStatus()

                    Toast.makeText(
                        this,
                        "Telegram credentials saved.",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
            .show()
    }

    override fun onResume() {
        super.onResume()

        if (::status.isInitialized) {
            updateStatus()
        }
    }
}
