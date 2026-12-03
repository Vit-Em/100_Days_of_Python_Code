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

  | Dictionary | Cards | Packs of 500 |
  |---|---:|---:|
  | German → Russian | 6,834 | 14 |
  | British English → Russian | 7,241 | 15 |
  | American English → Russian | 144,556 | 290 |

- **Part of speech** under the word on both sides. A `*` after a word means the dictionary has it on several
  cards, with a different translation or part of speech.

- **Packs instead of whole dictionaries:** words come in packs of 500, most frequent first. After 301 answered
  words the next pack opens; unknown words of the previous pack keep coming back. At most 1,500 words per
  active dictionary are in memory.
- **Weighted selection:** *Unknown* words appear more often, *Known* ones less.
- **Levels and badges:** 1 point per *Known* answer, a new level every 10 points, 101 badge designs from
  0 *Tabula Rasa* to 100 *Professor of Linguistics*.
- **Progress screen** (tap the footer): stacked bars per day by language, *Known answers* or
  *Mastered words*, 7 days / 30 days / all, language filter chips.
- **Share screenshots** with friends via the Android share sheet.
- **Motivation:** up to 50 answered words per session come back 3 times; a ring fills around the badge, tap it
  for the collection of all 101 badges; a time bar shows Auto Card Flip or the optional challenge timer.
- **UI in English, Deutsch, Русский** (switchable in the app; the launcher name follows the phone language),
  **Day / Night mode**, auto card flip, *Save learning progress* switch.

### Score levels

Every *Known* answer is **1 point**; every **10 points** raise the level by one. There are **101 levels (0–100)**
in **10 tiers of 10 levels** plus the final level; level 100 is reached at **1,000 points**. Each level has its own
badge. Names as shown in the app (`app/src/main/assets/achievements.json`):

| Tier | Levels | Level names |
|---|---|---|
| Tier 1: The Awakening | 0–9 | 0 Tabula Rasa (The Blank Slate), 1 The Silent Observer, 2 Babbler, 3 Sound Mimic, 4 Parrot, 5 Word Spotter, 6 Syllable Shaper, 7 Listener, 8 Repeater, 9 Vocab Novice |
| Tier 2: The Survivalist | 10–19 | 10 Tourist, 11 Backpacker, 12 Sign Reader, 13 Menu Decipherer, 14 Direction Asker, 15 Greeter, 16 Basic Buyer, 17 Pocket Phrasebook, 18 Slow Speaker, 19 Sentence Builder |
| Tier 3: The Student | 20–29 | 20 Language Pupil, 21 Note Taker, 22 Flashcard Flipper, 23 Grammar Grasper, 24 Verb Conjugator, 25 Tense Traveler, 26 Homework Hero, 27 Quiz Master, 28 Exam Passer, 29 Diligent Scholar |
| Tier 4: The Conversationalist | 30–39 | 30 Chatterbox, 31 Small Talker, 32 Ice Breaker, 33 Storyteller, 34 Joke Teller, 35 Slang Slinger, 36 Casual Debater, 37 Social Butterfly, 38 Fluent Friend, 39 Party Polyglot |
| Tier 5: The Professional | 40–49 | 40 Interpreter, 41 Translator, 42 Negotiator, 43 Diplomat, 44 Envoy, 45 Correspondent, 46 Journalist, 47 Technical Writer, 48 Contract Reader, 49 Business Voice |
| Tier 6: The Artist | 50–59 | 50 Poet, 51 Bard, 52 Lyricist, 53 Novelist, 54 Playwright, 55 Dramatist, 56 Actor, 57 Orator, 58 Rhetorician, 59 Wordsmith |
| Tier 7: The Native Shadow | 60–69 | 60 Local, 61 Native Impostor, 62 Accent Master, 63 Dialect Detective, 64 Cultural Insider, 65 Idiom Expert, 66 Pun Master, 67 Sarcasm Detector, 68 Subtext Reader, 69 Mind Reader |
| Tier 8: The Academic | 70–79 | 70 Analyst, 71 Critic, 72 Editor, 73 Proofreader, 74 Publisher, 75 Researcher, 76 Theorist, 77 Philosopher, 78 Historian, 79 Archivist |
| Tier 9: The Sage | 80–89 | 80 Tutor, 81 Teacher, 82 Instructor, 83 Mentor, 84 Guide, 85 Guru, 86 Elder, 87 Oracle, 88 Seer, 89 Prophet |
| Tier 10: The Legend | 90–99 | 90 Lexicographer (Dictionary Writer), 91 Etymologist (Origin Hunter), 92 Phonologist (Sound Master), 93 Semanticist (Meaning Master), 94 Syntactician (Structure Master), 95 Grammarian, 96 Morphologist, 97 Polyglot, 98 Hyperpolyglot, 99 Architect of Words |
| The Final Level | 100 | 100 Professor of Linguistics |

