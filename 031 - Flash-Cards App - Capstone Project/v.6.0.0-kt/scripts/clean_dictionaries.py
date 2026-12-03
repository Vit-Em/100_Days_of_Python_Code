#!/usr/bin/env python3
"""Removes junk rows from the dictionary CSVs: one-letter entries and rows that are not real words.

Usage: clean_dictionaries.py [--apply] [--drop-names] <dictionary.csv>...
Without --apply nothing is written, only the counts and examples are printed.
Kept rows stay byte-for-byte identical and in the same order.
"""
import collections
import csv
import os
import re
import sys

# Words with inner apostrophes/hyphens/spaces; Oxford marks homonyms as "bass1" or "grave (serious)".
WORD = re.compile(r"^[^\W\d_]+(?:(?:[-' /’]|\. )[^\W\d_]+)*$")
NOT_A_PART = {"", "unknown", "symbol", "foreign word", "possessive ending", "list item marker",
              "fehler", "zeichen", "sonderzeichen", "sonstiges", "abkürzung", "buchstabe", "titel"}
NAMES = ("proper noun", "eigenname")
OCR = re.compile(r"^l[bcdfghkmnpqrstvwxz]")  # "lch", "lhr": capital I scanned as l


def reason(row, drop_names):
    word = re.sub(r"\s*\(.*\)|(?<=\D)\d+$", "", row["Word_1"]).strip()
    part = row["Part_1"].strip().lower()
    if len(word) == 1:
        return "one letter"
    if not WORD.match(word) or OCR.match(word):
        return "not a word"
    if part in NOT_A_PART:
        return "no real part of speech"
    if drop_names and part.startswith(NAMES):
        return "proper name"
    if not row["Word_2"].strip() or "#VALUE" in row["Word_2"]:
        return "no translation"
    return None


def clean(path, apply, drop_names):
    with open(path, encoding="utf-8", newline="") as f:
        lines = f.read().splitlines(keepends=True)
    header = next(csv.reader([lines[0]]))
    kept, dropped = [lines[0]], collections.defaultdict(list)
    for line in lines[1:]:
        row = dict(zip(header, next(csv.reader([line.rstrip("\r\n")], strict=True))))
        why = reason(row, drop_names)
        if why:
            dropped[why].append(row["Word_1"])
        else:
            kept.append(line)
    print(f"{path}: {len(lines) - 1} rows -> {len(kept) - 1}")
    for why, words in dropped.items():
        print(f"  {why}: {len(words)}  e.g. {words[:12]}")
    if apply:
        with open(path + ".tmp", "w", encoding="utf-8", newline="") as f:
            f.write("".join(kept))
        os.replace(path + ".tmp", path)


def self_check():
    def r(w, p="noun", t="x"):
        return reason({"Word_1": w, "Part_1": p, "Word_2": t}, True)
    assert r("a") == "one letter" and r("bass1") is None and r("grave (serious)") is None
    assert r("#, Doppelkreuz") == "not a word" and r("lch") == "not a word" and r("long") is None
    assert r("Anna", "Eigenname") == "proper name" and r("cat", "Unknown") == "no real part of speech"
    assert r("don't") is None and r("cat", t="#VALUE!") == "no translation"


if __name__ == "__main__":
    self_check()
    args = sys.argv[1:]
    for p in (a for a in args if not a.startswith("--")):
        clean(p, "--apply" in args, "--drop-names" in args)
