<div align="center">
<picture>
  <source media="(prefers-color-scheme: dark)" srcset="app/src/main/assets/logo.png">
  <source media="(prefers-color-scheme: light)" srcset="app/src/main/assets/logo_light.png">
  <img src="app/src/main/assets/logo.png" alt="HondaOS" width="320">
</picture>

<h1>HondaOS</h1>
<b>Custom Honda City i-VTEC Launcher for Android Car Head Units (K2501 / 1024×600)</b>
<br><br>
<img src="https://img.shields.io/badge/Android-4.1%2B-3DDC84?logo=android&logoColor=white" alt="Android 4.1+">
<img src="https://img.shields.io/badge/Target-1024%C3%97600%20Head%20Unit-1E2128" alt="1024x600 Head Unit">
<a href="LICENSE"><img src="https://img.shields.io/github/license/konainm/StradaOS?label=license" alt="License"></a>
</div>

---

**HondaOS** is a customized, ad-free, open-source Android car head unit launcher forked from [StradaOS](https://github.com/lordnordic-debug/StradaOS) and tailored for a **Honda City i-VTEC** running on an Android K2501 (1024×600) head unit. It installs as a standard Android app with no rooting or flashing required.

<p align="center">
  <img src="app/src/main/assets/car_default_dark.png" width="44%" alt="Honda City i-VTEC Dark Mode Artwork">
  &nbsp;&nbsp;&nbsp;
  <img src="app/src/main/assets/car_default_light.png" width="44%" alt="Honda City i-VTEC Light Mode Artwork">
</p>

## Key Customizations

- **Custom Honda Branding & Theme-Aware Logos**: Replaces launcher icons and branding with flat monochrome transparent Honda logos (`logo.png` / `logo_light.png` and `logo_mark.png` / `logo_mark_light.png`) that adapt cleanly to Dark and Light modes, with **HondaOS** / **HONDA OS** naming throughout the UI.
- **Redesigned Left Dashboard Column**:
  - **Frameless Vehicle Hero**: Displays your customizable license plate/trim tag centered at the top above transparent Dark/Light **Honda City i-VTEC** artwork directly on the dashboard background.
  - **Standalone Speed & Maintenance Card**: Separates GPS speed, GPS status, and oil/maintenance tracking into its own full-width rounded card aligned with the Map and Audio cards.
- **Streamlined Interface & First-Run Setup**:
  - Removed vehicle name input and vehicle photo picker/override flows (locked to the bundled light/dark Honda City graphics).
  - Removed launcher boot/welcome animations so the Android head unit's native boot animation is used cleanly.
  - Removed the **Premium Themes** gallery from **Settings → Personalization**.
  - Cleaned up **Settings → About** to keep only core version, compatibility, and crash-log info (removing Updates, Official Download, Community, and Credits cards, and disabling background update checks).
- **Zero-Copy Bundled Offline Maps**: Supports bundling an uncompressed Mapsforge v5 `.map` file inside the APK (`app/src/main/assets/maps/*.map`) with direct zero-copy reads via `AssetFileDescriptor`, auto-loading on first launch with offline street names.
- **Complete English Localization**: Full English translations across all dashboard screens, Settings, Map/GPS diagnostics, Player/Bluetooth diagnostics, and the Crash log viewer, backed by segment-aware fallback translation in `I18n`.

## Core Launcher Features

- **Live & Offline Maps**: Smooth GPS-tracked map with offline Mapsforge `.map` rendering, street name display, 2D/3D view, and optional turn-by-turn navigation.
- **Android Auto & CarPlay**: One-tap launch for your head unit's built-in projection app or [Open Headunit](https://github.com/andreknieriem/headunit-revived) over USB.
- **Media & Bluetooth Controls**: Large driver-friendly audio controls showing track title, artist, album art, and playback progress.
- **Speedometer & Maintenance**: Digital, analog, or mixed speedometer with GPS/OBD odometer estimation and oil/service reminders.
- **Optional OBD-II Integration**: Connects to ELM327 Bluetooth, Wi-Fi, or USB adapters for live engine telemetry, voice alerts, charts, and trouble code explanations.
- **Flexible Layout & Backup**: Light, Dark, or Automatic themes, customizable app dock (normal, compact, side, or hidden), and local/USB JSON backup and restore.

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
4. Set your name, license plate tag, units, and app shortcuts in **Settings**.

## Privacy

HondaOS has no accounts, no ads, and no analytics. Location and vehicle data stay on the head unit.

## License & Credits

Licensed under the [GNU General Public License v3.0](LICENSE).

- Forked from [StradaOS](https://github.com/lordnordic-debug/StradaOS) by `lordnordic-debug` and contributors.
- Offline map rendering adapted from [Mapsforge](https://github.com/mapsforge/mapsforge) (LGPL-3.0) with map data © [OpenStreetMap contributors](https://www.openstreetmap.org/copyright).
- Weather data by [Open-Meteo](https://open-meteo.com).
- Icons from [Material Symbols](https://fonts.google.com/icons) (Apache 2.0).

*HondaOS is a personal open-source project and is not affiliated with Honda Motor Co., Ltd., Google LLC, or Apple Inc. Always keep your eyes on the road.*