### Dictionary data and yearly updates (for developers)

The app is built from the chunks in `app/src/dictionaries/chunks/<dictionary>/NNN.tsv` (no header, tab separated).
Each line holds parallel tables:

```
Weight,Word_1,Part_1,Word_2,Part_2 | Weight_2025,Word_1_2025,Part_1_2025,Word_2_2025,Part_2_2025 | (2026) | …
```

- **Yearly, for at least 3–5 years:** add the new year's five columns (`…_<year>`) to the right.
- **Never change existing columns** (cleaned state of 2026-12-03, after the noise removal): no editing or deleting of entries, and no order other than the one below.
- **Sort order (very important):** every table is sorted by its own weight, lowest at the top, highest at the
  bottom; blank cells stay at the bottom. `scripts/sort_tables.py` does this; run it after adding a table.
- **Chunks (500 entries):** numbered from the top of the file: `000` = rarest words, highest number = most popular
  (may be partly filled). The app starts at the highest number, moves down and keeps 3 chunks (max 1,500 words) per
  dictionary in memory, which keeps it fast.
- **Build:** the task `splitDictionaries` reads the chunks from the highest number down, shows identical cards of
  different years once, marks words with several cards with `*` and cuts packs of 500 cards.
- **Parts of speech** are stored once per dictionary (`dict/<name>.pos`); pack lines hold their numbers.
- **Updates keep users' progress:** learning weights are saved by word + translation, not by position.
  shortcut: the saved pack number is positional; after a big update a user may resume a few packs off.
- **The tables are independent:** a row only places them side by side.
- **No noise in flash cards:** a new table holds only real words with a part of speech and a translation. No
  one-letter junk (English `a` and `I` are real words), fragments or error values such as `#VALUE!`.
- **Noise check for every new table:** the translation must contain Russian letters (cards are for learning, the
  entries are not used for calculations). `scripts/remove_noise.py` applies this rule, table by table.
- **The cards show** the word and translation of every table, each with its part of speech.
- **Tool:** `scripts/build_2025_group.py` made the 2025 table. It is written for 2025 only: adapt it before the
  next year, so that it keeps the earlier tables untouched. New translations need review
  (`materials/new_words_2025_*.csv`).

### Build

Requirements: Android Studio (AGP 8.13), JDK 17, Android SDK 36 (target) / 24 (min).
Version 6.0.0, versionCode 602 (raise it with every Play upload).

```bash
./gradlew :app:testDebugUnitTest   # unit tests
./gradlew :app:assembleDebug       # debug APK
./gradlew :app:assembleStaging     # release-optimized APK, signed with the local debug key (for phone tests)
./gradlew :app:bundleRelease       # Play Store bundle (needs your upload key, see materials/play_store/)
```

APKs are written to `app/build/outputs/apk/<buildType>/`.

### How it works

