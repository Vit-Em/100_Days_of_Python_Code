# FlashCards Mobile v.0.6.0 (Python / Kivy / KivyMD, Android build kept, demo dictionaries)

> **WARNING: do not start the Docker or Buildozer setup casually.**
> `scripts/build_in_docker.sh` and `buildozer android debug` download the Android SDK, NDK and python-for-android and fill the disk with
> **about 7 GB** (`.buildozer/`, `bin/`, the Docker volume `flashcards_build_cache`). Run them only on purpose, with the space available,
> and delete the cache afterwards. For a quick look run the app on a PC (below). The follow-up version v.0.6.1 is the PC-only variant without these files.

The first mobile version of the flash-card app. The project was restarted in Kotlin as v.6 (Android, Jetpack Compose).

## Run on a PC
    python3 -m venv .venv && . .venv/bin/activate
    pip install -r requirements.txt
    python main.py

## Dictionaries
The first research and experiments of this project ran locally with the word lists of Matthias Buchmeier, the Oxford dictionary and the American National Corpus (ANC). Those materials were removed and replaced by open sources: Leipzig Corpora Collection (CC BY 4.0), Google Books Ngram (CC BY 3.0) and Tatoeba (CC BY 2.0 FR). The demo dictionaries are built only from the open sources; the original materials are not part of this repository.

Three demo dictionaries of 200 cards each (licence CC BY 4.0, sources in their `README.md`) live in the one data host of the project,
`demo_dictionaries/v.0/v.0.6.0/data/` (or `$FLASHCARDS_DEMO/v.0/v.0.6.0/data/`), not next to the code. The app reads that local copy
(`FlashCardConfig.DICTIONARY_DIR`); for the APK the build copies it into `data/` and buildozer packs it. Loading dictionaries from the network
was judged destructive and is switched off: `DictionaryDataHandler.fetch_from_network` is only a reserved stub.
The complete dictionaries are not part of this repository.
