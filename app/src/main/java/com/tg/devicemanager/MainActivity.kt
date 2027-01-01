package com.tg.devicemanager

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.text.InputType
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Switch
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import android.view.ViewGroup
import android.widget.TextView
import android.graphics.Color
import android.view.Gravity

class MainActivity : AppCompatActivity() {
    private lateinit var store: SecureStore
    private lateinit var consent: ConsentManager
    private lateinit var bot: TelegramBot
    private lateinit var status: TextView
    private lateinit var sharingSwitch: Switch
    private lateinit var contentSwitch: Switch

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        store = SecureStore(this)
        consent = ConsentManager(this)
        bot = TelegramBot(store)
        showConsentIfNeeded()
        buildUi()
    }

    private fun showConsentIfNeeded() {
        if (consent.consentAccepted) return
        AlertDialog.Builder(this)
            .setTitle("Notification sharing consent")
            .setMessage(
                "এই অ্যাপ আপনার অনুমতিতে ফোনের Notification থেকে App Name ও Sender Name " +
                "পড়তে পারে এবং আপনার নির্বাচনে Notification Content Telegram Bot-এ পাঠাতে পারে। " +
                "কোনো keylogging নেই। Android Settings থেকে Notification Access বন্ধ করতে পারবেন; " +
                "অ্যাপের Sharing switch-ও যেকোনো সময় বন্ধ করা যাবে। আপনি কি সম্মত?"
            )
            .setCancelable(false)
            .setNegativeButton("না, বন্ধ রাখুন") { _, _ ->
                consent.consentAccepted = false
                consent.sharingEnabled = false
                buildUi()
            }
            .setPositiveButton("আমি বুঝেছি ও সম্মত") { _, _ ->
                consent.consentAccepted = true
                consent.sharingEnabled = false
                buildUi()
            }
            .show()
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
            setPadding(0, 0, 0, 24)
        }
        fun label(text: String, size: Float = 16f): TextView {
            return TextView(this).apply {
                this.text = text
                textSize = size
                setTextColor(Color.rgb(220, 245, 225))
                setPadding(0, 12, 0, 12)
            }
        }
        fun button(text: String, action: () -> Unit) {
            val b = MaterialButton(this).apply {
                this.text = text
                setOnClickListener { action() }
            }
            panel.addView(b, LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 10 })
        }

        panel.addView(label("TG DEVICE MANAGER", 26f))
        panel.addView(label("Transparent notification sharing • Android + Telegram"))
        status = label("", 14f)
        panel.addView(status)

        button("Set Telegram Bot Token & Chat ID") { showCredentialsDialog() }
        button("Open Android Notification Access Settings") {
            startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
        }

        sharingSwitch = Switch(this).apply {
            text = "Enable notification sharing"
            setTextColor(Color.WHITE)
            isChecked = consent.sharingEnabled
            setOnCheckedChangeListener { _, checked ->
                if (checked && !consent.consentAccepted) {
                    isChecked = false
                    showConsentIfNeeded()
                    return@setOnCheckedChangeListener
                }
                if (checked && !hasNotificationAccess()) {
                    isChecked = false
                    Toast.makeText(this@MainActivity,
                        "আগে Android Notification Access অনুমতি দিন।", Toast.LENGTH_LONG).show()
                    startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
                } else {
                    consent.sharingEnabled = checked
                    updateStatus()
                }
            }
        }
        panel.addView(sharingSwitch)

        contentSwitch = Switch(this).apply {
            text = "Share notification content (optional)"
            setTextColor(Color.WHITE)
            isChecked = consent.contentSharingEnabled
            setOnCheckedChangeListener { _, checked ->
                if (checked && !consent.consentAccepted) {
                    isChecked = false
                    showConsentIfNeeded()
                } else {
                    consent.contentSharingEnabled = checked
                }
            }
        }
        panel.addView(contentSwitch)
        panel.addView(label(
            "Privacy: content sharing may expose personal messages. " +
            "Keep it off unless you understand and want this. Common 4–8 digit codes are redacted."
        , 12f))

        button("Send Telegram Test Message") {
            bot.send("TG Device Manager test: Telegram connection is working on ${android.os.Build.MODEL}.") { ok, msg ->
                runOnUiThread { Toast.makeText(this, msg, Toast.LENGTH_LONG).show() }
            }
        }
        button("Stop sharing and clear bot credentials") {
            consent.sharingEnabled = false
            consent.contentSharingEnabled = false
            sharingSwitch.isChecked = false
            contentSwitch.isChecked = false
            store.removeCredentials()
            updateStatus()
            Toast.makeText(this, "Sharing stopped; credentials cleared.", Toast.LENGTH_LONG).show()
        }
        panel.addView(label("This app does not record keystrokes, passwords, or hidden activity.", 12f))
        scroll.addView(panel)
        root.addView(scroll)
        setContentView(root)
        updateStatus()
    }

    private fun hasNotificationAccess(): Boolean {
        val enabled = Settings.Secure.getString(contentResolver, "enabled_notification_listeners")
            ?: return false
        return enabled.contains(packageName)
    }

    private fun updateStatus() {
        if (!::status.isInitialized) return
        status.text = "Device: ${android.os.Build.MODEL}\n" +
            "Telegram configured: ${if (bot.isConfigured()) "Yes" else "No"}\n" +
            "Notification access: ${if (hasNotificationAccess()) "Granted" else "Not granted"}\n" +
            "Sharing: ${if (consent.sharingEnabled) "ON" else "OFF"}"
    }

    private fun showCredentialsDialog() {
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 8, 24, 0)
        }
        val token = TextInputEditText(this).apply {
            hint = "123456:ABC... (Bot Token)"
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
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
            .setTitle("Telegram configuration")
            .setMessage("Token is encrypted on this device. Never share it.")
            .setView(container)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Save") { _, _ ->
                val t = token.text?.toString()?.trim().orEmpty()
                val c = chat.text?.toString()?.trim().orEmpty()
                if (t.isBlank() || c.isBlank()) {
                    Toast.makeText(this, "Token ও Chat ID দুটোই প্রয়োজন।", Toast.LENGTH_LONG).show()
                } else {
                    store.put("bot_token", t)
                    store.put("chat_id", c)
                    updateStatus()
                    Toast.makeText(this, "Credentials encrypted and saved.", Toast.LENGTH_LONG).show()
                }
            }.show()
    }

    override fun onResume() {
        super.onResume()
        if (::status.isInitialized) updateStatus()
    }
}
