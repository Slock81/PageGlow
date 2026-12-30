# PageGlow — Project Handoff

## 1. Current Status

**MVP + Batches 1–4 Complete** and verified on a physical device (`SM_S936U` / Android 10+):
- **Core MVP (Milestones 0–5)**:
  - AGP `9.1.1`, Gradle `9.6.0`, Kotlin `2.3.0`, Jetpack Compose BOM `2026.12.00`, `compileSdk = 37`, `minSdk = 29`.
  - `ACTION_SEND` (`text/plain`) share intake, `ShareIntentParser` + unit tests, clipboard paste fallback.
  - Live `QuoteCardPreview`, tabbed `EditorScreen` (`Style` / `Edit Text`), `PageGlowTheme` (Light/Dark + Material You).
  - High-res (`1080×1350` & `1080×1080`) local PNG rendering with iterative font-size fitting (`CardRenderer`), `MediaStore` save (`Pictures/PageGlow`), and `FileProvider` sharing.
- **Batch 1 (Quick Wins)**: `A-` / `A+` font-size stepper (`fontSizeOffsetSp`) and **Randomize** button.
- **Batch 2 (Typography & Atmosphere)**: 6 bundled OFL Google Fonts in `res/font/` (*Lora*, *Playfair Display*, *Cinzel*, *Dancing Script*, *Fredoka*, *JetBrains Mono*), 10 themes, and shared `BackdropRenderer` for scenic backdrops (*Dark Fantasy* moon & castle, *Cosmic*, *Botanical*, *Arch Frame*).
- **Batch 3 (Corner Icons)**: 8 single-color vector drawables in `res/drawable/` (*Wand*, *Lightning*, *Moon*, *Sword*, *Feather*, *Book*, *Leaf*, *Sparkles*) with `Opposite` / `Top` / `Bottom` corner placement rendered identically in preview and PNG export.
- **Batch 4 (Genre Matching & Local Cache)**: `INTERNET` permission + `GenreLookupService` (Open Library Search API with Kindle series parenthetical stripping), `BookGenre` presets (9 genres), and `BookGenreCache` (`SharedPreferences`) so books stay matched offline on future quotes.

## 2. Key Files

- `app/src/main/AndroidManifest.xml` — `INTERNET` permission, `ACTION_SEND` (`text/plain`) intent filter, `singleTop`, `adjustResize`, `FileProvider`.
- `app/src/main/java/com/pageglow/app/MainActivity.kt` — Intent handling, clipboard paste, async save/share, and genre lookup/cache orchestration.
- `app/src/main/java/com/pageglow/app/MainViewModel.kt` — `EditorUiState`, style/font-size/icon/genre actions, and `onRandomizeStyle()`.
- `app/src/main/java/com/pageglow/app/model/QuoteModels.kt` — `QuoteDraft`, `QuoteSource`, `ShareParseResult`.
- `app/src/main/java/com/pageglow/app/model/CardTemplate.kt` — `CardTemplate` (10 themes), `CardTypography` (7 fonts), `CardIcon` (8 icons), `IconPlacement`, `CardBackdrop`, `CardAspectRatio`, `CardStyle`.
- `app/src/main/java/com/pageglow/app/model/BookGenre.kt` — `BookGenre` presets and `BookGenreMatcher`.
- `app/src/main/java/com/pageglow/app/domain/ShareIntentParser.kt` — Conservative parser for Kindle and generic shared text.
- `app/src/main/java/com/pageglow/app/domain/BackdropRenderer.kt` — Shared `android.graphics.Canvas` renderer for scenic backdrops and tinted corner icons.
- `app/src/main/java/com/pageglow/app/domain/CardRenderer.kt` — `Canvas` + `StaticLayout` 1080px-wide PNG renderer with dynamic font-size fitting.
- `app/src/main/java/com/pageglow/app/domain/ImageExporter.kt` — `MediaStore` (`Pictures/PageGlow`) saver and `FileProvider` cache writer.
- `app/src/main/java/com/pageglow/app/domain/GenreLookupService.kt` — Open Library Search API client (`HttpURLConnection` + `org.json`).
- `app/src/main/java/com/pageglow/app/domain/BookGenreCache.kt` — `SharedPreferences` cache mapping `(bookTitle, author) -> BookGenre`.
- `app/src/main/java/com/pageglow/app/ui/components/QuoteCardPreview.kt` — Live Compose card preview.
- `app/src/main/java/com/pageglow/app/ui/editor/EditorScreen.kt` — Tabbed (`Style` / `Edit Text`) UI with **Randomize**, **Match Genre**, `A-`/`A+`, icon/theme pickers, and bottom `Save Image` / `Share Card` actions.
- `app/src/main/java/com/pageglow/app/ui/theme/Theme.kt` — `PageGlowTheme` (Light/Dark + Material You dynamic color on Android 12+).
- `app/src/test/java/com/pageglow/app/` — JVM unit tests (`ShareIntentParserTest`, `MainViewModelTest`, `BookGenreMatcherTest`).

## 3. Observed Kindle Android Share Format

Tested on-device with the Kindle Android app:
- **`EXTRA_SUBJECT`**: `Interesting quote from "<Book Title>"`
- **`EXTRA_TEXT`**:
  ```text
  I thought of you when I read this quote from "<Book Title>" by <Author> -

  "“<Quote Text>”"

  Start reading this book for free: https://read.amazon.com/kp/kshare?asin=...
  ```
- `ShareIntentParser` handles this format, older `— Author / Title` and `— Title by Author` formats, multi-paragraph quotes with internal dialogue, and plain text with missing metadata.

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

## 6. Potential Next Steps

- **9:16 Story Format**: Add a `1080×1920` Story aspect ratio alongside `4:5` and `1:1`.
- **Custom Color & Texture Controls**: Background/accent color overrides and subtle paper grain texture.
- **More Scenic Backdrops & Icons**: Additional genre-specific silhouettes (e.g., *Sci-Fi* planets, *Mystery* skyline/fog, *Romance* florals).
- **Play Store Readiness (if desired)**: Custom app icon/adaptive icon assets, release signing config, R8/ProGuard verification, and broader `minSdk` testing.
