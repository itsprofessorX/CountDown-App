<p align="center">
  <img src="docs/banner.svg" alt="Countdown 2028 Animated AMOLED Banner" width="100%" />
</p>

<p align="center">
  <a href="https://github.com/itsprofessorX/CountDown-App/releases/latest">
    <img src="https://img.shields.io/github/v/release/itsprofessorX/CountDown-App?style=flat-square&color=38BDF8&label=Release&logo=github" alt="Latest Release" />
  </a>
  <img src="https://img.shields.io/badge/Android-8.0%20–%2015%20(API%2026–35)-34D399?style=flat-square&logo=android&logoColor=white" alt="Android Support" />
  <img src="https://img.shields.io/badge/Theme-True%20AMOLED%20%23000000-000000?style=flat-square" alt="True AMOLED" />
  <img src="https://img.shields.io/badge/Dependencies-Zero-FBBF24?style=flat-square" alt="Zero Dependencies" />
</p>

<p align="center">
  A minimalist, ultra-lightweight native Android chronometer built on pure <strong><code>#000000</code> AMOLED black</strong>.<br/>
  Zero bloat libraries. Responsive on every screen size. Buttery 60/120fps native Canvas animations.
</p>

---

## Features (v3.0.0)

| Feature | What It Does |
| --- | --- |
| **Precision 2028 Dial** | 60 radial ticks, animated sweep arc, live pulsing endpoint dot, tabular `HH : MM : SS`, and fireworks on New Year 2028 *(tap dial to replay!)* |
| **Home Screen AMOLED Widget** | Pitch-black minimal widget showing days/hours left, year progress bar, and the next upcoming festival |
| **Zen / Desk Clock Mode** | Fullscreen AMOLED nightstand clock with **burn-in safe pixel-shifting** every 45 seconds |
| **365-Dot Year Matrix** | Interactive GitHub-style dot grid for all 365 days of 2027 — elapsed, **today**, and **gold festival dots** *(tap any dot to inspect!)* |
| **My Milestones** | Add personal custom countdowns *(Birthday, Exam, Trip, Goal)* stored locally with zero account needed |
| **Festival Notifications** | Opt-in daily reminders at **8:00 AM IST** (day of + day before, survives reboots, long-press to test) |
| **9:16 Story Card Share** | Renders a crisp **1080×1920 AMOLED** PNG card via native Canvas ready for WhatsApp Status / IG Stories |
| **Daily Minimalist Quote** | 20 curated 1-line reflections rotating daily at midnight — tap to shuffle |
| **5 AMOLED Accent Themes** | Instant live switching between **Cyan · Mono · Gold · Emerald · Crimson** |
| **Dynamic Haptic & Tick Sound** | Optional crisp mechanical click & haptic pulse (zero bundled audio files!) |
| **Animated Refresh & IST/LOCAL** | 360° spring refresh button syncing dial, bars, festivals, milestones, and widget immediately |
| **In-App Auto-Updater** | Silently checks GitHub Releases on launch + manual `Update` button in the compact bottom bar |

---

## Built to Fit Every Screen
- Responsive centered container (`max 600dp`) for **compact phones, tall OLED phones, foldables, and tablets**
- Dynamic dial scaling & proportional typography based on real display metrics
- Full edge-to-edge **WindowInsets** handling for notches, punch-holes, and gesture bars

---

## Download & Install
Download the latest **`Countdown-2028-AMOLED.apk`** from the **[Releases page](https://github.com/itsprofessorX/CountDown-App/releases/latest)**.

## Manual Build via GitHub Actions
Builds run **only on manual trigger** (no duplicate auto-builds on push):
1. Go to **Actions → Build & Release Android APK**
2. Click **Run workflow** *(optionally enter a custom `tag`, or leave blank to use `v<versionName>` from `app/build.gradle.kts`)*
3. Download the release APK straight from **Releases**.

---

## Why So Small?
- **Pure Java 17 + Android Framework SDK** (no Kotlin stdlib, no AndroidX/Material/Compose bloat, no WebView)
- **R8 Full Mode** (`minifyEnabled = true`, `shrinkResources = true`, `crunchPngs = true`)
- **Vector-only UI & Adaptive `28` Launcher Icon** + Android 13–15 monochrome themed icon

---

<p align="center">
  Built by <strong>ProFessor</strong>
</p>
