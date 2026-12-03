#!/usr/bin/env python3
"""Cleans the dictionaries and appends an independent 2025 group to the right of the original columns:
Weight_2025,Word_1_2025,Part_1_2025,Word_2_2025,Part_2_2025 (row i = i-th most frequent word of 2025).

Usage (in a venv with spaCy de/en models :
  build_2025_group.py <input dir> <corpus dir> <output dir>

Cleaning: one-letter rows are removed (except English "a" and "I"), as are rows that are not words.
Real words without a part of speech are tagged from corpus sentences, or dropped if the word has a tagged row.
Translations are reused from the dictionaries; missing ones come from translations_<lang>.tsv in the output dir.
"""
import collections
import csv
import io
import os
import re
import sys

WORD = re.compile(r"^[^\W\d_]+(?:(?:[-' /’]|\. )[^\W\d_]+)*['’]?$")
ONE_LETTER_OK = {"en": {"a", "i"}, "de": set()}
OCR = re.compile(r"^l[bcdfghkmnpqrstvwxz]")  # German subtitles: "lch" is "Ich" misread
NO_PART = {"", "unknown", "symbol", "foreign word", "possessive ending", "list item marker",
           "fehler", "zeichen", "sonderzeichen", "sonstiges"}
GROUP = ["Weight_2025", "Word_1_2025", "Part_1_2025", "Word_2_2025", "Part_2_2025"]
SAMPLES = 12  # sentences per word used to decide its part of speech

PENN = {"CC": "Coordinating conjunction", "CD": "Cardinal number", "DT": "Determiner",
        "EX": "Existential there", "IN": "Preposition or subordinating conjunction", "JJ": "Adjective",
        "JJR": "Adjective, comparative", "JJS": "Adjective, superlative", "MD": "Modal",
        "NN": "Noun, singular or mass", "NNS": "Noun, plural", "NNP": "Proper noun, singular",
        "NNPS": "Proper noun, plural", "PDT": "Predeterminer", "PRP": "Personal pronoun",
        "PRP$": "Possessive pronoun", "RB": "Adverb", "RBR": "Adverb, comparative",
        "RBS": "Adverb, superlative", "RP": "Particle", "TO": "to", "UH": "Interjection",
        "VB": "Verb, base form", "VBD": "Verb, past tense", "VBG": "Verb, gerund or present participle",
        "VBN": "Verb, past participle", "VBP": "Verb, non-3rd person singular present",
        "VBZ": "Verb, 3rd person singular present", "WDT": "Wh-determiner", "WP": "Wh-pronoun",
        "WP$": "Possessive wh-pronoun", "WRB": "Wh-adverb"}
SIMPLE_EN = {"NOUN": "noun", "PROPN": "proper noun", "VERB": "verb", "AUX": "verb", "ADJ": "adjective",
             "ADV": "adverb", "PRON": "pronoun", "DET": "determiner", "ADP": "preposition",
             "CCONJ": "conjunction", "SCONJ": "conjunction", "NUM": "number", "INTJ": "interjection",
             "PART": "particle"}
GERMAN = {"NOUN": "Substantiv", "PROPN": "Eigenname", "VERB": "Verb", "AUX": "Verb", "ADJ": "Adjektiv",
          "ADV": "Adverb", "PRON": "Pronomen", "DET": "Artikel", "ADP": "Präposition",
          "CCONJ": "Konjunktion", "SCONJ": "Subjunktion", "NUM": "Numeral", "INTJ": "Interjektion",
          "PART": "Partikel"}
RUSSIAN = {"noun": "существительное", "proper noun": "имя собственное", "verb": "глагол",
           "adjective": "прилагательное", "adverb": "наречие", "pronoun": "местоимение",
           "determiner": "определитель", "preposition": "предлог", "conjunction": "союз",
           "number": "числительное", "interjection": "междометие", "particle": "частица",
           "Cardinal number": "Количественное числительное"}


def parse(line):
    return next(csv.reader([line]))


def format_row(fields):
    buf = io.StringIO()
    csv.writer(buf, lineterminator="").writerow(fields)
    return buf.getvalue()


def bare(word):  # "bass1" and "grave (serious)" are the word itself
    return re.sub(r"\s*\(.*\)|(?<=\D)\d+$", "", word).strip().replace("’", "'")


def junk(word, lang):
    w = bare(word)
    if len(w) == 1:
        return w.lower() not in ONE_LETTER_OK[lang]
    return not WORD.match(w) or (lang == "de" and bool(OCR.match(w)))


def read_dictionary(path):
    """Returns header, eol and (original text without the old 2025 columns, row dict) pairs."""
    with open(path, encoding="utf-8", newline="") as f:
        lines = f.read().splitlines(keepends=True)
    eol = lines[0][len(lines[0].rstrip("\r\n")):]
    header = parse(lines[0].rstrip("\r\n"))
    old = header[-2:] == ["Count_2025", "Weight_2025"]
    if old:
        header = header[:-2]
    rows = []
    for line in lines[1:]:
        body = line.rstrip("\r\n")
        if old:
            body = body.rsplit(",", 2)[0]
        fields = parse(body)
        assert len(fields) == len(header), (path, body)
        rows.append((body, dict(zip(header, fields))))
    return header, eol, rows


