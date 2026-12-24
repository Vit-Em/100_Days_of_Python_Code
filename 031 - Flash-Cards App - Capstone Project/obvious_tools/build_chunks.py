#!/usr/bin/env python3
"""Builds the app's source chunks from the v.6 source CSVs. Reads the CSVs only; writes <out>/<name>/NNN.tsv.

Usage: python3 -I build_chunks.py [--strict] <sources dir> <out dir> [De_Ru British_en American_en]
The CSVs are read with common/dictionary_csv.py: cells are cleaned (spaces, invisible characters, Unicode form) and every
fix, format error and unusual label pairing is printed. --strict stops before writing if a file has a format error.
Chunk: the cleaned rows without the header, cells joined by tabs, 500 rows per file, numbered 000, 001, ...,
lines separated by "\\n" with no newline at the end of the file (the format of app/src/dictionaries/chunks).
Existing NNN.tsv files of a dictionary are replaced, so a shorter dictionary leaves no stale chunk behind.
"""
import pathlib
import sys

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parent / "common"))  # -I drops the script dir
from dictionary_csv import read  # noqa: E402
from dictionary_set import NAMES  # noqa: E402

SIZE = 500


def chunks(rows):
    """Rows (lists of cells) -> texts of the chunk files."""
    lines = ["\t".join(r) for r in rows]
    return ["\n".join(lines[i:i + SIZE]) for i in range(0, len(lines), SIZE)]


def build(src, out, name, strict):
    _, rows, issues = read(src / f"{name}.csv")
    for i in issues:
        print(f"  {name} line {i.line} {i.column}: {i.level} {i.kind}: {i.before!r}" + (f" -> {i.after!r}" if i.after else ""))
    errors = sum(i.level == "error" for i in issues)
    if strict and errors:
        sys.exit(f"{name}: {errors} format errors, nothing written (--strict)")
    target = out / name
    target.mkdir(parents=True, exist_ok=True)
    for old in target.glob("*.tsv"):
        old.unlink()
    texts = chunks(rows)
    for i, text in enumerate(texts):
        (target / f"{i:03d}.tsv").write_text(text, encoding="utf-8", newline="")
    count = {lv: sum(i.level == lv for i in issues) for lv in ("fixed", "error", "warn")}
    print(f"{name}: {len(rows)} rows -> {len(texts)} chunks in {target}; fixed {count['fixed']}, "
          f"errors {count['error']}, warnings {count['warn']}")


def self_check():
    assert chunks([["1", "a"], ["2", "b"]]) == ["1\ta\n2\tb"]
    assert len(chunks([["x"]] * 1001)) == 3 and chunks([["x"]] * 1001)[2] == "x"


if __name__ == "__main__":
    self_check()
    args = sys.argv[1:]
    strict = "--strict" in args
    args = [a for a in args if a != "--strict"]
    src, out = pathlib.Path(args[0]), pathlib.Path(args[1])
    for n in args[2:] or NAMES:
        build(src, out, n, strict)
