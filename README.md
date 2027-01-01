# Suno Reader

Screen par aane wale kisi bhi message ko floating lens icon ke zariye dheemi aur saaf Hindi awaaz mein suniye.

## Features
- **Floating Lens Overlay (`ReaderService`)**: Accessibility service ke zariye screen par draggable magnifying lens icon dikhata hai, jo chhodne par kinare par snap hota hai.
- **Drag to Read**: Lens icon ko kisi bhi message par chhodein — sirf us node ka text padhkar sunata hai (emoji aur symbols ko skip karke).
- **Offline-preferred Hindi TTS**: `hi-IN` voice (`0.75x` speed, `1.0` pitch), installed offline voice ko priority.
- **Easy Dismiss**: Lens icon ko neeche `X` wale gole par drag karke hata sakte hain; app dobara kholne par icon wapas aa jaata hai.
- **Setup Guide**: Kotlin + Jetpack Compose Material 3 home screen Hinglish setup steps aur Android 13+ restricted settings tip ke saath.

## Setup (Android)
1. App install karein aur kholein.
2. **ON karein** button dabayein, **Installed apps** mein **Suno Reader** chunein, aur ON karein.
3. Agar *Restricted* likha aaye to: **Settings > Apps > Suno Reader > upar 3 dots > Allow restricted settings**.
4. **Chat par jaayein** dabayein aur lens icon ko kisi bhi message par drag karke sunein.

## Tech Stack
- Kotlin, Jetpack Compose, Material Design 3
- Gradle Kotlin DSL (`AGP 9.1.1`, `Gradle 9.3.1`, `JDK 21`, `compileSdk 36`, `minSdk 26`)
