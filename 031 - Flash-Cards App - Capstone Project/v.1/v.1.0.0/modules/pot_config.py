# modules/pot_config.py
"""
Central configuration module for the Training Application.
Contains all configuration classes and constants for modular architecture.
"""


import glob
import os

from .pot_utils import external_path

# Module-level constants for column identifiers
PART_OF_SPEECH_DE_KEY = "Part of Speech (DE)"
PART_OF_SPEECH_TR_KEY = "Part of Speech (TR)"

class UIConfig:
    """Configuration class for user interface settings."""

    # Canvas dimensions
    CANVAS_WIDTH = 800
    CANVAS_HEIGHT = 500
    CARD_CENTER_X = 400
    CARD_CENTER_Y = 250

    # Text and font settings
    MAX_TEXT_WIDTH = 700
    BASE_FONT_SIZE = 14

    # Font sizes
    QUESTION_FONT_SIZE = 14
    QUESTION_FONT_WEIGHT = "normal"
    ANSWER_FONT_SIZE = 12
    CHECKBOX_FONT_SIZE = 12
    PROPERTY_FONT_SIZE = 10
    LINE_HEIGHT_OFFSET = 20

    # Position settings
    TITLE_Y = 80
    SUBTITLE_Y = 120

    # Colors
    TEXT_FRAME_BACK = "#f0f8ff"
    TEXT_FRAME_FRONT = "#e6f3ff"

    CORRECT_COLOR = "#90EE90"
    INCORRECT_COLOR = "#FF0000" # Changed from #FFB6C1 to a more distinct red
    BACKGROUND_COLOR = "#f0f8ff"
    FRONTSIDE_COLOR = "#e6f3ff"
    BACKSIDE_COLOR = "#f0f8ff"
    HELP_LINK_COLOR = "#0066CC"
    HELP_HOVER_COLOR = "#004499"
    TOPICS_FRAME_BG = "#ffffff"

    # Fonts
    FONT_FAMILY = "Arial"
    FONT_WEIGHT_BOLD = "bold"
    FONT_WEIGHT_NORMAL = "normal"
    TAB_BUTTON_FONT = ("Arial", 10)
    TAB_TITLE_FONT = ("Arial", 12)
    TAB_TITLE_FONT_WEIGHT_ACTIVE = "bold"
    TAB_TITLE_FONT_WEIGHT_INACTIVE = "normal"
    SESSION_COMPLETE_FONT = ("Arial", 16, "bold")

    # Text constants
    BONUS_QUESTIONS_TEXT = "Bonus Fragen"
    SESSION_COMPLETE_TEXT = "Session Complete!"

    # Layout constants
    WINDOW_PADX = 10
    WINDOW_PADY = 10
    CHECKBOX_PADX = 10
    BUTTON_PADX = 5
    QUESTION_ANSWER_VERTICAL_PADDING = 20
    LEFT_ALIGN_X = 10

    # Timer settings
    TIMER_START_VALUE = 0.0
    TIMER_INCREMENT = 0.1
    TIMER_UPDATE_INTERVAL = 100
    TIMER_DISPLAY_FORMAT = "{:.1f}s"
    TIMER_DEFAULT_DISPLAY = "0.0s"

    # Window settings
    WINDOW_TITLE = "Training Application"
    NO_DATA_MESSAGE = "No data available for training."

    # Exam Prep specific settings
    WINDOW_GEOMETRY = "1366x769" # Corrected from "725x1450" to 1.5 times bigger in area with 16:9 landscape ratio.
    WINDOW_TITLE_EXAM_PREP = 'Point of Tests'
    ACTIVE_TAB_COLOR = "#ddeeff"
    INACTIVE_TAB_COLOR = "#f0f8ff"

    # Tab titles
    TESTS_TAB_TEXT_TITLE = "Schriftlicher Test"
    TESTS_TAB_ORAL_TITLE = "Mündliche Tests"
    BASIC_DICT_TAB_TITLE = "Basic Wörterbuch"
    DEIN_DICT_TAB_TITLE = "Dein Wörterbuch"
    FLASHCARDS_TAB_TITLE = "FlashCards"

    # Oral Tests Tab
    ORAL_SHOW_ANSWER_BUTTON_TEXT = "Antwort"
    ORAL_FRAME_PADY = 20
    ORAL_FRAME_PADX = 20
    ORAL_QUESTION_FONT = ("Arial", 16, "bold")
    ORAL_ANSWER_PADY = 20
    ORAL_ANSWER_FONT = ("Arial", 14)
    ORAL_ANSWER_RELIEF = "ridge"
    ORAL_ANSWER_BORDERWIDTH = 2

    TOPICS_FRAME_TITLE = "Fach-Themen:"
    BACK_BUTTON_TEXT = "Zurück"
    OK_BUTTON_TEXT = "OK"
    NEXT_BUTTON_TEXT = "Vorwärts"
    CANCEL_BUTTON_TEXT = "Abbrechen"
    SAVE_BUTTON_TEXT = "Speichern"
    FLIP_BUTTON_TEXT = ""
    KNOW_BUTTON_TEXT = "Bekannt"
    DONT_KNOW_BUTTON_TEXT = "Unbekannt"

    # Layout padding and sizing
    TAB_HEADER_PADX = 2
    TAB_HEADER_HEIGHT = 80
    TAB_HEADER_PADY = (0, 10)
    TAB_BUTTON_PADX = 5
    TAB_BUTTON_PADY = 2
    TAB_TITLE_PADX = 10
    TAB_TITLE_PADY = 5
    TAB_BUTTON_FRAME_PADX = (5, 5)
    CONTENT_CONTAINER_BORDERWIDTH = 2
    TOPICS_FRAME_PADX = 10
    TOPICS_FRAME_PADY = 10
    QA_FRAME_PADX = 10
    QA_FRAME_PADY = 10
    BONUS_CB_PADX = (20, 0)

    TREE_FRAME_PADX = 10
    TREE_FRAME_PADY = 10

    # TreeView configuration
    USER_DICT_TREE_COLUMNS = ("German", PART_OF_SPEECH_DE_KEY, "Translation", PART_OF_SPEECH_TR_KEY)
    USER_DICT_TREE_COLUMN_WIDTHS = {
        "#0": 50,
        "German": 200,
        PART_OF_SPEECH_DE_KEY: 120,
        "Translation": 200,
        PART_OF_SPEECH_TR_KEY: 120
    }
    USER_DICT_TREE_COLUMN_ANCHORS = {
        "#0": "w",
        "German": "w",
        PART_OF_SPEECH_DE_KEY: "w",
        "Translation": "w",
        PART_OF_SPEECH_TR_KEY: "w"
    }
    USER_DICT_TREE_HEADINGS = {
        "#0": "",
        "German": "German",
        PART_OF_SPEECH_DE_KEY: "Wortart (DE)",
        "Translation": "Translation",
        PART_OF_SPEECH_TR_KEY: "Wortart (TR)"
    }

    # Messages
    SAVE_SUCCESS_MSG = "Daten sind gespeichert {{}}"
    SAVE_CANCEL_MSG = "Änderungen verworfen."

    # Error Display
    ERROR_FONT = ("Arial", 12)
    ERROR_COLOR = "red"
    ERROR_TEXT_INVALID_RENDER = "Invalid Render Constants"

    # Session settings
    SESSION_QUESTION_COUNT = 20
    SESSION_LOW_RATED_COUNT = 10
    SESSION_FILTER_THRESHOLD = 50

    # Tkinter constants
    RELIEF_RAISED = "raised"
    RELIEF_FLAT = "flat"
    RELIEF_SUNKEN = "sunken"
    SIDE_LEFT = "left"
    SIDE_RIGHT = "right"
    FILL_BOTH = "both"
    FILL_X = "x"
    FILL_Y = "y"
    EXPAND_TRUE = True
    ANCHOR_W = "w"
    STRETCH_NO = False
    ORIENT_VERTICAL = "vertical"

    # Collapsible Topics Panel Configuration
    TOPICS_PANEL_DEFAULT_EXPANDED = False
    TOPICS_SECTION_LABEL = "Topics:"
    TOPICS_SELECTED_COUNT_TEXT = "Topics ausgewählt"
    TOPICS_SUMMARY_NO_SELECTION = "Keine Auswahl"
    COLLAPSE_ARROW_COLLAPSED = "▶"
    COLLAPSE_ARROW_EXPANDED = "▼"
    TOPICS_TOGGLE_COLOR = "#0066CC"
    TOPICS_SUMMARY_COLOR_DEFAULT = "#0066CC"
    TOPICS_SUMMARY_COLOR_MULTIPLE = "#009900"
    TOPICS_SUMMARY_COLOR_NONE = "#CC0000"
    TOPICS_TOGGLE_FONT_SIZE = 12
    BONUS_QUESTIONS_COLOR = "#FF6600"

    # Topics Button
    TOPICS_BUTTON_TEXT = "Themen auswählen"
    TOPICS_BUTTON_RELIEF = "raised"

    # Performance Tracker Configuration
    STATS_NO_DATA_TEXT = "Letzte Sitzung: Keine Daten"
    STATS_TRACKER_UPDATE_INTERVAL = 100  # milliseconds (was TIMER_UPDATE_INTERVAL)

    # Stats display format
    STATS_CURRENT_COUNT_FORMAT = "{count}"
    STATS_CURRENT_CORRECT_FORMAT = "{correct}"
    STATS_CURRENT_INCORRECT_FORMAT = "{incorrect}"
    STATS_CURRENT_DURATION_FORMAT = "{duration:.1f}s"

    # Stats text labels
    STATS_LABEL_COUNT = "Anzahl:"
    STATS_LABEL_CORRECT = "Richtig:"
    STATS_LABEL_INCORRECT = "Falsch:"
    STATS_LABEL_DURATION = "Dauer:"

    # Last session display format
    STATS_LAST_SESSION_FORMAT = "Letzte Sitzung: {datetime} | Anzahl: {total} | Richtig: {correct}/{incorrect} | Dauer: {duration:.1f}s"
    STATS_DATETIME_UNKNOWN = "Unbekannt"

    # Stats Bar
    STATS_FRAME_PADX = 10
    STATS_FRAME_PADY = 5
    STATS_LABEL_FORMAT = "Korrekt: {correct} | Falsch: {incorrect} | Mittlere Zeit: {avg_time:.1f}s | Dauer: {session_duration:.1f}s"
    STATS_BAR_DEFAULT_TEXT = "Korrekt: 0 | Falsch: 0 | Mittlere Zeit: 0.0s | Dauer: 0.0s"
    STATS_BAR_FONT = ("Arial", 10)
    STATS_BAR_FG_COLOR = "#333333"
    STATS_BAR_PADX = 10

    # Stats Bar dimensions
    STATS_BAR_HEIGHT = 30
    STATS_BAR_WIDTH = 500

    # Tab Headers Width (missing from current config, required by pot_gui.py)
    TAB_HEADERS_WIDTH = 800 # Placeholder value, adjust if specific value is desired

    # Welcome screen
    WELCOME_TITLE = "Willkommen in 'Point of Tests'!"
    WELCOME_TITLE_FONT = ("Arial", 20, "bold")
    WELCOME_TITLE_FG_COLOR = "#0066CC"
    WELCOME_TITLE_PADY = 30
    WELCOME_MESSAGE_FONT = ("Arial", 12)
    WELCOME_MESSAGE_PADY = 20
    WELCOME_MESSAGE_PADX = (20, 20)
    WELCOME_MESSAGE_MAIN = """Wähle dir ein aus der interaktiven Lern-Werkzeugen für Sachkundeprüfung nach §34a GwO:

• Schriftliche Tests – Multiple-Choice-Fragen zu verschiedenen Themen
• Mündliche Tests – Übung für mündliche Prüfungen mit einzelnen Fragen
        Verwende die Themenauswahl, um Fragen nach Kategorien zu filtern.
        'Bonus Fragen' können in jeder Kategorie sein. 
        'Alle gemischt' wird gemischte Fragen aus allen Kategorien anzeigen.
        Rechts oben ist den Zähler mit gesehen Fragen, richtigen / falschen Antworten und Übungsdauer zu sehen.
• Grundwortschatz – Vorgegebenes-Tabelle Grundwortschatz lesen und lernen
• Dein Wörterbuch – Dein persönliches Wörterbuch erstellen, bearbeiten und ergänzen
• FlashCards – Klassisches Lernkartentraining für deutsche Fachbegriffe aus Grundwortschatz und deinem persönlichem Wörterbuch

Empfohlen ist für Anwendung das Fenster maximal zu vergrößern oder F11/esc für Vollbildschirm-Modus zu nutzen."""
    WELCOME_MESSAGE_CLOSING = "Viel Erfolg bei der Vorbereitung!"


