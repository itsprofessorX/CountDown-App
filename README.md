
# 2027 Countdown — AMOLED Minimalist Edition (Android)

An ultra-lightweight native Android app (~60–120 KB APK) featuring a **true `#000000` AMOLED dark theme**, **iOS-inspired frosted glassmorphism**, and buttery-smooth **60/120fps native Canvas animations** — with **zero external library dependencies**.

## Features
- **True AMOLED Dark Theme (`#000000`) + Light Glass Toggle** (saved automatically)
- **Live Chronometer** with **IST / Local** timezone switcher
- **Time Until 2027** with animated sliding digits, percentage badge, and shimmering gradient progress bar
- **Quick Perspective Strip** (Weeks Left, Weekends Left, Hours Left)
- **Time Elapsed in 2026** with animated digits, percentage done, and pink-to-violet shimmer progress bar
- **2026 & 2027 Festival Tracker** evaluated in IST, with region tags, tentative lunar/moon-sighting notes, hero badge (`Today!` or `Xd left`), and smooth expandable list of the next 5 festivals
- **New Year 2027 Fireworks Celebration** — native hardware-accelerated confetti burst overlay (tap the `Next Stop: 2027` headline anytime to replay!)
- **One-Tap Share** — copies summary to clipboard (long-press opens the Android Share Sheet)
- **Adaptive Vector Launcher Icon** + Android 13+ monochrome themed icon
- **Zero battery waste** — ticker & ambient animations pause cleanly in `onPause()`

## Build & Release Automatically via GitHub Actions
1. Create a new repository on GitHub.
2. Upload/extract all files from this folder (make sure `.github/workflows/build-release.yml` is included!).
3. Push to `main` (or trigger **Actions → Build & Release Android APK → Run workflow**).
4. Once complete (~1–2 minutes), download **`2027-Countdown-AMOLED.apk`** straight from the **Releases** page!

### Optional: Custom Release Signing
By default, GitHub Actions produces an immediately installable release APK signed with the Android debug key. To sign with your own keystore, add these **Repository Secrets** under **Settings → Secrets and variables → Actions**:
- `KEYSTORE_BASE64` — Base64-encoded `.jks` keystore file
- `KEYSTORE_PASSWORD`
- `KEY_ALIAS`
- `KEY_PASSWORD`

## Why Is the APK So Small?
- **Pure Java 17 + Android Framework SDK** (no Kotlin stdlib, no AndroidX/Material/Compose bloat, no WebView)
- **R8 Full Mode** (`minifyEnabled = true`, `shrinkResources = true`, `crunchPngs = true`, 5 optimization passes)
- **Vector-only UI & Adaptive Icons** (razor-sharp at any DPI, tiny byte footprint)

Made with ♥ by [ProFessor](https://itsprofessorx.com/) · [Telegram Bot](https://t.me/days_left_count_Bot)
