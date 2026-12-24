# side_programs/preprocess_dictionaries.py
"""
This utility script analyzes dictionary CSV files for the Flashcard App.
It calculates the optimal rendering parameters (font size, characters per line, and number of lines)
for the front (Word_1) and back (Word_2) of each card to ensure the text fits perfectly
within the predefined UI frames. It then saves these parameters into new columns
in the CSV, so the main application doesn't have to perform these expensive calculations at runtime.
"""

import pandas as pd
import tkinter as tk
from tkinter import font, filedialog, messagebox
import os
import sys
import re

# Try to import pyphen for proper German hyphenation
try:
    import pyphen
    PYPHEN_AVAILABLE = True
except ImportError:
    PYPHEN_AVAILABLE = False
    print("Warning: pyphen not installed. German hyphenation will use fallback method.")
    print("Install with: pip install pyphen")

# Add parent directory to path
sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), "common"))  # -I drops the script dir
from data_paths import ROOT  # noqa: E402

APP_ROOT = str(ROOT / 'v.0' / 'v.0.8.0')  # the app whose dictionaries are processed
sys.path.append(APP_ROOT)

from modules.flashcard_config import UIConfig, TextRenderConfig, DictionaryConfig

# --- Module-Level Path Configuration ---
SCRIPT_DIR = os.path.dirname(os.path.abspath(__file__))
PROJECT_ROOT = APP_ROOT
DEFAULT_DATA_DIR = os.path.join(PROJECT_ROOT, DictionaryConfig.DATA_DIR)

# --- Configuration Constants ---
FRAME_FRONT = UIConfig.TEXT_FRAME_FRONT
FRAME_BACK = UIConfig.TEXT_FRAME_BACK
FONT_FAMILY = UIConfig.FONT_FAMILY
FONT_WEIGHT = UIConfig.FONT_WEIGHT_BOLD
BASE_FONT_SIZE = UIConfig.BASE_FONT_SIZE
LINE_HEIGHT_OFFSET = UIConfig.LINE_HEIGHT_OFFSET
FRONT_RENDER_COL = 'Text_constants_front'
BACK_RENDER_COL = 'Text_constants_back'

# Initialize hyphenation dictionaries
if PYPHEN_AVAILABLE:
    HYPHEN_DE = pyphen.Pyphen(lang='de_DE')
    HYPHEN_EN = pyphen.Pyphen(lang='en_US')
else:
    HYPHEN_DE = None
    HYPHEN_EN = None


def clean_text(text):
    """Removes non-printable characters from a string, preserving essential whitespace."""
    if not isinstance(text, str):
        return text
    return re.sub(r'[\x00-\x08\x0b\x0c\x0e-\x1f\x7f-\x9f]', '', text)


def _is_german_text(text):
    """Detect if text is likely German based on character patterns."""
    if not isinstance(text, str):
        return False
    text_lower = text.lower()

    german_score = sum(1 for indicator in TextRenderConfig.GERMAN_INDICATORS
                       if indicator in text_lower)
    english_score = sum(1 for indicator in TextRenderConfig.ENGLISH_INDICATORS
                        if indicator in text_lower)

    return german_score > english_score


def _split_word_with_pyphen(word, max_width, font_obj, hyphenator):
    """Split a word using pyphen library for proper hyphenation."""
    if not hyphenator:
        return [word]

    pairs = hyphenator.iterate(word)
    result = []
    current_part = ""

    for left, right in pairs:
        test_part = left + "-"
        if font_obj.measure(test_part) <= max_width:
            current_part = left
        else:
            if current_part:
                result.append(current_part + "-")
                current_part = ""
            break

    if current_part:
        result.append(current_part + "-")
        remaining = word[len(current_part):]
        if remaining:
            result.extend(_split_word_with_pyphen(remaining, max_width, font_obj, hyphenator))
    else:
        result.append(word)

    return result if len(result) > 1 else [word]


def _can_break_at_position(word, i, vowels):
    """Check if we can break a German word at position i."""
    if i >= len(word) - 2:
        return False

    consonant_vowel = word[i] not in vowels and word[i+1] in vowels
    double_consonant = word[i] == word[i+1] and word[i] not in vowels

    return consonant_vowel or double_consonant


def _add_hyphenated_part(result, current_part, remaining_char, max_width, font_obj):
    """Add a hyphenated part to result if it exceeds max width."""
    if len(current_part) <= 1:
        return current_part

    test_with_hyphen = current_part + "-"
    if font_obj.measure(test_with_hyphen) > max_width:
        result.append(current_part[:-1] + "-")
        return remaining_char
    return current_part


