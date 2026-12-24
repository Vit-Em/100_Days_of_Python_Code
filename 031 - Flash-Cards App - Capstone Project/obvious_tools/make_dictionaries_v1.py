"""Writes the demo dictionaries of v.1.0.0 into <DEMO>/v.1/dictionaries (tab-separated, the formats v.1 reads).

Usage: python3 -I make_dictionaries_v1.py [<out dir>]      (default data_paths.DEMO)
  default_dictionary.tsv <- <DEMO>/sources/v1_basic_concepts.tsv   ("Basic Wörterbuch": term or question -> explanation)
  words_pairs_de_ru.tsv  <- <DEMO>/sources/v1_user_words_de_ru.tsv ("Dein Wörterbuch": German -> Russian, with parts of speech)
Both sources are written for the public repository (general facts on the Basic Law, first aid, fire safety, workplace
safety; CC BY 4.0, see 031/NOTICE). The full v.1 data (<FLASHCARDS_DATA>/v.1: dictionaries and tests) stays private.
"""
import csv
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent / "common"))  # -I drops the script dir
from data_paths import DEMO  # noqa: E402

OUT = (Path(sys.argv[1]) if len(sys.argv) > 1 else DEMO) / "v.1" / "dictionaries"
FILES = {"default_dictionary.tsv": ("v1_basic_concepts.tsv", ["Word_1", "Part_1", "Word_2", "Part_2"]),
         "words_pairs_de_ru.tsv": ("v1_user_words_de_ru.tsv", ["German", "Part of Speech (DE)", "Translation", "Part of Speech (TR)"])}


def main():
    OUT.mkdir(parents=True, exist_ok=True)
    for fn, (src, head) in FILES.items():
        with open(DEMO / "sources" / src, newline="", encoding="utf-8") as f:
            rows = list(csv.reader(f, delimiter="\t"))
        assert rows[0] == head and len(rows) > 1 and all(len(r) == 4 and all(r) for r in rows), src
        with open(OUT / fn, "w", newline="", encoding="utf-8") as f:
            csv.writer(f, delimiter="\t", lineterminator="\n").writerows(rows)
        print(fn, len(rows) - 1, OUT / fn)


if __name__ == "__main__":
    main()
