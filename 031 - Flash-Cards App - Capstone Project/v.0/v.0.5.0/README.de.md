# Flash-Cards v.0.5.0

*[English](README.md) · [Русский](README.ru.md)*

Die erste modulare Version: drei Wörterbücher zur Auswahl, gewichtete Auswahl nach Worthäufigkeit und Lernstatistik. Ein Desktop-Programm mit Tkinter.

![Programmfenster](images/FlashcardsHilfe_front_view.png)

## Start

```bash
pip install -r requirements.txt   # Tkinter gehört zu Python (Linux: python3-tk)
python Flash_Cards_v.0.5.0.py
```

Aus diesem Ordner starten (Bilder und Statistik werden relativ dazu gefunden).

## So funktioniert es

- **Wörterbücher:** die Häkchen oben wählen Deutsch, British English und American English (mehrere gleichzeitig).
- **Karte:** vorne Wort und Wortart, hinten die russische Übersetzung und ihre Wortart. Lange Einträge werden umbrochen und kleiner geschrieben.
- **❌** der erste Klick dreht die Karte um, der zweite zählt das Wort als unbekannt und zeigt die nächste Karte.
- **✅** zählt das Wort als bekannt und zeigt die nächste Karte.
- **Timer** zwischen den Knöpfen: Sekunden für die aktuelle Karte. **Zähler:** links unbekannt, rechts bekannt.
- **Gewichtete Auswahl:** häufige Wörter kommen öfter dran (Spalte `Weight`).
- **Statistik:** beim Schließen des Fensters kommt eine Zeile in `data/achievements.csv` (Datum, Uhrzeit, richtig, falsch, durchschnittliche Reaktionszeit bis ✅; „Übungsdauer“ bleibt in dieser Version `N/A`).
- **Hilfe:** der Link „Hilfe / Help / Справка“ über der Karte öffnet `help/FlashcardsHilfe.html` (Deutsch, Russisch, Englisch; Screenshots eingebettet).

## Wörterbücher

`De_Ru.csv`, `British_en.csv`, `American_en.csv`, Spalten `Weight,Word_1,Part_1,Word_2,Part_2`. Sie liegen außerhalb des Codes; das Programm nimmt den ersten Satz, der sie enthält:

1. `$FLASHCARDS_DATA/v.0/v.0.5.0/data/` — die vollen Wörterbücher (privat)
2. `031/dictionaries_and_tools/dictionaries/v.0/v.0.5.0/data/` — dieselben, Standardort
3. `$FLASHCARDS_DEMO/v.0/v.0.5.0/data/`
4. `031/demo_dictionaries/v.0/v.0.5.0/data/` — die öffentliche Demo, je 200 Karten

Beide Sätze schreibt `031/obvious_tools/make_dictionaries_v0.py` (`--full` für die vollen). Quellen: Leipzig Corpora Collection (CC BY 4.0), Google Books Ngram (CC BY 3.0), Tatoeba (CC BY 2.0 FR). Die deutsche Demo (`De_Ru.csv`, 200 Wörter: je 36 pro Niveau A1–C1 und 20 Abkürzungen) ist eine handgeschriebene Liste mit geprüften Übersetzungen (CC BY 4.0). Die ersten Versuche liefen mit den Wortlisten von Matthias Buchmeier, dem Oxford-Wörterbuch und dem American National Corpus (ANC); diese Materialien gehören nicht mehr zum Projekt.

## Dateien

| | |
|---|---|
| `Flash_Cards_v.0.5.0.py` | Start: lädt die Daten und öffnet das Fenster |
| `modules/gui.py` | Fenster, Karte, Knöpfe, Wörterbuchauswahl, Hilfe-Link |
| `modules/data_handler.py` | findet den Wörterbuchsatz und liest die CSV-Dateien |
| `modules/card_logic.py` | gewichtete Auswahl der nächsten Karte |
| `modules/statistics.py` | schreibt `data/achievements.csv` |
| `modules/translation_api.py` | die frühere Online-Übersetzung (Wiktionary/Google); heute ein Platzhalter: wird beim Start aufgerufen, liefert nichts, ohne Netz |
| `images/` | Kartenseiten, Knöpfe (PNG und SVG-Quellen), Screenshot der Hilfe |
| `help/FlashcardsHilfe.html` | Hilfe, DE/RU/EN |

Lizenz: MIT (siehe `031/LICENSE`).
