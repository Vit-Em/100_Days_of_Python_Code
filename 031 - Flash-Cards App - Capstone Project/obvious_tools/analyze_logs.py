"""Summary of the phone metrics logs: python3 -I analyze_logs.py <dir> <cold-start glob> <session files...>"""
import glob
import collections
import statistics as st
import sys
import os
d0 = sys.argv[1]


def rd(f):
    d = collections.defaultdict(list)
    for l in open(os.path.join(d0, f), encoding='utf-8'):
        p = l.rstrip('\n').split('\t')
        if len(p) > 3:
            try: d[p[2]].append(float(p[3]))
            except ValueError: d[p[2]].append(p[3])
    return d


cold = [os.path.basename(x) for x in sorted(glob.glob(os.path.join(d0, sys.argv[2])))]
print('cold starts', len(cold))
for k in ('session_start', 'ready_ms', 'first_card_ms', 'first_draw_ms'):
    v = [rd(f)[k][0] for f in cold if rd(f)[k]]
    if v: print(k, len(v), [round(x) for x in v], 'med', round(st.median(v)))
for f in sys.argv[3:]:
    d = rd(f)
    print('==', f, sum(len(v) for v in d.values()), 'lines')
    for k, v in sorted(d.items()):
        n = [x for x in v if isinstance(x, float)]
        s = f'med {st.median(n):.2f} p95 {sorted(n)[max(0, int(len(n) * .95) - 1)]:.2f} max {max(n):.2f}' if n else str(v[:2])
        print(' ', k, len(v), s)
