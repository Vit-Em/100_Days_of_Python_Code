"""One-off: rewrites the statements about the word sources in the Help files and READMEs of v.0.5.0 / v.0.6.0 / v.0.6.1 / v.0.8.0.
Usage: python3 -I history_docs.py <v.0 dir>   (back up the files first; the script asserts that every pattern matched)"""
import re
import sys
import zipfile
import shutil
from pathlib import Path

V0 = Path(sys.argv[1])
DE = ("Die ersten Untersuchungen und Experimente dieses Projekts liefen lokal mit den Wortlisten von Matthias Buchmeier (German frequency list 1-5000), "
      "dem Oxford-Wörterbuch und dem American National Corpus (ANC); die Wortarten und Übersetzungen ergänzte Vitali Emelianov am 11.02.2025. "
      "Diese Materialien wurden entfernt und durch offene Quellen ersetzt: Leipzig Corpora Collection (CC BY 4.0), Google Books Ngram (CC BY 3.0) "
      "und Tatoeba (CC BY 2.0 FR). Die mitgelieferten Demo-Wörterbücher (je 200 Karten) beruhen nur auf diesen offenen Quellen.")
RU = ("Первые исследования и эксперименты проекта проводились локально с материалами Маттиаса Бухмайера (список German frequency list 1-5000), "
      "словарём Oxford и American National Corpus (ANC); части речи и переводы дополнил Виталий Емельянов 11.02.2025. "
      "Эти материалы удалены и заменены открытыми источниками: Leipzig Corpora Collection (CC BY 4.0), Google Books Ngram (CC BY 3.0) "
      "и Tatoeba (CC BY 2.0 FR). Входящие в программу демо-словари (по 200 карточек) построены только на этих открытых источниках.")
RE_DE = re.compile(r"Die Häufigkeit von Worten.*?ergänzt\.", re.S)
RE_RU = re.compile(r"Частота слов в живом.*?11\.02\.2025\.", re.S)

def fix_text(s, where):
    s, n1 = RE_DE.subn(lambda m: DE, s, count=1)
    s, n2 = RE_RU.subn(lambda m: RU, s, count=1)
    assert n1 == 1 and n2 == 1, (where, n1, n2)
    return s

# --- Help: html, xml, odt (identical in v.0.5.0 and v.0.8.0)
for ver in ("v.0.5.0", "v.0.8.0"):
    h = V0 / ver / "help"
    for name in ("FlashcardsHilfe.html", "FlashcardsHilfe.xml"):
        p = h / name
        p.write_text(fix_text(p.read_text(encoding="utf-8"), p), encoding="utf-8")
    odt = h / "FlashcardsHilfe.odt"
    tmp = h / "FlashcardsHilfe.odt.new"
    with zipfile.ZipFile(odt) as zin, zipfile.ZipFile(tmp, "w") as zout:
        for item in zin.infolist():  # keeps the order: mimetype stays first and stored
            data = zin.read(item.filename)
            if item.filename == "content.xml":
                data = fix_text(data.decode("utf-8"), odt).encode("utf-8")
            zout.writestr(item, data, compress_type=item.compress_type)
    shutil.move(tmp, odt)

# --- READMEs: a section before the licence heading of each language
EN_T = ("The first research and experiments of this project ran locally with the word lists of Matthias Buchmeier, the Oxford dictionary and the "
        "American National Corpus (ANC). Those materials were removed and replaced by open sources: Leipzig Corpora Collection (CC BY 4.0), "
        "Google Books Ngram (CC BY 3.0) and Tatoeba (CC BY 2.0 FR). The demo dictionaries in `data/` are built only from the open sources; "
        "the original materials are not part of this repository.")
DE_T = ("Die ersten Untersuchungen und Experimente dieses Projekts liefen lokal mit den Wortlisten von Matthias Buchmeier, dem Oxford-Wörterbuch und dem "
        "American National Corpus (ANC). Diese Materialien wurden entfernt und durch offene Quellen ersetzt: Leipzig Corpora Collection (CC BY 4.0), "
        "Google Books Ngram (CC BY 3.0) und Tatoeba (CC BY 2.0 FR). Die Demo-Wörterbücher in `data/` entstehen nur aus den offenen Quellen; "
        "die ursprünglichen Materialien gehören nicht zu diesem Repository.")
RU_T = ("Первые исследования и эксперименты проекта проводились локально с материалами Маттиаса Бухмайера (Matthias Buchmeier), словарём Oxford и "
        "American National Corpus (ANC). Эти материалы удалены и заменены открытыми источниками: Leipzig Corpora Collection (CC BY 4.0), "
        "Google Books Ngram (CC BY 3.0) и Tatoeba (CC BY 2.0 FR). Демо-словари в `data/` построены только на открытых источниках; "
        "исходные материалы в репозиторий не входят.")
SECTIONS = {  # heading before which the section goes -> (new heading, text)
    "## License": ("## Origin of the word lists", EN_T), "## Lizenz": ("## Herkunft der Wortlisten", DE_T), "## Лицензия": ("## Происхождение словарей", RU_T),
}

def add_sections(p):
    lines = p.read_text(encoding="utf-8").split("\n")
    out, done = [], 0
    for l in lines:
        if l.strip() in SECTIONS:
            head, text = SECTIONS[l.strip()]
            out += [head, "", text, ""]
            done += 1
        out.append(l)
    assert done >= 1, p
    p.write_text("\n".join(out), encoding="utf-8")

for ver in ("v.0.5.0", "v.0.8.0"):
    add_sections(V0 / ver / "README.md")

# v.0.6.x: English README and data/README get one sentence each
for ver in ("v.0.6.0", "v.0.6.1"):
    for rel, marker in (("README.md", "## Dictionaries"), ("data/README.md", "Licence of the data:")):
        p = V0 / ver / rel
        s = p.read_text(encoding="utf-8")
        assert marker in s, p
        s = s.replace(marker, ("Origin: " if rel.startswith("data") else "") + EN_T + "\n\n" + marker, 1) if rel.startswith("data") else s.replace(marker, marker + "\n" + EN_T + "\n", 1)
        p.write_text(s, encoding="utf-8")
print("done")
