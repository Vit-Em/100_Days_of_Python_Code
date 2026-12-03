#!/usr/bin/env python3
"""Appends Count_<year>,Weight_<year> columns from a Leipzig *-words.txt list to a dictionary CSV.

Weight is log10(count) / log10(count of the most frequent word), 0..1; words not in the corpus get 0,0.0.
Original columns, row order and line endings stay untouched.

Usage: add_year_weights.py <words.txt> <year> <exact|nocase> <dictionary.csv>...
"""
import collections
import csv
import math
import os
import re
import sys

# Letters (incl. German umlauts/ß) with inner apostrophes/hyphens; used to find the top word.
VALID_WORD = re.compile(r"^[a-zA-ZäöüÄÖÜß]+(?:[-'][a-zA-ZäöüÄÖÜß]+)*$")


def load_counts(path, norm):
    counts = collections.Counter()
    with open(path, encoding="utf-8") as f:
        for line in f:
            parts = line.rstrip("\r\n").split("\t")
            if len(parts) >= 3:
                counts[norm(parts[1].replace("’", "'"))] += int(parts[2])
    return counts


def lookup_key(word, norm):  # "bass1" and "grave (serious)" count as the bare word
    return norm(re.sub(r"\s*\(.*\)|(?<=\D)\d+$", "", word.replace("’", "'")).strip())


def weight(count, max_log):
    return round(math.log10(count) / max_log, 4) if count else 0.0


def add_columns(path, counts, norm, year):
    with open(path, encoding="utf-8", newline="") as f:
        lines = f.read().splitlines(keepends=True)
    header = next(csv.reader([lines[0]]))
    if f"Count_{year}" in header:
        sys.exit(f"{path}: already has Count_{year}")
    max_log = math.log10(max(n for w, n in counts.items() if VALID_WORD.match(w)))
    word_col = header.index("Word_1")
    out, missing = [], 0
    for i, line in enumerate(lines):
        body = line.rstrip("\r\n")
        if i == 0:
            extra = f",Count_{year},Weight_{year}"
        else:
            row = next(csv.reader([body], strict=True))  # fails on multi-line fields
            if len(row) != len(header):
                sys.exit(f"{path}:{i + 1}: expected {len(header)} fields, got {len(row)}")
            n = counts[lookup_key(row[word_col], norm)]
            missing += not n
            extra = f",{n},{weight(n, max_log)}"
        out.append(body + extra + line[len(body):])
    with open(path + ".tmp", "w", encoding="utf-8", newline="") as f:
        f.write("".join(out))
    os.replace(path + ".tmp", path)
    print(f"{path}: {len(lines) - 1} rows, {missing} not in corpus")


if __name__ == "__main__":
    words, year, mode, *files = sys.argv[1:]
    norm = {"exact": str, "nocase": str.lower}[mode]
    counts = load_counts(words, norm)
    for path in files:
        add_columns(path, counts, norm, year)
