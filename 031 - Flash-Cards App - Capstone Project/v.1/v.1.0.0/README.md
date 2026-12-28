# Point of Tests v.1.0.0: an exam trainer

![Demo animation](images/v1_0_0.webp)

*[Русский](README.ru.md) · [Deutsch](README.de.md)*

Python · Tkinter · pandas · pyphen · pytest · fully offline

> **The tests and dictionaries live outside the code.** The program takes each file from the first set that has it (details in "Data" below): the author's own exam questions and dictionaries are private; this repository ships a small public demo set. Nothing is downloaded: the program does not use the network.

## Description

**Point of Tests v.1.0.0** is a specialised learning tool for test preparation with multiple-choice questions and flashcard modes. It grew out of the flashcard engine of the v.0.x versions (progressive loading, German hyphenation), but the task is different: not words alone, but exam questions with several answers, an oral part with a hidden answer, and statistics for every kind of session. This version has a refactored architecture and updated interface components.

**Motivation.** At the request of friends I tried once more to write a cross-platform application in Python (at first for Windows). A complete trainer was needed to prepare Russian-speaking participants of one course for computer-based exams. I myself rate my compact multi-window interface in Python as "Quick & Dirty": It has the all functions I and my friends wanted, but an interface is full of compromises. After using the program in further-training courses I lost all desire to develop GUIs, but not the backend logic in Python.

### ✨ Key features
- **Training modes:**
  - **Written tests:** multiple-choice questions for practising for the exam on a tablet (the behaviour and the questions of real exams are reproduced). You can choose single fields of knowledge.
  - **Oral tests:** individual questions with a hide/show answer function (on the FlashCards engine). You can choose single fields of knowledge.
  - **Flashcards:** the "FlashCards-modus" checkbox in the "Oral tests" tab switches it to cards from the dictionaries: the fixed basic dictionary (`default_dictionary.tsv`, terms with explanations) and your own dictionary (`words_pairs_de_ru.tsv`, editable in the program). Both are used together, without a filter by field of knowledge.
- **Code architecture:**
  - **Strategy pattern:** the test logic is handled by a `SessionManager` that uses `TestLogic` strategies (`WrittenTestLogic`, `OralTestLogic`, `FlashcardTestLogic`). This separates the rules of each test type from the management of the session state.
  - **UI/logic separation:** the test tab classes (`WrittenTestsTab`, `OralTestsTab`) are responsible only for the presentation. All session logic is delegated to the central `SessionManager`; the common part of both tabs lives in the base class `BaseTestTab` (template method pattern).
  - **Persistent sessions:** the main application keeps a separate, persistent session for every test tab, so progress is not lost when you switch between them.
- **Dictionary functions:**
  - **Popup viewer/editor:** a double click on a dictionary entry opens a `Toplevel` popup window. The basic dictionary opens a read-only viewer, the user dictionary a window for editing.
  - **New entry button:** the tab of the user dictionary has a "Neuer Eintrag" button that opens the editor popup for a new record. The "Save" and "Cancel" buttons are in this popup.
- **User interface:**
  - **Performance tracker:** the statistics bar at the top shows two sets of information at the same time:
    - **Live data:** the current session (system date and time, questions viewed, right/wrong, answer duration).
    - **Last session:** the final results of the previous session of the same type, as a fixed view.
  - **Tabbed interface:** several tabs for the training modes and the dictionaries.
  - **Dynamic text rendering:** questions and answers with several lines are drawn correctly and adapt to the size of the window; German words are hyphenated with Pyphen.
- **Data:** dictionaries, tests and session statistics (see "The files of a set" and "Statistics") are stored as TSV (Tab-Separated Values). This format was chosen for complex records: several lines, commas and semicolons inside a cell, and long sentences.

## 📂 Project file structure (`v.1.0.0/`)

