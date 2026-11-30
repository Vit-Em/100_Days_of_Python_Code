# Flash Cards (v.6.0.0) — native Android

**[English](#english)** · **[Deutsch](#deutsch)** · **[Русский](#русский)**

---

## English

Vocabulary trainer for Russian speakers learning **German** and **English** (British and American).
Native Kotlin / Jetpack Compose port of the Python/KivyMD app (v.0.5.0 – v.1.0.0 in the parent folder).

Works completely offline: no internet permission, no accounts, no ads, no tracking.

### Features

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
- **UI in English, Deutsch, Русский** (switchable in the app; the launcher name follows the phone language),
  **Day / Night mode**, auto card flip, *Save learning progress* switch.

### Build

Requirements: Android Studio (AGP 8.13), JDK 17, Android SDK 36 (target) / 24 (min).
Version 6.0.0, versionCode 600 (raise it with every Play upload).

```bash
./gradlew :app:testDebugUnitTest   # unit tests
./gradlew :app:assembleDebug       # debug APK
./gradlew :app:assembleStaging     # release-optimized APK, signed with the local debug key (for phone tests)
./gradlew :app:bundleRelease       # Play Store bundle (needs your upload key, see materials/play_store/)
```

APKs are written to `app/build/outputs/apk/<buildType>/`.

### How it works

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
| `com.flashcards.mobile` | `MainActivity` (splash, edge-to-edge, drawer, progress screen overlay) |
| `com.flashcards.ui.composables` | screen parts: top bar, card area, badge, footer, settings/help drawer, progress screen |
| `com.flashcards.ui.components` | flash card with flip animation and swipe gestures |
| `com.flashcards.ui.viewmodel` | `FlashcardViewModel` and its factory |
| `com.flashcards.util` | dictionary parts, `DeckWindow`, `ProgressStore`, levels, localization, constants |
| `com.flashcards.data` | settings (DataStore), card model, session stats |

- Texts: `app/src/main/assets/locales.json` (EN/DE/RU), achievements: `assets/achievements.json`.
- Badge and icon artwork: `materials/img_assets/` (SVG sources), converted to vector drawables with
  `scripts/SvgConv.java`.
- Each screen part observes only its own state, so only the changing part redraws.

### Tests

9 unit tests in `app/src/test/java/com/flashcards/util/`: dictionary parts, sliding window, progress index,
date ranges for the progress chart.

### Project files

- `project_brief.md`: platform, data, features and status at a glance
- `CLAUDE.md`: working rules and decisions for this project
- `materials/`: design assets, notes, Play Store documents (`materials/play_store/`), screenshots
- `scripts/git_commit_local.sh`: syncs this project into the repo folder and commits
- `scripts/crop_store_screenshots.sh`: crops phone screenshots to the Play format (PNG, ratio ≤ 2:1)
- `scripts/SvgConv.java`: converts the SVG artwork into Android vector drawables

### Status and history

v.0.5.0 – v.1.0.0: Python / KivyMD · v.6.0.0: native Kotlin port with the final design assets —
feature complete and phone-tested; Google Play release in preparation (`materials/play_store/release_checklist.md`).

---

## Deutsch

Vokabeltrainer für Russischsprachige, die **Deutsch** und **Englisch** (britisch und amerikanisch) lernen.
Native Kotlin-/Jetpack-Compose-Portierung der Python/KivyMD-App (v.0.5.0 – v.1.0.0 im übergeordneten Ordner).

Funktioniert komplett offline: keine Internetberechtigung, keine Konten, keine Werbung, kein Tracking.

### Funktionen

- **Lernkarten:** antippen zum Umdrehen, nochmals antippen zum Überspringen; nach rechts wischen = *Gewusst*,
  nach links = *Unbekannt* (auch ein kurzer, schneller Wisch zählt).
- **Drei Wörterbücher,** mit den Flaggen-Symbolen in jeder Kombination schaltbar:

  | Wörterbuch | Wörter | Pakete à 500 |
  |---|---:|---:|
  | Deutsch → Russisch | 4.486 | 9 |
  | Britisches Englisch → Russisch | 5.131 | 11 |
  | Amerikanisches Englisch → Russisch | 150.041 | 301 |

- **Pakete statt ganzer Wörterbücher:** Die Wörter kommen in Paketen zu 500, die häufigsten zuerst. Nach 301
  beantworteten Wörtern öffnet sich das nächste Paket; unbekannte Wörter des vorigen Pakets kommen weiterhin vor.
  Pro aktivem Wörterbuch sind höchstens 1.500 Wörter im Speicher.
- **Gewichtete Auswahl:** *Unbekannte* Wörter erscheinen häufiger, *gewusste* seltener.
- **Stufen und Abzeichen:** 1 Punkt pro *Gewusst*-Antwort, alle 10 Punkte eine neue Stufe, 101 Abzeichen-Designs
  von 0 *Tabula Rasa* bis 100 *Professor der Linguistik*.
- **Fortschritt** (Fußzeile antippen): gestapelte Balken pro Tag und Sprache, *Gewusste Antworten* oder
  *Gelernte Wörter*, 7 Tage / 30 Tage / alle, Sprachfilter.
- **Screenshots teilen** mit Freunden über das Android-Teilen-Menü.
- **Oberfläche auf English, Deutsch, Русский** (in der App umschaltbar; der App-Name folgt der Gerätesprache),
  **Tag-/Nachtmodus**, automatisches Umdrehen, Schalter *Lernfortschritt speichern*.

### Build

Voraussetzungen: Android Studio (AGP 8.13), JDK 17, Android SDK 36 (Ziel) / 24 (Minimum).
Version 6.0.0, versionCode 600 (bei jedem Play-Upload erhöhen).

```bash
./gradlew :app:testDebugUnitTest   # Unit-Tests
./gradlew :app:assembleDebug       # Debug-APK
./gradlew :app:assembleStaging     # Release-optimierte APK, mit dem lokalen Debug-Schlüssel signiert (Handy-Tests)
./gradlew :app:bundleRelease       # Play-Store-Bundle (braucht Ihren Upload-Schlüssel, siehe materials/play_store/)
```

Die APKs liegen in `app/build/outputs/apk/<buildType>/`.

### Funktionsweise

```
app/src/dictionaries/*.csv          Quell-Wörterbücher (Weight, Word_1, Part_1, Word_2, Part_2), nach Häufigkeit sortiert
        │  Gradle-Task splitDictionaries (app/build.gradle.kts)
        ▼
assets dict/<name>/000.tsv …        Teile à 500 Wörter, "Wort<TAB>Übersetzung", beim Build erzeugt
        │  DictionaryLoader
        ▼
DeckWindow                          voriges | aktuelles | nächstes Paket pro aktivem Wörterbuch
        │
FlashcardViewModel                  Kartenauswahl, Wertung, Pakete, automatisches Umdrehen
        │
ProgressStore (files/progress.tsv)  aktuelles Paket, Gewicht pro beantwortetem Wort, Tageslog für das Diagramm
```

| Paket | Inhalt |
|---|---|
| `com.flashcards.mobile` | `MainActivity` (Splash, Edge-to-Edge, Seitenmenü, Fortschritts-Overlay) |
| `com.flashcards.ui.composables` | Bildschirmteile: Kopfleiste, Kartenbereich, Abzeichen, Fußzeile, Einstellungen/Hilfe, Fortschritt |
| `com.flashcards.ui.components` | Lernkarte mit Umdreh-Animation und Wischgesten |
| `com.flashcards.ui.viewmodel` | `FlashcardViewModel` und seine Factory |
| `com.flashcards.util` | Wörterbuch-Teile, `DeckWindow`, `ProgressStore`, Stufen, Lokalisierung, Konstanten |
| `com.flashcards.data` | Einstellungen (DataStore), Kartenmodell, Sitzungsstatistik |

- Texte: `app/src/main/assets/locales.json` (EN/DE/RU), Errungenschaften: `assets/achievements.json`.
- Abzeichen- und Icon-Grafiken: `materials/img_assets/` (SVG-Quellen), mit `scripts/SvgConv.java` in
  Vector Drawables umgewandelt.
- Jeder Bildschirmteil beobachtet nur seinen eigenen Zustand; neu gezeichnet wird nur, was sich ändert.

### Tests

9 Unit-Tests in `app/src/test/java/com/flashcards/util/`: Wörterbuch-Teile, gleitendes Fenster,
Fortschrittsindex, Datumsbereiche für das Fortschrittsdiagramm.

### Projektdateien

- `project_brief.md`: Plattform, Daten, Funktionen und Stand auf einen Blick
- `CLAUDE.md`: Arbeitsregeln und Entscheidungen für dieses Projekt
- `materials/`: Design-Assets, Notizen, Play-Store-Dokumente (`materials/play_store/`), Screenshots
- `scripts/git_commit_local.sh`: synchronisiert das Projekt in den Repo-Ordner und committet
- `scripts/crop_store_screenshots.sh`: schneidet Handy-Screenshots auf das Play-Format zu (PNG, Verhältnis ≤ 2:1)
- `scripts/SvgConv.java`: wandelt die SVG-Grafiken in Android Vector Drawables um

### Stand und Geschichte

v.0.5.0 – v.1.0.0: Python / KivyMD · v.6.0.0: native Kotlin-Portierung mit den finalen Design-Assets —
funktional vollständig und auf dem Handy getestet; Google-Play-Veröffentlichung in Vorbereitung
(`materials/play_store/release_checklist.md`).

---

## Русский

Тренажёр словарного запаса для русскоговорящих, изучающих **немецкий** и **английский** (британский и американский).
Нативная версия на Kotlin / Jetpack Compose, перенесённая с приложения на Python/KivyMD (v.0.5.0 – v.1.0.0 в родительской папке).

Работает полностью офлайн: без доступа в интернет, без аккаунтов, без рекламы, без отслеживания.

### Возможности

- **Карточки:** касание переворачивает карточку, повторное касание пропускает её; свайп вправо = *Знакомо*,
  свайп влево = *Незнакомо* (быстрый короткий взмах тоже считается).
- **Три словаря,** включаются иконками флагов в любой комбинации:

  | Словарь | Слов | Пакетов по 500 |
  |---|---:|---:|
  | Немецкий → русский | 4 486 | 9 |
  | Британский английский → русский | 5 131 | 11 |
  | Американский английский → русский | 150 041 | 301 |

- **Пакеты вместо целых словарей:** слова идут пакетами по 500, самые частые — первыми. После 301 отвеченного
  слова открывается следующий пакет; незнакомые слова предыдущего пакета продолжают повторяться. В памяти —
  не более 1 500 слов на каждый активный словарь.
- **Взвешенный выбор:** *незнакомые* слова появляются чаще, *знакомые* — реже.
- **Уровни и значки:** 1 очко за каждый ответ *Знакомо*, новый уровень каждые 10 очков, 101 значок —
  от 0 *Tabula Rasa* до 100 *Профессор лингвистики*.
- **Экран прогресса** (коснитесь нижней панели): столбцы по дням с разбивкой по языкам, *Знакомые ответы* или
  *Выученные слова*, 7 дней / 30 дней / всё время, фильтр по языкам.
- **Скриншоты** можно отправить друзьям через меню Android «Поделиться».
- **Интерфейс на English, Deutsch, Русский** (переключается в приложении; название на экране телефона следует
  языку системы), **дневной / ночной режим**, автопереворот карточек, переключатель *Сохранять прогресс*.

### Сборка

Требования: Android Studio (AGP 8.13), JDK 17, Android SDK 36 (целевой) / 24 (минимальный).
Версия 6.0.0, versionCode 600 (увеличивать при каждой загрузке в Play).

```bash
./gradlew :app:testDebugUnitTest   # модульные тесты
./gradlew :app:assembleDebug       # отладочный APK
./gradlew :app:assembleStaging     # оптимизированный APK, подписанный локальным отладочным ключом (для теста на телефоне)
./gradlew :app:bundleRelease       # пакет для Play Store (нужен ваш ключ загрузки, см. materials/play_store/)
```

APK-файлы сохраняются в `app/build/outputs/apk/<buildType>/`.

### Как это устроено

```
app/src/dictionaries/*.csv          исходные словари (Weight, Word_1, Part_1, Word_2, Part_2), по частоте
        │  Gradle-задача splitDictionaries (app/build.gradle.kts)
        ▼
assets dict/<name>/000.tsv …        части по 500 слов, "слово<TAB>перевод", создаются при сборке
        │  DictionaryLoader
        ▼
DeckWindow                          предыдущий | текущий | следующий пакет для каждого активного словаря
        │
FlashcardViewModel                  выбор карточки, оценка, пакеты, автопереворот
        │
ProgressStore (files/progress.tsv)  текущий пакет, вес каждого отвеченного слова, дневной журнал для диаграммы
```

| Пакет | Содержимое |
|---|---|
| `com.flashcards.mobile` | `MainActivity` (заставка, edge-to-edge, боковое меню, экран прогресса) |
| `com.flashcards.ui.composables` | части экрана: верхняя панель, карточка, значок, нижняя панель, настройки/справка, прогресс |
| `com.flashcards.ui.components` | карточка с анимацией переворота и жестами свайпа |
| `com.flashcards.ui.viewmodel` | `FlashcardViewModel` и его фабрика |
| `com.flashcards.util` | части словарей, `DeckWindow`, `ProgressStore`, уровни, локализация, константы |
| `com.flashcards.data` | настройки (DataStore), модель карточки, статистика сессии |

- Тексты: `app/src/main/assets/locales.json` (EN/DE/RU), достижения: `assets/achievements.json`.
- Графика значков и иконок: `materials/img_assets/` (исходники SVG), преобразуется в векторные ресурсы
  скриптом `scripts/SvgConv.java`.
- Каждая часть экрана следит только за своим состоянием, поэтому перерисовывается только то, что изменилось.

### Тесты

9 модульных тестов в `app/src/test/java/com/flashcards/util/`: части словарей, скользящее окно, индекс прогресса,
диапазоны дат для диаграммы прогресса.

### Файлы проекта

- `project_brief.md`: платформа, данные, функции и состояние проекта кратко
- `CLAUDE.md`: рабочие правила и решения по проекту
- `materials/`: дизайн, заметки, документы для Play Store (`materials/play_store/`), скриншоты
- `scripts/git_commit_local.sh`: синхронизирует проект с папкой репозитория и делает коммит
- `scripts/crop_store_screenshots.sh`: обрезает скриншоты с телефона под формат Play (PNG, соотношение ≤ 2:1)
- `scripts/SvgConv.java`: преобразует SVG-графику в векторные ресурсы Android

### Состояние и история

v.0.5.0 – v.1.0.0: Python / KivyMD · v.6.0.0: нативная версия на Kotlin с финальным дизайном —
функционально завершена и проверена на телефоне; публикация в Google Play готовится
(`materials/play_store/release_checklist.md`).
