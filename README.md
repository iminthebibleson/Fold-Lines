<p align="center">
  <img src="docs/icon.png" width="132" alt="Fold Lines app icon">
</p>

<h1 align="center">Fold Lines</h1>

<p align="center">
  <b>A live wallpaper for foldables. Flowing contour lines that move with your music, your phone, and the way you fold it.</b>
</p>

<p align="center">
  <a href="https://github.com/iminthebibleson/Fold-Lines/releases/latest/download/FoldLines.apk">
    <img src="https://img.shields.io/badge/Download-Latest_APK-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Download latest APK">
  </a>
  <img src="https://img.shields.io/badge/Android-12%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Android 12 or newer">
  <img src="https://img.shields.io/badge/Design-Material_You_%7C_3_Expressive-6750A4?style=for-the-badge&logo=materialdesign&logoColor=white" alt="Material You and Material 3 Expressive">
</p>

Fold Lines paints soft, flowing lines across your screen. The lines bend, breathe, and change color with your album art. They sweep out from the crease when you fold or unfold the phone. They also react to bass, tilt, and taps.

The app is open source, written in Java, and made for Android 12 and newer.

---

## Live wallpaper in action

<p align="center">
  <img src="docs/screenshots/live-wallpaper.gif" width="280" alt="Live wallpaper lines changing color with the album art of the playing song">
</p>

<p align="center">
  <sub>The lines change color with the album cover of the song that is playing.</sub>
</p>

---

## Screenshots

<p align="center">
  <img src="docs/screenshots/onboarding-welcome.png" width="228" alt="Onboarding welcome screen with the Fold Lines icon">
  <img src="docs/screenshots/onboarding-features.png" width="228" alt="Onboarding screen that explains album colors, bass shake, and fold effects">
  <img src="docs/screenshots/onboarding-permissions.png" width="228" alt="Onboarding permission checklist">
</p>

<p align="center">
  <sub>Onboarding: welcome &nbsp;·&nbsp; What it does &nbsp;·&nbsp; Permissions</sub>
</p>

<p align="center">
  <img src="docs/screenshots/splash.png" width="168" alt="Fold Lines startup animation">
  <img src="docs/screenshots/material-you.png" width="168" alt="Material You app color styles in the settings screen">
  <img src="docs/screenshots/album-colors.png" width="168" alt="Album color styles in the settings screen">
  <img src="docs/screenshots/effects.png" width="168" alt="Touch and depth effects in the settings screen">
</p>

<p align="center">
  <sub>Startup animation &nbsp;·&nbsp; Material You app color &nbsp;·&nbsp; Album colors &nbsp;·&nbsp; Touch and depth</sub>
</p>

---

## Features

- **Album art colors** - Lines take their palette from the cover of the song that is playing. Colors fade softly when the song changes.
- **10 album color styles** - Tonal spot, Vibrant, Expressive, Rainbow, Fruit salad, Monochrome, Neutral, Content, Soft vivid, and Island accent.
- **Material You app colors** - Pick System to use the real colors and color style from your phone's Wallpaper & style, or choose a preset seed color. Each choice builds a full Material You palette.
- **Material 3 Expressive interface** - Rounded cards, connected buttons, tonal chips, spring press effects, animated onboarding, and a startup animation with the app icon.
- **Bass shake** - Bright lines jiggle a little when the bass hits. Includes a live bass meter and fine tuning controls.
- **Fold and unfold effects** - A sweep animation and a soft hinge blur when the phone folds or opens.
- **Touch, tilt, and depth** - Tap the home screen for a ripple. Tilt the phone for a small parallax shift. Add glow, edge fade, film grain, dashed lines, and more.
- **Night and power extras** - Dim the lines at night, pulse when charging, and ease off in Battery Saver.
- **Private by design** - Everything runs on your phone. No account, no ads, and nothing is sent anywhere.

---

## How the app works

Fold Lines is a live wallpaper service. It draws the lines with a small OpenGL shader and reads only what it needs:

| Feature | What it uses |
| --- | --- |
| Album colors | Android media sessions and notification listener access |
| Bass shake | Microphone audio, analyzed on the device |
| Fold effects | Hinge angle sensor and accelerometer |
| Taps and tilt | Wallpaper touch events and motion sensors |
| App colors | Android Material You system colors or the built-in Material color library |

The app asks for three permissions in onboarding:

1. **Audio recording** - Lets bass shake hear the music that plays. Nothing is recorded or saved.
2. **Music access** - Lets album colors see the current song and its cover art. Fold Lines never reads your notifications.
3. **Run in background** - Keeps bass shake, tilt, and hinge blur working while you use other apps.

You can change or remove these permissions at any time in Android Settings.