def _split_german_word(word, max_width, font_obj):
    """Split a German word according to German hyphenation rules."""
    if font_obj.measure(word) <= max_width:
        return [word]

    if PYPHEN_AVAILABLE and HYPHEN_DE:
        return _split_word_with_pyphen(word, max_width, font_obj, HYPHEN_DE)

    vowels = 'aeiouäöüAEIOUÄÖÜ'
    result = []
    current_part = ""

    for i, char in enumerate(word):
        current_part += char
        if _can_break_at_position(word, i, vowels):
            current_part = _add_hyphenated_part(result, current_part, char, max_width, font_obj)

    if current_part:
        result.append(current_part)

    return result if len(result) > 1 else [word]


def _handle_long_word(word, wrap_width, font_obj, is_german):
    """Handle words longer than wrap_width, splitting them according to language rules."""
    if is_german:
        return _split_german_word(word, wrap_width, font_obj)
    else:
        avg_char_width = font_obj.measure('m') or 1
        chars_per_line = max(1, int(wrap_width / avg_char_width))
        result = []
        for i in range(0, len(word), chars_per_line):
            result.append(word[i:i + chars_per_line])
        return result


def _handle_word_starting_with_paren(word, current_line, wrap_width, font_obj, final_lines):
    """Handle words starting with '(' - must stay with next word."""
    test_line = f"{current_line} {word}".strip() if current_line else word
    if font_obj.measure(test_line.replace("\u00A0", " ")) <= wrap_width:
        return test_line

    if current_line:
        final_lines.append(current_line)
    return word


def _handle_word_with_closing_paren(word, current_line, wrap_width, font_obj, final_lines):
    """Handle words with ')' - cannot be split."""
    measurable_word = word.replace("\u00A0", " ")

    if font_obj.measure(measurable_word) > wrap_width:
        if current_line:
            final_lines.append(current_line)
        final_lines.append(word)
        return ""

    test_line = f"{current_line} {word}".strip() if current_line else word
    if font_obj.measure(test_line.replace("\u00A0", " ")) <= wrap_width:
        return test_line

    if current_line:
        final_lines.append(current_line)
    return word


def _process_word_with_parentheses(word, current_line, wrap_width, font_obj, final_lines):
    """Handle words with parentheses according to rules."""
    if word.startswith('('):
        return _handle_word_starting_with_paren(word, current_line, wrap_width, font_obj, final_lines)

    if ')' in word:
        return _handle_word_with_closing_paren(word, current_line, wrap_width, font_obj, final_lines)

    return None


def _handle_long_word_in_paragraph(word, current_line, wrap_width, font_obj, final_lines, is_german):
    """Handle a word that's too long to fit on one line."""
    if current_line:
        final_lines.append(current_line)

    split_parts = _handle_long_word(word, wrap_width, font_obj, is_german)
    final_lines.extend(split_parts)
    return ""


def _try_add_word_to_line(word, current_line, wrap_width, font_obj, final_lines):
    """Try to add a word to the current line, wrapping if necessary."""
    test_line = f"{current_line} {word}".strip()
    if font_obj.measure(test_line.replace("\u00A0", " ")) <= wrap_width:
        return test_line

    if current_line:
        final_lines.append(current_line)
    return word


def _process_single_word(word, current_line, wrap_width, font_obj, final_lines, is_german):
    """Process a single word with all rules applied."""
    if not word:
        return current_line

    special_result = _process_word_with_parentheses(word, current_line, wrap_width, font_obj, final_lines)
    if special_result is not None:
        return special_result

    measurable_word = word.replace("\u00A0", " ")
    if font_obj.measure(measurable_word) > wrap_width:
        return _handle_long_word_in_paragraph(word, current_line, wrap_width, font_obj, final_lines, is_german)

    return _try_add_word_to_line(word, current_line, wrap_width, font_obj, final_lines)


def _process_paragraph(paragraph, wrap_width, font_obj, final_lines, is_german):
    """Helper to process and wrap a single paragraph with language-aware rules."""
    words = paragraph.split(' ')
    current_line = ""

    for word in words:
        current_line = _process_single_word(word, current_line, wrap_width, font_obj, final_lines, is_german)

    if current_line:
        final_lines.append(current_line)


def wrap_text(text, wrap_width, font_obj):
    """Canonical text wrapping function used by both preprocessing and rendering."""
    final_lines = []

    text = text.replace(TextRenderConfig.NON_BREAKABLE_SPACE_SYMBOL, "\u00A0")
    is_german = _is_german_text(text)

    text = re.sub(r'\s*\(\s*', ' (', text)
    text = re.sub(r'\s*\)', ')', text)

    paragraphs = text.split(TextRenderConfig.NEW_LINE_SYMBOL)

    for paragraph in paragraphs:
        paragraph = paragraph.strip()
        if paragraph:
            _process_paragraph(paragraph, wrap_width, font_obj, final_lines, is_german)

    return [line.replace("\u00A0", " ") for line in final_lines]


