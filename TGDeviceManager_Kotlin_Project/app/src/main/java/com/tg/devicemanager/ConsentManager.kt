package com.tg.devicemanager

import android.content.Context

class ConsentManager(context: Context) {
    private val prefs = context.getSharedPreferences("consent_settings", Context.MODE_PRIVATE)

    var sharingEnabled: Boolean
        get() = prefs.getBoolean("sharing_enabled", false)
        set(value) { prefs.edit().putBoolean("sharing_enabled", value).apply() }

    var contentSharingEnabled: Boolean
        get() = prefs.getBoolean("content_sharing_enabled", false)
        set(value) { prefs.edit().putBoolean("content_sharing_enabled", value).apply() }

    var consentAccepted: Boolean
        get() = prefs.getBoolean("consent_accepted", false)
        set(value) { prefs.edit().putBoolean("consent_accepted", value).apply() }
}
