# Flash Cards v.0.8.0: ein Lernwerkzeug für viele Zwecke

![Demo-Animation](images/v0_8_0.webp)

*[English](README.md) · [Русский](README.ru.md)*

> **Die Wörterbücher liegen außerhalb des Codes.** Die App nimmt den vollen Satz (`$FLASHCARDS_DATA/v.0/v.0.8.0/data/` oder `031/dictionaries_and_tools/dictionaries/…`, privat), wenn er da ist, sonst die öffentliche Demo (`031/demo_dictionaries/v.0/v.0.8.0/data/`): drei Wörterbücher mit je 200 Karten (Deutsch-Russisch, Britisch-Englisch-Russisch, Amerikanisch-Englisch-Russisch) und eine Scherz-Demo-Datei `custom_dict.csv` mit 200 Karten, deren Fragen und Antworten bewusst erfunden sind (das echte Prüfungswörterbuch ist privat; nimm eine eigene Datei mit denselben Spalten). Die unten genannten Wortzahlen beschreiben die vollen Wörterbücher; die Spalten `Text_constants_*` fehlen in der Demo, es gelten die Standardwerte.
> Beide Sätze schreibt `obvious_tools/make_dictionaries_v0.py` (im Arbeitsprojekt: `031/dictionaries_and_tools/tools/obvious_tools/`; die Demo ist CC BY 4.0, `--full` schreibt den privaten Satz).
> Für diese Version weder Docker noch Buildozer starten: Es ist ein Desktop-Programm mit Tkinter und braucht beides nicht.

## Beschreibung

**Motivation.** Dieses Programm war mein erster Versuch, den FlashCards-Algorithmus an einen flexiblen beruflichen Lernprozess für russischsprachige Lernende anzupassen. Es ist auch die erste Version, die eigens dafür entwickelt wurde, zu einer eigenständigen Anwendung für Windows-Nutzer kompiliert zu werden (und im Prinzip auch für Apple macOS; beigelegt sind nur die Windows-Dateien `Flash_Cards_v.0.8.0.spec` und `build_exe_file.bat`). Die Build-Werkzeuge gehören nicht zum Paket: Bei Bedarf in der eigenen IDE mit pip oder uv installieren.

**Flash Cards v.0.8.0** ist ein **Lernprogramm für viele Zwecke** mit **4 verschiedenen Wörterbüchern** für einen flexiblen und umfassenden, durch Sprachtraining unterstützten Lernprozess. Die Anwendung unterstützt das Lernen von Deutsch, Englisch und eigenem Fachwortschatz mit russischen Übersetzungen.

### 🎯 Design für viele Zwecke
Das Programm lässt sich für verschiedene Lernziele einsetzen:
- **Allgemeine Sprachbildung** (Deutsch, Englisch)
- **Spezialisiertes Lernen** (frei wählbar: Recht, Medizin, Technik usw.; du erstellst dein eigenes Spezialwörterbuch)
- **Prüfungsvorbereitung** (Niveaus B1, B2, C1)
- **Berufliche Weiterbildung** (Business-Englisch, technische und juristische Terminologie)

### 📚 4 Wörterbücher zur Auswahl
- **🇩🇪 Deutsche Wörter** (Deutsch-Russisch), Niveau B1
- **🇬🇧 Britisch-englische Wörter** (Englisch-Russisch), Niveaus B1–C1
- **🇺🇸 Amerikanisch-englische Wörter** (Englisch-Russisch), umfassend
- **⚖️ Benutzerwörterbuch** (deutsche Rechtsbegriffe): juristische Fachterminologie für Angehörige von Sicherheitsdiensten

### ✨ Flexible Kombinationen
Alle 4 Wörterbücher sind gewöhnliche Tabellen, die du mit üblichen Office-Programmen bearbeiten und aktualisieren kannst, ohne das Programm anzufassen. Sie werden im Programm **unabhängig voneinander** ausgewählt und lassen sich in **beliebigen Kombinationen** zu persönlichen Lernprogrammen zusammenstellen.

### 🚀 Leistung und „intelligenter Algorithmus“
- **Progressives Laden mit O(1):** schneller Start mit intelligentem Laden in Portionen
- **Dynamische Aktivierung der Wörterbücher:** Umschalten in Echtzeit, ohne Neustart
- **Intelligenter Zeilenumbruch:** deutsche Silbentrennung mit pixelgenauer Breitenberechnung
- **Dynamische Gewichtung nach Inhalt:** komplexe Definitionen kommen öfter dran
- **Stabilisierte Schriftgrößen:** einheitlich lesbarer Text
- **Kurze Abhängigkeitsliste:** drei Pakete (siehe Installation)

