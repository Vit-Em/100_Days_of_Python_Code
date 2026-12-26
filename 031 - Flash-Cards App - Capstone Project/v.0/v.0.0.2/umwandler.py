import csv

# Dateipfade
input_file = 'German Frequenttly Dic 1- 5000.txt'
output_file = 'german_frequent_words.csv'

# Datenstruktur erstellen
data = []

# Lesen der Eingabedatei
with open(input_file, 'r', encoding='utf-8') as file:
    content = file.read()

# Aufteilen in Elemente (basierend auf Leerzeichen)
elements = content.split()

# Die Elemente in Paare (Häufigkeit, Wort) umwandeln
for i in range(0, len(elements), 2):
    try:
# Versuche, die Zahl zu lesen und das folgende Wort zuzuordnen
        frequency = int(elements[i])   # Stelle sicher, dass dies eine Zahl ist
        word = elements[i + 1]  # Hole das Wort
        data.append((word, frequency))
    except (ValueError, IndexError): print(f"Überspringe ungültiges Paar: {elements[i:i + 2]}") # Ignoriert fehlerhafte Paare oder ungerade Datensätze
# Schreiben in die CSV-Datei
with open(output_file, 'w', newline='', encoding='utf-8') as csvfile:
    writer = csv.writer(csvfile)
    writer.writerow(["Word", "Frequency"])  # Überschriften
    writer.writerows(data)

print(f"Datei erfolgreich in {output_file} umgewandelt.")