class TreeViewConfig:
    """Configuration class for TreeView events and bindings."""

    DOUBLE_CLICK_EVENT = "<Double-1>"
    COPY_EVENT = "<Control-c>"
    PASTE_EVENT = "<Control-v>"
    RETURN_EVENT = "<Return>"
    FOCUS_OUT_EVENT = "<FocusOut>"


class CSVConfig:
    """Configuration class for CSV handling."""

    SEPARATOR = '\t'
    EXPORT_INDEX = False



def load_dynamic_dictionaries(base_dictionaries: dict) -> dict:
    """
    Scans the dictionaries directory for user-defined dictionary files
    (words_pairs_*.tsv) and adds them to the base dictionary config.
    """
    updated_dictionaries = base_dictionaries.copy()
    dictionary_path = external_path("dictionaries")
    
    for file_path in glob.glob(os.path.join(dictionary_path, "words_pairs_*_*.tsv")):
        file_name = os.path.basename(file_path)
        # Create a unique key, e.g., 'de_ru' from 'words_pairs_de_ru.tsv'
        dict_key = file_name.replace("words_pairs_", "").replace(".tsv", "")
        display_name = f"Dein Wörterbuch ({dict_key})"
        
        updated_dictionaries[dict_key] = {
            "file": file_path,
            "source": dict_key,
            "delimiter": "\t",
            "default_checked": False,
            "display_name": display_name,
            "type": "simple"
        }
    return updated_dictionaries