Die Anwendung speichert Übungsstatistiken und hat eine moderne, modulare Architektur mit besserer Leistung und Bedienbarkeit.

## Projektstruktur

```
v.0.8.0/
├── Flash_Cards_v.0.8.0.py                      # Hauptmodul: Einstiegspunkt des Programms
├── Flash_Cards_v.0.8.0.spec                    # PyInstaller-Spezifikation (Windows-EXE)
├── build_exe_file.bat                          # baut die EXE unter Windows
├── modules/                                    # Ordner für einzelne Module
│   ├── gui.py                                  # GUI: Tkinter-Fenster, Canvas, Knöpfe usw.
│   ├── flashcard_config.py                     # Konfiguration: alle Konstanten und Einstellungen
│   ├── flashcard_text_renderer.py              # Textausgabe: dynamische Schriftgrößen und Zeilenumbruch
│   ├── flashcard_dictionary_manager.py         # Wörterbuchverwaltung: Laden und Verwalten
│   ├── flashcard_progressive_loader.py         # Progressives Laden für Leistung nach O(1)
│   ├── flashcard_card_display.py               # Kartenanzeige: Vorder- und Rückseite
│   ├── flashcard_timer_manager.py              # Timer: Messung der Reaktionszeit
│   ├── flashcard_checkbox_factory.py           # Checkbox-Fabrik: Erzeugung nach dem DRY-Prinzip
│   ├── statistics.py                           # Statistik: Speichern, Laden, Berechnen
│   ├── data_handler.py                         # Daten: Laden und Speichern der Wörterbücher (CSV)
│   ├── card_logic.py                           # Kartenlogik: Auswahl, Anzeige, Umdrehen
│   ├── tracing.py                              # Zentrales Tracing-Werkzeug
│   └── __init__.py                             # Macht 'modules' zu einem importierbaren Paket
├── data/                                       # Ordner für Daten
│   └── achievements.csv                        # Lernstatistik zur Selbstkontrolle und Motivation
├── images/                                     # Ordner für Bilder
│   ├── card_front.png                          # Vorderseite der Karte
│   ├── card_back.png                           # Rückseite der Karte
│   ├── right.png                               # Knopf „Ich weiß es“
│   ├── wrong.png                               # Knopf „Ich weiß es nicht“
│   ├── GER-RUS_icon.png                        # Symbol für deutsche Wörter
│   ├── ENG-RUS_icon.png                        # Symbol für britisch-englische Wörter
│   ├── USA-RUS_icon.png                        # Symbol für amerikanisch-englische Wörter
│   ├── LAW_icon.png                            # Symbol für das Benutzerwörterbuch
│   └── Program_icon.png                        # Programmsymbol
├── help/                                       # Ordner für Hilfedateien
│   └── FlashcardsHilfe_v080.html                    # Hilfedatei im HTML-Format
├── requirements.txt                            # Python-Abhängigkeiten
└── README.md                                   # Projektbeschreibung
```

### Module
*   **Flash_Cards_v.0.8.0.py**: startet die Anwendung und verbindet die Module
*   **modules/gui.py**: das Haupt-GUI-Modul mit modularem Aufbau
*   **modules/flashcard_config.py**: zentrale Konfiguration aller Konstanten und Einstellungen
*   **modules/flashcard_text_renderer.py**: dynamische Textausgabe mit automatischer Anpassung der Schriftgröße
*   **modules/flashcard_dictionary_manager.py**: Verwaltung und Laden der Wörterbücher
*   **modules/flashcard_card_display.py**: Darstellung von Vorder- und Rückseite der Karte
*   **modules/flashcard_timer_manager.py**: Timer-Verwaltung für die Messung der Reaktionszeit
*   **modules/flashcard_checkbox_factory.py**: Erzeugung der Checkboxen nach dem DRY-Prinzip
*   **modules/statistics.py**: Speichern und Verwalten der Lernstatistik
*   **modules/data_handler.py**: Laden und Speichern der CSV-Daten
*   **modules/card_logic.py**: Kartenlogik für die gewichtete Auswahl

