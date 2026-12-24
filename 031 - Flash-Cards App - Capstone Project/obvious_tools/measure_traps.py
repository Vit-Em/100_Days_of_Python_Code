#!/usr/bin/env python3
"""Measures how many words of a dictionary have a similar-spelled word (a "trap" for the game "Guess the translation").

For a sample of the most popular words, counts the share that has another word with Levenshtein distance <= 1 and <= 2
(a different translation), searched (a) in the 1,500-card window the app keeps in memory, (b) in the whole dictionary.
Read only. Usage: python3 -I measure_traps.py [path/to/dictionaries.db] [sample size]
"""
import sqlite3
import pathlib
import sys

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parent))  # -I drops the script dir
sys.path.insert(0, str(pathlib.Path(__file__).resolve().parent / "common"))  # shared: env_settings, data_paths, dictionary_csv
import data_paths  # noqa: E402

DB = sys.argv[1] if len(sys.argv) > 1 else str(data_paths.DB)
SAMPLE = int(sys.argv[2]) if len(sys.argv) > 2 else 500
STEP = 1_000_000


def within(a, b, k):
    """True if the Levenshtein distance of a and b is <= k (banded, early exit)."""
    if abs(len(a) - len(b)) > k:
        return False
    prev = list(range(len(b) + 1))
    for i, ca in enumerate(a, 1):
        cur = [i] + [0] * len(b)
        lo = max(1, i - k)
        hi = min(len(b), i + k)
        for j in range(1, len(b) + 1):
            if j < lo or j > hi:
                cur[j] = k + 1
                continue
            cur[j] = min(prev[j] + 1, cur[j - 1] + 1, prev[j - 1] + (ca != b[j - 1]))
        if min(cur[lo - 1:hi + 1]) > k:
            return False
        prev = cur
    return prev[-1] <= k


def coverage(sample, pool, k):
    hits = 0
    for _, word, tr in sample:
        w = word.lower()
        if any(o_tr != tr and o_word.lower() != w and within(w, o_word.lower(), k) for _, o_word, o_tr in pool):
            hits += 1
    return 100.0 * hits / len(sample)


db = sqlite3.connect(f"file:{DB}?mode=ro", uri=True)
for dict_id, name in db.execute("select id, name from dictionary order by id").fetchall():
    lo, hi = dict_id * STEP, (dict_id + 1) * STEP
    sample = db.execute("select id, word, translation from card where id >= ? and id < ? order by id limit ?", (lo, hi, SAMPLE)).fetchall()
    window = db.execute("select id, word, translation from card where id >= ? and id < ? order by id limit 1500", (lo, hi)).fetchall()
    print(f"{name}: sample {len(sample)} most popular words")
    for k in (1, 2):
        print(f"  distance <= {k}: in the 1,500-card window {coverage(sample, window, k):5.1f} %", end="")
        if name != "American_en":  # the whole ANC dictionary (140,000 cards) is too slow for plain Python
            whole = db.execute("select id, word, translation from card where id >= ? and id < ?", (lo, hi)).fetchall()
            print(f", in the whole dictionary {coverage(sample, whole, k):5.1f} %")
        else:
            print()
