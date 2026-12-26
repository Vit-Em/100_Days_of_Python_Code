"""Writes the dictionaries of the old versions v.0.5.0 / v.0.8.0 (their own delimiters) and v.0.6.0 / v.0.6.1 (v.6 columns)
from the v.6 sources, for the demo set or for the full set, into <set>/v.0/<version>/data (data_paths.v0_data).

Usage: python3 -I make_dictionaries_v0.py [--full] [<out dir>]
  demo (default): <DEMO>/sources (200 cards each, CC BY 4.0) -> <DEMO>, equal weight for every card
  --full:         <SOURCES> = <FLASHCARDS_DATA>/v.6/sources (complete, private) -> <FLASHCARDS_DATA>, weights of the sources
The apps take the full set if it is there and the demo set otherwise (same file names: De_Ru.csv, British_en.csv, American_en.csv).
Deterministic, no randomness. custom_dict.csv of v.0.8.0 is the invented 200-card demo in both sets.
"""
import csv
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent / "common"))  # -I drops the script dir
from data_paths import DATA, DEMO as _DEMO, SOURCES, v0_data  # noqa: E402
from dictionary_set import DEMO_CARDS, NAMES as PROJECT_NAMES  # noqa: E402

FULL = "--full" in sys.argv[1:]
ARGS = [a for a in sys.argv[1:] if a != "--full"]
SRC = SOURCES if FULL else _DEMO / "sources"
OUT = Path(ARGS[0]) if ARGS else (DATA if FULL else _DEMO)
NAMES = {n: f"{n}.csv" for n in PROJECT_NAMES}
HEAD = ["Weight", "Word_1", "Part_1", "Word_2", "Part_2"]

def rows(name):
    with open(SRC / f"{name}.csv", newline="", encoding="utf-8") as f:
        r = list(csv.DictReader(f))
    if not FULL:
        assert len(r) == DEMO_CARDS, (name, len(r))
    # old apps draw by weight: the demo gives every card the same weight, the full set keeps the weights of the sources
    return [[x["Weight"] if FULL else "100"] + [x[c] for c in HEAD[1:]] for x in r]

THINGS = ["Zorbax-Kompass", "Glibberlampe", "Wurzelmixer", "Nebelklavier", "Quarkschleuder", "Mondstaubsauger", "Wolkenpumpe",
          "Sockenradar", "Pilzorchester", "Käsetrompete", "Eiswürfelkompass", "Schattenwaschmaschine", "Echo-Aquarium",
          "Brummkreisel", "Regenbogenzange", "Knopfvulkan", "Zahnradmärchen", "Pfützenuhr", "Löffelmagnet", "Bärtelmaschine"]
