"""Lists offensive words found as dictionary entries (for the content rating). Run: python3 -I scripts/check_profanity.py"""
import pathlib

root = pathlib.Path(__file__).resolve().parent.parent / "app/src/dictionaries/chunks"
PROFANITY = {"fuck", "fucking", "fucked", "fucker", "motherfucker", "shit", "bullshit", "bitch", "cunt", "asshole",
             "bastard", "dick", "pussy", "cock", "whore", "slut", "damn", "piss", "scheiße", "arschloch", "fick", "hure"}
SLURS = {"nigger", "niggers", "nigga", "faggot", "fag", "kike", "spic", "chink", "retard"}
SEXUAL = {"porn", "porno", "pornography", "orgasm", "masturbation", "blowjob", "dildo", "erotic"}

for folder in sorted(p for p in root.iterdir() if p.is_dir()):
    words = set()
    for chunk in folder.glob("*.tsv"):
        for line in chunk.read_text(encoding="utf-8").split("\n"):
            cols = line.split("\t")
            words.update(cols[i].strip().lower() for i in range(1, len(cols), 5))
    for name, group in (("profanity", PROFANITY), ("slurs", SLURS), ("sexual", SEXUAL)):
        found = sorted(words & group)
        print(f"{folder.name:10} {name:9} {len(found):2}: {', '.join(found)}")
