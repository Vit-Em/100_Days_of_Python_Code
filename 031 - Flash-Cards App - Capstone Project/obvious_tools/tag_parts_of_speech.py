"""v.0 pipeline: tags every word of a table with its part of speech (spaCy)."""
import spacy
import pandas as pd
import os
import sys

# Absoluter Pfad zum Skriptverzeichnis
sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), "common"))  # -I drops the script dir
from data_paths import WORK  # noqa: E402

W = str(WORK)  # inputs and outputs of the pipeline (031/.env FLASHCARDS_WORK)

# Absoluter Pfad zur CSV-Datei
csv_file_path = os.path.join(
    W, "german_words.csv"
)

# Überprüfen, ob die Datei existiert
if not os.path.isfile(csv_file_path):
    print(f"Fehler: Die Datei '{csv_file_path}' wurde nicht gefunden.")
    exit()

# Laden der deutschen und russischen spaCy-Modelle
try:
    nlp_de = spacy.load("de_core_news_sm")
except OSError:
    print("Deutsches Sprachmodell nicht gefunden. Bitte installieren.")
    exit()

try:
    nlp_ru = spacy.load("ru_core_news_sm")
except OSError:
    print("Russisches Sprachmodell nicht gefunden. Bitte installieren.")
    exit()

# Einlesen der Tabelle in einen Pandas DataFrame
tabelle = pd.read_csv(csv_file_path, encoding="utf-8")


# Funktion zur Verarbeitung eines Wortes mit spaCy
def wortart_bestimmen(wort, sprache):
    if isinstance(wort, str):
        if sprache == "de":
            doc = nlp_de(wort)
        elif sprache == "ru":
            doc = nlp_ru(wort)
        else:
            return None, None
        if doc:
            return doc[0].pos_, doc[0].tag_
        else:
            return None, None
    return None, None


# Anwenden der Funktion auf Deutsch und Russisch
tabelle["Wortart_de_grob"], tabelle["Wortart_de_fein"] = zip(
    *tabelle["Deutsch"].apply(lambda x: wortart_bestimmen(x, "de"))
)
tabelle["Wortart_ru_grob"], tabelle["Wortart_ru_fein"] = zip(
    *tabelle["Russisch"].apply(lambda x: wortart_bestimmen(x, "ru"))
)

# Speichern der aktualisierten Tabelle
tabelle.to_csv(os.path.join(W, "tabelle_mit_wortarten.csv"), index=False, encoding="utf-8")
print("Die Tabelle wurde erfolgreich mit Wortarten ergänzt.")
