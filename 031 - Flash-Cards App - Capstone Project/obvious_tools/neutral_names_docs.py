"""One-off: replaces the old third-party list names in the READMEs of v.0.5.0 / v.0.8.0 by the neutral demo names. Usage: python3 -I neutral_names_docs.py <v.0 dir>"""
import re
import sys
from pathlib import Path

V0 = Path(sys.argv[1])
SUBS = [
    ("5k_German_frequent_words(deu-rus).csv", "De_Ru.csv"), ("Words_deu-rus_v1.csv", "De_Ru.csv"),
    ("5k_Oxford_eng_words.csv", "British_en.csv"), ("150k_ANC_eng_words_couted.csv", "American_en.csv"),
    ("5k Oxford English Words", "British English Words"), ("5k Oxford Englische Wörter", "Britische Englische Wörter"),
    ("5k Oxford English words", "British English words"),
    ("150k American", "American"), ("150k Amerikanische", "Amerikanische"), ("150k Американских", "Американских"),
    ("5k German Words", "German Words"), ("5k German words", "German words"), ("5k Deutsche Wörter", "Deutsche Wörter"),
    ("5k Немецких слов", "Немецких слов"),
    ("**5k Wörter**", "**Deutsch**"), ("**5k words** (Oxford English Words)", "**British** (British English Words)"),
    ("**5k words** (Oxford Englische Wörter)", "**British** (Britische Englische Wörter)"),
    ("**5k words** (Оксфордские английские слова)", "**British** (Британские английские слова)"),
    ("**150k words**", "**American**"),
    ("5k Оксфордских английских слов", "Британских английских слов"), ("Оксфордских английских", "британских английских"),
    ("Oxford englische", "britische englische"), ("Oxford Englische", "Britische Englische"), ("Oxford English", "British English"),
    ("(German, Oxford, American, Custom)", "(German, British, American, Custom)"),
    ("(Deutsch, Oxford, Amerikanisch, Custom)", "(Deutsch, Britisch, Amerikanisch, Custom)"),
    ("Oxford", "British"),
    ("ca. 4500 deutschen, 5000 britisch englischen und", "je 200 (Demo) deutschen, britisch englischen und"),
    ("150k amerikanisch englischen", "amerikanisch englischen"),
]
REGEX = [(r"\b(5,000|150,000|5\.000|150\.000)\b", "200 (demo)"), (r"die (5000|150000) von", "die 200 (Demo) von")]
BANNER = ("> The data files are named neutrally (`De_Ru.csv`, `British_en.csv`, `American_en.csv`); the content is the demo\n"
          "> (CC BY 4.0, built by `obvious_tools/make_demo_v0.py` from the same selection as the later versions). The complete dictionaries are not published.\n")

for ver in ("v.0.5.0", "v.0.8.0"):
    p = V0 / ver / "README.md"
    lines = p.read_text(encoding="utf-8").split("\n")
    out = []
    for i, l in enumerate(lines):
        if l.startswith("> The file names ("):
            continue  # old two-line note, replaced below
        if l.startswith("> (CC BY 4.0, built by"):
            out.append(BANNER.rstrip("\n").split("\n")[0])
            out.append(BANNER.rstrip("\n").split("\n")[1])
            continue
        for a, b in SUBS:
            l = l.replace(a, b)
        for a, b in REGEX:
            l = re.sub(a, b, l)
        out.append(l)
    p.write_text("\n".join(out), encoding="utf-8")
    print(ver, "done")