class DictionaryConfig:
    """Configuration class for dictionary-related settings."""

    DICTIONARY_SEPARATOR = "\t"

    # Directory paths
    DATA_DIR = "data"

    # Column names for user dictionary (MOVED FROM UIConfig - CORRECT LOCATION)
    USER_DICT_GERMAN_COL = "German"
    USER_DICT_TRANSLATION_COL = "Translation"
    PART_OF_SPEECH_DE_COLUMN = PART_OF_SPEECH_DE_KEY
    PART_OF_SPEECH_TR_COLUMN = PART_OF_SPEECH_TR_KEY

    # Translation dictionary mapping
    TRANSLATION = {
        "de": "German",
        "ru": "Russian",
        "en": "English"
    }

    # Static dictionary configurations
    _BASE_DICTIONARIES = {
        "basic_dict": {
            "file": external_path("dictionaries/default_dictionary.tsv"),
            "source": "basic_dict",
            "delimiter": "\t",
            "default_checked": False,
            "display_name": "Basic Dictionary",
            "type": "simple"
        },
        "text_tests": {
            "file": external_path("tests/text_tests.tsv"),
            "source": "text_tests",
            "delimiter": "\t",
            "default_checked": True,
            "display_name": "Test Text Questions",
            "type": "training"
        },
        "oral_tests": {
            "file": external_path("tests/oral_tests.tsv"),
            "source": "oral_tests",
            "delimiter": "\t",
            "default_checked": True,
            "display_name": "Test Oral Questions",
            "type": "training"
        }
    }
    
    # Dynamically load user dictionaries at class definition time
    DICTIONARIES = load_dynamic_dictionaries(_BASE_DICTIONARIES)

    # Image and help paths
    ICONS_DIR = "images"
    HELP_DIR = external_path("help")
    HELP_FILE = "PointOfTests_Hilfe.html"

    # Program icon
    PROGRAM_ICON = "PoT_icon.png"

    # Column names for dictionaries
    WEIGHT_COLUMN = "weight"
    WORD_1_COLUMN = "word_1"
    PART_1_COLUMN = "part_1"
    WORD_2_COLUMN = "word_2"
    PART_2_COLUMN = "part_2"
    SOURCE_COLUMN = "source"

    # Column names for test data
    QUESTION_COLUMN = "question"
    TOPIC_1_COLUMN = "topic_1"
    ANSWER_1_COLUMN = "answer_1"
    ANSWER_2_COLUMN = "answer_2"
    ANSWER_3_COLUMN = "answer_3"
    ANSWER_4_COLUMN = "answer_4"
    ANSWER_5_COLUMN = "answer_5"
    ANSWER_6_COLUMN = "answer_6"
    ANSWER_7_COLUMN = "answer_7"
    CORRECT_ANSWERS_COLUMN = "correct_answers"
    BONUS_COLUMN = "bonus"

    # Default values
    DEFAULT_WEIGHT = 1.0

    # Topic Configuration
    TOPIC_ALL_MIXED = "Alle Gemischt"
    TOPICS = [
        TOPIC_ALL_MIXED,
        "BS", "BGB", "DSGVO", "EH", "GWO", "GGB", "JMR",
        "RöSuO", "StGB&StPO", "StGB", "UmM", "WaffG", "UVV"
    ]
    TOPIC_COLUMNS = 7
    TOPIC_DEFAULT_SELECTION = TOPIC_ALL_MIXED


