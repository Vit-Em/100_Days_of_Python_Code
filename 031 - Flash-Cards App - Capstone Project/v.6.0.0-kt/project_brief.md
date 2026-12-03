# Project Brief: Flash Cards Mobile (Kotlin)

**Type:** native Android app (Kotlin, Jetpack Compose, Material 3)
**Version:** 6.0.0 (versionCode 602) · predecessor: v.0.5.0 – v.1.0.0 (Python / KivyMD)
**Status (30 Nov 2026):** feature complete, phone-tested (Xiaomi Mi 9T Pro); Play Store preparation in progress

## 1. Summary
Offline vocabulary trainer for Russian speakers learning German and English. Cards are flipped and swiped
(known / unknown); weighted selection repeats unknown words; 101 levels with own badge artworks; a progress
screen shows daily learning by language. UI in English, German and Russian, Day and Night mode.

## 2. Platform
- minSdk 24 (Android 7.0), target/compile SDK 36, edge-to-edge
- AGP 8.13.2, Kotlin 1.9.24, Compose BOM 2024.05, JDK 17
- No permissions, no network, R8-minified release; native DataStore libs 16 KB aligned

## 3. Data
| | Cards | Packs (500) |
|---|---:|---:|
| German → Russian | 6,834 | 14 |
| British English → Russian | 7,241 | 15 |
| American English → Russian | 144,556 | 290 |

- Sources `app/src/dictionaries/chunks/` (5 columns per year, rarest first); the Gradle task `splitDictionaries`
  builds 500-card packs, most popular first, without identical duplicates.
- Cards show the part of speech on both sides; `*` marks a word with several cards.
- Memory: per active dictionary only previous | current | next pack (max 1,500 words). The next pack opens after
  301 answered words of the current one; unknown words of the previous pack keep coming back.
- Progress index (`files/progress.tsv` on the phone): pack per dictionary, weight + seen count per answered word,
  daily log (known / unknown / mastered per language). Kept only if *Save learning progress* is on.
- Settings and total score: Jetpack DataStore.

## 4. Features (all done)
Direction-icon dictionary switch · localized title with GER/GBR/USA codes · card flip + swipe (fling aware) ·
weighted selection · auto flip 1–10 s · levels 0–100 with 101 badges and level-up flip · footer stats with share
button · progress screen (stacked bars, score types, language chips, 7/30/all days) · settings + help drawer ·
EN/DE/RU instant switch · Day/Night · adaptive launcher icon · splash.

## 5. Quality
- Unit tests: dictionary parts, sliding window, progress index, date ranges, word list (13 tests)
- Performance: audit Nov 2026 — packs instead of whole dictionaries, no per-swipe list scans, part-wise redraws

## 6. Release
See `materials/play_store/` (store texts EN/DE/RU, privacy policy, release checklist) and `CLAUDE.md`.