### Daten
*   **De_Ru.csv**: deutscher Wortschatz (Deutsch-Russisch)
*   **British_en.csv**: britisch-englischer Wortschatz (Englisch-Russisch)
*   **American_en.csv**: amerikanisch-englischer Wortschatz (Englisch-Russisch)
*   **custom_dict.csv**: Benutzerwörterbuch (z. B. juristische Terminologie). Es unterstützt komplexe, mehrzeilige Inhalte und verwendet einen Tabulator (`\t`) als Trennzeichen. Nach jeder Änderung muss es mit dem Skript `preprocess_dictionaries.py` verarbeitet werden.
*   **data/achievements.csv**: Lernstatistik und Fortschrittsdaten

### Bilder
*   **images/card_front.png**, **images/card_back.png**: Vorder- und Rückseite der Karte
*   **images/right.png**, **images/wrong.png**: die Knöpfe „Ich weiß es“ und „Ich weiß es nicht“
*   **images/GER-RUS_icon.png**, **ENG-RUS_icon.png**, **USA-RUS_icon.png**: Symbole für deutsche, britische und amerikanische Wörter
*   **images/LAW_icon.png**: Symbol für das Benutzerwörterbuch
*   **images/Program_icon.png**: Programmsymbol

### Hilfedateien
*   **help/FlashcardsHilfe_v080.html**: Hilfedatei im HTML-Format (Deutsch, Russisch, Englisch)

## Installation

1. **Python 3.12+ installieren** (empfohlen)
2. **Virtuelle Umgebung anlegen**:
   ```bash
   python3 -m venv .venv
   source .venv/bin/activate  # Linux/Mac
   # oder
   .venv\Scripts\activate     # Windows
   ```
3. **Abhängigkeiten installieren**:
   ```bash
   pip install -r requirements.txt   # oder mit uv: uv pip install -r requirements.txt
   ```

   `requirements.txt`: pandas, pyphen (deutsche Silbentrennung), icecream (Tracing). Die Bibliotheken für das Netz (requests, beautifulsoup4, deep-translator) entfallen: Das Programm arbeitet vollständig offline (das Modul der früheren Online-Übersetzung liegt in den privaten Werkzeugen). Tkinter gehört zu Python (Linux: `python3-tk`).

## Verwendung

1. **Benutzerwörterbuch vorverarbeiten (falls geändert)**:
   Nach jeder Änderung von `custom_dict.csv` das Vorverarbeitungsskript ausführen. Es analysiert den Text und berechnet die beste Art der Anzeige.
   ```bash
   python ../../obvious_tools/preprocess_dictionaries.py
   ```
   (Im Arbeitsprojekt liegt das Skript in `031/dictionaries_and_tools/tools/obvious_tools/`.)

2. **Anwendung starten**:
   ```bash
   python Flash_Cards_v.0.8.0.py
   ```

3. **Wörterbücher auswählen**: Mit den Checkboxen lassen sich verschiedene Wörterbücher kombinieren:
   - 🇩🇪 **Deutsch** (deutsche Wörter)
   - 🇬🇧 **British** (britisch-englische Wörter)
   - 🇺🇸 **American** (amerikanisch-englische Wörter)
   - ⚖️ **custom dict** (Benutzerwörterbuch)

4. **Lernen**: Mit den Knöpfen „Ich weiß es“ und „Ich weiß es nicht“ markierst du deinen Fortschritt.

5. **Statistik**: Die Lernstatistik wird automatisch gespeichert.

## Leistungsverbesserungen

### 🚀 Progressives Laden mit O(1)
- **Schneller Start:** Zuerst werden nur 1.000 Einträge geladen, nicht das ganze Wörterbuch
- **Laden im Hintergrund:** alle 180 Sekunden eine neue Portion von 1.000 Einträgen, bis zu 10.000 Einträge pro Wörterbuch im Speicher, sodass das Lernen nie unterbrochen wird
- **Speicherschonend:** nur aktive Wörterbücher belegen Speicher
- **Dynamische Aktivierung:** Wörterbücher ohne Neustart umschalten

### 🧠 Intelligente Gewichtung nach Inhalt
- **Komplexe Definitionen:** je länger oder strukturierter die Antwort, desto höher das Gewicht ihrer Karte (bis zum etwa Sechsfachen des Grundgewichts)
- **Inhaltsanalyse:** Länge, Wortzahl, Aufzählungen und Paragraphenzeichen sowie typische juristische Begriffe werden automatisch erkannt
- **Ausgewogenes Lernen:** wichtige Begriffe kommen häufiger vor
- **Dynamische Anwendung:** Die Gewichte werden beim Laden des Wörterbuchs berechnet