QA = [  # (question template, 20 absurd answers); the 10 templates x 20 items = 200 unique cards
 ("Wer hat „{t}“ erfunden?", ["Ein Walross namens Kurt", "Die Mondgenossenschaft", "Der Nachtwächter von Nirgendwo", "Eine sprechende Kartoffel", "Frau Dr. Wabernix", "Ein Komitee aus Wolken", "Der dritte Zwilling von Herrn Quast", "Niemand, es wuchs im Keller", "Ein Pinguin im Ruhestand", "Der Erfinder des Erfindens", "Eine Gruppe schlauer Socken", "Die Nebelkönigin", "Ein Schachtelmännchen", "Professor Plumps", "Das Orchester der Pilze", "Ein Besen mit Doktortitel", "Der Mond persönlich", "Ein Zufall mit Bart", "Die Dienstagsgesellschaft", "Ein sehr alter Keks"]),
 ("Wie viele Beine hat „{t}“?", ["Genau 17, aber nur bei Neumond", "Sieben und ein halbes", "Keine, es schwebt beleidigt", "Dreihundert, alle links", "Vier, davon zwei imaginär", "Es hat Flügel statt Beine", "Neun im Winter, null im Sommer", "Ein Bein und viel Hoffnung", "Zwölf, geliehen", "Beine sind hier verboten", "Pi Beine", "Acht, aber verknotet", "Eine Million, zählt niemand", "Zwei, nur sonntags", "Sechs, plus Reserve", "Das ist Betriebsgeheimnis", "Dreieinhalb", "Ein Dutzend Dutzend", "Minus drei", "Unbekannt, es wackelt"]),
 ("In welchem Jahr wurde „{t}“ verboten?", ["Im Jahr 3024 (rückwirkend)", "Nie, es ist unsichtbar erlaubt", "Im Jahr der zwei Dienstage", "1492 v. Mittag", "Im Jahr des großen Gähnens", "Gestern, aber vorsichtshalber", "Im Schaltjahr 31", "Erst nach der Erfindung der Zukunft", "Im Jahr des lila Schnees", "Zweimal, beide Male vergeblich", "Im Jahr 0, Datum ungültig", "Im Jahr der sprechenden Katzen", "Im Jahr 12 nach dem Käse", "Es wurde nur ernsthaft ermahnt", "Im Jahr des verlorenen Schlüssels", "In einem Jahr ohne Namen", "Im Jahr 2999 vor morgen", "Im Jahr des Hustens", "Im ewigen Frühling", "Im Jahr der falschen Uhr"]),
 ("Welche Farbe hat der Geschmack von „{t}“?", ["Quietschgrün mit Streifen", "Ein dunkles Dienstagsgrau", "Hellblau, aber salzig", "Durchsichtig und laut", "Das Orange der Stille", "Nach Zimt in Violett", "Rosa mit Schnupfen", "Schwarz wie ein Gähnen", "Senfgelb, wenn man pfeift", "Das Gold der Gummibärchen", "Türkis, leicht gekränkt", "Schimmelweiß", "Ein Rot, das nach links schmeckt", "Karierter Himmel", "Das Braun der Nacht", "Grünlich-sonntäglich", "Perlmutt mit Soße", "Hellgrau und freundlich", "Neonschlamm", "Farblos, aber stolz"]),
 ("Wo wird „{t}“ offiziell aufbewahrt?", ["In der Besenkammer des Mondes", "Hinter dem dritten Regenbogen", "Im Kühlschrank von Herrn Quast", "Unter einem sehr alten Sofa", "In einer Wolke auf Pfand", "Im Museum der verlorenen Socken", "Im Keller der Zeit", "Auf dem Dach des Dienstags", "In einer Teekanne ohne Boden", "Bei der Fundstelle für Träume", "Im Schatten eines Zweifels", "In einer Schublade aus Nebel", "Im Nordpol-Archiv", "In einem hohlen Gähnen", "Am Ende des Gartenschlauchs", "In der Tasche des Weihnachtsmanns (Dienstreise)", "Im Aquarium der Gedanken", "Im Rathaus der Pilze", "In der Mitte von Nirgendwo", "Im Brotkasten der Weltgeschichte"]),
 ("Wie wird „{t}“ korrekt ausgesprochen?", ["Mit geschlossenen Ohren", "Rückwärts und ein bisschen flüsternd", "Wie ein niesender Frosch", "Gar nicht, man summt es", "Im Dreivierteltakt", "Mit einem Löffel im Mund", "Wie ein Gähnen in Moll", "Singend, aber falsch", "Auf Zehenspitzen", "Wie eine zufallende Tür", "Mit dem rechten Ellbogen", "Ohne Vokale, mit Gefühl", "Von hinten nach vorne", "Wie ein höflicher Donner", "Mit Pausen im Plural", "Mit Honig im Hals", "Wie eine müde Kaffeemaschine", "Nach Gehör, aber ohne Gehör", "Laut, aber leise", "So wie es geschrieben wird, nur anders"]),
 ("Wovor schützt „{t}“?", ["Vor zu viel Dienstag", "Vor sprechenden Regenschirmen", "Vor unerwartetem Konfetti", "Vor dem Montag, bedingt", "Vor Schnupfen auf dem Mond", "Vor schlecht gelaunten Wolken", "Vor Mücken mit Doktortitel", "Vor der Rückkehr der Dinosaurier-Socke", "Vor Langeweile in Pfützen", "Vor falschen Sonntagen", "Vor Gedanken mit Zacken", "Vor dem Gähnen der Zukunft", "Vor allem, außer vor sich selbst", "Vor kalten Füßen im Traum", "Vor Spinat mit Absicht", "Vor Nebel mit Meinung", "Vor zu hohen Bergen im Keller", "Vor Besuch aus der Zukunft", "Vor Pilzen mit Plänen", "Vor nichts, aber elegant"]),
 ("Was passiert, wenn man „{t}“ gießt?", ["Es beginnt zu singen", "Es wird dienstags größer", "Es blüht in Karo", "Es stellt Rückfragen", "Es wird kurz durchsichtig", "Nichts, es ist beleidigt", "Es wächst nach innen", "Es verlangt ein Taschentuch", "Es tanzt langsam im Kreis", "Es duftet nach Montag", "Es erfindet ein Gerücht", "Es wird zur Pfütze mit Namen", "Es schmilzt zu einem Gedanken", "Es wirft Schatten ohne Licht", "Es kündigt freundlich", "Es verwandelt sich in Gelee", "Es spricht rückwärts", "Es trägt plötzlich einen Hut", "Es bittet um Tee", "Es wird lauter, aber kleiner"]),
 ("Wer darf „{t}“ ohne Genehmigung benutzen?", ["Nur Wesen mit drei Schatten", "Jeder, der laut genug niest", "Der Mond, aber nur halb", "Menschen, die rückwärts denken", "Katzen mit Führerschein", "Alle, die Dienstag heißen", "Niemand, es benutzt sich selbst", "Wer eine Banane grüßt", "Pilze ab zwölf Jahren", "Wer ein Echo adoptiert hat", "Nur der Nachtwächter von Nirgendwo", "Wer im Sitzen schweben kann", "Fische mit Hut", "Wolken mit Bewährung", "Jeder mit Sockenerlaubnis", "Wer den Käse versteht", "Die Dienstagsgesellschaft", "Nur Kinder der Zukunft", "Wer sich nicht erinnert", "Nur Besen im Dienst"]),
 ("Wie viel kostet „{t}“ auf dem Mond?", ["Drei Kekse und ein Gähnen", "Zwölf Echos", "Ein Dienstag, gebraucht", "Genau einen Gedanken", "Sieben Pfützen", "Eine Wolke auf Raten", "Vierzig Socken, links", "Nichts, nur Zeit", "Einen halben Regenbogen", "Zwei Löffel Nebel", "Fünf Sonntage", "Einen Pinguin im Tausch", "Eine Million Hoffnungen", "Ein Gramm Schatten", "Neun Pilze und ein Lächeln", "Ein Glas Dunkelheit", "Einen Kuss vom Mond", "Ein Paar Beine, gebraucht", "Eine Tüte Konfetti", "Unbezahlbar, aber im Angebot"]),
]

