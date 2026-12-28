# Flash Cards v.0.8.0: a multi-purpose learning tool

![Demo animation](images/v0_8_0.webp)

*[Русский](README.ru.md) · [Deutsch](README.de.md)*

> **Dictionaries live outside the code.** The app takes the full set (`$FLASHCARDS_DATA/v.0/v.0.8.0/data/` or `031/dictionaries_and_tools/dictionaries/…`, private) if it is there, otherwise the public demo (`031/demo_dictionaries/v.0/v.0.8.0/data/`): three dictionaries of 200 cards each (German-Russian, British English-Russian, American English-Russian) and a joke demo file `custom_dict.csv` of 200 cards with deliberately unreal questions and answers (the real exam dictionary is private; use your own file with the same columns). The word counts named below describe the full dictionaries; the `Text_constants_*` columns are missing in the demo, the defaults are used.
> Both sets are written by `obvious_tools/make_dictionaries_v0.py` (in the working project: `031/dictionaries_and_tools/tools/obvious_tools/`; the demo is CC BY 4.0, `--full` writes the private set).
> Do not run Docker or Buildozer for this version: it is a desktop Tkinter program and needs neither.

## Description

**Motivation.** This program was my first attempt to adapt the FlashCards algorithm to a flexible professional learning process for Russian-speaking learners. It is also the first version developed especially to be compiled into a stand-alone application for Windows users (and, in principle, for Apple macOS users; only the Windows files, `Flash_Cards_v.0.8.0.spec` and `build_exe_file.bat`, are included). The build tools are not part of this package: install them with pip or uv in your IDE if needed.

**Flash Cards v.0.8.0** is a **multi-purpose learning program** with **4 different dictionaries** for a flexible and comprehensive learning process supported by language training. The application supports learning German, English and your own professional vocabulary with Russian translations.

### 🎯 Multi-purpose design
The program can be used for various learning purposes:
- **General language education** (German, English)
- **Specialised learning** (you are free to choose law, medicine, technology and so on, and to create your own special dictionary)
- **Exam preparation** (levels B1, B2, C1)
- **Professional development** (business English, technical and legal terminology)

### 📚 4 dictionaries to choose from
- **🇩🇪 German words** (German-Russian), level B1
- **🇬🇧 British English words** (English-Russian), levels B1-C1
- **🇺🇸 American English words** (English-Russian), comprehensive
- **⚖️ Custom dictionary** (German law terms): specialised legal terminology for security service personnel

### ✨ Flexible combinations
All 4 dictionaries are ordinary tables that you can edit or update with everyday office tools, without touching the program. They are selected in the program **independently** and can be used in **any combination** to create personalised learning programs.

### 🚀 Performance and an "intelligent algorithm"
- **O(1) progressive loading:** fast start with intelligent batch loading
- **Dynamic dictionary activation:** switch dictionaries in real time, without a restart
- **Intelligent text wrapping:** German hyphenation with pixel-based width calculation
- **Dynamic content weighting:** complex definitions appear more often
- **Stabilised font sizes:** consistent, readable text
- **A short dependency list:** three packages (see Installation)

The application saves practice statistics and has a modern, modular architecture with better performance and usability.

## Project structure