def load_counts(path):
    counts = collections.Counter()
    with open(path, encoding="utf-8") as f:
        for line in f:
            p = line.rstrip("\r\n").split("\t")
            if len(p) >= 3:
                counts[p[1].replace("’", "'")] += int(p[2])
    return counts


def tag_words(nlp, sentences_path, words, lang):
    """word (lower case) -> (spaCy pos, tag, surface form), by majority over corpus sentences."""
    wanted = {w.lower() for w in words}
    seen = collections.Counter()
    picked = []
    with open(sentences_path, encoding="utf-8") as f:
        for line in f:
            text = line.rstrip("\r\n").split("\t", 1)[-1].replace("’", "'")
            hits = {t.lower() for t in re.findall(r"[^\W\d_]+(?:[-'][^\W\d_]+)*", text)} & wanted
            hits = {h for h in hits if seen[h] < SAMPLES}
            if hits:
                seen.update(hits)
                picked.append((text, hits))
    votes = collections.defaultdict(list)
    for doc, hits in nlp.pipe(picked, as_tuples=True, batch_size=256):
        for i, tok in enumerate(doc):
            # hyphenated words are split by spaCy, so rebuild them from the pieces
            end = i
            while end + 2 < len(doc) and doc[end + 1].text == "-" and not doc[end].whitespace_:
                end += 2
            if end > i:
                span = doc[i:end + 1].text
                if span.lower() in hits:
                    votes[span.lower()].append((doc[end].pos_, doc[end].tag_, span, i == 0))
            low = tok.text.lower()
            if low in hits:
                votes[low].append((tok.pos_, tok.tag_, tok.text, i == 0))
    result = {}
    for w, v in votes.items():
        v = [x for x in v if not x[3]] or v  # sentence starts say nothing about capitalisation
        pos, tag = collections.Counter((x[0], x[1]) for x in v).most_common(1)[0][0]
        form = collections.Counter(x[2] for x in v if x[0] == pos).most_common(1)[0][0]
        if lang == "de" and pos not in ("NOUN", "PROPN"):
            form = form.lower()
        result[w] = (pos, tag, form)
    return result


def part_name(style, pos, tag):
    if style == "penn":
        return PENN.get(tag)
    return (GERMAN if style == "de" else SIMPLE_EN).get(pos)


def translations(words, parts, sentences_path, out_dir, lang):
    """Reads translations_<lang>.tsv (word<TAB>Russian). Missing words go to todo_<lang>.tsv with
    their part of speech and a corpus sentence, and show as MISSING until they are filled in."""
    path = f"{out_dir}/translations_{lang}.tsv"
    done = {}
    if os.path.exists(path):
        with open(path, encoding="utf-8") as f:
            done = dict(l.rstrip("\n").split("\t", 1) for l in f if "\t" in l)
    todo = [w for w in words if not done.get(w)]
    examples = {}
    wanted = {w.lower(): w for w in todo}
    with open(sentences_path, encoding="utf-8") as f:
        for line in f:
            if not wanted:
                break
            text = line.rstrip("\r\n").split("\t", 1)[-1]
            if not 30 <= len(text) <= 90:
                continue
            for t in re.findall(r"[^\W\d_]+(?:[-'’][^\W\d_]+)*", text):
                key = t.lower().replace("’", "'")
                if key in wanted:
                    examples[wanted.pop(key)] = text
    with open(f"{out_dir}/todo_{lang}.tsv", "w", encoding="utf-8") as f:
        f.writelines(f"{w}\t{parts.get(w, '')}\t{examples.get(w, '')}\n" for w in todo)
    print(f"{lang}: {len(words)} new words, {len(todo)} without translation", flush=True)
    return collections.defaultdict(lambda: "MISSING", done)


