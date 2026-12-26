# modules/pot_utils.py
"""
Utility module containing helper functions and reusable UI components.
"""

import os
import sys
import tkinter as tk
import datetime

# Define LOG_FILE locally for ic output
_IC_LOG_FILE = "fullscreen_debug.log"


def _ic_local_write_log(message):
    """Local logging function for icecream to use."""
    timestamp = datetime.datetime.now().strftime("%Y-%m-%d %H:%M:%S.%f")[:-3]
    with open(_IC_LOG_FILE, "a") as f:
        f.write(f"[{timestamp}] ic | {message}\n")


def resource_path(relative_path):
    """Get the absolute path to the resource, works for dev and for PyInstaller"""
    try:
        # PyInstaller creates a temp folder and stores the path in _MEIPASS
        base_path = sys._MEIPASS
    except Exception:
        base_path = os.path.abspath(os.path.join(os.path.dirname(__file__), '..'))

    return os.path.join(base_path, relative_path)


DATA_FOLDERS = ("dictionaries", "tests")  # live outside the code, in <set>/v.1 (031/.env), not in the code


def data_sets():
    """Full set (<FLASHCARDS_DATA or 031/dictionaries_and_tools/dictionaries>, private) first, then the public demo set
    (<FLASHCARDS_DEMO or 031/demo_dictionaries>); each file is taken from the first set that has it."""
    root = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "..", "..")
    sets = (os.environ.get("FLASHCARDS_DATA"), os.path.join(root, "dictionaries_and_tools", "dictionaries"),
            os.environ.get("FLASHCARDS_DEMO"), os.path.join(root, "demo_dictionaries"))
    return [os.path.abspath(os.path.join(s, "v.1")) for s in sets if s]


def external_path(relative_path):
    """Get path for external folders (data, help) next to EXE; dictionaries and tests come from the full or the demo set."""
    if relative_path.split("/")[0] in DATA_FOLDERS:
        paths = [os.path.join(s, relative_path) for s in data_sets()]
        return next((p for p in paths if os.path.exists(p)), paths[-1])
    if getattr(sys, 'frozen', False):
        base_path = os.path.dirname(sys.executable)
    else:
        base_path = os.path.abspath(os.path.join(os.path.dirname(__file__), '..'))
    return os.path.join(base_path, relative_path)


def process_text_for_display(text: str) -> str:
    """Replaces literal '\n' with actual newline characters and tabs with spaces."""
    if not isinstance(text, str):
        return ""
    # Replace literal '\n' (two backslashes and 'n') with actual newline '\n'
    processed_text = text.replace('\\n', '\n')
    # Replace tabs with spaces for consistent display
    processed_text = processed_text.replace('\t', '    ')
    return processed_text


def create_tab_button(parent, text, command, ui_config, padx=6, pady=2):
    """Factory method for creating consistent tab buttons."""
    return tk.Button(
        parent,
        text=text,
        command=command,
        padx=padx,
        pady=pady,
        font=ui_config.TAB_BUTTON_FONT
    )


def create_tab_header(parent, title, bg_color, relief, ui_config):
    """Create a tab header frame with title."""
    header = tk.Frame(parent, bg=bg_color, relief=relief, borderwidth=2)
    header.pack(side=tk.LEFT, padx=ui_config.TAB_HEADER_PADX)

    title_label = tk.Label(
        header,
        text=title,
        font=(ui_config.FONT_FAMILY, ui_config.BASE_FONT_SIZE, ui_config.FONT_WEIGHT_BOLD),
        bg=bg_color,
        padx=ui_config.TAB_TITLE_PADX,
        pady=ui_config.TAB_TITLE_PADY
    )
    title_label.pack(side=tk.LEFT)

    return header, title_label