```
app/src/dictionaries/chunks/        source dictionaries (Weight, Word_1, Part_1, Word_2, Part_2), lowest weight first
        │  Gradle task splitDictionaries (app/build.gradle.kts)
        ▼
assets dict/<name>/000.tsv …        500-card packs, most popular first: word, part, translation, part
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

13 unit tests in `app/src/test/java/com/flashcards/util/`: dictionary parts, sliding window, progress index,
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

  | Wörterbuch | Karten | Pakete à 500 |
  |---|---:|---:|
  | Deutsch → Russisch | 6.834 | 14 |
  | Britisches Englisch → Russisch | 7.241 | 15 |
  | Amerikanisches Englisch → Russisch | 144.556 | 290 |

- **Wortart** unter dem Wort, auf beiden Seiten. Ein `*` hinter einem Wort bedeutet: Das Wörterbuch führt es auf
  mehreren Karten, mit anderer Übersetzung oder Wortart.

- **Pakete statt ganzer Wörterbücher:** Die Wörter kommen in Paketen zu 500, die häufigsten zuerst. Nach 301
  beantworteten Wörtern öffnet sich das nächste Paket; unbekannte Wörter des vorigen Pakets kommen weiterhin vor.
  Pro aktivem Wörterbuch sind höchstens 1.500 Wörter im Speicher.
- **Gewichtete Auswahl:** *Unbekannte* Wörter erscheinen häufiger, *gewusste* seltener.
- **Stufen und Abzeichen:** 1 Punkt pro *Gewusst*-Antwort, alle 10 Punkte eine neue Stufe, 101 Abzeichen-Designs
  von 0 *Tabula Rasa* bis 100 *Professor der Linguistik*.
- **Fortschritt** (Fußzeile antippen): gestapelte Balken pro Tag und Sprache, *Gewusste Antworten* oder
  *Gelernte Wörter*, 7 Tage / 30 Tage / alle, Sprachfilter.
- **Screenshots teilen** mit Freunden über das Android-Teilen-Menü.
- **Motivation:** bis zu 50 beantwortete Wörter pro Sitzung kommen 3-mal wieder; um das Abzeichen füllt sich ein
  Ring, Antippen öffnet die Sammlung aller 101 Abzeichen; ein Zeitbalken zeigt Auto-Umdrehen oder die
  Zeit-Herausforderung.
- **Oberfläche auf English, Deutsch, Русский** (in der App umschaltbar; der App-Name folgt der Gerätesprache),
  **Tag-/Nachtmodus**, automatisches Umdrehen, Schalter *Lernfortschritt speichern*.

### Punktestufen

Jede *Gewusst*-Antwort bringt **1 Punkt**; alle **10 Punkte** steigt die Stufe um eins. Es gibt **101 Stufen (0–100)**
in **10 Rängen zu je 10 Stufen** plus die letzte Stufe; Stufe 100 ist bei **1.000 Punkten** erreicht. Jede Stufe hat
ihr eigenes Abzeichen. Namen wie in der App (`app/src/main/assets/achievements.json`):

| Rang | Stufen | Namen der Stufen |
|---|---|---|
| Rang 1: Das Erwachen | 0–9 | 0 Tabula Rasa (Das unbeschriebene Blatt), 1 Der stille Beobachter, 2 Plapperer, 3 Laut-Imitator, 4 Papagei, 5 Wort-Entdecker, 6 Silbenformer, 7 Zuhörer, 8 Nachsprecher, 9 Vokabel-Neuling |
| Rang 2: Der Überlebenskünstler | 10–19 | 10 Tourist, 11 Rucksackreisender, 12 Schilderleser, 13 Speisekarten-Entzifferer, 14 Wegweiser-Frager, 15 Begrüßer, 16 Einfacher Käufer, 17 Taschen-Sprachführer, 18 Langsamsprecher, 19 Satzbauer |
| Rang 3: Der Schüler | 20–29 | 20 Sprachschüler, 21 Notizenschreiber, 22 Karteikarten-Profi, 23 Grammatik-Versteher, 24 Verb-Konjugator, 25 Zeitformen-Reisender, 26 Hausaufgaben-Held, 27 Quiz-Meister, 28 Prüfungs-Bezwinger, 29 Fleißiger Gelehrter |
| Rang 4: Der Unterhalter | 30–39 | 30 Plaudertasche, 31 Small-Talk-Experte, 32 Eisbrecher, 33 Geschichtenerzähler, 34 Witzereißer, 35 Slang-Spezialist, 36 Freizeit-Debattierer, 37 Gesellschaftslöwe, 38 Fließender Freund, 39 Party-Polyglott |
| Rang 5: Der Profi | 40–49 | 40 Dolmetscher, 41 Übersetzer, 42 Unterhändler, 43 Diplomat, 44 Gesandter, 45 Korrespondent, 46 Journalist, 47 Technischer Redakteur, 48 Vertragsleser, 49 Stimme der Geschäftswelt |
| Rang 6: Der Künstler | 50–59 | 50 Dichter, 51 Barde, 52 Liedtexter, 53 Romanautor, 54 Dramatiker, 55 Dramaturg, 56 Schauspieler, 57 Redner, 58 Rhetoriker, 59 Wortakrobat |
| Rang 7: Der einheimische Schatten | 60–69 | 60 Einheimischer, 61 Muttersprachler-Imitator, 62 Akzent-Meister, 63 Dialekt-Detektiv, 64 Kultur-Insider, 65 Redewendungs-Experte, 66 Wortspiel-Meister, 67 Sarkasmus-Detektor, 68 Subtext-Leser, 69 Gedankenleser |
| Rang 8: Der Akademiker | 70–79 | 70 Analyst, 71 Kritiker, 72 Redakteur, 73 Korrektor, 74 Herausgeber, 75 Forscher, 76 Theoretiker, 77 Philosoph, 78 Historiker, 79 Archivar |
| Rang 9: Der Weise | 80–89 | 80 Nachhilfelehrer, 81 Lehrer, 82 Dozent, 83 Mentor, 84 Wegweiser, 85 Guru, 86 Ältester, 87 Orakel, 88 Seher, 89 Prophet |
| Rang 10: Die Legende | 90–99 | 90 Lexikograf, 91 Etymologe, 92 Phonologe, 93 Semantiker, 94 Syntaktiker, 95 Grammatiker, 96 Morphologe, 97 Polyglott, 98 Hyperpolyglott, 99 Wortarchitekt |
| Die letzte Stufe | 100 | 100 Professor der Linguistik |

### Build

Voraussetzungen: Android Studio (AGP 8.13), JDK 17, Android SDK 36 (Ziel) / 24 (Minimum).
Version 6.0.0, versionCode 602 (bei jedem Play-Upload erhöhen).

```bash
./gradlew :app:testDebugUnitTest   # Unit-Tests
./gradlew :app:assembleDebug       # Debug-APK
./gradlew :app:assembleStaging     # Release-optimierte APK, mit dem lokalen Debug-Schlüssel signiert (Handy-Tests)
./gradlew :app:bundleRelease       # Play-Store-Bundle (braucht Ihren Upload-Schlüssel, siehe materials/play_store/)
```

Die APKs liegen in `app/build/outputs/apk/<buildType>/`.

### Funktionsweise

```
app/src/dictionaries/chunks/        Quell-Wörterbücher (Weight, Word_1, Part_1, Word_2, Part_2), niedrigstes Gewicht zuerst
        │  Gradle-Task splitDictionaries (app/build.gradle.kts)
        ▼
