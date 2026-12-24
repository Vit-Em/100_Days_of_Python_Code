"""Read-only check of the 10-column chunks against the CSVs. Run: python3 -I analyze_dictionaries.py"""
import collections
import csv
import pathlib

import sys
sys.path.insert(0, str(pathlib.Path(__file__).resolve().parent))  # -I drops the script dir
sys.path.insert(0, str(pathlib.Path(__file__).resolve().parent / "common"))  # shared: env_settings, data_paths, dictionary_csv
from data_paths import CHUNKS, SOURCES  # noqa: E402
from dictionary_set import NAMES  # noqa: E402

for name in NAMES:
    chunk_dir = name
    with open(SOURCES / f"{name}.csv", encoding="utf-8-sig", newline="") as f:
        header, *rows = list(csv.reader(f))
    files = sorted((CHUNKS / chunk_dir).glob("*.tsv"))
    parts = [[l.rstrip("\r").split("\t") for l in p.read_text(encoding="utf-8").split("\n") if l.strip()] for p in files]
    lines = [l for p in parts for l in p]
    sizes = [len(p) for p in parts]
    print(f"\n=== {chunk_dir}: {len(files)} files, {len(lines)} lines, columns {dict(collections.Counter(map(len, lines)))}")
    print(f" numbering gapless: {[p.stem for p in files] == ['%03d' % i for i in range(len(files))]}; size of 000: {sizes[0]}, last: {sizes[-1]}, smallest: {min(sizes)}, files != 500: {[(files[i].stem, n) for i, n in enumerate(sizes) if n != 500][:6]}")
    print(f" chunk lines equal CSV rows (same order): {lines == rows}")
    for s in (0, 5):
        cells = [l[s:s + 5] for l in lines if len(l) == 10 and l[s + 1].strip()]
        w = [float(c[0]) for c in cells if c[0].strip()]
        print(f" set {s // 5 + 1}: {len(cells)} words, no translation {sum(not c[3].strip() for c in cells)}, no part of speech {sum(not c[2].strip() or not c[4].strip() for c in cells)}, no weight {len(cells) - len(w)}, ascending {w == sorted(w)}")
    cards = {(c[1], c[2], c[3], c[4]) for l in lines if len(l) == 10 for c in (l[:5], l[5:]) if c[1].strip() and c[3].strip()}
    byword = collections.defaultdict(set)
    for c in cards:
        byword[c[0]].add(c)
    multi = {w: v for w, v in byword.items() if len(v) > 1}
    print(f" distinct cards (word+part+translation+part): {len(cards)}; words with a conflict: {len(multi)}; cards that get '*': {sum(map(len, multi.values()))}")