def handle_topic_selection_logic(topic, topic_selector):
    """
    Enforces the logic for topic selection in a TopicSelector.
    - If "Alle Gemischt" is selected, deselect all others (except "Bonus Fragen").
    - If another topic is selected, deselect "Alle Gemischt".
    - If no topics are selected, re-select "Alle Gemischt".
    """
    topic_vars = topic_selector.topic_vars
    is_topic_selected = topic_vars[topic].get()

    alle_gemischt_topic = "Alle Gemischt"
    bonus_fragen_topic = "Bonus Fragen"

    if topic == alle_gemischt_topic and is_topic_selected:
        # When "Alle Gemischt" is selected, deselect all other regular topics.
        for t, var in topic_vars.items():
            if t not in [alle_gemischt_topic, bonus_fragen_topic]:
                var.set(False)
    elif topic != alle_gemischt_topic and is_topic_selected:
        # When any other topic is selected, deselect "Alle Gemischt".
        if alle_gemischt_topic in topic_vars:
            topic_vars[alle_gemischt_topic].set(False)

    # Ensure at least one topic (or "Alle Gemischt") is selected.
    regular_topics = [t for t in topic_vars if t not in [alle_gemischt_topic, bonus_fragen_topic]]
    if not any(topic_vars[t].get() for t in regular_topics):
        if alle_gemischt_topic in topic_vars:
            topic_vars[alle_gemischt_topic].set(True)


class Counter:
    """A class to encapsulate the UI and logic for a single statistics counter."""

    def __init__(self, parent_frame, ui_config, display_name: str):
        """
        Initializes a new Counter instance.

        Args:
            parent_frame (tk.Frame): The parent frame to pack this counter into.
            ui_config (UIConfig): The UI configuration object.
            display_name (str): The name to display for this counter (e.g., "Text Test").
        """
        self.ui_config = ui_config
        self.frame = tk.Frame(parent_frame, bg=self.ui_config.BACKGROUND_COLOR)

        type_label = tk.Label(
            self.frame,
            text=f"{display_name}:",
            font=self.ui_config.STATS_BAR_FONT,
            bg=self.ui_config.BACKGROUND_COLOR,
            fg=self.ui_config.STATS_BAR_FG_COLOR
        )
        type_label.pack(side=tk.LEFT, padx=(0, 5))

        self.stats_label = tk.Label(
            self.frame,
            font=self.ui_config.STATS_BAR_FONT,
            bg=self.ui_config.BACKGROUND_COLOR,
            fg=self.ui_config.STATS_BAR_FG_COLOR
        )
        self.stats_label.pack(side=tk.LEFT)

        self.reset()  # Initialize with a clean state

    def update_display(self, correct: int = 0, incorrect: int = 0, avg_time: float = 0.0, session_duration: float = 0.0):
        """Updates the text on the statistics label."""
        self.stats_label.config(
            text=self.ui_config.STATS_LABEL_FORMAT.format(
                correct=correct,
                incorrect=incorrect,
                avg_time=avg_time,
                session_duration=session_duration
            )
        )

    def show(self):
        """Shows the counter frame."""
        self.frame.pack(side=tk.LEFT, padx=self.ui_config.STATS_BAR_PADX, pady=self.ui_config.STATS_FRAME_PADY)

    def hide(self):
        """Hides the counter frame."""
        self.frame.pack_forget()

    def reset(self):
        """Resets the counter display to its default, zeroed state."""
        self.update_display(0, 0, 0.0, 0.0)


# ============================================================================
# PERFORMANCE TRACKER UI COMPONENT
# ============================================================================

# FIXED: Lazy import DevConfig to avoid circular dependency
def _get_dev_config():
    """Lazy import of DevConfig to break circular import."""
    from .pot_config import DevConfig
    return DevConfig

# Configure icecream for this module (lazy evaluation)
def _get_ic():
    """Get configured icecream instance based on DevConfig."""
    dev_config = _get_dev_config()
    if dev_config.ENABLE_ICECREAM:
        try:
            from icecream import ic
            return ic
        except ImportError:
            return lambda *args: args[0] if len(args) == 1 else args
    else:
        return lambda *args: args[0] if len(args) == 1 else args

# Create ic as a callable that uses lazy evaluation
class _ICWrapper:
    """Wrapper to delay ic configuration until first use."""
    def __init__(self):
        self._ic = None

    def __call__(self, *args, **kwargs):
        if self._ic is None:
            self._ic = _get_ic()
        return self._ic(*args, **kwargs)

ic = _ICWrapper()


