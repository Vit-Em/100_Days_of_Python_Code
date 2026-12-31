# FlashCards v.6.0.0: a rewrite in Kotlin and Jetpack Compose

*[Русский](README.ru.md) · [Deutsch](README.de.md)*

Kotlin · Jetpack Compose · Material 3 · Room · fully offline

**FlashCards** is a vocabulary trainer for Android, made for Russian speakers who learn **German** or **English** (British or American).
You flip cards, show the app which words you know, and it makes sure the words you don't know come back until they stick. Along the way
you earn points, climb through 101 levels with their own humorous badges, follow your progress on a chart and test yourself in four small test games.

All functions work offline: no accounts, no payments, no ads and no tracking. The app has no internet permission.

## Where it comes from and how far it got

FlashCards began as the capstone of a Python course (Day 31) and went through Tkinter, Kivy and an exam trainer (the [overview of all versions](../../README.md)). I was regularly asked about an app for smartphones, but the attempt with Kivy on a phone (v.0.6.0 and v.0.6.1) showed that Python was too clumsy for a mobile interface, so v.6 restarts the project natively: Kotlin, Jetpack Compose, Room and Material 3. The solutions found in the earlier versions of FlashCards lived on in v.6: swipe gestures, a weight for every word, switches in a side panel, statistics in the bottom line.

And even after the start in Kotlin, this version stalled precisely because of the interface. My pitiful attempts to draw the graphic elements put me off for 10 months. When I heard about the new version of NanoBanana, I reluctantly tried to redraw the flags and badges with that service. The effect was like an explosion in the coloured-fondant workshop of a confectionery factory. But bright, emotional badges with correctly drawn numbers brought back my passionate wish to finish FlashCards v.6 as an app registered in Google Play. At a late stage of the project, after long thought, I decided to offer my work on F-Droid as well. On both services my app will be free for now. You can express your thanks freely with the "Buy Me Coffee" button.

<p><a href="https://buymeacoffee.com/vitem" target="_blank"><img src="https://img.shields.io/badge/Buy%20Me%20a%20Coffee-FFDD00?style=for-the-badge&logo=buymeacoffee&logoColor=black" alt="Buy Me A Coffee" height="32"></a></p>

## How you study

- **Tap the card** to flip it and see the translation. **Tap again** to skip the card without scoring.
- **Swipe right** if you know the word, **left** if you don't. A quick flick counts too; a short, slow drag snaps back.
- Under every word you see its **part of speech**, on both sides. A `*` after a word means the dictionary has it on several cards with a
  different translation or part of speech; all of them are valid meanings.
- **Listen:** a button speaks the word aloud. You can choose the voice, and if your phone has no offline voice for the language, the app tells you
  how to install one.
- **Mother tongue / foreign:** show the foreign word first, or the Russian one.
- **About:** tap the name "FlashCards" at the top left (or the entry in the side panel): a window opens with the version of the app, the version and the number of cards of the dictionaries, the author and an e-mail address for contact. The button "Help and sources" leads to the licences.

<p><img src="docs/v6_1_card.webp" width="240" alt="Flipping and swiping cards"></p>

## Three dictionaries

| Dictionary | Words | Cards |
|---|---:|---:|
| German → Russian | 200 | 200 |
| British English → Russian | 200 | 200 |
| American English → Russian | 200 | 200 |

A word can have several cards (another translation or part of speech; that is the `*` after the word).The numbers are counted from the dictionary file of this build.
Switch any of them on or off with the double-flag images at the top, in any combination.

Words come in packs of 500, **the most frequent words first**, so you always learn what matters most. When you have answered most of a pack,
the next one opens; words of the earlier pack that you didn't know yet keep coming back. With **weighted selection** on, the words you marked
*unknown* appear more often and the ones you know appear less often. With it off, cards come in random order.

An optional switch, **Acronyms / abbreviations**, works from the first level; every abbreviation appears at its own level (A1 to C1). It shows the acronym cards that are hidden otherwise (20 in German, 20 in British, 20 in American English).

**Cards from beyond the pack.** Up to 30 % of the cards do not come from the pack you are in: the abbreviation decks (at most 15 %) and a random pick of words from further down the frequency list that match your level (A1 to C1). Words you already know and words already shown in the session are skipped. A word of the open step that is rare still gets its chance.

<p><img src="docs/v6_8_dictionary-switch.webp" width="240" alt="Switching the dictionary"></p>

