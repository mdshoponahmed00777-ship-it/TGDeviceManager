# TG Device Manager (Kotlin Android)

A transparent, consent-based Android notification sharing app. It sends selected notification metadata/content to a Telegram chat using the Telegram Bot API.

## Included
- Kotlin Android app, Material UI
- Android `NotificationListenerService`
- Explicit first-run consent dialog
- Separate sharing and notification-content switches
- Telegram Bot API integration
- AES/GCM credential encryption using Android Keystore
- Stops sharing when the in-app switch is off
- No keylogging, password capture, stealth mode, or permission bypass

## Requirements
- Android Studio (current stable)
- JDK 17
- Android SDK 35
- Android device running Android 8.0 (API 26) or later

## Build
1. Open this project folder in Android Studio.
2. Allow Gradle sync and install the requested SDK.
3. Connect your own Android phone or start an emulator.
4. Select `app` and run the app.
5. Build an APK using **Build > Build Bundle(s) / APK(s) > Build APK(s)**.

## Telegram setup
1. Create a bot using Telegram's official `@BotFather`.
2. Keep the bot token private.
3. Obtain the destination chat ID for a chat where you control access.
4. In the app, choose **Set Telegram Bot Token & Chat ID**.
5. Tap **Send Telegram Test Message**.
6. On the device, open **Android Notification Access Settings** and manually enable access for TG Device Manager.
7. Return to the app and enable notification sharing.
8. Enable content sharing only if you explicitly want notification text sent.

Each participating device must be configured by its owner. Do not install or enable notification access on someone else's device without their informed permission.

## Privacy and Android permission behavior
Android requires the user to grant Notification Access through system Settings. The app cannot silently grant it or suppress Android's system permission controls. The in-app sharing switch can stop forwarding at any time. Android Settings can revoke Notification Access.

Notification content can contain private messages or one-time codes. The app redacts common standalone 4–8 digit sequences, but this is not a guarantee that all sensitive information is removed. Keep content sharing off unless necessary.

## Troubleshooting
- **No messages arrive:** verify bot token and chat ID, press test message, check internet connectivity.
- **Notification Access not active:** open Android Notification Access Settings and enable the app.
- **Sharing is off:** enable the in-app sharing switch after consent.
- **Telegram HTTP error:** confirm token and chat ID; do not paste your token into public issue trackers.
- **Android battery restrictions:** some device vendors may restrict background services; check system battery settings if notifications are delayed.

## Project notes
- Uses HTTPS only for Telegram API calls.
- Bot credentials are encrypted locally with an Android Keystore AES key.
- This starter sends notification events as they arrive; it does not provide a remote device-control or keylogging feature.
- For production distribution, add a privacy policy, data retention controls, user-visible disclosure, and testing across Android OEM versions.
