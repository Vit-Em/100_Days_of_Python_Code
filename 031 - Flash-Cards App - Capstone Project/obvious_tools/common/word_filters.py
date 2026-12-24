"""The content filter of the tools in one place: word lists and patterns for slurs and strong language.

The data is not code: it lives in a private JSON file (data_paths.WORD_FILTERS, 031/.env FLASHCARDS_WORD_FILTERS),
next to the full dictionaries. Lists come back as frozensets, patterns and phrases as strings, cases as lists.
"""
import json
import sys

from data_paths import WORD_FILTERS

LISTS = ("slur_words", "slur_translations", "profane_en", "profane_de", "audit_profanity", "audit_slurs", "audit_sexual")
TEXTS = ("rude_mark", "profane_phrase", "slur_form_word", "slur_form_translation")
CASES = ("profane_cases",)


def load(path=WORD_FILTERS):
    if not path.exists():
        sys.exit(f"No word filter file: {path} (private data; set FLASHCARDS_WORD_FILTERS in 031/.env)")
    raw = json.loads(path.read_text(encoding="utf-8"))
    missing = [k for k in LISTS + TEXTS + CASES if k not in raw]
    if missing:
        sys.exit(f"{path}: missing keys {missing}")
    return {**{k: frozenset(raw[k]) for k in LISTS}, **{k: raw[k] for k in TEXTS + CASES}}


FILTERS = load()
