"""Facts of the project that several tools share, each written once.

NAMES: the three dictionaries in id order (id = position; abbreviation decks follow as <name>_abbr).
DEMO_*: the public demo set (decision of 21.12.2026): per dictionary DEMO_CARDS cards, DEMO_ACRONYMS of them acronyms,
the rest spread evenly over the CEFR levels LEVELS (A1..C1), DEMO_LEVEL_CARDS per level.
"""
NAMES = ("De_Ru", "British_en", "American_en")
LEVELS = (1, 2, 3, 4, 5)
DEMO_CARDS = 200
DEMO_ACRONYMS = 20
DEMO_LEVEL_CARDS = (DEMO_CARDS - DEMO_ACRONYMS) // len(LEVELS)
assert DEMO_ACRONYMS + DEMO_LEVEL_CARDS * len(LEVELS) == DEMO_CARDS
