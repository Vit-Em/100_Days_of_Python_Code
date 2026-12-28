# Flash-Cards v.0.0.2

*[Русский](README.ru.md) · [Deutsch](README.de.md)*

The root of the project: the first flash-card program after the course capstone. One window, one German→Russian dictionary, a ❌ and a ✅.

![Program window](images/FlashcardsHilfe_front_view.png)

![Demo animation](images/v0_0_2.webp)

## Run

```bash
pip install pandas        # Tkinter comes with Python (Linux: python3-tk)
python FlashCards_v.0.0.2.py
```

The script finds its files by its own location, so it can be started from any folder.

## How it works

- **Card:** front: German word and part of speech; back: Russian word and part of speech.
- **❌** first click turns the card over; the second one counts the word as unknown and shows the next card.
- **✅** counts the word as known and shows the next card.
- **Timer** between the buttons: seconds spent on the current card; restarts with every card.
- **Counters:** unknown on the left, known on the right.
- **Weighted choice:** frequent words come up more often (column `Weight`).
- **Statistics:** on closing the window one line goes to `data/achievements.csv` (date, time, duration, right, wrong).
- **Help:** the "Hilfe / Справка" link on the card opens `help/FlashcardsHilfe.html` (German and Russian; the screenshot is embedded in the page).

## Dictionary

One file, `De_Ru.csv`, columns `Weight,Word_1,Part_1,Word_2,Part_2` (renamed on reading to the program's original column names). The program takes the first set that has it:

1. `$FLASHCARDS_DATA/v.0/v.0.0.2/data/` — the full dictionary (private)
2. `031/dictionaries_and_tools/dictionaries/v.0/v.0.0.2/data/` — the same, default location
3. `$FLASHCARDS_DEMO/v.0/v.0.0.2/data/`
4. `031/demo_dictionaries/v.0/v.0.0.2/data/` — the public demo, 200 cards

CSV (Comma Separated Values) was chosen as the format for this simple dictionary: it holds two "word + part of speech" pairs (German and Russian) and the weight of the German word in the draw.
The full and the demo set are written by `obvious_tools/make_dictionaries_v0.py` (in the working project it lives in `031/dictionaries_and_tools/tools/obvious_tools/`; `--full` for the full set). The weight comes from the frequencies in the sources: Leipzig Corpora Collection (CC BY 4.0), Google Books Ngram (CC BY 3.0), Tatoeba (CC BY 2.0 FR). The German demo (`De_Ru.csv`, 200 words: 36 per level A1–C1 and 20 abbreviations) is a lightweight showcase list, written by hand, with checked translations (CC BY-SA 4.0).

## Files

| | |
|---|---|
| `FlashCards_v.0.0.2.py` | the program |
| `images/` | card sides, buttons, help screenshot |
| `help/FlashcardsHilfe.html` | help, DE/RU |
| `data/` | `achievements.csv` (created on first close) |
| `umwandler.py` | one-off converter of the first frequency list to CSV (its input file is no longer part of the project) |
