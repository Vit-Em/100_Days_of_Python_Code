# FlashCards Mobile v.0.6.1 (Python / Kivy, a dead-end branch, desktop only)

> **WARNING: do not run Docker or Buildozer for this project.**
> Building the Android package (`buildozer android debug`, or the old Docker image around it) downloads the Android SDK, NDK and
> python-for-android and fills the disk with **about 7 GB** in `.buildozer/` (plus `bin/`, `.venv`, `.ruff_cache`). v.0.6.0 was
> removed for exactly this reason. v.0.6.1 is a PC-only dead-end branch: no Dockerfile, no `buildozer.spec`, no APK.
> Set up the environment only with the three commands below (`venv` + `pip`, a few tens of MB).

The first mobile version of the flash-card app (Kivy + KivyMD). It stopped here: the project was restarted in Kotlin as v.6
(Android, Jetpack Compose). v.0.6.1 is v.0.6.0 without Docker, without Android build files and without build leftovers: it runs on a PC
and no APK is built from it any more. The code is unchanged except the dictionary addresses.

## Run on a PC
    python3 -m venv .venv && . .venv/bin/activate
    pip install -r requirements.txt
    python main.py

## Dictionaries
The first research and experiments of this project ran locally with the word lists of Matthias Buchmeier, the Oxford dictionary and the American National Corpus (ANC). Those materials were removed and replaced by open sources: Leipzig Corpora Collection (CC BY 4.0), Google Books Ngram (CC BY 3.0) and Tatoeba (CC BY 2.0 FR). The demo dictionaries are built only from the open sources; the original materials are not part of this repository.

Three demo dictionaries of 200 cards each (licence CC BY 4.0, sources in their `README.md`) live in the one data host of the project,
`demo_dictionaries/v.0/v.0.6.1/data/` (or `$FLASHCARDS_DEMO/v.0/v.0.6.1/data/`), not next to the code. The app reads that local copy
(`FlashCardConfig.DICTIONARY_DIR`); for the APK the build copies it into `data/` and buildozer packs it. Loading dictionaries from the network
was judged destructive and is switched off: `DictionaryDataHandler.fetch_from_network` is only a reserved stub.
The complete dictionaries are not part of this repository.