def custom():
    out = []
    for q, answers in QA:
        for i, t in enumerate(THINGS):
            out.append(["100", q.format(t=t), "DEMO – erfundene Frage", answers[(i * 7 + len(out)) % 20], "DEMO – erfundene Antwort"])
    assert len(out) == DEMO_CARDS and len({r[1] for r in out}) == DEMO_CARDS
    return out

def write(path, delim, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    with open(path, "w", newline="", encoding="utf-8") as f:
        w = csv.writer(f, delimiter=delim, lineterminator="\n")
        w.writerow(HEAD)
        w.writerows(data)

TARGETS = {"v.0.0.2": ",", "v.0.5.0": ",", "v.0.8.0": "\t"}
ONLY_DE_RU = ("v.0.0.2",)  # the original program has one German-Russian dictionary
SAME_AS_V6 = ("v.0.6.0", "v.0.6.1")  # read the v.6 columns
for ver, delim in TARGETS.items():
    base = v0_data(OUT, ver)
    for name, fn in NAMES.items():
        if ver not in ONLY_DE_RU or fn == "De_Ru.csv":
            write(base / fn, delim, rows(name))
    if ver == "v.0.8.0":
        write(base / "custom_dict.csv", delim, custom())
    print(ver, "ok", base)
for ver in SAME_AS_V6:
    base = v0_data(OUT, ver)
    base.mkdir(parents=True, exist_ok=True)
    for name, fn in NAMES.items():
        # never copy the source file: its Weight column is the row position (0 = rarest), and these apps draw with
        # random.choices(weights=...), so weight 0 would never come up; rows() gives the demo equal weights and drops the 2025 columns of the full set
        write(base / fn, ",", rows(name))
    print(ver, "ok", base)