def main(in_dir, corpus, out_dir):
    import spacy
    jobs = [("en", "eng", "en_core_web_sm", [("Oxford_en", "simple"), ("ANC_en", "penn")]),
            ("de", "deu", "de_core_news_sm", [("De_Ru", "de")])]
    for lang, code, model, files in jobs:
        nlp = spacy.load(model, disable=["parser", "ner", "lemmatizer"])
        counts = load_counts(f"{corpus}/{code}_news_2025_1M-words.txt")
        sentences = f"{corpus}/{code}_news_2025_1M-sentences.txt"
        lower = collections.Counter()
        for w, n in counts.items():
            lower[w.lower()] += n
        dicts = {name: read_dictionary(f"{in_dir}/{name}.csv") for name, _ in files}

        known = {}  # lower-case word -> best existing row with a part of speech and a translation
        for name, _ in files:
            for _, r in dicts[name][2]:
                if (junk(r["Word_1"], lang) or r["Part_1"].strip().lower() in NO_PART
                        or not r["Word_2"].strip() or "#" in r["Word_2"]):
                    continue
                key, score = bare(r["Word_1"]).lower(), float(r.get("Weight") or 0)
                old = known.get((name, key))
                if not old or score > old[0]:
                    known[(name, key)] = (score, r)

        # how many ranked words each file needs, and which corpus words are candidates
        ranked = [w for w, _ in lower.most_common()
                  if not junk(w, lang) and not w.endswith(("'s", "s'", "'"))]
        limit = {name: len(dicts[name][2]) for name, _ in files}
        # ANC: new words are translated only within the top 20000; below that only known words are listed
        depth = {name: 20000 if name == "ANC_en" else int(limit[name] * 1.5) for name, _ in files}
        untagged = {bare(r["Word_1"]).lower() for name, _ in files for _, r in dicts[name][2]
                    if r["Part_1"].strip().lower() in NO_PART and not junk(r["Word_1"], lang)
                    and (name, bare(r["Word_1"]).lower()) not in known}
        tags = tag_words(nlp, sentences, set(ranked[:max(depth.values())]) | untagged, lang)

        selected = {}
        for name, style in files:
            others = {k for (n, k) in known}
            chosen = []
            for i, w in enumerate(ranked):
                if len(chosen) >= limit[name]:
                    break
                own = known.get((name, w))
                if own:
                    r = own[1]
                    chosen.append((lower[w], bare(r["Word_1"]), r["Part_1"], r["Word_2"], r["Part_2"], False))
                elif i < depth[name] or (name == "ANC_en" and w in others):
                    if w not in tags:
                        if w not in others:
                            continue
                        found = nlp(w)[0]
                        tags[w] = (found.pos_, found.tag_, w)
                    pos, tag, form = tags[w]
                    part = part_name(style, pos, tag)
                    if not part:
                        continue
                    if lang == "en":
                        form = "I" if w == "i" else w
                    chosen.append((lower[w], form, part, None, None, True))
            selected[name] = chosen

        def source_translation(w):
            for (n, k), (_, r) in known.items():
                if k == w:
                    return r["Word_2"]

        index = {}
        for (n, k), (_, r) in known.items():
            index.setdefault(k, r["Word_2"])
        need = sorted({c[1] for cs in selected.values() for c in cs if c[5] and c[1].lower() not in index}
                      | {w for w in untagged if w not in index})
        parts = {c[1]: c[2] for cs in selected.values() for c in cs}
        fresh = translations(need, parts, sentences, out_dir, lang)

        review = {}
        for name, style in files:
            header, eol, rows = dicts[name]
            russian = collections.defaultdict(collections.Counter)
            for _, r in rows:
                if r["Part_2"].strip() and "#" not in r["Part_2"]:
                    russian[r["Part_1"]][r["Part_2"]] += 1

            def part_ru(part):
                return russian[part].most_common(1)[0][0] if russian[part] else RUSSIAN[part]

            kept, removed, tagged = [], [], 0
            for body, r in rows:
                key = bare(r["Word_1"]).lower()
                if junk(r["Word_1"], lang):
                    removed.append((body, "not a word"))
                elif r["Part_1"].strip().lower() in NO_PART:
                    part = key in tags and part_name(style, *tags[key][:2])
                    if (name, key) in known or not part:
                        removed.append((body, "no part of speech"))
                        continue
                    r.update(Part_1=part, Part_2=part_ru(part))
                    if not r["Word_2"].strip() or "#" in r["Word_2"]:
                        r["Word_2"] = index.get(key) or fresh[key]
                    kept.append(format_row([r[h] for h in header]))
                    tagged += 1
                else:
                    kept.append(body)

            group = []
            for count, word, part, ru, pru, new in selected[name][:len(kept)]:
                if new:
                    ru = index.get(word.lower()) or fresh[word]
                    pru = part_ru(part)
                    if word.lower() not in index:
                        review[word] = (count, word, part, ru, pru)
                group.append(format_row([count, word, part, ru, pru]))
            blank = "," * (len(GROUP) - 1)
            with open(f"{out_dir}/{name}.csv", "w", encoding="utf-8", newline="") as f:
                f.write(",".join(header + GROUP) + eol)
                for i, body in enumerate(kept):
                    f.write(body + "," + (group[i] if i < len(group) else blank) + eol)
            with open(f"{out_dir}/removed_{name}.csv", "w", encoding="utf-8") as f:
                f.writelines(f"{b}\t{why}\n" for b, why in removed)
            print(f"{name}: {len(rows)} rows -> {len(kept)} (removed {len(removed)}, tagged {tagged}); "
                  f"2025 group {len(group)} rows, {sum(c[5] for c in selected[name][:len(kept)])} not from this file",
                  flush=True)
        with open(f"{out_dir}/new_words_2025_{lang}.csv", "w", encoding="utf-8", newline="") as f:
            w = csv.writer(f)
            w.writerow(GROUP)
            w.writerows(sorted(review.values(), reverse=True))
        print(f"{lang}: {len(review)} newly translated words", flush=True)


def self_check():
    assert not junk("a", "en") and not junk("I", "en") and junk("s", "en") and junk("O", "de")
    assert not junk("bass1", "en") and junk("#ERROR!", "de") and junk("lch", "de") and not junk("ldl", "en")
    assert format_row(["a,b", "c"]) == '"a,b",c'


if __name__ == "__main__":
    self_check()
    main(*sys.argv[1:])
