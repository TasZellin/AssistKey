# AssistKey

Open the Android digital assistant with a tap, a launcher shortcut, a configurable hardware key or a Quick Settings tile. To use ChatGPT Voice, sign into the official app, test voice there and select ChatGPT as the system assistant.

[中文](README.md) · Android 8.0+ · [MIT](LICENSE)

## Setup

1. Long-press the AssistKey icon and choose **Setup → Choose default assistant**. Select your assistant in Android's default apps. Tap **Try it now** in AssistKey.
2. Tap the app icon once to register **Voice shortcut**. Map a programmable button to the shortcut under app services, or select the app if the phone only offers apps. You can also pin the shortcut to your home screen.
3. For Quick Settings, edit the panel and add **AssistKey**. On Android 13 and newer you can request the tile from Setup. Unlock the device before use.

If the phone offers a digital assistant option for a long press of the power key, select it directly. If the OEM reserves the power key, AssistKey cannot intercept it. Launcher transitions, assistant availability and voice UI vary across devices. The public beta is awaiting [device reports](tests/DEVICES.md). Only the earlier Lite shortcut has been verified on a vivo X300 Pro.

## Privacy and implementation

No root, Accessibility service, Shizuku, network or microphone permission. No analytics or persistent background process. A transparent activity requests the current assistant with Android's showAssist API, then finishes. System UI binds the tile on demand. Android may share context with the chosen assistant under your device settings. The assistant handles audio and its own data processing.

## Build

Use Linux or WSL with JDK 17 or 21, Python 3, zip, Android SDK Platform 35 and Build Tools 35.0.0. Set ANDROID_HOME and run `bash build.sh`. The script verifies `build/AssistKey.apk` and runs package checks. The default key is for local debug builds only. Set KEYSTORE to your own release keystore to publish updates. Keep signing material private.

Independent project, unaffiliated with OpenAI, Google and phone manufacturers.
