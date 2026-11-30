# Flash Cards (v.6.0.0) — native Android

Vocabulary trainer for Russian speakers learning **German** and **English** (British and American).
Native Kotlin / Jetpack Compose port of the Python/KivyMD app (v.0.5.0 – v.1.0.0 in the parent folder).

Works completely offline: no internet permission, no accounts, no ads, no tracking.

## Features

- **Flash cards:** tap to flip, tap again to skip; swipe right = *Known*, swipe left = *Unknown*
  (quick flicks count too).
- **Three dictionaries,** switchable in any combination with the flag icons:

  | Dictionary | Words | Packs of 500 |
  |---|---:|---:|
  | German → Russian | 4,486 | 9 |
  | British English → Russian | 5,131 | 11 |
  | American English → Russian | 150,041 | 301 |

- **Packs instead of whole dictionaries:** words come in packs of 500, most frequent first. After 301 answered
  words the next pack opens; unknown words of the previous pack keep coming back. At most 1,500 words per
  active dictionary are in memory.
- **Weighted selection:** *Unknown* words appear more often, *Known* ones less.
- **Levels and badges:** 1 point per *Known* answer, a new level every 10 points, 101 badge designs from
  0 *Tabula Rasa* to 100 *Professor of Linguistics*.
- **Progress screen** (tap the footer): stacked bars per day by language, *Known answers* or
  *Mastered words*, 7 days / 30 days / all, language filter chips.
- **Share screenshots** with friends via the Android share sheet.
- **UI in English, Deutsch, Русский** (switchable in the app), **Day / Night mode**, auto card flip,
  *Save learning progress* switch.

## Build

Requirements: Android Studio (AGP 8.13), JDK 17, Android SDK 36 (target) / 24 (min).

```bash
./gradlew :app:testDebugUnitTest   # unit tests
./gradlew :app:assembleDebug       # debug APK
./gradlew :app:assembleStaging     # release-optimized APK, signed with the local debug key (for phone tests)
./gradlew :app:bundleRelease       # Play Store bundle (needs your upload key, see materials/play_store/)
```

APKs are written to `app/build/outputs/apk/<buildType>/`.

## How it works

```
app/src/dictionaries/*.csv          source dictionaries (Weight, Word_1, Part_1, Word_2, Part_2), sorted by frequency
        │  Gradle task splitDictionaries (app/build.gradle.kts)
        ▼
assets dict/<name>/000.tsv …        500-word parts, "word<TAB>translation", generated at build time
        │  DictionaryLoader
        ▼
DeckWindow                          previous | current | next part per active dictionary
        │
FlashcardViewModel                  card choice, scoring, packs, auto flip
        │
ProgressStore (files/progress.tsv)  current pack, weight per answered word, daily log for the chart
```

| Package | Contents |
|---|---|
| `com.flashcards.mobile` | `MainActivity` (splash, drawer, progress screen overlay) |
| `com.flashcards.ui.composables` | screen parts: top bar, card area, badge, footer, settings/help drawer, progress screen |
| `com.flashcards.ui.components` | flash card with flip animation and swipe gestures |
| `com.flashcards.ui.viewmodel` | `FlashcardViewModel` and its factory |
| `com.flashcards.util` | dictionary parts, `DeckWindow`, `ProgressStore`, levels, localization, constants |
| `com.flashcards.data` | settings (DataStore), card model, session stats |

- Texts: `app/src/main/assets/locales.json` (EN/DE/RU), achievements: `assets/achievements.json`.
- Badge and icon artwork: `materials/img_assets/` (SVG sources), converted to vector drawables with
  `scripts/SvgConv.java`.

## Tests

`app/src/test/java/com/flashcards/util/`: dictionary parts, sliding window, progress index, date ranges
for the progress chart.

## Project files

- `project_brief.md`: platform, data, features and status at a glance
- `CLAUDE.md`: working rules and decisions for this project
- `materials/`: design assets, notes, Play Store documents (`materials/play_store/`)
- `scripts/git_commit_local.sh`: syncs this project into the repo folder and commits

## History

v.0.5.0 – v.1.0.0: Python / KivyMD · v.6.0.0-kt: native Kotlin port with the final design assets.
