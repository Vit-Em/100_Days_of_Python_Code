#!/usr/bin/env python3
"""Sorts every 5-column table of the dictionary CSVs by its weight, lowest first. Blank cells stay at the bottom.

Usage: sort_tables.py <dictionary.csv>...
Safe to run again. Tables are sorted independently; entries stay byte-for-byte.
"""
import os
import sys

from remove_noise import FIELD, WIDTH, value


def sort_lines(lines):
    """lines: header and rows without line endings."""
    rows = [FIELD.findall(line) for line in lines[1:]]
    size = len(FIELD.findall(lines[0]))
    assert size % WIDTH == 0 and all(len(r) == size for r in rows)
    tables = []
    for start in range(0, size, WIDTH):
        entries = [r[start:start + WIDTH] for r in rows if any(r[start:start + WIDTH])]
        weights = [float(value(e[0])) for e in entries]
        if weights != sorted(weights):
            # reversed first: equal weights of a highest-first table keep their order when the app reverses
            entries = sorted(reversed(entries), key=lambda e: float(value(e[0])))
        tables.append(entries)
    blank = [""] * WIDTH
    return [lines[0]] + [",".join(c for t in tables for c in (t[i] if i < len(t) else blank))
                         for i in range(len(rows))]


def self_check():
    head = ",".join("abcdefghij")
    got = sort_lines([head, "9,x,p,t,p,5,y,p,t,p", "9,z,p,t,p,7,w,p,t,p", "1,q,p,t,p,,,,,"])
    assert got == [head, "1,q,p,t,p,5,y,p,t,p", "9,z,p,t,p,7,w,p,t,p", "9,x,p,t,p,,,,,"] and sort_lines(got) == got


if __name__ == "__main__":
    self_check()
    for path in sys.argv[1:]:
        with open(path, encoding="utf-8", newline="") as f:
            text = f.read()
        eol = "\r\n" if "\r\n" in text else "\n"
        with open(path + ".tmp", "w", encoding="utf-8", newline="") as f:
            f.write("".join(line + eol for line in sort_lines(text.split(eol)[:-1])))
        os.replace(path + ".tmp", path)
        print("sorted", path)
