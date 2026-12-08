# Oasis Lights — Unofficial Android App, Local Bridge & CLI

> [!WARNING]
> **Unofficial Software — Use at Your Own Risk**
> This is an **unofficial, independent, open-source community project**. The author is **not affiliated with, endorsed by, sponsored by, or connected in any way to Oasis Lighting, HeyOasis, or Mixtiles**.
>
> Because this project controls your lights through an **unofficial, undocumented control path** (including direct 5-channel RGB PWM commands), **the author is not responsible or liable for any damage, malfunction, hardware degradation, voided warranties, or other issues that may occur from using this software**. All product names, trademarks, and registered trademarks belong to their respective owners.

Control **[Oasis Ambient 2](https://heyoasis.com)** smart bulbs (by [Oasis](https://heyoasis.com)) directly from a native Android app (with a Home Screen widget), a lightweight local Python bridge + installable PWA, or a zero-dependency Python CLI — **including full calibrated RGB color control and on-device RGB color schedules** unlocked directly on the bulbs' 5-channel LED driver.

---

## Full RGB Color Control (Highlight Feature)

Oasis Ambient 2 bulbs ship with an **ESP32-C6** and an **SM5235E 5-channel LED driver** (`red`, `green`, `blue`, `cold`, `warm`) running on ESP RainMaker. While the stock experience centers on white/warmth temperatures, the firmware exposes direct 5-channel PWM control through the `Light Set` parameter — unlocking full RGB color lighting across every bulb.

### What's Included for RGB
- **Perceptually Calibrated Color Output:** Raw linear PWM washes out mixed hues (orange, purple, pink, cyan) and over-drives green/blue emitters. Both the Android app and Python bridge apply a calibrated pipeline tuned for the SM5235E driver:
  - **sRGB → Linear Gamma (`γ = 2.2`)** for true-to-picker mixed colors
  - **Perceptual Brightness Curve (`(brightness / 100)^1.6`, floor `0.02`)** for smooth dimming without color collapse
  - **Per-Channel RGB Gain Balance (`R = 1.0`, `G = 0.72`, `B = 0.85`)** to keep whites neutral and hues saturated
- **Inline 2D Hue × Saturation Touch Pad (Android):** Drag or tap across the full hue spectrum and saturation range with live debounced cloud updates and an OLED-dark ambient backdrop that glows to match your room.
- **Dedicated Saturation Bar & `#RRGGBB` Hex Input:** Fine-tune pastel-to-vivid saturation or type exact hex color codes (auto-dismisses keyboard on Apply).
- **8 Vivid Color Swatches + Persistent Saved Colors:** One-tap presets (*Crimson, Sunset, Gold, Emerald, Cyan, Ocean, Violet, Magenta*) plus `+ Save` to pin custom hex colors locally across sessions.
- **Room-Wide or Per-Bulb RGB:** Apply colors to all bulbs simultaneously from the master card, or tap any bulb tile to open its individual control sheet and set independent colors per bulb.
- **On-Device RGB Color Schedules (`Schedule.Schedules`):** Schedule automatic RGB colors and brightness by time of day and days of week using ESP RainMaker's native `esp.service.schedule` service (up to 10 schedules stored directly on the bulbs — they fire even when your phone is offline).

For wire payloads, firmware quirks, and calibration math, see [docs/RGB_PROTOCOL.md](docs/RGB_PROTOCOL.md).

---

## All Features

### 1. Native Android App (`android/`)
Standalone Kotlin + Jetpack Compose (Material 3) app that communicates directly with the Oasis ESP RainMaker cloud over Wi-Fi or mobile data (no PC or local server required).

<table>
  <tr>
    <td align="center" width="33%">
      <img src="docs/images/android-rgb-color.png" alt="Android app RGB color pad with dynamic blue ambient glow" width="240" /><br />
      <sub><b>RGB Color Control</b><br />2D Hue × Saturation pad, hex input &amp; live ambient glow</sub>
    </td>
    <td align="center" width="33%">
      <img src="docs/images/android-warmth-ambient.png" alt="Android app warm amber 2400K ambient glow and bulb grid" width="240" /><br />
      <sub><b>Dynamic Warmth Backdrop</b><br />OLED UI adapts to live bulb temperature &amp; 2×2 bulb grid</sub>
    </td>
    <td align="center" width="33%">
      <img src="docs/images/android-color-schedule.png" alt="Android app on-device RGB color schedule editor" width="240" /><br />
      <sub><b>On-Device RGB Schedules</b><br />Schedule calibrated RGB colors &amp; repeat days on-bulb</sub>
    </td>
  </tr>
</table>

- **OLED-Dark Dynamic UI:** Ambient radial backdrop smoothly animates to match the live warmth or RGB color of your room.
- **Master Control Card + 2×2 Bulb Grid:** Toggle all lights, drag the tactile glowing brightness bar, switch between **Warmth** and **Color** tabs, or tap any bulb tile for an individual slide-up control sheet.
- **Warmth & Tunable White (`1000K–4000K`):** Continuous Kelvin spectrum bar plus all 9 Oasis warmth presets (*Bright 4000K, Neutral 3600K, Soft 3200K, Glow 2800K, Amber 2400K, Candle 2000K, Dusk 1500K, Maui 1100K, Red 1000K*).
- **Dual Schedule Engine (`Schedules` tab):**
  - **Warmth Schedules (`Automations`):** Fixed time or **Sunrise / Sunset** triggers (±120 min offset), repeat day masks, target brightness (`0%` = Turn Off) & Kelvin, smooth fade durations (`Instant` to `60m`), plus a global **Pause Schedules** switch.
  - **RGB Color Schedules (`Schedule.Schedules`):** Native on-bulb RainMaker schedules that turn on and set calibrated `Light Set` RGB values automatically.
- **Home Screen Widget (`OasisWidgetProvider`):** Instant one-tap **All On**, **All Off**, **Candle (2000K)**, **Glow (2800K)**, and **Bright (4000K)** controls right from your Android home screen.
- **Optimistic State Reconciliation:** Smooth 35-second optimistic UI prevents slider snap-back during the ~20-second cloud state echo delay.

### 2. Local Python Bridge & Installable PWA (`oasisd.py` + `web/`)
Zero external dependencies (Python standard library only).
- Runs a local HTTP bridge (`http://127.0.0.1:8765`) with background state polling, automatic token refresh, optimistic writes, and calibrated RGB support.
- Serves a mobile-first **Progressive Web App** (`web/index.html`, `manifest.webmanifest`, `sw.js`) with master and per-bulb brightness, Kelvin, warmth presets, 8 RGB swatches, and a custom color picker.
- Exposes a simple JSON API (`/api/lights`, `/api/all/set`, `/api/light/<id>/set`, `/api/refresh`) suitable for scripts, dashboards, or remote access via Tailscale (`tailscale serve --bg 8765`).

### 3. Stdlib Python CLI (`oasis_probe.py`)
Zero-dependency command-line tool for signing in, inspecting RainMaker node metadata/parameters, and controlling individual bulbs from the terminal.

---

## Installation & Quick Start

### Android Release APK
1. Download the signed release APK (`oasis-lights-v1.0.0.apk`) from the [**GitHub Releases**](../../releases) page.
2. Install it on your Android device (Android 8.0 / API 26 or newer; enable *Install unknown apps* if prompted).
3. Sign in with your Oasis account email and password.
4. *(Optional)* Long-press your home screen → **Widgets** → add **Oasis Lights** for one-tap room presets.

To compile the Android app from source, see [docs/BUILDING_ANDROID.md](docs/BUILDING_ANDROID.md).

### Python CLI & Local Web Bridge / PWA
Requires **Python 3.10+** (standard library only — no `pip install` needed).

1. **Authenticate (one time):**
   ```bash
   python oasis_probe.py login your-email@example.com
   ```
   *(Tokens are saved locally in `%LOCALAPPDATA%\oasis\tokens.json` on Windows or `~/oasis/tokens.json` on macOS/Linux — never inside the repository.)*

2. **Inspect or control bulbs from the CLI:**
   ```bash
   python oasis_probe.py probe
   python oasis_probe.py set 0 Power true
   python oasis_probe.py set 0 Brightness 75
   python oasis_probe.py set 0 CCT 2400
   ```

3. **Run the Local Bridge + PWA:**
   ```bash
   python oasisd.py --host 127.0.0.1 --port 8765
   ```
   Open `http://127.0.0.1:8765` in your browser (or install it as a PWA on your phone).

---

## Documentation

- [docs/RGB_PROTOCOL.md](docs/RGB_PROTOCOL.md) — 5-channel `Light Set` RGB protocol, SM5235E calibration math, and on-device RainMaker RGB schedules.
- [docs/API_AND_ARCHITECTURE.md](docs/API_AND_ARCHITECTURE.md) — RainMaker Cloud API endpoints, auth/token refresh, Warmth `Automations` schema, optimistic UI design, and local bridge HTTP API.
- [docs/BUILDING_ANDROID.md](docs/BUILDING_ANDROID.md) — Building debug and signed release APKs from source with Gradle.

---

## Repository Layout

```text
.
├── android/                  # Native Kotlin + Jetpack Compose Android app & widget
│   ├── app/src/main/java/com/local/oasislights/
│   │   ├── MainActivity.kt
│   │   ├── OasisViewModel.kt
│   │   ├── data/             # OasisApi, OasisModels (RGB PWM calibration), TokenStore
│   │   ├── ui/               # OasisScreen (2D RGB pad, hex, presets), SchedulesSection
│   │   └── widget/           # OasisWidgetProvider (Android home screen widget)
│   └── gradlew / gradlew.bat # Gradle 9.6.0 wrapper
├── docs/                     # Protocol, API, architecture, and build documentation
├── web/                      # Installable PWA served by oasisd.py
├── oasisd.py                 # Local stdlib Python HTTP bridge + PWA host
├── oasis_probe.py            # Stdlib Python CLI for auth, probing, and control
├── LICENSE                   # MIT License
└── README.md
```

---

## Attributions & Acknowledgments

This project builds on reverse-engineering and protocol discoveries shared generously by the open-source community:

- **[longweekendprojects/oasis-lights](https://github.com/longweekendprojects/oasis-lights)** *(MIT License)* — Documented the Oasis ESP RainMaker cloud API endpoints, authentication flow, and warmth presets.
- **[malpern/oasis-lights-mac](https://github.com/malpern/oasis-lights-mac)** & **[Oasis Lights — An Unofficial Technical Field Guide](https://malpern.github.io/oasis-lights-mac/)** *(MIT License)* — Documented the Oasis Ambient 2 hardware/firmware architecture (ESP32-C6 + SM5235E 5-channel LED driver), direct `Light Set` 5-channel RGB PWM control, and the native `Automations` schedule protocol.
- **Espressif ESP RainMaker** — Cloud device parameter API and on-device `esp.service.schedule` scheduling protocol used by Oasis Ambient bulbs.
- **Android Jetpack Compose, Material 3 & Kotlin Coroutines** — Open-source UI and concurrency libraries powering the Android client (Apache 2.0 License).

---

## Disclaimer, Liability & Privacy

- **Not Affiliated:** This repository is not created by, maintained by, or affiliated with Oasis Lighting / HeyOasis / Mixtiles.
- **No Warranty / Not Responsible for Damage:** This software interacts with your bulbs through an unofficial path that is not supported by the manufacturer. It is provided **"AS IS"**, without warranty of any kind. **The author assumes no responsibility or liability for any hardware damage, bulb malfunction, account issues, or other losses resulting from its use.**
- **Credentials Stay Local:** Your Oasis credentials are sent only to the Oasis ESP RainMaker authentication endpoint; tokens are stored exclusively on your own device (`SharedPreferences` with `allowBackup="false"` on Android, or your local user directory for Python tools). No telemetry or third-party analytics are included.

---

## License

This project is licensed under the **MIT License** — see [LICENSE](LICENSE) for full terms.