## Points, levels and badges

Every word you know is **one point**; every ten points raise your level. There are **101 levels, from 0 *Tabula Rasa* to 100 *Professor of Linguistics***, in ten
tiers (the Awakening, the Survivalist, the Student, the Conversationalist … the Legend). Each level has its own badge. A ring around the badge fills as you
approach the next level; tap the badge to open the **collection of all 101 badges**. All levels and titles are humorous and only apply inside the app. But they show clearly how far you have come in your serious training. The same information, in numbers and charts, can be followed at any time on the "Progress" screen.

The first two levels (0 and 1) are free. From then on every second level (2, 4, 6 …) opens after a short **knowledge check**, played as one of the games below; the level after it opens at once. If it
doesn't work out, you can practise once or twice more, or try again at once with other words; nothing is taken away. Every dictionary has its own level and points.

## Staying motivated

- **Word rounds:** up to 50 words you have just answered come back three times in the same session, after a handful, a few dozen and a few
  hundred cards, until they are firmly in your head.
- **A time bar** above the footer shows the time left, when you use *auto card flip* or the optional **challenge timer**, which gives you about twice your
  usual reaction time per card, with no penalty. The same bar is part of the game *Master’s Word*.
- **Vibration** on every swipe, if you like it. You can switch it off.

## Games

Short games open as you level up, and each one is harder than the one before. Games never change your score; they only test your knowledge and open the next levels.

| Game | What you do | Opens at |
|---|---|---|
| **Guess the translation** | A word comes with a translation: the right one or a look-alike trap (*affect* / *effect*). Swipe right if it is correct, left if not. | level 1 |
| **Guess the part of speech** | Noun, verb, adjective …? Swipe the same way. Played entirely in the language of the dictionary. | level 10 |
| **Master's Word** | Your own hardest words: pick the right translation out of three. A clock you set yourself (3 s by default). Guess the word or its part of speech. Passing the check: 8 of 10. | level 30 |
| **What’s it short for?** | Decode abbreviations and acronyms (federal states of Germany, districts of Austria, car codes, NASA …): each question asks one field, the abbreviation or the Russian translation. Hint 1 shows the number of letters; hint 2 and “Expected” mean the answer does not count. Passing the check: 9 of 10. | level 40 |

Open **Games** in the top bar and tap the name of a game; **Rules** next to it explains it. The game is played in the dictionary of the card on the screen. There are no points in games: they test your knowledge. A passed knowledge check opens the next level with new words; otherwise you train with the words of the previous level (no points) and can repeat the check at any time. At the end of a round you see the list of your answers: the task in black, right answers in green, wrong ones in red. I hope you reach better results than I did. If you open the "About" window during a game or a knowledge check, the round starts again after you close it.

<p><img src="docs/v6_7_guess-translation.webp" width="240" alt="Game: Guess the translation"> <img src="docs/v6_3_masters-word.webp" width="240" alt="Game: Master's Word"></p>

## Your progress

Tap the footer to open the **progress screen**: your total score and level, and bars per day coloured by language. Choose between *known answers* and *mastered words*,
between time spent per session and your mean reaction time, and between 7 days, 30 days and everything. The footer itself shows the date and time, the length
of the session, your mean reaction time and how many cards you viewed, knew and didn't know. This information is for your self-control and for your pride in the words
you have learned in the current session. A button on the left **shares a screenshot** with friends.

## Settings

Language (English, Deutsch, Русский) · night mode · mother tongue / foreign · weighted selection · auto card flip with the seconds you like (1 to 10) · save learning
progress (turn it off and the app forgets the words when you close it; your total score is always kept) · vibration · voice · acronyms / abbreviations ·
*reset statistics*, which asks twice and keeps a backup copy on the phone first.

<p><img src="docs/v6_5_themes-languages.webp" width="240" alt="Night mode"></p>

## Get it running

**FlashCards** is on its way to Google Play: a closed test comes first, then the public release. Until then you can build the app yourself (see below).

**Screen:** phones from 360 × 640 dp work (game windows scroll when the room is short or the keyboard is open); for comfortable play of all games a height of about 800 dp or more is recommended (for example 411 × 914 dp). Font scale up to 1.3 is supported.


## Build it yourself

You need Android Studio (it brings its own JDK and the Android SDK) and a device or emulator with Android 7.0 (API 24) or newer; the app is built for API 36.