---

## Design

The whole interface uses one Material style:

- **Material You** colors for the theme, cards, buttons, and controls.
- **Material 3** components, spacing, and color roles.
- **Material 3 Expressive** shapes, connected controls, and spring motion.

The UI uses only the Android SDK and custom views. It does not need a third-party UI library.

---

## Install

### From a release APK

1. Tap the **Download Latest APK** badge at the top, or open the [latest release](https://github.com/iminthebibleson/Fold-Lines/releases/latest) on your phone.
2. Download `FoldLines.apk`.
3. Allow install from your browser or file manager when Android asks.
4. Open Fold Lines, finish the short setup, and tap **Set wallpaper**.

If a debug build is already installed, uninstall it first. Debug and release builds use different signing keys.

Your phone must run Android 12 (API 31) or newer. A foldable phone gives the full experience, but the wallpaper also works on normal phones.

### Build from source

You need Android Studio or the Android command line tools, the Android SDK 35, and a JDK that supports Gradle 9.

```bash
# Debug APK, signed with the debug key and ready to install
./gradlew :app:assembleDebug

# Release APK, signed with your private key
./gradlew :app:assembleRelease
```

The output files are:

- `app/build/outputs/apk/debug/app-debug.apk`
- `app/build/outputs/apk/release/app-release.apk`

Release signing reads `keystore.properties` from the project root. That file and the `*.jks` keystore are ignored by Git. Never commit them or share them. Without `keystore.properties`, the release build is unsigned, but debug builds still work.

To make your own signing files, run this in the project root:

```bash
keytool -genkeypair -keystore foldlines-release.jks -alias foldlines \
  -keyalg RSA -keysize 2048 -validity 10000
```

Then create `keystore.properties` with the same values:

```properties
storeFile=foldlines-release.jks
storePassword=your-password
keyAlias=foldlines
keyPassword=your-password
```

### Automatic releases on GitHub

Every push to `main` runs the `Build and release APK` workflow. It builds the app and updates the **latest** GitHub Release with a signed `FoldLines.apk`.

The workflow reads these four repository secrets in **Settings → Secrets and variables → Actions**:

| Secret | Value |
| --- | --- |
| `KEYSTORE_BASE64` | Your keystore file encoded as base64 |
| `KEYSTORE_PASSWORD` | Your keystore password |
| `KEY_ALIAS` | Your key alias |
| `KEY_PASSWORD` | Your key password |

Make the base64 value in Git Bash with:

```bash
base64 -w0 foldlines-release.jks
```

Without these secrets, the workflow still runs, but it attaches a debug APK named `FoldLines-debug.apk` instead of a signed release APK.

---

## Project structure

```text
app/src/main/java/com/foldlines/
  Main.java, Config.java, Permissions.java   App entry, saved settings, permissions
  ui/          Settings screen, tabs, controls, onboarding, splash, animations
  wall/        Live wallpaper service, render engine, OpenGL helpers
  color/       Album art colors, palette styles, music session reader
  audio/       Bass detection and background service

app/src/main/java/hct/, palettes/, quantize/, score/, utils/, temperature/, dislike/
             Material color utilities library

app/src/main/assets/lines.frag    Wallpaper shader
app/src/main/res/                 App icon and wallpaper metadata
docs/                             README icon and screenshots
```

---

## Credits

Made by **iminthebibleson**.

- GitHub: [github.com/iminthebibleson](https://github.com/iminthebibleson)
- Portfolio: [iminthebibleson.vercel.app](https://iminthebibleson.vercel.app)

This project would not be the same without these open source projects and design systems:

- **[Material Color Utilities](https://github.com/material-foundation/material-color-utilities)** by Google - HCT color math, tonal palettes, color scoring, and quantization. This code is included under the Apache License 2.0. See `LICENSE-material-color-utilities`.
- **[Metrolist](https://github.com/MetrolistGroup/Metrolist)** and **[MaterialKolor](https://github.com/jordond/MaterialKolor)** - Album art sampling and Material 3 palette style recipes. Tonal spot, Vibrant, Expressive, and Neutral follow the 2025 dark-phone recipes. Rainbow, Fruit salad, Monochrome, and Content follow the 2021 recipes.
- **[essentials](https://github.com/sameerasw/essentials)** by sameerasw - The dynamic island media player album art color logic, adapted for the **Island accent** style.
- **Material Design 3, Material You, and Material 3 Expressive** by Google - The design language used for colors, shapes, and motion.

Thank you to everyone who shares their work openly.

---

## License

The Material color utilities files in this project are licensed under the Apache License 2.0. See `LICENSE-material-color-utilities`.

All other code belongs to the Fold Lines project and its author.
