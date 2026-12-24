"""Simulation of an ordinary player: how many words are 'hard' (weight > 1.0 / > 1.5 / ever missed) after N answers.
Model of the app: weight x0.8 (known) or x1.2 (unknown), 0.1..10; WordRound: a list of up to 50 answered words, each repeated 3 times
(gaps 10, 40, 150 cards), 'unknown' starts the repeats over, a full list with all repeats done is emptied (weights stay).
The player knows a new word with probability P_NEW, an already seen word with probability P_SEEN (it was shown before).
Usage: python3 -I sim_hard_words.py"""
import random

GAPS = (10, 40, 150)

def run(answers, p_new, p_seen, seed, close_every=None):
    rnd = random.Random(seed)
    weight, misses, seen = {}, {}, set()
    entries, clock, last_repeat, nxt = [], 0, False, 0
    for n in range(answers):
        if close_every and n and n % close_every == 0:
            entries, last_repeat = [], False  # the app was closed: the round list is lost, weights stay
        clock += 1
        rep = None
        if not last_repeat:
            due = [e for e in entries if e["done"] < 3 and e["due"] <= clock]
            rep = min(due, key=lambda e: e["due"]) if due else None
        last_repeat = rep is not None
        if rep:
            rep["due"] = clock + GAPS[rep["done"]]
            w = rep["w"]
        else:
            w = nxt
            nxt += 1
        known = rnd.random() < (p_seen if w in seen else p_new)
        seen.add(w)
        weight[w] = min(10.0, max(0.1, weight.get(w, 1.0) * (0.8 if known else 1.2)))
        if not known:
            misses[w] = misses.get(w, 0) + 1
        e = next((x for x in entries if x["w"] == w), None)
        if e is None:
            if len(entries) < 50:
                entries.append({"w": w, "done": 0, "due": clock + GAPS[0]})
        elif e["done"] < 3:
            e["done"] = e["done"] + 1 if known else 0
            if e["done"] < 3:
                e["due"] = clock + GAPS[e["done"]]
        if len(entries) >= 50 and all(x["done"] >= 3 for x in entries):
            entries = []
    return (sum(1 for v in weight.values() if v > 1.0), sum(1 for v in weight.values() if v > 1.5), sum(1 for v in misses.values() if v >= 1), len(weight))

for label, pn, ps, close in (("knows 70 % of new words", 0.7, 0.8, None), ("knows 50 % of new words", 0.5, 0.7, None), ("knows 70 %, closes the app every 100 answers", 0.7, 0.8, 100)):
    for n in (150, 300, 600):
        res = [run(n, pn, ps, s, close) for s in range(20)]
        avg = [sum(r[i] for r in res) / len(res) for i in range(4)]
        print(f"{label:46s} answers {n:4d}: weight>1.0: {avg[0]:5.1f}   weight>1.5: {avg[1]:4.1f}   ever missed: {avg[2]:5.1f}   words seen: {avg[3]:5.0f}")
