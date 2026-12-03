"""How many words reach "mastered" with the app's selection rules? Run: python3 -I scripts/simulate_mastered.py"""
import random

def run(answers, threshold, review_every, p_known=0.85):
    weight, mastered, seen = [1.0] * 500, 0, set()  # current pack
    previous, current_answered, offset = [], set(), 0
    for n in range(1, answers + 1):
        pool = list(range(offset, offset + 500)) + [i for i in previous if weight[i] >= 1.0]
        learning = [i for i in seen if threshold < weight[i] < 1.0]
        if review_every and n % review_every == 0 and learning:
            card = random.choice(learning)
        else:
            card = random.choices(pool, [weight[i] for i in pool])[0]
        before = weight[card]
        weight[card] = min(10, max(0.1, before * (0.8 if random.random() < p_known else 1.2)))
        seen.add(card)
        mastered += before > threshold >= weight[card]
        if card >= offset:
            current_answered.add(card)
        if len(current_answered) >= 301:  # next pack
            previous, offset, current_answered = list(range(offset, offset + 500)), offset + 500, set()
            weight += [1.0] * 500
    return mastered

random.seed(1)
for label, threshold, every in [("today: 3 net known (<=0.52)", 0.52, 0), ("2 net known (<=0.65)", 0.65, 0),
                                ("2 net known + every 5th card a review", 0.65, 5), ("3 net known + every 5th card a review", 0.52, 5)]:
    row = [sum(run(a, threshold, every) for _ in range(10)) / 10 for a in (50, 200, 1000)]
    print(f"{label:40} after 50: {row[0]:5.1f}   after 200: {row[1]:5.1f}   after 1000: {row[2]:6.1f}")
