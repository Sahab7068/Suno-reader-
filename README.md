# Chat Reader

Drag the floating magnifying glass icon over any message on screen to hear only that text read aloud.

## Features
- **Floating Magnifying Glass (`ReaderService`)**: Draggable `🔍` Accessibility overlay that snaps to the screen edge when released.
- **Read Only What You Select**: Finds the deepest visible non-password text node under the lens, strips emojis/symbols, and speaks it aloud.
- **Voice Settings**: Choose reading language (`Hindi`, `English (IN)`, `English (US)`) and speed (`Slow`, `Normal`, `Fast`), plus a **Test voice** preview. Prefers the highest-quality offline voice installed on the device.
- **Accessibility Disclosure Dialog**: Prominent in-app consent dialog shown before opening Accessibility Settings, clearly explaining on-screen text usage and in-memory privacy.
- **Smooth Startup & Ads**: Branded loading splash (~1.6–2.3s) with Google Mobile Ads App Open Ad and cooldown-protected Interstitial Ad on natural transition to chat.

## Setup
1. Install and open **Chat Reader**.
2. Read the **Accessibility Service disclosure** and tap **I agree, open settings**.
3. Under **Installed apps**, select **Chat Reader** and turn it **ON**.
4. On Android 13+, if you see *Restricted setting*, go to **Settings > Apps > Chat Reader > 3 dots > Allow restricted settings**.
5. Tap **Go to chat**, then drag the floating magnifying glass onto any message.

## GitHub Actions (APK & Release AAB)
The workflow at `.github/workflows/build.yml` automatically:
- Generates `debug.keystore` if missing (fixes `validateSigningDebug` failure).
- Builds `ChatReader-debug-apk` (`app/build/outputs/apk/debug/app-debug.apk`).
- Builds `ChatReader-release-aab` (`app/build/outputs/bundle/release/app-release.aab`).

To produce a **signed** release `.aab` for Google Play, add these repository secrets in GitHub (**Settings > Secrets and variables > Actions**):
- `KEYSTORE_BASE64`: Base64-encoded `.jks` / `.keystore` file (`base64 -w 0 release.jks`).
- `KEYSTORE_PASSWORD`: Keystore password.
- `KEY_ALIAS`: Key alias inside the keystore.
- `KEY_PASSWORD`: Key password.

## Tech Stack
- Kotlin, Jetpack Compose, Material Design 3
- Google Mobile Ads SDK (App Open & Interstitial)
- Gradle Kotlin DSL (`AGP 9.1.1`, `Gradle 9.3.1`, `JDK 21`, `compileSdk 36`, `minSdk 26`)