def find_optimal_render_settings(text, frame_coords):
    """Analyzes a text string to find the optimal font size and layout to fit a frame."""
    if not isinstance(text, str) or not text.strip():
        return 0, 0, 0

    frame_width = frame_coords[2]
    frame_height = frame_coords[3]

    min_fs = 8
    max_fs = BASE_FONT_SIZE
    optimal_fs = 8
    optimal_lines = []

    while min_fs <= max_fs:
        current_fs = (min_fs + max_fs) // 2
        if current_fs < 8:
            break

        font_obj = font.Font(family=FONT_FAMILY, size=current_fs, weight=FONT_WEIGHT)
        line_height = current_fs + LINE_HEIGHT_OFFSET

        lines = wrap_text(text, frame_width, font_obj)
        total_height = len(lines) * line_height

        if total_height <= frame_height:
            optimal_fs = current_fs
            optimal_lines = lines
            min_fs = current_fs + 1
        else:
            max_fs = current_fs - 1

    if not optimal_lines:
        return 0, 0, 0

    total_chars = sum(len(line) for line in optimal_lines)
    avg_chars_per_line = total_chars // len(optimal_lines) if optimal_lines else 0
    num_lines = len(optimal_lines)

    return optimal_fs, avg_chars_per_line, num_lines


def _load_dataframe(file_path):
    """Load and validate the CSV file."""
    try:
        df = pd.read_csv(file_path, sep='\t')
        df['Word_1'] = df['Word_1'].apply(clean_text)
        df['Word_2'] = df['Word_2'].apply(clean_text)
        return df
    except FileNotFoundError:
        messagebox.showerror("Error", f"File not found at {file_path}")
        return None
    except Exception as e:
        messagebox.showerror("Error", f"Error reading CSV file: {e}")
        return None


def _ensure_columns_exist(df):
    """Ensure required columns exist in the dataframe."""
    if FRONT_RENDER_COL not in df.columns:
        df[FRONT_RENDER_COL] = None
    if BACK_RENDER_COL not in df.columns:
        df[BACK_RENDER_COL] = None


def _calculate_total_items(df, reshape_existing):
    """Calculate total number of items to process."""
    total_items = 0
    for _, row in df.iterrows():
        if pd.isna(row[FRONT_RENDER_COL]) or reshape_existing:
            total_items += 1
        if pd.isna(row[BACK_RENDER_COL]) or reshape_existing:
            total_items += 1
    return total_items


def _process_entry(df, index, row, column, word_column, frame, reshape_existing, progress_callback, processed_count, total_items):
    """Process a single entry (front or back) of a flashcard."""
    should_process = pd.isna(row[column]) or reshape_existing
    if should_process:
        side = "Front" if column == FRONT_RENDER_COL else "Back"
        print(f"Analyzing row {index+1}: {side}...")
        fs, cpl, nl = find_optimal_render_settings(row[word_column], frame)
        df.loc[index, column] = f"{fs},{cpl},{nl}"
        processed_count += 1
        if progress_callback:
            progress_callback(processed_count, total_items)
    return processed_count


def _save_dataframe(df, file_path, reshape_existing, processed_count):
    """Save the processed dataframe to CSV."""
    try:
        df.to_csv(file_path, sep='\t', index=False)
        mode_msg = "all entries" if reshape_existing else "new entries only"
        messagebox.showinfo("Success", f"Processing complete ({mode_msg}).\n{processed_count} items processed.\nFile saved.")
    except Exception as e:
        messagebox.showerror("Error", f"Error saving updated CSV file: {e}")


def process_dictionary(file_path, frame_front, frame_back, reshape_existing=False, progress_callback=None):
    """Opens a dictionary CSV, cleans it, calculates rendering constants, and saves it back."""
    print(f"Processing file: {file_path}...")
    print(f"Mode: {'Reshape Existing Entries' if reshape_existing else 'Shape New Entries Only'}")

    df = _load_dataframe(file_path)
    if df is None:
        return

    _ensure_columns_exist(df)
    total_items = _calculate_total_items(df, reshape_existing)
    processed_count = 0

    for index, row in df.iterrows():
        processed_count = _process_entry(
            df, index, row, FRONT_RENDER_COL, 'Word_1',
            frame_front, reshape_existing, progress_callback,
            processed_count, total_items
        )

        processed_count = _process_entry(
            df, index, row, BACK_RENDER_COL, 'Word_2',
            frame_back, reshape_existing, progress_callback,
            processed_count, total_items
        )

    _save_dataframe(df, file_path, reshape_existing, processed_count)


