# PageGlow

PageGlow is a native Android application that transforms highlighted text passages from Kindle (and other reading apps) into polished, shareable quote cards.

## Features (Planned MVP)

- **Android Share Target**: Receive highlighted passages directly from Kindle and other apps via `ACTION_SEND` (`text/plain`), with a manual paste fallback.
- **Smart Quote Parsing**: Extracts the passage and best-effort book title / author metadata while stripping trailing copyright notices and store links.
- **Live Editorial Editor**: Edit quote text, book title, and author with real-time card preview.
- **Curated Templates & Styling**: Multiple literary templates with customizable typography, alignment, colors, and subtle backgrounds/gradients.
- **Local High-Res Export & Share**: Renders crisp PNG quote cards locally, saves to `Pictures/PageGlow` via `MediaStore`, and shares via the native Android Sharesheet.

## Tech Stack

- **Language**: Kotlin
- **UI**: Jetpack Compose + Material 3
- **Architecture**: Single-module MVVM + Unidirectional Data Flow (UDF)
- **Minimum SDK**: Android 10 (API 29)
- **Storage / Privacy**: 100% local rendering; no backend, no user accounts, no `INTERNET` permission required

## Planned Milestones

- **Milestone 0**: Toolchain setup & Gradle/Compose project scaffold
- **Milestone 1**: `ACTION_SEND` share intake, `ShareIntentParser` + unit tests, and manual paste fallback
- **Milestone 2**: Quote editor & live WYSIWYG card preview
- **Milestone 3**: Editorial templates, typography, alignment, and color/background customization
- **Milestone 4**: High-res `Bitmap` rendering, `MediaStore` save, and `FileProvider` sharing
- **Milestone 5**: Dynamic text sizing, polish, and verification

## Status

**MVP Complete (Milestones 0–5)**:
- `ACTION_SEND` (`text/plain`) share intake from Kindle and other reading apps + clipboard paste fallback
- Conservative `ShareIntentParser` with unit test coverage
- Live WYSIWYG quote card editor with 5 literary themes, typography/alignment/format controls, and adaptive Dark Mode / Material You UI
- High-resolution (`1080×1350` & `1080×1080`) local PNG rendering with dynamic text fitting
- Local gallery save (`Pictures/PageGlow` via `MediaStore`) and native Android share via `FileProvider`

## Build & Test

```powershell
.\gradlew.bat testDebugUnitTest assembleDebug
```

## Development Note

This project is being built collaboratively using **Antigravity** and **Gemini Hydrogen**.