```
v.1.0.0/
├── PoT_34aGWO.py                          # Main module: program entry point
├── modules/                               # Folder for individual modules
│   ├── pot_gui.py                         # Main application class: builds the UI, holds the session managers, F1 / F11 / Esc
│   ├── pot_config.py                      # Configuration: all constants, settings and file paths
│   ├── pot_dictionary_manager.py          # Loads, combines and saves all dictionary and test data
│   ├── pot_logic.py                       # Core logic (e.g. dictionary data handling)
│   ├── pot_test_session_manager.py        # State of a test session; delegates the rules to a strategy
│   ├── pot_test_logic_strategies.py       # The strategies: written, oral, flashcards
│   ├── pot_base_tab.py                    # Base class of all tabs
│   ├── pot_base_test_tab.py               # Base class of the test tabs (template method pattern)
│   ├── pot_written_tests_tab.py           # "Written tests" tab
│   ├── pot_oral_tests_tab.py              # "Oral tests" / "Flashcards" tab
│   ├── pot_dictionaries_tabs.py           # Both dictionary tabs and their popups
│   ├── pot_question_display.py            # Drawing of a question and its answers on a canvas
│   ├── pot_topic_selector.py              # Drop-down selection of the topics
│   ├── pot_checkbox_factory.py            # Creation of the dictionary checkboxes
│   ├── pot_timer_manager.py               # Timer: measurement of the reaction time
│   ├── pot_performance_tracker.py         # Statistics for the top bar: retrieval and formatting
│   ├── pot_training_statistics.py         # Saving and loading of the session statistics
│   ├── pot_training_progressive_loader.py # Progressive loading of large dictionaries
│   ├── pot_training_text_renderer.py      # Text rendering: font sizes, wrapping, German hyphenation
│   ├── pot_utils.py                       # Helper functions and the StatsLineDisplay component
│   ├── pot_tracing.py                     # Central tracing and debug log
│   ├── pot_i18n.py                        # Interface texts: language choice and reading of ui_texts/*.json
│   └── __init__.py                        # Makes 'modules' an importable package
├── ui_texts/                              # Interface texts: ui_de.json, ui_ru.json, ui_en.json
├── results/                               # Folder for statistics
│   └── achievements.tsv                   # Learning statistics (session data)
├── images/                                # Application icon
├── help/PointOfTests_Hilfe.html           # Help (DE/RU/EN)
├── unit_tests/                            # pytest tests (56)
├── pytest.ini                             # pytest settings
├── requirements.txt                       # Python dependencies
└── README.md                              # Project description
```

## Data

The tests and dictionaries are not next to the code. The program takes each file from the first set that has it:
1. `$FLASHCARDS_DATA/v.1/` or `031/dictionaries_and_tools/dictionaries/v.1/`: the author's own exam questions and dictionaries (private, not published);
2. `$FLASHCARDS_DEMO/v.1/` or `031/demo_dictionaries/v.1/`: the public demo: a few general test questions (Basic Law, first aid, fire safety), 40 terms with explanations ("Basic Wörterbuch"), 40 German-Russian words ("Dein Wörterbuch"); CC BY 4.0. The demo is written by `obvious_tools/make_dictionaries_v1.py` (in the working project: `031/dictionaries_and_tools/tools/obvious_tools/`).

The files of a set:

| File | Content |
|---|---|
| `tests/text_tests.tsv` | the written test; columns `Question, Topic_1, Answer_1 … Answer_7, Correct_Answers, Bonus`: the first `Correct_Answers` answers are the right ones, the program shuffles the options |
| `tests/oral_tests.tsv` | the oral test; columns `Question, Topic_1, Answer_1, Bonus` |
| `tests/themes.txt` | the list of topics for the filter, e.g. `Grundgesetz [GGB]` |
| `dictionaries/default_dictionary.tsv` | the basic dictionary (terms with explanations), read only |
| `dictionaries/words_pairs_*_*.tsv` | "Dein Wörterbuch": your own words, e.g. `words_pairs_de_ru.tsv`; editable in the program; the program finds every such file by itself |

To train on your own material, put your own files with the same names and the same columns into a set of your own (the set of columns is fixed). The demo contains no real exam content.

## Installation

1. **Install Python 3.12+** (recommended)
2. **Create a virtual environment:**
   ```bash
   python3 -m venv .venv
   source .venv/bin/activate  # Linux/Mac
   # or
   .venv\Scripts\activate     # Windows
   ```
