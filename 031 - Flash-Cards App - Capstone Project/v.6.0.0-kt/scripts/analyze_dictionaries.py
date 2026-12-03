"""Read-only check of the multi-set dictionary CSVs and the chunks. Run: python3 -I scripts/analyze_dictionaries.py"""
import collections, csv, pathlib

root = pathlib.Path(__file__).resolve().parent.parent / "dictionaries"
for name, chunk_dir in [("Words_deu-rus_v1", "De_Ru"), ("5k_Oxford_eng_words", "Oxford_en"), ("150k_ANC_eng_words_couted", "ANC_en")]:
    with open(root / f"{name}.csv", encoding="utf-8-sig", newline="") as f:
        header, *rows = list(csv.reader(f))
    print(f"\n=== {name}: {len(header)} columns, {len(rows)} rows, bad width: {sum(len(r) != len(header) for r in rows)}")
    sets = []
    for s in range(len(header) // 5):
        cells = [r[s * 5:s * 5 + 5] for r in rows if len(r) == len(header)]
        full = [c for c in cells if c[1].strip() and c[3].strip()]
        partial = sum(any(x.strip() for x in c) and not (c[1].strip() and c[3].strip()) for c in cells)
        weights = [float(c[0]) for c in full if c[0].strip()]
        steps = list(zip(weights, weights[1:]))
        order = "ascending" if all(a <= b for a, b in steps) else "descending" if all(a >= b for a, b in steps) else f"mixed ({sum(a > b for a, b in steps)} falls, {sum(a < b for a, b in steps)} rises)"
        words = collections.Counter(c[1] for c in full)
        top = collections.Counter(weights).most_common(1)[0]
        print(f" set {header[s * 5]}: {len(full)} words, partial rows {partial}, no weight {len(full) - len(weights)}, weight {min(weights)}..{max(weights)} {order},"
              f" distinct weights {len(set(weights))}, biggest tie {int(top[1])}x{top[0]}, repeated words {sum(n - 1 for n in words.values())},"
              f" no part of speech {sum(not c[2].strip() or not c[4].strip() for c in full)}, longest part {max(len(c[2]) for c in full)}/{max(len(c[4]) for c in full)}")
        sets.append(full)
    key = lambda c: (c[1].strip(), c[2].strip(), c[3].strip())
    union = {key(c) for full in sets for c in full}
    print(f" cards after merging all sets: {len(union)} by word+part+translation, {len({(k[0], k[2]) for k in union})} by word+translation")
    print(f" exact duplicate rows inside a set: {[len(f) - len({key(c) for c in f}) for f in sets]}")
    if len(sets) > 1:
        a, b = ({c[1].lower() for c in x} for x in sets[:2])
        pa, pb = ({(c[1].lower(), c[3].lower()) for c in x} for x in sets[:2])
        print(f" overlap between sets: {len(a & b)} words, {len(pa & pb)} word+translation pairs")
    files = sorted((root / "chunks" / chunk_dir).glob("*.tsv"))
    lines = [l.split("\t") for p in files for l in p.read_text(encoding="utf-8").split("\n") if l]
    got = collections.Counter(tuple(l) for l in lines)
    print(f" chunks: {len(files)} files, {len(lines)} lines, columns {dict(collections.Counter(map(len, lines)))}")
    for s, full in enumerate(sets):
        pairs = [(c[1].strip(), c[3].strip()) for c in full]
        print(f"  set {s + 1} pairs found in chunks: {sum((collections.Counter(pairs) & got).values())}/{len(pairs)}; same order: {[tuple(l) for l in lines] == pairs}")
