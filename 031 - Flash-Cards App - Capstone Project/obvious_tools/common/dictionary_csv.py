"""Reader for the v.6 dictionary CSVs: cleans every cell and reports what is wrong. Never writes a file.

A row holds sets of 5 columns (Weight, Word_1, Part_1, Word_2, Part_2), one set per year: the header names them
Weight, Word_1, ... and then Weight_2025, Word_1_2025, ... Every row has the header's number of columns.

    header, rows, issues = read(path)

rows are lists of cleaned cells. issues are Issue(line, column, kind, level, before, after); line is the CSV line
(header = 1), column the header name. Levels:
  fixed  the cell was cleaned (outer or doubled spaces, odd spaces, invisible characters, Unicode form)
  error  the row breaks the format: column count, weight, half-filled set, malformed part-of-speech label
  warn   unusual for this dictionary: a Part_1 label paired with a rare Part_2 (learned from the file itself)
Content (which label or translation is right) is never changed: only reported.
"""
import collections
import csv
import re
import unicodedata
from typing import NamedTuple

FIELDS = ("Weight", "Word_1", "Part_1", "Word_2", "Part_2")
ODD_SPACE = re.compile(r"[^\S ]|[  -   　]")  # tabs, newlines, no-break and thin spaces
INVISIBLE = re.compile(r"[​-‍⁠﻿­]")  # zero width, word joiner, BOM, soft hyphen
LABEL_BAD = re.compile(r"^[\s,;/]|[,;/]\s*$|,\s*,")  # a label starting/ending with a separator or with an empty part
RARE = 0.01  # a Part_1 -> Part_2 pairing at most 1% of that Part_1 is reported


class Issue(NamedTuple):
    line: int
    column: str
    kind: str
    level: str
    before: str
    after: str


def clean(cell):
    """-> (cleaned cell, list of what was fixed)."""
    kinds, out = [], unicodedata.normalize("NFC", cell)
    if out != cell:
        kinds.append("unicode form")
    if INVISIBLE.search(out):
        out, _ = INVISIBLE.subn("", out)
        kinds.append("invisible character")
    if ODD_SPACE.search(out):
        out = ODD_SPACE.sub(" ", out)
        kinds.append("odd space")
    if "  " in out:
        out = re.sub(" {2,}", " ", out)
        kinds.append("doubled space")
    if out != out.strip(" "):
        out = out.strip(" ")
        kinds.append("outer space")
    return out, kinds



def check_header(header):
    """-> list of problems; the header must be FIELDS, then FIELDS with a _<year> suffix per further set."""
    if len(header) % 5:
        return [f"{len(header)} columns, expected a multiple of 5"]
    problems = []
    for s in range(0, len(header), 5):
        suffix = "" if s == 0 else header[s][len("Weight"):]
        if s and not re.fullmatch(r"_\d{4}", suffix):
            problems.append(f"column {s + 1}: {header[s]!r}, expected Weight_<year>")
        want = [f + suffix for f in FIELDS]
        if header[s:s + 5] != want:
            problems.append(f"columns {s + 1}-{s + 5}: {header[s:s + 5]}, expected {want}")
    return problems


def read(path):
    """-> (header, cleaned rows, issues). Raises ValueError on a broken header."""
    with open(path, encoding="utf-8-sig", newline="") as f:
        header, *raw = list(csv.reader(f))
    problems = check_header(header)
    if problems:
        raise ValueError(f"{path}: " + "; ".join(problems))
    issues, rows = [], []
    for n, r in enumerate(raw, start=2):
        if len(r) != len(header):
            issues.append(Issue(n, "", "column count", "error", str(len(r)), str(len(header))))
        row = []
        for i, cell in enumerate(r):
            out, kinds = clean(cell)
            name = header[i] if i < len(header) else f"#{i + 1}"
            issues += [Issue(n, name, k, "fixed", cell, out) for k in kinds]
            row.append(out)
        rows.append(row)
        issues += check_sets(n, header, row)
    issues += rare_pairs(header, rows)
    return header, rows, issues


def check_sets(n, header, row):
    out = []
    for s in range(0, min(len(row), len(header)) - 4, 5):
        weight, word, part1, word2, part2 = row[s:s + 5]
        if not any(row[s:s + 5]):
            continue
        if weight:
            try:
                float(weight)
            except ValueError:
                out.append(Issue(n, header[s], "weight not a number", "error", weight, ""))
        missing = [header[s + i] for i in range(1, 5) if not row[s + i]]
        if missing:
            out.append(Issue(n, ", ".join(missing), "half-filled set", "error", "", ""))
        for i, label in ((2, part1), (4, part2)):
            if label and LABEL_BAD.search(label):
                out.append(Issue(n, header[s + i], "malformed label", "error", label, ""))
    return out


def rare_pairs(header, rows):
    """Part_1 -> Part_2 pairings that are rare for that Part_1 in this file (e.g. Substantiv -> глагол)."""
    seen = collections.defaultdict(collections.Counter)
    where = collections.defaultdict(list)
    for n, row in enumerate(rows, start=2):
        for s in range(0, len(row) - 4, 5):
            if row[s + 2] and row[s + 4]:
                seen[row[s + 2]][row[s + 4]] += 1
                where[row[s + 2], row[s + 4]].append((n, header[s + 4]))
    out = []
    for p1, c in seen.items():
        total = sum(c.values())
        for p2, k in c.items():
            if total >= 20 and k / total <= RARE:
                out += [Issue(n, col, f"rare pairing ({k} of {total} {p1!r})", "warn", f"{p1} | {p2}", "")
                        for n, col in where[p1, p2]]
    return out


def self_check():
    assert clean(" предварительно") == ("предварительно", ["outer space"])
    assert clean("a  b") == ("a b", ["doubled space"])
    assert clean("a b") == ("a b", ["odd space"])
    assert clean("ab​") == ("ab", ["invisible character"])
    assert clean("й") == ("й", ["unicode form"])
    assert clean("кот") == ("кот", [])
    assert check_header(list(FIELDS) + [f + "_2025" for f in FIELDS]) == []
    assert check_header(list(FIELDS) + ["Weight_25"] + list(FIELDS[1:])) != []
    assert check_header(list(FIELDS)[:4]) != []
    h = list(FIELDS)
    assert [i.kind for i in check_sets(2, h, ["1", "a", ", prep.", "b", "x"])] == ["malformed label"]
    assert [i.kind for i in check_sets(2, h, ["x", "a", "N", "", "N"])] == ["weight not a number", "half-filled set"]
    assert check_sets(2, h, ["", "", "", "", ""]) == []
    rows = [["1", "w", "Noun", "t", "сущ"]] * 99 + [["1", "w", "Noun", "t", "глагол"]]
    assert [i.level for i in rare_pairs(h, rows)] == ["warn"]


self_check()