assets dict/<name>/000.tsv …        Pakete à 500 Karten, häufigste zuerst: Wort, Wortart, Übersetzung, Wortart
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

13 Unit-Tests in `app/src/test/java/com/flashcards/util/`: Wörterbuch-Teile, gleitendes Fenster,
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
  | Немецкий → русский | 6 834 | 14 |
  | Британский английский → русский | 7 241 | 15 |
  | Американский английский → русский | 144 556 | 290 |

- **Часть речи** под словом на обеих сторонах. Знак `*` после слова: в словаре это слово есть на нескольких
  карточках — с другим переводом или другой частью речи.

- **Пакеты вместо целых словарей:** слова идут пакетами по 500, самые частые — первыми. После 301 отвеченного
  слова открывается следующий пакет; незнакомые слова предыдущего пакета продолжают повторяться. В памяти —
  не более 1 500 слов на каждый активный словарь.
- **Взвешенный выбор:** *незнакомые* слова появляются чаще, *знакомые* — реже.
- **Уровни и значки:** 1 очко за каждый ответ *Знакомо*, новый уровень каждые 10 очков, 101 значок —
  от 0 *Tabula Rasa* до 100 *Профессор лингвистики*.
- **Экран прогресса** (коснитесь нижней панели): столбцы по дням с разбивкой по языкам, *Знакомые ответы* или
  *Выученные слова*, 7 дней / 30 дней / всё время, фильтр по языкам.
- **Скриншоты** можно отправить друзьям через меню Android «Поделиться».
- **Мотивация:** до 50 отвеченных слов за сессию возвращаются 3 раза; вокруг значка заполняется кольцо, касание
  открывает коллекцию всех 101 значка; полоса времени показывает автопереворот или таймер-вызов.
- **Интерфейс на English, Deutsch, Русский** (переключается в приложении; название на экране телефона следует
  языку системы), **дневной / ночной режим**, автопереворот карточек, переключатель *Сохранять прогресс*.

### Уровни

Каждый ответ *Знакомо* — **1 очко**; каждые **10 очков** повышают уровень на один. Всего **101 уровень (0–100)**:
**10 ступеней по 10 уровней** и финальный уровень; уровень 100 достигается при **1 000 очков**. У каждого уровня свой
значок. Названия как в приложении (`app/src/main/assets/achievements.json`):