class PreshapingApp:
    def __init__(self, root):
        self.root = root
        self.root.title("Preshaping Utility")
        self.root.resizable(False, False)

        self.file_path = tk.StringVar()
        self.frame_width = tk.IntVar(value=UIConfig.TEXT_FRAME_FRONT[2])
        self.frame_height = tk.IntVar(value=UIConfig.TEXT_FRAME_FRONT[3])
        self.selected_action = tk.StringVar(value="shape_new")
        self.progress_text = tk.StringVar(value="Ready")

        # File selection
        file_frame = tk.Frame(root, padx=10, pady=10)
        file_frame.pack()

        tk.Label(file_frame, text="File Path:").pack(side=tk.LEFT)
        tk.Entry(file_frame, textvariable=self.file_path, width=50).pack(side=tk.LEFT)
        tk.Button(file_frame, text="Select File", command=self.select_file).pack(side=tk.LEFT)

        # Window size
        size_frame = tk.Frame(root, padx=10, pady=10)
        size_frame.pack()

        tk.Label(size_frame, text="Text Window Width:").pack(side=tk.LEFT)
        tk.Entry(size_frame, textvariable=self.frame_width, width=10).pack(side=tk.LEFT, padx=(0, 10))

        tk.Label(size_frame, text="Text Window Height:").pack(side=tk.LEFT)
        tk.Entry(size_frame, textvariable=self.frame_height, width=10).pack(side=tk.LEFT)

        # Action selection
        action_frame = tk.LabelFrame(root, text="Select Action", padx=10, pady=10)
        action_frame.pack(pady=10)

        tk.Radiobutton(action_frame, text="Shape New Entries Only",
                       variable=self.selected_action, value="shape_new").pack(anchor=tk.W)
        tk.Radiobutton(action_frame, text="Reshape Existing Entries",
                       variable=self.selected_action, value="reshape_existing").pack(anchor=tk.W)
        tk.Radiobutton(action_frame, text="Exit Utility",
                       variable=self.selected_action, value="exit").pack(anchor=tk.W)

        # Progress display
        progress_frame = tk.Frame(root, padx=10, pady=5)
        progress_frame.pack()

        tk.Label(progress_frame, text="Status:").pack(side=tk.LEFT)
        tk.Label(progress_frame, textvariable=self.progress_text,
                font=("Arial", 10, "bold"), fg="blue").pack(side=tk.LEFT, padx=5)

        # Execute button
        tk.Button(root, text="Execute", command=self.execute_action).pack(pady=10)

    def select_file(self):
        initial_dir = DEFAULT_DATA_DIR if os.path.exists(DEFAULT_DATA_DIR) else PROJECT_ROOT

        path = filedialog.askopenfilename(
            title="Select a dictionary file",
            initialdir=initial_dir,
            filetypes=(("CSV files", "*.csv"), ("All files", "*.*"))
        )
        if path:
            self.file_path.set(path)

    def update_progress(self, current, total):
        percentage = int((current / total) * 100) if total > 0 else 0
        self.progress_text.set(f"Processing: {current}/{total} ({percentage}%)")
        self.root.update_idletasks()

    def process_dictionary_file(self, reshape_existing=False):
        path = self.file_path.get()
        if not path:
            messagebox.showerror("Error", "Please select a file first.")
            return

        width = self.frame_width.get()
        height = self.frame_height.get()

        center_x = UIConfig.TEXT_FRAME_FRONT[0]
        center_y = UIConfig.TEXT_FRAME_FRONT[1]

        frame_front = (center_x, center_y, width, height)
        frame_back = (center_x, center_y, width, height)

        self.progress_text.set("Starting processing...")
        self.root.update_idletasks()

        process_dictionary(path, frame_front, frame_back, reshape_existing, self.update_progress)

        self.progress_text.set("Complete!")
        self.root.after(3000, lambda: self.progress_text.set("Ready"))

    def execute_action(self):
        action = self.selected_action.get()
        if action == "shape_new":
            self.process_dictionary_file(reshape_existing=False)
        elif action == "reshape_existing":
            self.process_dictionary_file(reshape_existing=True)
        elif action == "exit":
            self.root.quit()


def main():
    """Main entry point for the application."""
    print("=" * 60)
    print("Preshaping Utility - Path Information")
    print("=" * 60)
    print(f"Script location: {SCRIPT_DIR}")
    print(f"Project root: {PROJECT_ROOT}")
    print(f"Data directory: {DEFAULT_DATA_DIR}")
    print(f"Data directory exists: {os.path.exists(DEFAULT_DATA_DIR)}")
    print("=" * 60)

    root = tk.Tk()
    PreshapingApp(root)
    root.mainloop()


if __name__ == "__main__":
    main()