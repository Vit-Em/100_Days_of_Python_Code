#!/usr/bin/env python3
"""Simulates the app's learning loop to check the audit of 2026-12-07 (points, levels, exams, unique words).

Rules copied from the app: card weight x0.8 on Known / x1.2 on Unknown (0.1..10), mastered at weight <= 0.65, the pool is the
current pack of 500 plus the unmastered words of the previous pack, the next card is weighted random by weight, the session
round (50 words, 3 repeats after about 10, 40 and 150 cards, never two repeats in a row), the next pack opens after 301
different answered words, 1 point per Known answer, a level per 10 points.

The learner: each word has a recognition chance r (start: spread around `mean`); Known with probability r; every exposure
raises r by LEARN * (1 - r). The "farmer" swipes Known on everything.
Usage: python3 -I sim_motivation.py
"""
import random

PART = 500
SEEDS = 6  # runs per case; the pure-Python loop is slow
GAPS = (10, 40, 150)


def run(mean, learn, farmer, target_points, seed):
    rnd = random.Random(seed)
    r = {}
    weight = {}
    seen = set()
    entries = []  # [word, done, due]
    clock = 0
    last_repeat = False
    shown = None
    part = 0
    answered_in_part = set()
    points = answers = mastered_events = 0
    mastered = set()
    ge = [0] * (target_points // 10 + 2)  # answers needed to reach each level
    while points < target_points:
        clock += 1
        pool = [w for w in range(part * PART, (part + 1) * PART)] + [
            w for w in range(max(0, (part - 1)) * PART, part * PART) if part > 0 and weight.get(w, 1.0) >= 1.0
        ]
        repeat = None
        if not last_repeat:
            due = [e for e in entries if e[1] < 3 and e[2] <= clock and e[0] != shown]
            if due:
                repeat = min(due, key=lambda e: e[2])
        last_repeat = repeat is not None
        if repeat:
            repeat[2] = clock + GAPS[repeat[1]]
            word = repeat[0]
        else:
            total = sum(weight.get(w, 1.0) for w in pool)
            x = rnd.random() * total
            word = pool[-1]
            for w in pool:
                x -= weight.get(w, 1.0)
                if x <= 0:
                    word = w
                    break
        shown = word
        if word not in r:
            r[word] = min(0.99, max(0.01, rnd.gauss(mean, 0.25)))
        known = True if farmer else rnd.random() < r[word]
        r[word] += learn * (1 - r[word])
        before = weight.get(word, 1.0)
        weight[word] = min(10.0, max(0.1, before * (0.8 if known else 1.2)))
        if before > 0.65 >= weight[word]:
            mastered_events += 1
        if weight[word] <= 0.65:
            mastered.add(word)
        else:
            mastered.discard(word)
        seen.add(word)
        answers += 1
        if known:
            points += 1
            if points % 10 == 0:
                ge[points // 10] = answers
        # session round
        entry = next((e for e in entries if e[0] == word), None)
        if entry is None:
            if len(entries) < 50:
                entries.append([word, 0, clock + GAPS[0]])
        elif entry[1] < 3:
            entry[1] = entry[1] + 1 if known else 0
            if entry[1] < 3:
                entry[2] = clock + GAPS[entry[1]]
        if len(entries) >= 50 and all(e[1] >= 3 for e in entries):
            entries.clear()
        # next pack
        if part * PART <= word < (part + 1) * PART:
            answered_in_part.add(word)
        if len(answered_in_part) >= 301:
            part += 1
            answered_in_part = set()
    return answers, len(seen), len(mastered), ge


def avg(values):
    return sum(values) / len(values)


if __name__ == "__main__":
    print("Points -> unique words seen / mastered words (weight <= 0.65), answers needed")
    print("learner (mean recognition, learn rate)       | level 100 = 1000 points                    | level 20 = 200 points")
    for name, mean, learn, farmer in (
        ("beginner      (r0 0.2, learn 0.15)", 0.2, 0.15, False),
        ("average       (r0 0.5, learn 0.15)", 0.5, 0.15, False),
        ("strong        (r0 0.8, learn 0.15)", 0.8, 0.15, False),
        ("slow learner  (r0 0.3, learn 0.05)", 0.3, 0.05, False),
        ("farmer        (always Known)      ", 0.5, 0.0, True),
    ):
        res = {t: [run(mean, learn, farmer, t, seed) for seed in range(SEEDS)] for t in (200, 1000)}
        a, s, m, _ = zip(*res[1000])
        a2, s2, m2, _ = zip(*res[200])
        print(f"{name} | answers {avg(a):6.0f}  unique {avg(s):5.0f}  mastered {avg(m):5.0f} | answers {avg(a2):5.0f}  unique {avg(s2):4.0f}  mastered {avg(m2):4.0f}")
    print()
    print("Time per level (minutes) and an exam every N minutes, for the average learner at different paces:")
    a, s, m, ge = zip(*[run(0.5, 0.15, False, 1000, seed) for seed in range(SEEDS)])
    per_point = avg(a) / 1000  # answers per point
    for pace in (120, 40, 25, 15):
        minutes_per_level = 10 * per_point / pace
        print(f"  {pace:3d} answers/min: {minutes_per_level:4.1f} min per level, 1000 points in {avg(a) / pace:5.0f} min "
              f"({avg(a) / pace / 60:4.1f} h)")
