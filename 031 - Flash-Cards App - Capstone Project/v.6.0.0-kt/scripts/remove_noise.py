#!/usr/bin/env python3
"""Removes noise entries from the parallel tables (5 columns each) of the dictionary CSVs.

Usage: remove_noise.py <dictionary.csv>...
Noise: the translation has no Russian letters, the word has Russian letters, or it is in NOISE.
Each table is cleaned on its own and its later entries move up; kept entries stay byte-for-byte.
"""
import csv
import os
import re
import sys

NOISE = {"ii", "iii", "ots"}
RUSSIAN = re.compile("[а-яё]", re.I)
FIELD = re.compile(r'(?:^|,)("(?:[^"]|"")*"|[^,]*)')
WIDTH = 5  # Weight, Word_1, Part_1, Word_2, Part_2


def value(raw):
    return next(csv.reader([raw]))[0] if raw else ""


def is_noise(word, translation):
    return word.lower() in NOISE or bool(RUSSIAN.search(word)) or not RUSSIAN.search(translation)


def clean_lines(lines):
    """lines: header and rows without line endings. Returns (new lines, removed count per table)."""
    rows = [FIELD.findall(line) for line in lines[1:]]
    size = len(FIELD.findall(lines[0]))
    assert size % WIDTH == 0 and all(len(r) == size and ",".join(r) == l for r, l in zip(rows, lines[1:]))
    tables, removed = [], []
    for start in range(0, size, WIDTH):
        entries = [r[start:start + WIDTH] for r in rows]
        entries = [e for e in entries if any(e)]
        kept = [e for e in entries if not is_noise(value(e[1]), value(e[3]))]
        tables.append(kept)
        removed.append(len(entries) - len(kept))
    blank = [""] * WIDTH
    out = [",".join(c for t in tables for c in (t[i] if i < len(t) else blank))
           for i in range(max(map(len, tables)))]
    return [lines[0]] + out, removed


def self_check():
    head = ",".join("abcdefghij")
    out, removed = clean_lines([head, '1,ii,p,ii,p,9,"a,b",p,"да, нет",p', "1,cat,p,кот,p,8,www,p,www,p"])
    assert removed == [1, 1] and out == [head, '1,cat,p,кот,p,9,"a,b",p,"да, нет",p']


if __name__ == "__main__":
    self_check()
    for path in sys.argv[1:]:
        with open(path, encoding="utf-8", newline="") as f:
            text = f.read()
        eol = "\r\n" if "\r\n" in text else "\n"
        lines, removed = clean_lines(text.split(eol)[:-1])
        with open(path + ".tmp", "w", encoding="utf-8", newline="") as f:
            f.write("".join(line + eol for line in lines))
        os.replace(path + ".tmp", path)
        print(f"{path}: removed per table {removed}, {len(lines) - 1} rows left")