3. **Install the dependencies:**
   ```bash
   pip install -r requirements.txt   # or with uv: uv pip install -r requirements.txt
   ```

   `requirements.txt`: pandas, pyphen (German hyphenation), icecream (tracing). Tkinter comes with Python (Linux: `python3-tk`). There are no libraries for the network: the program works fully offline.

## Usage

1. **Start the application:**
   ```bash
   python3 PoT_34aGWO.py
   ```

   **Help:** the link "Help (F1)" at the right of the tab bar ("Hilfe (F1)" in the German interface, "Справка (F1)" in the Russian one), or **F1**, opens `help/PointOfTests_Hilfe.html` (German, Russian, English, with screenshots). **F11** toggles full screen, **Esc** leaves it.

2. **"Written tests" tab:**
   - Select one or more topics to filter the multiple-choice questions.
   - Answer by selecting the appropriate checkboxes and click "OK" to check the answer.
   - Use the "Back" and "Next" buttons to move between the questions.

3. **"Oral tests" / "Flashcards" tab:**
   - Practise individual questions (file `oral_tests.tsv`, topics can be chosen): "Bekannt" counts as right; "Unbekannt" shows the answer (counts as wrong), a second click goes on.
   - The "FlashCards-modus" checkbox switches the tab to cards: the basic dictionary and your dictionary together, no topic selection.
   - Navigate with the "Back", "Next", "Known" and "Unknown" buttons.

4. **"Basic Dictionary" tab:**
   - View the read-only basic vocabulary.
   - Double-click any entry to open a popup window with the full, multi-line content of that entry.

5. **"Your Dictionary" tab:**
   - View and manage your own dictionary.
   - Double-click an existing entry to open a popup window where you can edit it.
   - Click the "Neuer Eintrag" (New entry) button to open an empty popup window and create a new entry.
   - The "Save" and "Cancel" buttons for editing are inside the popup window.

## Interface language

All texts of the interface (tabs, buttons, messages, the statistics line, the welcome text, the headings of the dictionary tables) are not in the code but in three files: `ui_texts/ui_de.json`, `ui_texts/ui_ru.json` and `ui_texts/ui_en.json`. The language is chosen at the start with the environment variable `POT_LANG` (`de`, `ru` or `en`; default `de`):

```bash
POT_LANG=en python3 PoT_34aGWO.py          # Linux/Mac
set POT_LANG=en&& python PoT_34aGWO.py     # Windows (cmd)
```

- The keys are grouped (`buttons.back`, `tabs.oral`, …). Some texts contain placeholders like `{correct}`: they must stay the same in a translation. A long text (the welcome text) is written as a list of lines.
- A key without a translation falls back to German; if it is missing there too, the key itself is shown. The program does not stop because of it.
- A new language: copy `ui_de.json` to `ui_xx.json`, translate the values and add `xx` to `LANGUAGES` in `modules/pot_i18n.py`.
- The test `unit_tests/test_i18n.py` checks that all languages have the same keys, no empty texts and the same placeholders, and that every key used in the code exists in the files.
- Not translated are the internal topic names the topic filter works with (`Alle Gemischt`, `Bonus Fragen`) and the topics, questions, answers and dictionaries of the data files. The help is one file in three languages.

## Statistics

Every session gets one line in `results/achievements.tsv` with the columns `Datum, Zeit, SessionType, Uebungsdauer, Richtig, Falsch, Durchschnittliche Reaktionszeit, Antworten` (date, time, type of the session, duration of the practice, right, wrong, average reaction time, the answers given). The published file contains the header line only: the results are the author's own.

## Tests and debug log

The logic is covered by 56 unit tests (`unit_tests/`: session manager, test session manager, dictionary manager, statistics, interface texts):

```bash
pip install pytest && python3 -m pytest
```

While running, the program writes a debug log `fullscreen_debug.log` into the working folder. It is only for debugging.

## License

This project is licensed under the [MIT License](https://opensource.org/licenses/MIT).