class TextRenderConfig:
    """Configuration class for text rendering and processing."""

    NEW_LINE_SYMBOL = "\\n"
    NON_BREAKABLE_SPACE_SYMBOL = "\\u00A0"

    FONT_SIZE_MULTIPLIERS = {
        "question": 1.0,
        "answer": 1.0,
        "property": 0.8,
        "title": 1.4,
        "subtitle": 1.1
    }

    MAX_LINES_FRONT = 8
    MAX_LINES_BACK = 12
    MIN_WORDS_FOR_WRAPPING = 3
    MAX_PIXEL_WIDTH = 650
    HYPHENATION_ENABLED = True
    FALLBACK_TO_WORD_COUNT = False

    GERMAN_INDICATORS = [
        "der", "die", "das", "und", "oder", "aber", "mit", "von", "zu", "in", "an", "auf", "für", "durch", "über",
        "unter", "zwischen", "während", "wegen", "trotz", "statt", "ohne", "gegen", "um", "nach", "vor", "bei", "seit"
    ]

    ENGLISH_INDICATORS = [
        "the", "and", "or", "but", "with", "from", "to", "in", "on", "at", "for", "by", "through", "over",
        "under", "between", "during", "because", "despite", "instead", "without", "against", "around", "after", "before", "since"
    ]