```
v.0.8.0/
├── Flash_Cards_v.0.8.0.py                      # Main module: program entry point
├── Flash_Cards_v.0.8.0.spec                    # PyInstaller spec (Windows EXE)
├── build_exe_file.bat                          # builds the EXE on Windows
├── modules/                                    # Folder for individual modules
│   ├── gui.py                                  # GUI module: Tkinter window, Canvas, buttons, etc.
│   ├── flashcard_config.py                     # Configuration: all constants and settings
│   ├── flashcard_text_renderer.py              # Text rendering: dynamic font sizes and text wrapping
│   ├── flashcard_dictionary_manager.py         # Dictionary manager: loading and managing dictionaries
│   ├── flashcard_progressive_loader.py         # Progressive loading system for O(1) performance
│   ├── flashcard_card_display.py               # Card display: rendering the front and back of a card
│   ├── flashcard_timer_manager.py              # Timer manager: reaction time measurement
│   ├── flashcard_checkbox_factory.py           # Checkbox factory: DRY checkbox creation
│   ├── statistics.py                           # Statistics module: save, load, calculate
│   ├── data_handler.py                         # Data module: load and save vocabulary data (CSV)
│   ├── card_logic.py                           # Card logic: selection, display, flipping
│   ├── tracing.py                              # Central tracing utility
│   └── __init__.py                             # Makes 'modules' an importable package
├── data/                                       # Folder for data
│   └── achievements.csv                        # Learning statistics for self-control and motivation
├── images/                                     # Folder for images
│   ├── card_front.png                          # Front side of a card
│   ├── card_back.png                           # Back side of a card
│   ├── right.png                               # "I know" button
│   ├── wrong.png                               # "I don't know" button
│   ├── GER-RUS_icon.png                        # Icon for German words
│   ├── ENG-RUS_icon.png                        # Icon for British English words
│   ├── USA-RUS_icon.png                        # Icon for American English words
│   ├── LAW_icon.png                            # Icon for the custom dictionary
│   └── Program_icon.png                        # Program icon
├── help/                                       # Folder for help files
│   └── FlashcardsHilfe_v080.html                    # Help file in HTML format
├── requirements.txt                            # Python dependencies
└── README.md                                   # Project description
```

### Modules
*   **Flash_Cards_v.0.8.0.py**: starts the application and connects the modules
*   **modules/gui.py**: the main GUI module with a modular design
*   **modules/flashcard_config.py**: central configuration of all constants and settings
*   **modules/flashcard_text_renderer.py**: dynamic text rendering with automatic font size adjustment
*   **modules/flashcard_dictionary_manager.py**: dictionary management and loading
*   **modules/flashcard_card_display.py**: card rendering for the front and the back
*   **modules/flashcard_timer_manager.py**: timer management for reaction time measurement
*   **modules/flashcard_checkbox_factory.py**: DRY checkbox creation
*   **modules/statistics.py**: saving and managing learning statistics
*   **modules/data_handler.py**: loading and saving CSV data
*   **modules/card_logic.py**: card logic for weighted selection

### Data
*   **De_Ru.csv**: German vocabulary (German-Russian)
*   **British_en.csv**: British English vocabulary (English-Russian)
*   **American_en.csv**: American English vocabulary (English-Russian)
*   **custom_dict.csv**: custom dictionary (e.g. legal terminology). It supports complex, multi-line content and uses a tab (`\t`) as the delimiter. After any change it must be processed with the script `preprocess_dictionaries.py`.
*   **data/achievements.csv**: learning statistics and progress data

### Images
*   **images/card_front.png**, **images/card_back.png**: front and back of a card
*   **images/right.png**, **images/wrong.png**: the "I know" and "I don't know" buttons
*   **images/GER-RUS_icon.png**, **ENG-RUS_icon.png**, **USA-RUS_icon.png**: icons for German, British and American words
*   **images/LAW_icon.png**: icon for the custom dictionary
*   **images/Program_icon.png**: program icon

### Help files
*   **help/FlashcardsHilfe_v080.html**: help file in HTML format (German, Russian, English)

## Installation

1. **Install Python 3.12+** (recommended)
2. **Create a virtual environment**:
   ```bash
   python3 -m venv .venv
   source .venv/bin/activate  # Linux/Mac
   # or
   .venv\Scripts\activate     # Windows
   ```
3. **Install the dependencies**:
   ```bash
   pip install -r requirements.txt   # or with uv: uv pip install -r requirements.txt
   ```

   `requirements.txt`: pandas, pyphen (German hyphenation), icecream (tracing). The libraries for the network (requests, beautifulsoup4, deep-translator) are gone: the program works fully offline (the former online translation module lives in the private tools). Tkinter comes with Python (Linux: `python3-tk`).

## Usage

1. **Pre-process the custom dictionary (if you changed it)**:
   After any change of `custom_dict.csv` run the pre-processing script. It analyses the text and calculates the best way to display it.
   ```bash
   python ../../obvious_tools/preprocess_dictionaries.py
   ```
   (In the working project the script lives in `031/dictionaries_and_tools/tools/obvious_tools/`.)

2. **Start the application**:
   ```bash
   python Flash_Cards_v.0.8.0.py
   ```