### 📝 Verbesserte Textausgabe
- **Deutsche Silbentrennung:** korrektes Trennen von Wörtern mit der Bibliothek Pyphen
- **Umbruch nach Pixeln:** einheitliche Zeilenlängen unabhängig von der Wortlänge
- **Stabilisierte Schriften:** einheitlich lesbarer Text
- **Mehrzeilige Ausrichtung:** richtige vertikale Abstände bei komplexen Definitionen

## Neu in v.0.8.0

### ✅ Erweiterte Unterstützung für Benutzerwörterbücher
- **Komplexe Texte:** volle Unterstützung für mehrzeilige Absätze, Listen und komplexe Strukturen in `custom_dict.csv`, sodass detaillierte Inhalte wie juristische Texte oder technische Definitionen möglich sind.
- **Neues CSV-Format:** `custom_dict.csv` verwendet einen Tabulator (`\t`) als Trennzeichen, um komplexen Text mit Kommas und Semikolons zuverlässig zu verarbeiten.

### ✅ Vorverarbeitung für mehr Tempo
- **`preprocess_dictionaries.py`:** ein Werkzeug, das `custom_dict.csv` analysiert und für jede Karte die optimale Schriftgröße und das Layout im Voraus berechnet.
- **Schneller zur Laufzeit:** Weil die Darstellungsparameter vorab berechnet sind, spart sich die Anwendung teure Berechnungen im laufenden Betrieb und arbeitet flüssiger und schneller.

### ✅ Progressives Ladesystem
- **`flashcard_progressive_loader.py`:** ein neues Modul mit einem progressiven Ladesystem.
- **Startzeit O(1):** Die Anwendung startet sofort, unabhängig von der Größe der Wörterbücher.
- **Dynamisches Entdecken von Inhalten:** Der Loader findet und lädt im Hintergrund neue Inhalte, sodass das Lernen abwechslungsreich und ununterbrochen bleibt.
- **Speichereffizienz:** Nur aktive Wörterbücher belegen Speicher; der Loader arbeitet in Portionen von Einträgen.

### ✅ Verbessertes Tracing
- **`tracing.py`:** ein zentrales Tracing-Werkzeug zum Debuggen und Beobachten des Verhaltens der Anwendung.
- **Bedingtes Tracing:** Es lässt sich per Umgebungsvariable ein- oder ausschalten: detaillierte Einblicke, ohne im Normalbetrieb die Ausgabe zu überladen.

## Merkmale der Linie v.0.6.x

### ✅ Modulare Architektur
- **DRY- und SOLID-Prinzipien** umgesetzt
- **Funktionale Dateinamen** statt allgemeiner
- **Zentrale Konfiguration** aller Konstanten
- **Modulare Komponenten** für bessere Wartbarkeit

### ✅ Erweiterte Unterstützung von Wörterbüchern
- **4 Wörterbücher** zur Auswahl (Deutsch, Britisch, Amerikanisch, benutzerdefiniert)
- **Unabhängige Auswahl per Checkbox:** alle Kombinationen sind möglich
- **Benutzerwörterbuch** für Spezialgebiete (z. B. juristische Terminologie)
- **Dynamische Aktivierung der Wörterbücher:** Umschalten in Echtzeit ohne Neustart

### ✅ Technische Verbesserungen
- **Timer-Verwaltung** zur Messung der Reaktionszeit
- **Fehlerbehandlung** und Stabilität
- **Kurze Abhängigkeitsliste** (drei Pakete, darunter Pyphen)
- **Virtuelle Umgebung** für eine isolierte Installation
- **Progressives Laden** mit Hintergrund-Threads

## Herkunft der Wortlisten

Die ersten Recherchen und Versuche des Projekts liefen lokal mit den Wortlisten von Matthias Buchmeier, der Oxford-5000-Liste und dem American National Corpus (ANC). Diese Materialien wurden entfernt und durch offene Quellen ersetzt: Leipzig Corpora Collection (CC BY 4.0), Google Books Ngram (CC BY 3.0) und Tatoeba (CC BY 2.0 FR). Die deutsche Demo (`De_Ru.csv`, 200 Wörter: je 36 pro Niveau A1–C1 und 20 Abkürzungen) ist eine handgeschriebene Liste mit geprüften Übersetzungen (CC BY 4.0). Die Demo-Wörterbücher entstehen nur aus den offenen Quellen; die ursprünglichen Materialien gehören nicht zu diesem Repository.

## Lizenz

Dieses Projekt steht unter der [MIT-Lizenz](https://opensource.org/licenses/MIT).