class DisplayConfig:
    """Configuration class for display layout and positioning."""

    HELP_LABELS = {
        "title": "Flash Cards Training Help",
        "content": "Use the checkboxes to select dictionaries and start learning!"
    }

    DICTIONARY_ROW = 0
    CANVAS_ROW = 1
    STATS_ROW = 2
    HELP_COLUMN = 2


class APIConfig:
    """Configuration class for API integration."""

    API_WORDS = {
        "count": 1000,
        "format": "json"
    }

    DEFAULT_SOURCE_LANGUAGE = "de"
    DEFAULT_TARGET_LANGUAGE = "ru"
    WORD_COUNT = 1000
    WORD_PAIRS_FILENAME = "words_pairs_de_ru.tsv"
    DAEMON_THREAD = True


class ProgressiveLoadingConfig:
    """Configuration class for progressive loading system."""



    BATCH_SIZE = 100
    LOADING_INTERVAL = 2.0
    MAX_LOADED_ENTRIES = 1000
    ENABLE_PROGRESSIVE_LOADING = False
    BACKGROUND_LOADING = True
    CACHE_LOADED_RANGES = True


class StatisticsConfig:
    """Configuration class for statistics and achievements."""

    ACHIEVEMENTS_FILE = external_path("results/achievements.tsv")
    REACTION_TIME_COLUMN = "Durchschnittliche Reaktionszeit"

    # Session types for tracking independent statistics
    SESSION_TYPE_TEXT = "text_test"
    SESSION_TYPE_ORAL = "oral_test"
    SESSION_TYPE_FLASHCARD = "flashcard"

    STATS_COLUMNS = [
        "Datum", "Zeit", "SessionType", "Uebungsdauer", "Richtig", "Falsch",
        "Durchschnittliche Reaktionszeit", "Antworten"
    ]


class DevConfig:
    """Configuration class for development settings."""
    ENABLE_ICECREAM = False
    ENABLE_RUFF = True