"""v.0 pipeline: replaces part-of-speech tags (NN, VB, ...) by German names."""
import pandas as pd
import os
import sys

# Absoluter Pfad des Skripts
sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), "common"))  # -I drops the script dir
from data_paths import WORK  # noqa: E402

W = str(WORK)  # inputs and outputs of the pipeline (031/.env FLASHCARDS_WORK)
csv_file_path = os.path.join(W, "tabelle_mit_wortarten.csv")

# Mapping für deutsche Begriffe
deutsch_mapping = {
    "NOUN": "Substantiv",
    "VERB": "Verb",
    "ADJ": "Adjektiv",
    "ADV": "Adverb",
    "DET": "Artikel",
    "PRON": "Pronomen",
    "PROPN": "Eigenname",
    "CONJ": "Konjunktion",
    "SCONJ": "Subjunktion",
    "NUM": "Numeral",
    "PART": "Partikel",
    "PUNCT": "Satzzeichen",
    "SYM": "Symbol",
    "X": "Sonstiges",
}

# Mapping für russische Begriffe
russisch_mapping = {
    "NOUN": "существительное",
    "VERB": "глагол",
    "ADJ": "прилагательное",
    "ADV": "наречие",
    "DET": "артикль",
    "PRON": "местоимение",
    "PROPN": "имя собственное",
    "CONJ": "союз",
    "SCONJ": "подчинительный союз",
    "NUM": "числительное",
    "PART": "частица",
    "PUNCT": "знак препинания",
    "SYM": "символ",
    "X": "прочее",
}


# Funktion zur Ersetzung der Abkürzungen durch Begriffe
def acronyme_ersetzen(tabelle):
    # Ersetzen der deutschen Wortarten
    tabelle["Wortart_de_grob"] = (
        tabelle["Wortart_de_grob"].map(deutsch_mapping).fillna("Unbekannt")
    )
    tabelle["Wortart_de_fein"] = (
        tabelle["Wortart_de_fein"].map(deutsch_mapping).fillna("Unbekannt")
    )

    # Ersetzen der russischen Wortarten
    tabelle["Wortart_ru_grob"] = (
        tabelle["Wortart_ru_grob"].map(russisch_mapping).fillna("Неизвестно")
    )
    tabelle["Wortart_ru_fein"] = (
        tabelle["Wortart_ru_fein"].map(russisch_mapping).fillna("Неизвестно")
    )

    return tabelle


# Überprüfen, ob die Datei existiert
if not os.path.isfile(csv_file_path):
    print(f"Fehler: Die Datei '{csv_file_path}' wurde nicht gefunden.")
    exit()

# Tabelle einlesen
tabelle = pd.read_csv(csv_file_path, encoding="utf-8")

# Kryptische Abkürzungen durch Begriffe ersetzen
tabelle = acronyme_ersetzen(tabelle)

# Aktualisierte Tabelle speichern
neue_csv_datei = os.path.join(W, "tabelle_mit_übersetzten_wortarten.csv")
tabelle.to_csv(neue_csv_datei, index=False, encoding="utf-8")

print(
    f"Die Tabelle wurde erfolgreich mit übersetzten Wortarten ergänzt und in '{neue_csv_datei}' gespeichert."
)