| Ступень | Уровни | Названия уровней |
|---|---|---|
| Ступень 1: Пробуждение | 0–9 | 0 Tabula Rasa (Чистый лист), 1 Молчаливый наблюдатель, 2 Лепетун, 3 Звуковой подражатель, 4 Попугай, 5 Охотник за словами, 6 Мастер слогов, 7 Слушатель, 8 Повторитель, 9 Новичок в лексике |
| Ступень 2: Выживальщик | 10–19 | 10 Турист, 11 Бэкпэкер, 12 Читатель вывесок, 13 Дешифратор меню, 14 Опрашиватель дороги, 15 Приветствователь, 16 Покупатель, 17 Карманный разговорник, 18 Медленно говорящий, 19 Строитель предложений |
| Ступень 3: Студент | 20–29 | 20 Изучающий язык, 21 Конспектор, 22 Мастер карточек, 23 Знаток грамматики, 24 Мастер спряжений, 25 Путешественник по временам, 26 Герой домашки, 27 Мастер викторин, 28 Успешный экзаменатор, 29 Прилежный ученый |
| Ступень 4: Собеседник | 30–39 | 30 Болтун, 31 Мастер смол-тока, 32 Ледокол, 33 Рассказчик, 34 Шутник, 35 Любитель сленга, 36 Любитель дискуссий, 37 Душа компании, 38 Свободный собеседник, 39 Полиглот вечеринок |
| Ступень 5: Профессионал | 40–49 | 40 Переводчик (устный), 41 Переводчик (письменный), 42 Переговорщик, 43 Дипломат, 44 Посланник, 45 Корреспондент, 46 Журналист, 47 Технический писатель, 48 Читатель контрактов, 49 Голос бизнеса |
| Ступень 6: Художник | 50–59 | 50 Поэт, 51 Бард, 52 Лирик, 53 Романист, 54 Драматург, 55 Драматист, 56 Актер, 57 Оратор, 58 Ритор, 59 Мастер слова |
| Ступень 7: Тень носителя | 60–69 | 60 Местный, 61 Подражатель носителя, 62 Мастер акцента, 63 Детектив диалектов, 64 Культурный инсайдер, 65 Знаток идиом, 66 Мастер каламбуров, 67 Детектор сарказма, 68 Читатель подтекста, 69 Читатель мыслей |
| Ступень 8: Академик | 70–79 | 70 Аналитик, 71 Критик, 72 Редактор, 73 Корректор, 74 Издатель, 75 Исследователь, 76 Теоретик, 77 Философ, 78 Историк, 79 Архивариус |
| Ступень 9: Мудрец | 80–89 | 80 Репетитор, 81 Учитель, 82 Наставник, 83 Ментор, 84 Проводник, 85 Гуру, 86 Старейшина, 87 Оракул, 88 Провидец, 89 Пророк |
| Ступень 10: Легенда | 90–99 | 90 Лексикограф, 91 Этимолог, 92 Фонолог, 93 Семантик, 94 Синтаксист, 95 Грамматик, 96 Морфолог, 97 Полиглот, 98 Гиперполиглот, 99 Архитектор слов |
| Финальный уровень | 100 | 100 Профессор лингвистики |

### Сборка

Требования: Android Studio (AGP 8.13), JDK 17, Android SDK 36 (целевой) / 24 (минимальный).
Версия 6.0.0, versionCode 602 (увеличивать при каждой загрузке в Play).

```bash
./gradlew :app:testDebugUnitTest   # модульные тесты
./gradlew :app:assembleDebug       # отладочный APK
./gradlew :app:assembleStaging     # оптимизированный APK, подписанный локальным отладочным ключом (для теста на телефоне)
./gradlew :app:bundleRelease       # пакет для Play Store (нужен ваш ключ загрузки, см. materials/play_store/)
```

APK-файлы сохраняются в `app/build/outputs/apk/<buildType>/`.

### Как это устроено

```
app/src/dictionaries/chunks/        исходные словари (Weight, Word_1, Part_1, Word_2, Part_2), по возрастанию веса
        │  Gradle-задача splitDictionaries (app/build.gradle.kts)
        ▼
assets dict/<name>/000.tsv …        пакеты по 500 карточек, сначала частые: слово, часть речи, перевод, часть речи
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

13 модульных тестов в `app/src/test/java/com/flashcards/util/`: части словарей, скользящее окно, индекс прогресса,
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
