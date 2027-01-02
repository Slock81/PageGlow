<p align="center">
  <img src="docs/branding/readme_hero.png" alt="PageGlow — Turn book highlights into shareable editorial quote cards" width="100%" />
</p>

<p align="center">
  <strong>Native Android</strong> &bull;
  <strong>Kotlin &amp; Jetpack Compose</strong> &bull;
  <strong>Material 3</strong> &bull;
  <strong>Android 10+ (API 29+)</strong> &bull;
  <strong>Offline-First &amp; Ad-Free</strong>
</p>

PageGlow is a native Android application that transforms highlighted text passages from Kindle (and other reading apps) into polished, shareable quote cards.

## Example Cards

| Dark Fantasy (`Cinzel`) | Warm Paper (`Lora`) | Terracotta (`Playfair Display`) |
| :---: | :---: | :---: |
| ![Dark Fantasy Quote Card](docs/examples/dark_fantasy_card.png) | ![Warm Paper Quote Card](docs/examples/warm_paper_card.png) | ![Terracotta Quote Card](docs/examples/terracotta_card.png) |

## Features

- **Android Share Target**: Receive highlighted passages directly from Kindle and other apps via `ACTION_SEND` (`text/plain`), with a manual clipboard paste fallback.
- **Smart Kindle Quote Parsing**: Strips Kindle header/footer boilerplate and extracts book title and author metadata while preserving multi-paragraph quotes and internal dialogue.
- **Live Editorial Editor**: Edit quote text, book title, and author with a real-time WYSIWYG card preview and adaptive Dark Mode / Material You app theme.
- **10 Literary Themes & Scenic Backdrops**: *Warm Paper*, *Nocturne*, *Dark Fantasy* (moon & castle silhouette), *Sage* (botanical), *Swiss*, *Dusk* (cosmic), *Midnight*, *Terracotta* (editorial arch), *Rosewood*, and *Whimsy*.
- **7 Typography Styles + Quick Font Sizing**: Bundled OFL fonts (*Lora*, *Playfair Display*, *Cinzel*, *Dancing Script*, *Fredoka*, *JetBrains Mono*, plus *Modern Sans*) with `A-` / `A+` size controls.
- **Corner Icons & Randomize**: 8 single-color corner icons (*Wand*, *Lightning*, *Moon*, *Sword*, *Feather*, *Book*, *Leaf*, *Sparkles*) with placement options, plus a one-tap **Randomize** button.
- **Genre Matching & Local Book Cache**: Looks up book subjects via the Open Library Search API to auto-style cards by genre (*Dark Fantasy*, *Fantasy*, *Sci-Fi*, *Romance*, *Mystery*, *Humor*, *Nature / History*, *Non-Fiction*, *Literary*) and caches the genre per book locally.
- **Local High-Res Export & Share**: Renders `1080×1350` (4:5) or `1080×1080` (1:1) PNGs locally with dynamic text fitting, saves to `Pictures/PageGlow` via `MediaStore`, and shares via the native Android Sharesheet.

## Tech Stack

- **Language**: Kotlin
- **UI**: Jetpack Compose + Material 3
- **Architecture**: Single-module MVVM + Unidirectional Data Flow (UDF)
- **Minimum SDK**: Android 10 (API 29)
- **Privacy**: All card rendering and book genre caching happen locally; no backend or user accounts (`INTERNET` permission is used only when tapping **Match Genre** to query Open Library).

## Build & Test

```powershell
.\gradlew.bat testDebugUnitTest assembleDebug
```

## Development Note

This project is being built collaboratively using **Antigravity** and **Gemini Hydrogen**.