```bash
./gradlew :app:assembleDebug        # debug build with the open demo dictionaries
./gradlew :app:testDebugUnitTest    # the unit tests
```

A release build is signed with the file `keystore.properties` of the author (never committed). Without it the release package stays unsigned, which is what a clean clone and F-Droid build. The build type `staging` is the release build signed with the debug key, for trying it out. Finished APK and AAB files are not part of this repository.

## Project structure

```
v.6.0.0/
├── app/
│   ├── build.gradle.kts                   # the one module; how the dictionary database is linked
│   └── src/
│       ├── main/java/com/flashcards/
│       │   ├── mobile/MainActivity.kt     # the only activity
│       │   ├── data/                      # Room database of the dictionaries, settings (DataStore), models
│       │   ├── games/                     # the four games and the level rules (no imports of the interface)
│       │   ├── ui/                        # theme, screens (composables: card, badge, drawer, statistics), ViewModel
│       │   └── util/                      # draw of the cards, saving of progress, levels, localisation, speech …
│       ├── main/assets/                   # locales.json (texts EN, DE, RU), achievements.json (levels)
│       └── test/                          # 137 unit tests
├── docs/                                  # privacy policy (privacy.html) and the animations of this README
├── fastlane/metadata/                     # texts of the store listings
├── gradle/libs.versions.toml              # versions of all libraries
├── LICENSE · NOTICE · OFL_Lato.txt        # licences and attributions
├── DATA_LICENSE.md · CONTRIBUTING.md · LICENSES/   # data licence, how to contribute, licence texts
└── README.md · README.ru.md · README.de.md
```

## Data

The dictionaries are not in the code: the app reads a ready-made, read-only database `dictionaries.db` (Room) that is packed into the APK. Which database the build packs:
1. the folder named by the environment variable `FLASHCARDS_DATA` or by `flashcards.data` in `local.properties`: the complete, private dictionaries (`<folder>/v.6/db`);
2. otherwise the open demo database of this repository, `demo_dictionaries/v.6/db` (two folders up from the project; CC BY-SA 4.0). A clean clone builds with it.

Your progress is kept apart from the dictionary file and is not replaced when the dictionaries are updated. The numbers in the table "Three dictionaries" are counted from the database of the build.

Every `dictionaries.db` carries its identity in the table `meta` (format, version, licence CC-BY-SA-4.0, credit, SHA-256 of the content) and a signature made with the author's release key. *About the app → Check dictionaries* recomputes the hash on the phone (about 5 s with the complete database) and shows a green "signed" or a red "unsigned".

## Tests

137 unit tests in `app/src/test/`: the draw of the cards (window of parts, extended pick), saving of the progress, levels and knowledge checks, the four games, statistics. `GamesArchitectureTest` forbids the games to import the interface; `DictionaryVersionTest` checks the demo database; `DictionaryIntegrityTest` the hash and the signature of the database.

```bash
./gradlew :app:testDebugUnitTest
```

## Quality, measured on a real phone

First card after a fresh install: **0.53 s**. Answering a card: **2.6 ms** (median of 26 answers). Slow frames: **under 2 %** in every measuring window. Measured on a Xiaomi Mi 9T Pro (Android 11), test build with the complete database, 25 Dec 2026; the build is **7.7 MB**.

## Credits

The order of the words is computed from open data: Leipzig Corpora Collection (CC BY 4.0), Google Books Ngram (CC BY 3.0) and Tatoeba (CC BY 2.0 FR). Parts of speech
were tagged with spaCy (MIT); abbreviations use own proofreading and Wikidata (CC0). The full attribution is in the app's Help screen and in [NOTICE](NOTICE).
Licences: the dictionaries are open data under [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/) (details: [DATA_LICENSE.md](DATA_LICENSE.md)), the source code is under the MIT licence. The graphics (icon, badges, direction icons) were created by the author with an AI image generator (Nano Banana) and are under CC BY-SA 4.0 (details: [NOTICE](NOTICE)).

Graphics check (28 Dec 2026): the images come from Google's Gemini (Nano Banana) under Google's Terms of Service. They say Google does not claim ownership of content you generate; the author stays responsible for third-party rights and does not hide the AI origin. Whether purely AI-made images are protected by copyright depends on the country and is not settled here. A reverse image search (Google Cloud Vision, Web Detection, 106 images) found no full match; the partial hits were generic (circles, stickers, animals, plants). Trademark databases and the invisible SynthID mark were not checked.
