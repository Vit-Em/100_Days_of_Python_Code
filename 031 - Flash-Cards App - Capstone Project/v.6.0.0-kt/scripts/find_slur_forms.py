"""Finds other forms of the removed slurs in words and translations. Run: python3 -I scripts/find_slur_forms.py"""
import pathlib, re

root = pathlib.Path(__file__).resolve().parent.parent / "app/src/dictionaries/chunks"
WORD = re.compile(r"nigg|fagg|^fags?$|^kikes?$|^chinks?$|^spics?$|^retards?$", re.I)
TRANSLATION = re.compile(r"ниггер|нигер(?!и)|пидор|педик|жид(?![кеёо])|чурк", re.I)

for folder in sorted(p for p in root.iterdir() if p.is_dir()):
    found = set()
    for chunk in folder.glob("*.tsv"):
        for line in chunk.read_text(encoding="utf-8").split("\n"):
            c = line.split("\t")
            for i in range(0, len(c) - 4, 5):
                if WORD.search(c[i + 1].strip()) or TRANSLATION.search(c[i + 3]):
                    found.add(f"{c[i + 1].strip()} = {c[i + 3].strip()}")
    print(f"{folder.name} ({len(found)}):", "; ".join(sorted(found)))
