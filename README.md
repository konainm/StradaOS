<div align="center">
<picture>
  <source media="(prefers-color-scheme: dark)" srcset="app/src/main/assets/logo.png">
  <source media="(prefers-color-scheme: light)" srcset="app/src/main/assets/logo_light.png">
  <img src="app/src/main/assets/logo_light.png" alt="HondaOS" width="320">
</picture>

<h1>HondaOS</h1>
<b>Custom Honda City i-VTEC Launcher for Android Car Head Units (K2501 / 1024×600)</b>
<br><br>
<img src="https://img.shields.io/badge/Android-4.1%2B-3DDC84?logo=android&logoColor=white" alt="Android 4.1+">
<img src="https://img.shields.io/badge/Target-1024%C3%97600%20Head%20Unit-1E2128" alt="1024x600 Head Unit">
<a href="LICENSE"><img src="https://img.shields.io/github/license/konainm/StradaOS?label=license" alt="License"></a>
</div>

---

**HondaOS** is a customized, lightweight, English-only, ad-free, open-source Android car head unit launcher forked from [StradaOS](https://github.com/lordnordic-debug/StradaOS) and tailored for a **Honda City i-VTEC** running on an Android K2501 (1024×600) head unit. It installs as a standard Android app with no rooting or flashing required.

<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="app/src/main/assets/car_default_dark.png">
    <source media="(prefers-color-scheme: light)" srcset="app/src/main/assets/car_default_light.png">
    <img src="app/src/main/assets/car_default_light.png" width="46%" alt="Honda City i-VTEC Dashboard Artwork">
  </picture>
</p>

## Key Customizations

- **Light, Dark & Automatic (System) Themes**: Full Light mode, Dark mode, and **Automatic** mode (following Android's system dark/light theme out of the box, with optional fixed schedule, GPS sunrise/sunset, screen brightness, or FYT headlights switching) across all cards, dialogs, icons, Honda artwork, and daytime/night map styles.
- **Custom Honda Branding & Adaptive System Icon**:
  - Replaces launcher branding with crisp monochrome transparent Honda logos (`logo.png` / `logo_light.png` and `logo_mark.png` / `logo_mark_light.png`) and **HondaOS** / **HONDA OS** naming across the UI.
  - Includes a custom Android adaptive + legacy app icon (`ic_launcher`) with a gunmetal badge and centered white Honda **H** emblem for sharp visibility in both Android Light and Dark modes.
- **9-Button Auto-Reflow Bottom Dock**:
  - Dedicated **HondaOS Settings** button (Honda **H** + gear icon), plus separate configurable **Car Settings** and **Android Settings** dock buttons alongside Radio, Bluetooth, Camera, Browser, Files, and Apps.
  - Per-button visibility toggles in **HondaOS Settings → App bar** (and long-press menu) — hiding any button automatically redistributes the remaining icons across the full dock width.
- **Redesigned Left Dashboard Column**:
  - **Frameless Vehicle Hero**: Displays your customizable license plate/trim tag centered above transparent **Honda City i-VTEC** artwork tailored for both dark and light themes.
  - **Standalone Speed & Maintenance Card**: Separates GPS speed and centered oil/maintenance tracking into its own full-width rounded card aligned with the Map and Audio cards (with GPS indicator clutter removed).
- **Lightweight, Streamlined UI**:
  - Removed the entire **Personalization** / premium themes engine and non-English localization files for a fast, English-only APK (~1.6 MB).
  - Removed vehicle name/photo overrides, boot animations, update/community/credits cards from **About**, "Radio" from the idle music card subtitle, and Android version/API text from the **Apps** drawer title.
- **External & Optional Bundled Offline Maps**: Loads external Mapsforge v5 `.map` files from internal storage or USB (via **HondaOS Settings → Map & weather → Map file**) to keep the APK tiny, while still supporting optional zero-copy bundled `.map` files in `app/src/main/assets/maps/*.map`.

## Core Launcher Features

- **Live & Offline Maps**: Smooth GPS-tracked light and dark maps (Classic, Clean, Midnight, and Contrast styles + dark brightness control) with offline Mapsforge `.map` rendering, street name display, 2D/3D view, and optional turn-by-turn navigation.
- **Android Auto & CarPlay**: One-tap launch for your head unit's built-in projection app or [Open Headunit](https://github.com/andreknieriem/headunit-revived) over USB.
- **Media & Bluetooth Controls**: Large driver-friendly audio controls showing track title, artist, album art, and playback progress.
- **Speedometer & Maintenance**: Digital, analog, or mixed speedometer with GPS/OBD odometer estimation and oil/service reminders.
- **Optional OBD-II Integration**: Connects to ELM327 Bluetooth, Wi-Fi, or USB adapters for live engine telemetry, voice alerts, charts, and trouble code explanations.
- **Flexible Dock & Backup**: Customizable app dock (normal, compact, side, or hidden) with custom app shortcuts and local/USB JSON backup and restore.

## Compatibility

| Requirement | Details |
|---|---|
| Minimum Android | Android 4.1 (API 16), landscape or portrait head units |
| Target / Compile SDK | `targetSdk 28`, `compileSdk 35` |
| Primary Display | 1024×600 (160 dpi) K2501 car head unit |

## Building from Source

### Prerequisites

- **JDK 17** (Gradle 8.11.1 + Android Gradle Plugin 8.7.3)
- **Android SDK** with `platforms;android-35` and `build-tools;34.0.0`

### 1. Configure Local SDK Path

Create `local.properties` (git-ignored) in the repository root:

```properties
sdk.dir=/path/to/Android/Sdk
```

### 2. Optional: Bundle an Offline Map

Offline `.map` files exceed GitHub's 100 MB limit and are git-ignored. To bundle an offline map directly inside the APK (for example, India Western Zone — Maharashtra, Gujarat, Goa):

1. Download a Mapsforge v5 `.map` file (e.g. `western-zone.map` from [download.mapsforge.org](https://download.mapsforge.org/maps/v5/asia/india/)).
2. Place it at:
   ```text
   app/src/main/assets/maps/western-zone.map
   ```
   `app/build.gradle` automatically keeps `.map` files uncompressed (`noCompress += 'map'`) so `OfflineMap` reads tiles directly from the APK with zero extraction overhead.

### 3. Configure Release Signing

Generate a release keystore (git-ignored) and create `keystore.properties` (also git-ignored) in the repository root:

```properties
storeFile=hondaos-release.jks
storePassword=your-store-password
keyAlias=hondaos
keyPassword=your-key-password
```

### 4. Build the Signed Release APK

```bash
./gradlew --no-daemon assembleRelease
```

On Windows PowerShell:

```powershell
.\gradlew.bat --no-daemon assembleRelease
```

The signed APK is output to:

```text
app/build/outputs/apk/release/HondaOS-<version>.apk
```

## Installation on a Head Unit

1. Copy **`HondaOS-<version>.apk`** to the head unit's internal storage (or via USB drive).
2. Enable **Settings → Security → Unknown sources** and install the APK.
3. Press **Home** and select **HondaOS → Always** to set it as the default launcher.
4. Open **HondaOS Settings** on the bottom dock to set your name, license plate tag, units, and app shortcuts.

## Privacy

HondaOS has no accounts, no ads, and no analytics. Location and vehicle data stay on the head unit.

## License & Credits

Licensed under the [GNU General Public License v3.0](LICENSE).

- Forked from [StradaOS](https://github.com/lordnordic-debug/StradaOS) by `lordnordic-debug` and contributors.
- Offline map rendering adapted from [Mapsforge](https://github.com/mapsforge/mapsforge) (LGPL-3.0) with map data © [OpenStreetMap contributors](https://www.openstreetmap.org/copyright).
- Weather data by [Open-Meteo](https://open-meteo.com).
- Icons from [Material Symbols](https://fonts.google.com/icons) (Apache 2.0).

*HondaOS is a personal open-source project and is not affiliated with Honda Motor Co., Ltd., Google LLC, or Apple Inc. Always keep your eyes on the road.*
