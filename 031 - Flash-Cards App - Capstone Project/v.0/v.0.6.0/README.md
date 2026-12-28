# Flash-Cards v.0.6.0: a first attempt to create a phone app

![Demo animation](images/v0_6_0.webp)

*[Русский](README.ru.md) · [Deutsch](README.de.md)*

Python · Kivy · KivyMD · APK build with Buildozer · demo dictionaries

> **Warning: do not start the Buildozer setup casually.**
> `buildozer android debug` downloads the Android SDK, NDK and python-for-android and fills the disk with
> **about 7 GB** (the folders `.buildozer/` and `bin/`). Run it only on purpose, with the space available,
> and delete the cache afterwards. For a quick look run the app on a PC (below).
> The follow-up version v.0.6.1 is the demo build of the same program: no network, no Docker files.

## The story

This was my first attempt to move the flash cards from the computer to touch-screen devices. Despite their simple and clear controls, the earlier versions were more like demonstrations: buttons and menus drew attention away from learning the words. Touch devices (tablets and smartphones) are controlled intuitively, and the attention stays on the words and the languages.

But this version came with new limits. The Tkinter window of v.0.5.0 does not suit a phone: it needs big touch targets, gestures and a large font. So I rewrote the interface in Kivy and KivyMD, built an APK and ran it on a real tablet. That is where I learned what a phone needs: cards are flipped with a finger, not with mouse buttons, the settings must be at hand, and the program must work without a network.

However, the Python tools, even with Kivy and KivyMD, turned out too clumsy for mobile apps: they are aimed at backend work and data processing, while in a mobile app the interface plays the special role. In this project I also tried the Ruff linter, extra security checks with SonarQube and a build in a Docker container. Yet simply porting a finished program to another platform took an unjustifiable amount of disk space. All these shortcomings made me put the mobile app aside and think hard about how to continue the project.

Later I restarted the project in Kotlin (v.6, Android, Jetpack Compose). What I found here — gestures, the weight of a word after every answer, switches in a side panel, statistics in the bottom line — turned out to be too alien to the v.0.6.x line and was formed anew in a separate branch, v.6.

## What it looks like and what it can do

The window is made for a portrait phone (360 × 640).

- **Gestures instead of buttons.** The card follows your finger. A swipe to the right means "I know it", to the left "I don't".
  A short tap turns the card over and shows the translation; a second tap moves on to the next card without a rating.
- **The weight of a word changes after every answer.** A known word comes up less often (weight × 0.8, not below 0.1), an unknown one
  more often (weight × 1.5, not above 5.0). This can be switched off to get an even random pick.
- **Three dictionaries at a touch.** The flags in the header switch German (DE), British (GB) and American (US) English on and off.
- **A settings side panel** (the ⋮ menu or a quick swipe from the right edge): day/night, interface language (English, German, Russian),
  weighted choice, automatic card flip (off by default; 5 seconds, adjustable), saving words
  to the local cache `tempt/`. All settings are remembered in `user_settings.json`.
- **A bottom line:** cards viewed, known and unknown, the average reaction time and a clock.
- **Help** in a dialog in three languages and a **screenshot button**: on Android the picture goes to `DCIM/Screenshots`, on a PC to `screenshots/`.

## Run on a PC

    python3 -m venv .venv && . .venv/bin/activate
    pip install -r requirements.txt
    python Flash_Cards_v.0.6.0.py

(Buildozer and python-for-android need an entry point called `main.py`: it is a short wrapper that starts the same program.)

## Build the APK

The recommended way is a Docker container, so that the build is clean and repeatable. The script `scripts/build_in_docker.sh`
builds the APK for `arm64-v8a` and `x86_64` (phones and the emulator). The build parameters are in `buildozer.spec`
(Android API 33, minimum 29, portrait orientation). I do not put finished APK or AAB files into the repository.

## Dictionaries

The first research and experiments of this project ran locally with the word lists of Matthias Buchmeier, the Oxford 5000 list
and the American National Corpus (ANC). Those materials were removed and replaced by open sources: Leipzig Corpora Collection (CC BY 4.0),
Google Books Ngram (CC BY 3.0) and Tatoeba (CC BY 2.0 FR). The German demo (`De_Ru.csv`, 200 words: 36 per level A1–C1 and 20 abbreviations) is a
hand-written list with checked translations (CC BY-SA 4.0). The demo dictionaries are built only from the open sources;
the original materials are not part of this repository.

The dictionaries live in the one data host of the project, not next to the code. The app takes the full set
(`$FLASHCARDS_DATA/v.0/v.0.6.0/data/` or `031/dictionaries_and_tools/dictionaries/v.0/v.0.6.0/data/`, private) if it is there, otherwise the
three public demo dictionaries of 200 cards each (`demo_dictionaries/v.0/v.0.6.0/data/` or `$FLASHCARDS_DEMO/…`;
CC BY-SA 4.0, sources in their `README.md`). It reads that local copy (`FlashCardConfig.DICTIONARY_DIR`);
for the APK the build copies it into `data/` and Buildozer packs it. Loading dictionaries from the network
was judged unjustifiably dangerous for this project and is switched off: `DictionaryDataHandler.fetch_from_network` is only a reserved stub.
The complete dictionaries are not part of this repository.

## What is inside

| | |
|---|---|
| `Flash_Cards_v.0.6.0.py` | the app (KivyMD), settings, gestures, screenshot |
| `main.py` | entry point for Buildozer, starts the program above |
| `modules/` | configuration, selection and weight logic, dictionary loading, interface |
| `assets/` | app and flag icons, default settings |
| `side_programs/` | the `icecream` debug log: part of the program, it does not start without it |
| `scripts/build_in_docker.sh`, `Dockerfile` | APK build in a container |
| `buildozer.spec` | Android build parameters |