3. **Select dictionaries**: use the checkboxes to combine different dictionaries:
   - 🇩🇪 **Deutsch** (German words)
   - 🇬🇧 **British** (British English words)
   - 🇺🇸 **American** (American English words)
   - ⚖️ **custom dict** (custom dictionary)

4. **Learn**: use the "I know" and "I don't know" buttons to mark your progress.

5. **Statistics**: your learning statistics are saved automatically.

## Performance improvements

### 🚀 O(1) progressive loading
- **Fast start:** only 1,000 entries are loaded at first, not the whole dictionary
- **Background loading:** a new batch of 1,000 entries every 180 seconds, up to 10,000 entries per dictionary in memory, so learning is never interrupted
- **Memory efficient:** only active dictionaries use memory
- **Dynamic activation:** switch dictionaries without a restart

### 🧠 Intelligent content weighting
- **Complex definitions:** the longer or more structured the answer, the higher the weight of its card (up to about six times the basic weight)
- **Content analysis:** length, number of words, enumerations and paragraph signs, and typical legal terms are detected automatically
- **Balanced learning:** important concepts get more exposure
- **Dynamic application:** the weights are calculated while the dictionary is loaded

### 📝 Advanced text rendering
- **German hyphenation:** proper word breaking with the Pyphen library
- **Pixel-based wrapping:** consistent line lengths regardless of word length
- **Stabilised fonts:** consistent, readable text
- **Multi-line alignment:** proper vertical spacing for complex definitions

## New features in v.0.8.0

### ✅ Advanced custom dictionary support
- **Complex text:** full support for multi-line paragraphs, lists and complex structures in `custom_dict.csv`, so detailed content such as legal texts or technical definitions is possible.
- **New CSV format:** `custom_dict.csv` uses a tab (`\t`) as the delimiter, to handle complex text with commas and semicolons reliably.

### ✅ Pre-processing for performance
- **`preprocess_dictionaries.py`:** a tool that analyses `custom_dict.csv` and pre-calculates the optimal font size and layout of every card.
- **Faster at run time:** with the rendering parameters calculated in advance, the application avoids expensive on-the-fly calculations and runs smoother and faster.

### ✅ Progressive loading system
- **`flashcard_progressive_loader.py`:** a new module with a progressive loading system.
- **O(1) start-up time:** the application starts at once, regardless of the size of the dictionaries.
- **Dynamic content discovery:** the loader finds and loads new content in the background, so the learning stays varied and seamless.
- **Memory efficiency:** only active dictionaries use memory; the loader works in batches of entries.

### ✅ Enhanced tracing
- **`tracing.py`:** a central tracing utility for debugging and monitoring the behaviour of the application.
- **Conditional tracing:** it can be switched on or off with an environment variable, so there are detailed insights without cluttering the output in normal use.

## Features from the v.0.6.x line

### ✅ Modular architecture
- **DRY and SOLID principles** implemented
- **Functional file names** instead of generic ones
- **Central configuration** of all constants
- **Modular components** for better maintainability

### ✅ Extended dictionary support
- **4 dictionaries** to choose from (German, British, American, custom)
- **Independent checkbox selection:** all combinations are possible
- **Custom dictionary** for special areas (e.g. legal terminology)
- **Dynamic dictionary activation:** real-time switching without a restart

### ✅ Technical improvements
- **Timer management** for reaction time measurement
- **Error handling** and stability
- **A short dependency list** (three packages, including Pyphen)
- **A virtual environment** for an isolated installation
- **Progressive loading** with background threading

## Origin of the word lists

The first research and experiments of this project ran locally with the word lists of Matthias Buchmeier, the Oxford 5000 list and the American National Corpus (ANC). Those materials were removed and replaced by open sources: Leipzig Corpora Collection (CC BY 4.0), Google Books Ngram (CC BY 3.0) and Tatoeba (CC BY 2.0 FR). The German demo (`De_Ru.csv`, 200 words: 36 per level A1–C1 and 20 abbreviations) is a hand-written list with checked translations (CC BY 4.0). The demo dictionaries are built only from the open sources; the original materials are not part of this repository.

## License

This project is licensed under the [MIT License](https://opensource.org/licenses/MIT).
