# Flash-Cards v.0.0.2

*[English](README.md) · [Русский](README.ru.md)*

Die Wurzel des Projekts: das erste Sprachkarten-Programm nach der Abschlussaufgabe des Kurses. Ein Fenster, ein Wörterbuch Deutsch→Russisch, ein ❌ und ein ✅.

![Programmfenster](images/FlashcardsHilfe_front_view.png)

![Demo-Animation](images/v0_0_2.webp)

## Start

```bash
pip install pandas        # Tkinter gehört zu Python (Linux: python3-tk)
python FlashCards_v.0.0.2.py
```

Das Skript findet seine Dateien über den eigenen Speicherort und lässt sich aus jedem Ordner starten.

## So funktioniert es

- **Karte:** vorne das deutsche Wort und seine Wortart, hinten das russische Wort und seine Wortart.
- **❌** der erste Klick dreht die Karte um, der zweite zählt das Wort als unbekannt und zeigt die nächste Karte.
- **✅** zählt das Wort als bekannt und zeigt die nächste Karte.
- **Timer** zwischen den Knöpfen: Sekunden für die aktuelle Karte; beginnt bei jeder Karte neu.
- **Zähler:** links unbekannt, rechts bekannt.
- **Gewichtete Auswahl:** häufige Wörter kommen öfter dran (Spalte `Weight`).
- **Statistik:** beim Schließen des Fensters kommt eine Zeile in `data/achievements.csv` (Datum, Uhrzeit, Dauer, richtig, falsch).
- **Hilfe:** der Link „Hilfe / Справка“ auf der Karte öffnet `help/FlashcardsHilfe.html` (Deutsch und Russisch; der Screenshot ist in die Seite eingebettet).

## Wörterbuch

Eine Datei, `De_Ru.csv`, Spalten `Weight,Word_1,Part_1,Word_2,Part_2` (beim Lesen in die ursprünglichen Spaltennamen des Programms umbenannt). Das Programm nimmt den ersten Satz, der sie enthält:

1. `$FLASHCARDS_DATA/v.0/v.0.0.2/data/` — das volle Wörterbuch (privat)
2. `031/dictionaries_and_tools/dictionaries/v.0/v.0.0.2/data/` — dasselbe, Standardort
3. `$FLASHCARDS_DEMO/v.0/v.0.0.2/data/`
4. `031/demo_dictionaries/v.0/v.0.0.2/data/` — die öffentliche Demo, 200 Karten

Für dieses einfache Wörterbuch wurde das Format CSV (Comma Separated Values) gewählt: Es enthält zwei Paare „Wort + Wortart“ (deutsch und russisch) und das Gewicht des deutschen Wortes bei der Auswahl.
Den vollen und den Demo-Satz schreibt `obvious_tools/make_dictionaries_v0.py` (im Arbeitsprojekt liegt es in `031/dictionaries_and_tools/tools/obvious_tools/`; `--full` für den vollen Satz). Das Gewicht stammt aus den Häufigkeiten in den Quellen: Leipzig Corpora Collection (CC BY 4.0), Google Books Ngram (CC BY 3.0), Tatoeba (CC BY 2.0 FR). Die deutsche Demo (`De_Ru.csv`, 200 Wörter: je 36 pro Niveau A1–C1 und 20 Abkürzungen) ist eine abgespeckte Präsentationsliste, von Hand geschrieben, mit geprüften Übersetzungen (CC BY-SA 4.0).

## Dateien

| | |
|---|---|
| `FlashCards_v.0.0.2.py` | das Programm |
| `images/` | Kartenseiten, Knöpfe, Screenshot der Hilfe |
| `help/FlashcardsHilfe.html` | Hilfe, DE/RU |
| `data/` | `achievements.csv` (entsteht beim ersten Schließen) |
| `umwandler.py` | einmaliger Konverter der ersten Häufigkeitsliste nach CSV (seine Eingabedatei gehört nicht mehr zum Projekt) |
