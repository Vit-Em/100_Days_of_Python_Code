<div align="center">

**English** · [Русский](README.ru.md) · [Deutsch](README.de.md)

# 🃏 FlashCards: from a Python course exercise to an Android app

**One idea, every version in one repo: a small Python flash-card trainer that grew into an exam coach and a full offline Android app.**

`Python · Tkinter` → `Kivy` → `exam trainer` → `Kotlin · Jetpack Compose`

![code](https://img.shields.io/badge/code-MIT-2ea44f) ![demo data](https://img.shields.io/badge/demo%20data-CC%20BY%204.0-1f6feb) ![languages](https://img.shields.io/badge/UI-EN%20·%20DE%20·%20RU-8250df) ![offline](https://img.shields.io/badge/Android-100%25%20offline-f59e0b)

<a href="https://buymeacoffee.com/vitem" target="_blank"><img src="https://img.shields.io/badge/Buy%20Me%20a%20Coffee-FFDD00?style=for-the-badge&logo=buymeacoffee&logoColor=black" alt="Buy Me A Coffee" height="32"></a>

<!-- HERO GIF (8-12 s, 640 px): the same word on v.0.0.0 → v.0.8.0 → v.6.0.0, side by side. docs/hero.gif -->

</div>

---

## The story in one minute

Day 31 of a Python course asked for a flash-card script with GUI: one CSV, one window, a ❌ and a ✅. I did not stop there.

<img src="FlashCards-Project.svg" alt="The family tree of the project: v.0.0.0 to v.6.0.0" width="100%">

The project tree shows where each version came from — the desktop line, the mobile line, the fork into an exam trainer and the restart in Kotlin. Each box is a branch of this repository; the table below opens it.

| | Version | What changed | Try it |
|---|---|---|---|
| 🌱 | **v.0.0.0** | The course capstone: Tkinter, one German→Russian CSV. **Not included** in the repository: it is too trivial, so the first version here is v.0.0.2, a little more advanced but still a beginner's program. | [read](v.0/README.md) |
| 🌿 | **v.0.0.2** | My first own program: one window, German→Russian, words picked by weight from their frequency, session statistics. | [open](https://github.com/Vit-Em/100_Days_of_Python_Code/tree/v.0.0.2/031%20-%20Flash-Cards%20App%20-%20Capstone%20Project/v.0/v.0.0.2) |
| 🧠 | **v.0.5.0** | Three dictionaries (German, British and American English → Russian), weighted random picks, learning statistics. | [open](https://github.com/Vit-Em/100_Days_of_Python_Code/tree/v.0.5.0/031%20-%20Flash-Cards%20App%20-%20Capstone%20Project/v.0/v.0.5.0) |
| 🧰 | **v.0.8.0** | Four dictionaries, a custom dictionary (any Q&A set), progressive loading, smart text wrapping. | [open](https://github.com/Vit-Em/100_Days_of_Python_Code/tree/v.0.8.0/031%20-%20Flash-Cards%20App%20-%20Capstone%20Project/v.0/v.0.8.0) |
| 📱 | **v.0.6.0** | First mobile attempt: Kivy / KivyMD, an APK. It ran on a real tablet and taught me what a phone needs. | [open](https://github.com/Vit-Em/100_Days_of_Python_Code/tree/v.0.6.0/031%20-%20Flash-Cards%20App%20-%20Capstone%20Project/v.0/v.0.6.0) |
| 🧱 | **v.0.6.1** | The demo build of the same program: no network, its own package `flashcards061`. My attempts to write mobile apps in Python ended here. | [open](https://github.com/Vit-Em/100_Days_of_Python_Code/tree/v.0.6.1/031%20-%20Flash-Cards%20App%20-%20Capstone%20Project/v.0/v.0.6.1) |
| 🎓 | **v.1.0.0** | *Point of Tests*: an exam trainer (text and oral questions) built from the same engine. | [open](https://github.com/Vit-Em/100_Days_of_Python_Code/tree/v.1.0.0/031%20-%20Flash-Cards%20App%20-%20Capstone%20Project/v.1/v.1.0.0) |
| 🚀 | **v.6.0.0** | A rewrite in Kotlin and Jetpack Compose: levels A1–C1, mini-games, badges, day/night, EN·DE·RU, no network. | [open](https://github.com/Vit-Em/100_Days_of_Python_Code/tree/v.6.0.0/031%20-%20Flash-Cards%20App%20-%20Capstone%20Project/v.6/v.6.0.0) |

> Every version is a branch of this repository, so you can `git checkout v.0.5.0` and run the program exactly as it was.

## Why it is more than a toy

- **What drove me.** In every branch of the project I spent most of my time on the dictionaries: large tables and databases. I like working with data (parsing, formatting, migrating, calculating, analysing) and automating it in Python and Bash, and tests if such programs and results are correct is a fascinating field of its own. The most challenging aspects of the project were the graphical interfaces and design. The strength to keep developing and rebuilding the project, more than once, came from helping Russian-speaking friends who needed to get by in English and German.
- **Words come from corpora, not from a list I liked.** In all published versions the order of the cards is computed from open data: Leipzig Corpora Collection (CC BY 4.0), Google Books Ngram (CC BY 3.0) and Tatoeba (CC BY 2.0 FR).
- **It learns with you.** Every card has a weight, and the weights decide what you see next (in the Android app a missed word returns within the same session).
- **It grew up.** The Android app keeps a window of the vocabulary by frequency, saves progress safely in the background, and is covered by 137 unit tests.
- **Honest about data.** My programming practice (almost all versions) began on proprietary lists: Oxford 5000 (© Oxford University Press), the frequency counts of the American National Corpus and Matthias Buchmeier's "German frequency list 1–5000". Before publishing, I moved every dictionary to open sources (see above). This repository ships only *demo* dictionaries (3 × 200 cards). The complete dictionaries are not published, but they come inside the built APK and AAB files. With the `FLASHCARDS_DATA` variable set, every version takes the complete set, otherwise the demo set.

## Pick your version

- *I want to see it in 10 seconds* → watch the GIF at the top of each version's page.
- *I want to run it* → every version has a three-line **Run** block in its README.
- *I want to read the code of the journey* → start with v.0.0.2, then v.0.5.0, then v.0.8.0, then v.6.

## Credits & licence

Code: MIT. Demo dictionaries: CC BY-SA 4.0 (sources and attribution in `demo_dictionaries/v.0/<version>/data/README.md` and `NOTICE`).
Started as the capstone of the *100 Days of Code: Python* course, Day 31 (yes, one day stretched to more than a year).

---

<div align="center">

Like my winding, branching journey? <a href="https://buymeacoffee.com/vitem" target="_blank"><img src="https://img.shields.io/badge/Buy%20Me%20a%20Coffee-FFDD00?style=for-the-badge&logo=buymeacoffee&logoColor=black" alt="Buy Me A Coffee" height="32"></a>

</div>
