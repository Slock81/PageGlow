# PageGlow — Project Handoff

## 1. Current Status

**MVP Complete (Milestones 0–5)** and verified on a physical device (`SM_S936U` / Android 10+):
- **Milestone 0**: Project scaffolded with AGP `9.1.1`, Gradle `9.6.0`, Kotlin `2.3.0`, Jetpack Compose BOM `2026.12.00`, `compileSdk = 37`, `minSdk = 29`.
- **Milestone 1**: `ACTION_SEND` (`text/plain`) share intake, conservative `ShareIntentParser` with unit tests, and clipboard paste fallback.
- **Milestone 2**: `MainViewModel` (`StateFlow`), live WYSIWYG `QuoteCardPreview`, and `EditorScreen`.
- **Milestone 3**: 5 literary themes (*Warm Paper*, *Nocturne*, *Sage*, *Swiss*, *Dusk*), typography (*Serif*, *Sans*, *Mono*), alignment (*Left*, *Center*), and format (*4:5 Portrait*, *1:1 Square*) controls.
- **Milestone 4**: High-res (`1080×1350` & `1080×1080`) local PNG rendering via `CardRenderer`, gallery save to `Pictures/PageGlow` via `MediaStore`, and native Android Sharesheet export via `FileProvider`.
- **Milestone 5**: Adaptive Dark Mode / Material You app theme (`PageGlowTheme`), iterative font-size fitting in `CardRenderer` to prevent clipping on long quotes, balanced quote-unwrapping fix for dialogue, and edge-case unit tests.

## 2. Key Files

- `app/src/main/AndroidManifest.xml` — `ACTION_SEND` (`text/plain`) intent filter, `singleTop` launch mode, `adjustResize`, and `FileProvider` registration.
- `app/src/main/java/com/pageglow/app/MainActivity.kt` — Intent handling (`onCreate` / `onNewIntent`), clipboard paste, and async save/share orchestration.
- `app/src/main/java/com/pageglow/app/MainViewModel.kt` — `EditorUiState` and state updates for draft text and card styling.
- `app/src/main/java/com/pageglow/app/model/QuoteModels.kt` — `QuoteDraft`, `QuoteSource`, `ShareParseResult`.
- `app/src/main/java/com/pageglow/app/model/CardTemplate.kt` — `CardTemplate`, `CardStyle`, `CardTypography`, `CardAlignment`, `CardAspectRatio`.
- `app/src/main/java/com/pageglow/app/domain/ShareIntentParser.kt` — Conservative parser for Kindle and generic shared text.
- `app/src/main/java/com/pageglow/app/domain/CardRenderer.kt` — `Canvas` + `StaticLayout` 1080px-wide PNG renderer with dynamic font-size fitting.
- `app/src/main/java/com/pageglow/app/domain/ImageExporter.kt` — `MediaStore` (`Pictures/PageGlow`) saver and `FileProvider` cache writer.
- `app/src/main/java/com/pageglow/app/ui/components/QuoteCardPreview.kt` — Live Compose card preview.
- `app/src/main/java/com/pageglow/app/ui/editor/EditorScreen.kt` — Tabbed (`Style` / `Edit Text`) UI with bottom `Save Image` / `Share Card` actions.
- `app/src/main/java/com/pageglow/app/ui/theme/Theme.kt` — `PageGlowTheme` (Light/Dark + Material You dynamic color on Android 12+).
- `app/src/test/java/com/pageglow/app/domain/ShareIntentParserTest.kt` & `MainViewModelTest.kt` — JVM unit tests (13 tests passing).

## 3. Observed Kindle Android Share Format

Tested on-device with the Kindle Android app:
- **`EXTRA_SUBJECT`**: `Interesting quote from "<Book Title>"`
- **`EXTRA_TEXT`**:
  ```text
  I thought of you when I read this quote from "<Book Title>" by <Author> -

  "“<Quote Text>”"

  Start reading this book for free: https://read.amazon.com/kp/kshare?asin=...
  ```
- `ShareIntentParser` handles this format as well as older `— Author / Title` formats, `— Title by Author` formats, and plain text with missing metadata.

## 4. Environment & Build Notes

- **JDK**: Uses Android Studio Rabbit 3's bundled JBR (`C:\Program Files\Android\Android Studio\jbr`, OpenJDK 25).
- **Android SDK**: `%LOCALAPPDATA%\Android\Sdk` (configured in git-ignored `local.properties`).
- **Build & Test Command**:
  ```powershell
  $env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
  .\gradlew.bat testDebugUnitTest assembleDebug --no-daemon --offline
  ```
- **Device Install Note**: On Samsung devices, **Auto Blocker** can disable USB debugging/file transfer; keep it off (or use Wireless Debugging) when deploying via `adb`.

## 5. How to Resume in a New Session

1. Open `d:\AG\PageGlow` in a new Antigravity conversation.
2. Start with: *"Read `HANDOFF.md` and `README.md` to get up to speed on PageGlow. Here's what I'd like to work on next: ..."*
3. Mention any feedback from your test spin (UI tweaks, new Kindle/other reading-app share formats, or new features).

## 6. Potential Next Steps (Post-MVP)

- **Bundled Editorial Fonts**: Add custom `.ttf`/`.otf` literary fonts (e.g., *Literata*, *Playfair Display*, *Lora*, *JetBrains Mono*) in `res/font/` for both `QuoteCardPreview` and `CardRenderer`.
- **Subtle Paper Textures & Watermarks**: Optional subtle grain/paper texture overlay and an optional toggleable `PageGlow` footer mark.
- **9:16 Story Format**: Add a `1080×1920` Story aspect ratio alongside `4:5` and `1:1`.
- **Fine-Grained Style Controls**: Custom background/accent color picker, font size override slider, and padding controls.
- **Play Store Readiness (if needed later)**: App icon/adaptive icon assets, release signing config, ProGuard/R8 rules verification, and broader `minSdk` / device testing.
