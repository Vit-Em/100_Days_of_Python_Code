"""v.0 pipeline: turns a plain word list into a CSV table."""
import csv
import os
import sys

sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), "common"))  # -I drops the script dir
from data_paths import WORK  # noqa: E402

W = str(WORK)  # inputs and outputs of the pipeline (031/.env FLASHCARDS_WORK)

# Dateipfade
input_file = os.path.join(W, "english_word_list.txt")
output_file = os.path.join(W, "german_words.csv")

# Datenstruktur erstellen
data = []

# Lesen der Eingabedatei
with open(input_file, "r", encoding="utf-8") as file:
    content = file.read()

# Aufteilen in Elemente (basierend auf Leerzeichen)
elements = content.split()

# Die Elemente in Paare (Häufigkeit, Wort) umwandeln
for i in range(0, len(elements), 2):
    try:
        # Versuche, die Zahl zu lesen und das folgende Wort zuzuordnen
        frequency = int(elements[i])  # Stelle sicher, dass dies eine Zahl ist
        word = elements[i + 1]  # Hole das Wort
        data.append((word, frequency))
    except (ValueError, IndexError):
        # Ignoriert fehlerhafte Paare oder ungerade Datensätze
        print(f"Überspringe ungültiges Paar: {elements[i : i + 2]}")

# Schreiben in die CSV-Datei
with open(output_file, "w", newline="", encoding="utf-8") as csvfile:
    writer = csv.writer(csvfile)
    writer.writerow(["Word", "Frequency"])  # Überschriften
    writer.writerows(data)

print(f"Datei erfolgreich in {output_file} umgewandelt.")
