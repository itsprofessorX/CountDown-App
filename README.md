<p align="center">
  <img src="docs/banner.svg" alt="Countdown 2028 Animated AMOLED Banner" width="100%" />
</p>

<p align="center">
  <a href="https://github.com/itsprofessorX/CountDown-App/releases/latest">
    <img src="https://img.shields.io/github/v/release/itsprofessorX/CountDown-App?style=flat-square&color=38BDF8&label=Release&logo=github" alt="Latest Release" />
  </a>
  <img src="https://img.shields.io/badge/Version-2.2.0-A855F7?style=flat-square" alt="Version 2.2.0" />
  <img src="https://img.shields.io/badge/Android-8.0%20–%2018%20(API%2026–38)-34D399?style=flat-square&logo=android&logoColor=white" alt="Android Support" />
  <img src="https://img.shields.io/badge/Theme-AMOLED%20Dark%20%26%20Light-000000?style=flat-square" alt="AMOLED Dark and Light" />
  <img src="https://img.shields.io/badge/Dependencies-Zero-FBBF24?style=flat-square" alt="Zero Dependencies" />
</p>

<p align="center">
  A minimalist, ultra-lightweight native Android chronometer featuring <strong>true <code>#000000</code> AMOLED Dark</strong> and crisp <strong>Light</strong> themes.<br/>
  Zero bloat libraries. Responsive on every screen size. Smooth 60/120fps native Canvas animations.
</p>

---

## Features

| Feature | Details |
| --- | --- |
| **Dual Themes (Dark & Light)** | One-tap Moon/Sun toggle in the top bar switching smoothly between **True `#000000` AMOLED Dark** and crisp **`#F5F7FB` Light** mode — persisted across restarts and synced across every screen, card, dialog, and bar |
| **Gradient Header & Live Clock** | Sleek `LIVE` pulsing indicator, dual-tone gradient **`Countdown 2028`** title (fits cleanly on all phone widths), enlarged today's date (`15sp` bold), and **IST / LOCAL** timezone toggle |
| **Precision 2028 Dial** | 60 radial ticks, animated sweep arc, pulsing live endpoint dot, tabular `HH : MM : SS`, and native spark fireworks on New Year 2028 *(tap the dial anytime to replay!)* |
| **Live Daily Quotes (Free API)** | Larger, bold high-contrast quotes fetched from free zero-key APIs (`zenquotes.io` with `dummyjson.com` fallback), cached daily, with offline curated fallback — *tap to fetch a new quote anytime* |
| **5 Circular Accent Themes** | Concentric dot picker to switch live between **Cyan · Mono · Gold · Emerald · Crimson** across the dial, bars, dot matrix, buttons, dialogs, and home widget |
| **Uniform Stat Boxes** | Clean equal-height **`WEEKS` · `WEEKENDS` · `HOURS`** cards with centered bold tabular numbers |
| **2027 Elapsed Tracker** | Live `DDd HHh MMm SSs` readout, percentage done, and animated hairline progress bar |
| **Interactive 365-Dot Year Matrix** | GitHub-style dot grid for all 365 days of 2027 — color-coded **`Today`** & **gold `Festival`** legend, plus a dedicated bottom **info box** showing the tapped date, `FESTIVAL` / `DAY X / 365` badge, and all-religion festival details |
| **All-Religion 2027 Festival Calendar** | 100+ observances across **Hindu, Islamic, Christian (Western & Orthodox), Sikh, Jain, Buddhist, Jewish, Parsi/Zoroastrian, Bahá'í**, National & Regional cultural dates — evaluated in IST with moon-sighting notes |
| **Festival Notifications** | Opt-in daily reminders at **8:00 AM IST** (day of + day before, survives reboots, Android 13+ runtime permission prompt, long-press to send a test alert) |
| **My Milestones** | Personal custom countdowns *(Birthday, Exam, Trip, Goal)* stored locally with custom sleek AMOLED/Light **Add** & **Delete** card dialogs |
| **Zen / Desk Clock Mode** | Fullscreen AMOLED nightstand clock with `FLAG_KEEP_SCREEN_ON` and **burn-in safe pixel-shifting** every 45 seconds |
| **Home Screen AMOLED Widget** | Minimal widget showing days/hours left, year progress bar (dynamically tinted on Android 12+), and next upcoming festival |
| **9:16 Story Card Generator** | Renders a crisp **1080×1920 AMOLED PNG** via native Canvas featuring the live dial, quote, and next festival — ready for WhatsApp Status & IG Stories |
| **Dynamic Haptic & Tick Sound** | Optional subtle click & haptic pulse using built-in Android system feedback (zero bundled audio files) |
| **In-App Auto-Updater** | Silently checks GitHub Releases on launch + manual `Update` button in the compact bottom bar — includes a **live download progress dialog** (`%`, `KB/MB`), `OpenableColumns` install provider, and consistent cached signing key |

---

## Responsive Design
- Centered container (`max 600dp`) tailored for **compact phones, tall OLED phones, foldables, and tablets**
- Dynamic dial & typography scaling based on real display metrics
- Full edge-to-edge **WindowInsets** handling for notches, punch-holes, and gesture bars

---

## Download
Grab the latest **`Countdown-2028-AMOLED.apk`** directly from the **[Releases page](https://github.com/itsprofessorX/CountDown-App/releases/latest)**.

---

## Build & Release Workflows (Manual Only)
No auto-builds run on push — preventing unwanted or duplicate releases:

1. **Test first:** Go to **Actions → `Build APK (Test Only)` → Run workflow**.
   Downloads `Countdown-2028-AMOLED.apk` as a workflow artifact **without** touching the Releases page.
2. **Publish release:** Go to **Actions → `Release APK (Publish to Releases)` → Run workflow**.
   Optionally pass a custom `tag` (defaults to `v<versionName>` from `app/build.gradle.kts`). Automatically generates a full **What's Changed** changelog from commit history since the previous tag and publishes the release.

---

## Why So Small?
- **Pure Java 17 + Android Framework SDK** — zero Kotlin stdlib, zero AndroidX/Material/Compose bloat, zero WebView
- **R8 Full Mode** (`minifyEnabled = true`, `shrinkResources = true`, `crunchPngs = true`)
- **Vector-only UI & Adaptive `28` Launcher Icon** + Android 13–18 monochrome themed icon

---

<p align="center">
  Built by <strong>ProFessor</strong>
</p>
