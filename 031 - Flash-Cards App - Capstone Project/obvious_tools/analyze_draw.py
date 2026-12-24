"""Analysis of the draw from the metrics log (card_shown / card_answer). Usage: python3 -I analyze_draw.py <metrics.tsv>"""
import sys
import collections

rows = [l.rstrip('\n').split('\t') for l in open(sys.argv[1], encoding='utf-8')]
shown, answers = [], []
for r in rows:
    if len(r) < 4:
        continue
    if r[2] == 'card_shown':
        d = dict(kv.split('=', 1) for kv in r[4].split() if '=' in kv)
        d['src'] = r[4].split()[0]
        d['rank'] = int(float(r[3]))
        shown.append(d)
    elif r[2] == 'card_answer':
        answers.append((r[3], r[4]))
print('shown', len(shown), 'answers', len(answers))
win = [d for d in shown if d['layer'] == 'window']
deck = [d for d in shown if d['layer'] == 'deck']
print('window', len(win), 'deck', len(deck), 'deck share', round(len(deck) / max(1, len(shown)), 3))
for src in sorted({d['src'] for d in win}):
    w = [d for d in win if d['src'] == src]
    ranks = [d['rank'] for d in w]
    parts = collections.Counter(int(d['part']) for d in w)
    lv = [int(d['level']) for d in w]
    print(f"{src}: {len(w)} cards, level {min(lv)}..{max(lv)}, rank max {max(ranks)}, parts {dict(sorted(parts.items()))}, winPart {sorted({int(d['winPart']) for d in w})}")
    out = [d for d in w if int(d['part']) not in (int(d['winPart']) - 1, int(d['winPart']))]
    print('   outside window (part not current or previous):', len(out))
    acr = [d for d in w if int(d['acr']) > 0]
    wl = collections.Counter(int(d['wl']) for d in w)
    print('   acronym cards', len(acr), 'by step', dict(collections.Counter(int(d['acr']) for d in acr)), '| white list level of cards', dict(sorted(wl.items())))
    for step in sorted({int(d['step']) for d in w}):
        ws = [d for d in w if int(d['step']) == step]
        n_wl = sum(1 for d in ws if int(d['wl']) > 0)
        hi = sum(1 for d in ws if int(d['wl']) > step)
        print(f"   step {step}: {len(ws)} cards, in white list {n_wl}, white list level above the step {hi}, mean rank {sum(d['rank'] for d in ws)//len(ws)}")
for src in sorted({d['src'] for d in deck}):
    w = [d for d in deck if d['src'] == src]
    print(f"{src}: {len(w)} deck cards, {len({d['rank'] for d in w})} distinct, steps {dict(collections.Counter(int(d['step']) for d in w))}")
k = collections.Counter(a[0] for a in answers)
print('known share', round(k['1'] / max(1, len(answers)), 3), 'practice', sum('practice=true' in a[1] for a in answers))