class StatsLineDisplay:
    """
    UI Component for Performance Tracker statistics display.
    Shows current session stats with clock (left) and last session stats with clock (right).
    ONLY UI - no business logic.
    """

    def __init__(self, parent_frame: tk.Frame, ui_config, tracker_logic):
        """
        Initialize the stats display UI component using tk.StringVar for robust updates.
        """
        ic("StatsLineDisplay.__init__ called")
        self.ui_config = ui_config
        self.tracker_logic = tracker_logic
        self.no_data_text = self.ui_config.STATS_NO_DATA_TEXT

        self.frame = tk.Frame(parent_frame, bg=self.ui_config.BACKGROUND_COLOR)

        # --- StringVars for dynamic labels ---
        self.current_datetime_var = tk.StringVar(value="--.--.---- --:--")
        self.current_count_var = tk.StringVar(value="0")
        self.current_correct_var = tk.StringVar(value="0")
        self.current_incorrect_var = tk.StringVar(value="0")
        self.current_duration_var = tk.StringVar(value="0.0s")
        self.last_stats_var = tk.StringVar(value=self.no_data_text)

        # Configure grid
        self.frame.grid_columnconfigure(0, weight=1)
        self.frame.grid_columnconfigure(1, weight=0)
        self.frame.grid_columnconfigure(2, weight=1)
        self.frame.grid_rowconfigure(0, weight=1)

        font = self.ui_config.STATS_BAR_FONT
        fg_color = self.ui_config.STATS_BAR_FG_COLOR
        bg_color = self.ui_config.BACKGROUND_COLOR

        # --- Current Session Stats (Left Side) ---
        current_stats_frame = tk.Frame(self.frame, bg=bg_color)
        current_stats_frame.grid(row=0, column=0, sticky="w", padx=self.ui_config.STATS_BAR_PADX)

        tk.Label(
            current_stats_frame,
            textvariable=self.current_datetime_var,
            font=font, bg=bg_color, fg=fg_color
        ).pack(side=tk.LEFT, padx=(0, 15))

        # Dynamically create labels and link them to StringVars
        stats_labels_config = [
            {"text": self.ui_config.STATS_LABEL_COUNT, "var": self.current_count_var},
            {"text": self.ui_config.STATS_LABEL_CORRECT, "var": self.current_correct_var},
            {"text": self.ui_config.STATS_LABEL_INCORRECT, "var": self.current_incorrect_var},
            {"text": self.ui_config.STATS_LABEL_DURATION, "var": self.current_duration_var},
        ]

        for config in stats_labels_config:
            tk.Label(
                current_stats_frame, text=config["text"],
                font=font, bg=bg_color, fg=fg_color
            ).pack(side=tk.LEFT)
            tk.Label(
                current_stats_frame, textvariable=config["var"],
                font=font, bg=bg_color, fg=fg_color
            ).pack(side=tk.LEFT, padx=(0, 10))

        # --- Last Session Stats (Right Side) ---
        tk.Label(
            self.frame,
            textvariable=self.last_stats_var,
            font=font, bg=bg_color, fg=fg_color
        ).grid(row=0, column=2, sticky="e", padx=self.ui_config.STATS_BAR_PADX)

        ic("StatsLineDisplay created successfully using StringVars")

    def update_current_stats(self, count: int = 0, correct: int = 0,
                             incorrect: int = 0, session_duration: float = 0.0):
        """
        Updates the current session statistics by setting the StringVars.
        """
        ic(f"Updating current stats: count={count}, correct={correct}, incorrect={incorrect}, duration={session_duration:.1f}s")
        current_datetime = datetime.datetime.now().strftime("%d.%m.%Y %H:%M")
        self.current_datetime_var.set(current_datetime)
        self.current_count_var.set(str(count))
        self.current_correct_var.set(str(correct))
        self.current_incorrect_var.set(str(incorrect))
        self.current_duration_var.set(f"{session_duration:.1f}s")

    def update_last_stats(self, stats: dict):
        """
        Updates the last session statistics by setting the StringVar.
        """
        ic(f"update_last_stats called with: {stats}")
        formatted_text = self.tracker_logic.format_last_session_text(stats, self.no_data_text)
        self.last_stats_var.set(formatted_text)

    def reset(self):
        """Resets all statistics StringVars to their default state."""
        ic("Resetting stats display")
        self.current_datetime_var.set("--.--.---- --:--")
        self.current_count_var.set("0")
        self.current_correct_var.set("0")
        self.current_incorrect_var.set("0")
        self.current_duration_var.set("0.0s")
        self.last_stats_var.set(self.no_data_text)


# --- Fallback ic configuration (for backwards compatibility) ---
def _dummy_ic_func(*args, **kwargs):
    return None

# For modules that import ic directly (backwards compatibility)
try:
    from icecream import ic as _original_ic
except ImportError:
    _original_ic = _dummy_ic_func