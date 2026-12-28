# Flash-Cards v.0.5.0

*[Русский](README.ru.md) · [Deutsch](README.de.md)*

The first modular version: three dictionaries to choose from, weighted picks by word frequency and learning statistics. A desktop Tkinter program.

![Program window](images/FlashcardsHilfe_front_view.png)

![Demo animation](images/v0_5_0.webp)

## Run

```bash
pip install -r requirements.txt   # Tkinter comes with Python (Linux: python3-tk)
python Flash_Cards_v.0.5.0.py
```

Start it from this folder (images and statistics are found relative to it).

## How it works

- **Dictionaries:** the check boxes at the top choose Deutsch, British English and American English (several at once).
- **Card:** front: word and part of speech; back: Russian translation and part of speech. Long entries wrap and get a smaller font.
- **❌** first click turns the card over; the second one counts the word as unknown and shows the next card.
- **✅** counts the word as known and shows the next card.
- **Timer** between the buttons: seconds spent on the current card. **Counters:** unknown left, known right.
- **Weighted choice:** frequent words come up more often (column `Weight`).
- **Statistics**, for the learner's self-check: on closing the window one line goes to `data/achievements.csv` (written by `modules/statistics.py`): `Datum, Zeit, Übungsdauer, Richtig, Falsch, Durchschnittliche Reaktionszeit`, i.e. date, time, duration of practice, right, wrong and the average reaction time (from showing the card to pressing ✅). The duration is not calculated in this version: it stays `N/A`.
- **Help:** the link "Hilfe / Help / Справка" above the card opens `help/FlashcardsHilfe.html` (German, Russian, English; screenshots embedded).

## Dictionaries

`De_Ru.csv`, `British_en.csv`, `American_en.csv`, columns `Weight,Word_1,Part_1,Word_2,Part_2`. They live outside the code; the program takes the first set that has them:

1. `$FLASHCARDS_DATA/v.0/v.0.5.0/data/` — the full dictionaries (private)
2. `031/dictionaries_and_tools/dictionaries/v.0/v.0.5.0/data/` — the same, default location
3. `$FLASHCARDS_DEMO/v.0/v.0.5.0/data/`
4. `031/demo_dictionaries/v.0/v.0.5.0/data/` — the public demo, 200 cards each

Each simple dictionary is a CSV file (Comma Separated Values) holding two "word + part of speech" pairs (German and Russian, British and Russian, or American and Russian) and the weight of the foreign word in the draw.
The full and the demo set are written by `obvious_tools/make_dictionaries_v0.py` (in the working project it lives in `031/dictionaries_and_tools/tools/obvious_tools/`; `--full` for the full set). The weight comes from the frequencies in the sources: Leipzig Corpora Collection (CC BY 4.0), Google Books Ngram (CC BY 3.0), Tatoeba (CC BY 2.0 FR). The German demo (`De_Ru.csv`, 200 words: 36 per level A1–C1 and 20 abbreviations) is a lightweight showcase list, written by hand, with checked translations (CC BY-SA 4.0).
The first experiments used the word lists of Matthias Buchmeier, the Oxford 5000 list and the American National Corpus (ANC); these materials are no longer part of the project.

## Files

| | |
|---|---|
| `Flash_Cards_v.0.5.0.py` | start: loads the data and opens the window |
| `modules/gui.py` | window, card, buttons, dictionary selection, help link |
| `modules/data_handler.py` | finds the dictionary set and reads the CSV files |
| `modules/card_logic.py` | weighted choice of the next card |
| `modules/statistics.py` | writes `data/achievements.csv` |
| `images/` | card sides, buttons (PNG and SVG sources), help screenshot |
| `help/FlashcardsHilfe.html` | help, DE/RU/EN |

Licence: MIT (see `031/LICENSE`).
