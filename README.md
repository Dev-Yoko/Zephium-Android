<div align="center">
  <h1>Zephium for Android</h1>
  <p><strong>A fast, calm, private Android browser built in Kotlin, Jetpack Compose & Material 3.</strong></p>
  <p>
    <a href="LICENSE"><img src="https://img.shields.io/badge/license-MPL--2.0-blue" alt="License: MPL-2.0" /></a>
    <img src="https://img.shields.io/badge/platform-Android%208.0%2B%20(API%2026--35)-3DDC84" alt="Android 8.0+" />
    <img src="https://img.shields.io/badge/UI-Jetpack%20Compose%20%2B%20Material%203-7FB3F5" alt="Jetpack Compose" />
  </p>
</div>

Zephium for Android is a clean, Android-only native browser repository migrated from [Dev-Yoko/Zephium](https://github.com/Dev-Yoko/Zephium). All desktop-only code (`desktop/`, `crates/`, `vendor/`, Tauri/Wry forks, macOS/Windows/Linux adapters, and installers) has been removed; only Android-native source code, Gradle build files, and migrated Zephium assets live here.

## Features

- **Sky New Tab**: Day/night sky photography (`sky_day.png` / `sky_night.png`), the exact Zephium vector wordmark rising out of blur (`720ms` `cubic-bezier(0.16, 1, 0.3, 1)`), live clock & date, time-aware greeting, Kept Sites grid, and daily figures (Trackers Blocked, Focus progress meter, Tasks due).
- **Exact Zephium Design & Motion System**: All 13 desktop theme presets (`Zephium`, `Paper`, `Midnight`, `Sand`, `Nord`, `Catppuccin`, `Dracula`, `Gruvbox`, `Rosé Pine`, `Solarized`, `Tokyo Night`, `Everforest`, `GitHub`), 8 space tints, tonal luminance ladder, exact cubic-bezier curves, damped springs, shimmer bars, orbit spinner, press scale (`0.97`), and full reduced-motion support.
- **Native Ad & Tracker Shield**: Ships Zephium's bundled `blocker-seed/v1/` filter lists (EasyList, EasyPrivacy, and uBlock Origin uAssets) compressed as `.txt.gz`, intercepts requests inside `WebViewClient.shouldInterceptRequest`, injects generic cosmetic hiding rules, supports per-site pause, and tracks daily/total blocked counts.
- **Tabs & Spaces**: Color-tinted Spaces, isolated Private tabs (no history, cookies, or DOM storage persisted), pinning, sleeping tab indicator, duplicate, close-all, and undo closed tab snackbar.
- **Command Launcher**: Mobile counterpart to desktop `⌘⇧Space` supporting `!g`, `!d`, `!b`, `!br` search shortcuts, `@tabs`, `@history`, `@notes`, and `>` command scopes, plus one-tap **Add as Task**.
- **Ask Zephium AI (BYOK)**: Bring your own key for OpenAI, Anthropic, Google Gemini, xAI, Mistral, DeepSeek, Groq, Cerebras, OpenRouter, or local Ollama/custom OpenAI-compatible servers. Keys are encrypted via Android Keystore (`AES/GCM/NoPadding`) and excluded from cloud backups.
- **Built-in Productivity**:
  - **Tasks**: Natural-language parsing (e.g. `"Call Anna tomorrow at 3pm !high"`), Today/Tomorrow/Upcoming/Completed groups, priorities, and linked clickable page URLs.
  - **Notes**: Markdown editor with live preview, 7 Zephium note tints, linked page URLs, and share sheet.
  - **Time & Focus**: Device-only per-domain web time breakdown and Focus countdown timer (25/45/60m) that pauses distracting sites until your round ends.
- **Full Browser Essentials**: Bottom or top adaptive address bar, default-browser intent filters (`http`/`https`), Reader Mode (Dark/Sepia/Light + font size), Find in Page, Desktop Site toggle, Bookmarks, History, Downloads (`DownloadManager`), SSL warning refusal dialog, Camera/Microphone permission prompts, fullscreen HTML5 video, and home-screen app shortcuts.

## Migrated Assets from Desktop Zephium

| Source in `Zephium` | Destination in `Zephium-Android` |
| --- | --- |
| `desktop/icons/android/*` | `app/src/main/res/mipmap-*` & `values/ic_launcher_background.xml` |
| `assets/blocker-seed/v1/*` | `app/src/main/assets/blocker-seed/v1/` (EasyList, EasyPrivacy, uBlock, licenses, NOTICE) |
| `assets/sky/day-source.png`, `night-source.png` | `app/src/main/res/drawable-nodpi/sky_day.png`, `sky_night.png` |
| `assets/brand/zephium-logo.png` | `app/src/main/res/drawable-nodpi/zephium_logo.png` |
| `assets/sounds/intro.m4a` | `app/src/main/res/raw/intro.m4a` |
| `frame/src/shared/ipc/theme-presets.json` | `app/src/main/assets/theme-presets.json` + `ThemePresets.kt` |
| `frame/src/shared/lib/wordmark.ts` | `ui/components/ZephiumWordmark.kt` |
| `frame/src/styles/tokens.css`, `NewTab.svelte` | `ui/theme/ZephiumTheme.kt`, `ZephiumMotion.kt`, `ui/components/ZephiumAnimations.kt` |
| `crates/zephium-core/src/search.rs` | `data/SearchPolicy.kt` |
| `LICENSE` | `LICENSE` (MPL-2.0) |

## Project Structure

```text
app/src/main/java/app/zephium/browser/
├── MainActivity.kt              # Edge-to-edge host, intents, app shortcuts, reduced motion
├── ZephiumApplication.kt        # App container & notification channels
├── data/                        # Models, SQLite store, BlockerEngine, SearchPolicy, AI client, KeyStore
├── viewmodel/BrowserViewModel.kt
└── ui/
    ├── theme/                   # ZephiumTheme (13 presets, 8 tints) & ZephiumMotion
    ├── components/              # ZephiumWebViewHost, ZephiumWordmark, animations, controls
    └── screens/                 # NewTab, Browser, TabSwitcher, Launcher, Ask, Tasks, Notes, TimeFocus, Library, Shield, Reader, Settings, Onboarding
```

## Build & Run

Open the project in **Android Studio** (JDK 17, Android SDK 35) or run from the CLI:

```sh
gradle :app:testDebugUnitTest
gradle :app:lintDebug
gradle :app:assembleDebug
```

Debug APKs are also built automatically by [`.github/workflows/android.yml`](.github/workflows/android.yml) on every push to `main` and uploaded as the `Zephium-Android-debug-apk` artifact.

## Privacy & Licensing

- **Zero first-party telemetry.** History, bookmarks, tasks, notes, time tracking, and tab state stay on-device.
- Licensed under **MPL-2.0**. Bundled filter lists retain their unmodified upstream licenses: **CC-BY-SA-3.0** (EasyList / EasyPrivacy) and **GPL-3.0-only** (uBlock Origin uAssets).
