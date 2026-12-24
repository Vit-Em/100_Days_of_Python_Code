"""Writes the demo dictionaries of v.1.0.0 into <DEMO>/v.1/dictionaries (tab-separated, the formats v.1 reads).

Usage: python3 -I make_dictionaries_v1.py [<out dir>]      (default data_paths.DEMO)
  words_pairs_de_ru.tsv  <- <DEMO>/sources/De_Ru.csv      (German, Part of Speech (DE), Translation, Part of Speech (TR))
  default_dictionary.tsv <- <DEMO>/sources/British_en.csv (Word_1, Part_1, Word_2, Part_2)
The full v.1 data (<FLASHCARDS_DATA>/v.1: dictionaries and tests) is the author's own and stays private.
"""
import csv
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent / "common"))  # -I drops the script dir
from data_paths import DEMO  # noqa: E402
from dictionary_set import DEMO_CARDS  # noqa: E402

OUT = (Path(sys.argv[1]) if len(sys.argv) > 1 else DEMO) / "v.1" / "dictionaries"
COLS = ["Word_1", "Part_1", "Word_2", "Part_2"]
FILES = {"words_pairs_de_ru.tsv": ("De_Ru", ["German", "Part of Speech (DE)", "Translation", "Part of Speech (TR)"]),
         "default_dictionary.tsv": ("British_en", COLS)}


def main():
    OUT.mkdir(parents=True, exist_ok=True)
    for fn, (name, head) in FILES.items():
        with open(DEMO / "sources" / f"{name}.csv", newline="", encoding="utf-8") as f:
            rows = [[r[c] for c in COLS] for r in csv.DictReader(f)]
        assert len(rows) == DEMO_CARDS, (name, len(rows))
        with open(OUT / fn, "w", newline="", encoding="utf-8") as f:
            w = csv.writer(f, delimiter="\t", lineterminator="\n")
            w.writerow(head)
            w.writerows(rows)
        print(fn, len(rows), OUT / fn)


if __name__ == "__main__":
    main()
