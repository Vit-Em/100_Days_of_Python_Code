"""Counts how often the dictionary of the shown card (and so the badge: level and points) changes between two cards. Usage: python3 -I badge_switches.py <metrics.tsv>"""
import re
import sys
import collections
prev = None
switches = 0
n = 0
seq = []
for line in open(sys.argv[1], encoding='utf-8'):
    p = line.rstrip('\n').split('\t')
    if len(p) > 4 and p[2] == 'card_shown':
        m = re.match(r'(\w+) layer=(\w+).*?level=(\d+).*?points=(\d+)', p[4])
        if not m:
            continue
        d, layer, level, points = m.group(1), m.group(2), int(m.group(3)), int(m.group(4))
        n += 1
        key = (d, level, points // 10)
        if prev is not None and prev[0] != d:
            switches += 1
        seq.append((p[0][11:19], d, layer, level, points))
        prev = key
print('cards', n, 'dictionary switches', switches)
c = collections.Counter(d for _, d, *_ in seq)
print('by dictionary', dict(c))
for row in seq[:60]:
    print(*row)
