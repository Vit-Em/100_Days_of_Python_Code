# Point of Tests v.1.0.0: ein Prüfungstrainer

![Demo-Animation](images/v1_0_0.webp)

*[English](README.md) · [Русский](README.ru.md)*

Python · Tkinter · pandas · pyphen · pytest · vollständig offline

> **Die Tests und Wörterbücher liegen außerhalb des Codes.** Das Programm nimmt jede Datei aus dem ersten Satz, der sie enthält (Einzelheiten im Abschnitt „Daten“): Die eigenen Prüfungsfragen und Wörterbücher des Autors sind privat; dieses Repository enthält einen kleinen öffentlichen Demo-Satz. Es wird nichts heruntergeladen: Das Programm nutzt das Netz nicht.

## Beschreibung

**Point of Tests v.1.0.0** ist ein spezialisiertes Lernwerkzeug zur Prüfungsvorbereitung mit Multiple-Choice-Fragen und Lernkartenmodi. Es ist aus dem Karteikarten-Kern der Versionen v.0.x gewachsen (progressives Laden, deutsche Silbentrennung), doch die Aufgabe ist eine andere: nicht nur Wörter, sondern Prüfungsfragen mit mehreren Antworten, ein mündlicher Teil mit verdeckter Antwort und eine Statistik für jede Art von Übung. Diese Version hat eine überarbeitete Architektur und aktualisierte Oberflächenkomponenten.

**Motivation.** Auf Bitten von Freunden habe ich noch einmal versucht, in Python eine plattformübergreifende Anwendung zu schreiben (zunächst für Windows). Gebraucht wurde ein umfassender Trainer zur Vorbereitung russischsprachiger Teilnehmer eines Kurses auf computergestützte Prüfungen. Meine kompakte Mehrfenster-Oberfläche in Python habe ich selbst als „Quick & Dirty“ eingestuft: es hat alle die gewünschten Funktionen, aber eine Oberfläche voller Kompromisse. Nachdem ich das Programm in Fortbildungskursen benutzt hatte, war mir jede Lust vergangen, Oberflächen, aber nicht das BackEnd-Logik in Python zu entwickeln.

### ✨ Hauptmerkmale
- **Trainingsmodi:**
  - **Schriftliche Tests:** Multiple-Choice-Fragen zum Üben für die Prüfung am Tablet (Ablauf und Fragen echter Prüfungen sind nachgebildet). Einzelne Wissensgebiete lassen sich auswählen.
  - **Mündliche Tests:** einzelne Fragen mit Ein- und Ausblenden der Antwort (auf dem FlashCards-Kern). Einzelne Wissensgebiete lassen sich auswählen.
  - **Lernkarten:** Die Checkbox „FlashCards-modus“ im Reiter „Mündliche Tests“ schaltet ihn auf Karten aus den Wörterbüchern um: das unveränderliche Basiswörterbuch (`default_dictionary.tsv`, Begriffe mit Erklärungen) und dein eigenes Wörterbuch (`words_pairs_de_ru.tsv`, im Programm bearbeitbar). Beide werden zusammen verwendet, ohne Filter nach Wissensgebieten.
- **Code-Architektur:**
  - **Strategie-Muster:** Die Testlogik führt ein `SessionManager`, der `TestLogic`-Strategien (`WrittenTestLogic`, `OralTestLogic`, `FlashcardTestLogic`) verwendet. So sind die Regeln jedes Testtyps von der Verwaltung des Sitzungszustands getrennt.
  - **Trennung von Oberfläche und Logik:** Die Reiterklassen (`WrittenTestsTab`, `OralTestsTab`) sind nur für die Darstellung zuständig. Die gesamte Sitzungslogik liegt beim zentralen `SessionManager`; der gemeinsame Teil beider Reiter steckt in der Basisklasse `BaseTestTab` (Schablonenmethode).
  - **Dauerhafte Sitzungen:** Die Hauptanwendung hält für jeden Test-Reiter eine eigene dauerhafte Sitzung, sodass beim Wechseln zwischen ihnen kein Fortschritt verloren geht.
- **Wörterbuch-Funktionen:**
  - **Popup zum Ansehen und Bearbeiten:** Ein Doppelklick auf einen Wörterbucheintrag öffnet ein `Toplevel`-Fenster. Das Basiswörterbuch öffnet sich schreibgeschützt, das Benutzerwörterbuch in einem Bearbeitungsfenster.
  - **Schaltfläche für neue Einträge:** Im Reiter des Benutzerwörterbuchs öffnet die Schaltfläche „Neuer Eintrag“ den Editor für einen neuen Eintrag. „Speichern“ und „Abbrechen“ liegen in diesem Fenster.
- **Oberfläche:**
  - **Ergebnisanzeige:** Die obere Statistikzeile zeigt gleichzeitig zwei Informationssätze:
    - **Live-Daten:** die aktuelle Sitzung (Systemdatum und -uhrzeit, angesehene Fragen, richtig und falsch, Antwortdauer).
    - **Letzte Sitzung:** die Ergebnisse der vorigen Sitzung desselben Typs, unverändert.
  - **Reiter:** mehrere Reiter für die Trainingsmodi und die Wörterbücher.
  - **Dynamische Textdarstellung:** Fragen und Antworten über mehrere Zeilen werden richtig gezeichnet und passen sich der Fenstergröße an; deutsche Wörter werden mit Pyphen getrennt.
- **Daten:** Wörterbücher, Tests und Übungsstatistik (siehe „Dateien eines Satzes“ und „Statistik“) liegen als TSV (Tab-Separated Values, durch Tabulator getrennte Werte) vor. Das Format wurde für komplexe Einträge gewählt: mehrzeilig, mit Kommas und Semikolons in einer Zelle und mit langen Sätzen.

## 📂 Projektdateistruktur (`v.1.0.0/`)

```
v.1.0.0/
├── PoT_34aGWO.py                          # Hauptmodul: Programmeinstiegspunkt
├── modules/                               # Ordner für einzelne Module
│   ├── pot_gui.py                         # Hauptklasse: baut die Oberfläche, hält die Sitzungsmanager, F1 / F11 / Esc
│   ├── pot_config.py                      # Konfiguration: alle Konstanten, Einstellungen und Dateipfade
│   ├── pot_dictionary_manager.py          # Lädt, kombiniert und speichert alle Wörterbuch- und Testdaten
│   ├── pot_logic.py                       # Kernlogik (z. B. Umgang mit Wörterbuchdaten)
│   ├── pot_test_session_manager.py        # Zustand einer Testsitzung; gibt die Regeln an eine Strategie weiter
│   ├── pot_test_logic_strategies.py       # Die Strategien: schriftlich, mündlich, Lernkarten
│   ├── pot_base_tab.py                    # Basisklasse aller Reiter
│   ├── pot_base_test_tab.py               # Basisklasse der Test-Reiter (Schablonenmethode)
│   ├── pot_written_tests_tab.py           # Reiter „Schriftliche Tests“
│   ├── pot_oral_tests_tab.py              # Reiter „Mündliche Tests“ / „Lernkarten“
│   ├── pot_dictionaries_tabs.py           # Beide Wörterbuch-Reiter und ihre Popups
│   ├── pot_question_display.py            # Darstellung einer Frage und ihrer Antworten auf einer Zeichenfläche
│   ├── pot_topic_selector.py              # Auswahl der Themen per Aufklappliste
│   ├── pot_checkbox_factory.py            # Erzeugung der Wörterbuch-Checkboxen
│   ├── pot_timer_manager.py               # Timer: Messung der Reaktionszeit
│   ├── pot_performance_tracker.py         # Statistik für die obere Zeile: Abruf und Formatierung
│   ├── pot_training_statistics.py         # Speichern und Laden der Sitzungsstatistik
│   ├── pot_training_progressive_loader.py # Progressives Laden großer Wörterbücher
│   ├── pot_training_text_renderer.py      # Textausgabe: Schriftgrößen, Umbruch, deutsche Silbentrennung
│   ├── pot_utils.py                       # Hilfsfunktionen und die Komponente StatsLineDisplay
│   ├── pot_tracing.py                     # Zentrales Tracing und Debug-Protokoll
│   ├── pot_i18n.py                        # Texte der Oberfläche: Sprachwahl und Lesen von ui_texts/*.json
│   └── __init__.py                        # Macht 'modules' zu einem importierbaren Paket
├── ui_texts/                              # Texte der Oberfläche: ui_de.json, ui_ru.json, ui_en.json
├── results/                               # Ordner für Statistiken
│   └── achievements.tsv                   # Lernstatistik (Sitzungsdaten)
├── images/                                # Programmsymbol
├── help/PointOfTests_Hilfe.html           # Hilfe (DE/RU/EN)
├── unit_tests/                            # pytest-Tests (56)
├── pytest.ini                             # pytest-Einstellungen
├── requirements.txt                       # Python-Abhängigkeiten
└── README.md                              # Projektbeschreibung
```

## Daten

Tests und Wörterbücher liegen nicht neben dem Code. Das Programm nimmt jede Datei aus dem ersten Satz, der sie enthält:
1. `$FLASHCARDS_DATA/v.1/` oder `031/dictionaries_and_tools/dictionaries/v.1/`: die eigenen Prüfungsfragen und Wörterbücher des Autors (privat, nicht veröffentlicht);
2. `$FLASHCARDS_DEMO/v.1/` oder `031/demo_dictionaries/v.1/`: die öffentliche Demo: einige allgemeine Testfragen (Grundgesetz, Erste Hilfe, Brandschutz), 40 Begriffe mit Erklärungen („Basic Wörterbuch“), 40 Wörter Deutsch-Russisch („Dein Wörterbuch“); CC BY 4.0. Die Demo erzeugt `obvious_tools/make_dictionaries_v1.py` (im Arbeitsprojekt: `031/dictionaries_and_tools/tools/obvious_tools/`).

Dateien eines Satzes:

| Datei | Inhalt |
|---|---|
| `tests/text_tests.tsv` | der schriftliche Test; Spalten `Question, Topic_1, Answer_1 … Answer_7, Correct_Answers, Bonus`: Die ersten `Correct_Answers` Antworten sind richtig, das Programm mischt die Optionen |
| `tests/oral_tests.tsv` | der mündliche Test; Spalten `Question, Topic_1, Answer_1, Bonus` |
| `tests/themes.txt` | die Liste der Themen für den Filter, z. B. `Grundgesetz [GGB]` |
| `dictionaries/default_dictionary.tsv` | das Basiswörterbuch (Begriffe mit Erklärungen), schreibgeschützt |
| `dictionaries/words_pairs_*_*.tsv` | „Dein Wörterbuch“: deine eigenen Wörter, z. B. `words_pairs_de_ru.tsv`; im Programm bearbeitbar; jede solche Datei findet das Programm selbst |

Um mit eigenem Material zu üben, lege deine Dateien mit denselben Namen und denselben Spalten in einen eigenen Satz (die Spalten sind fest vorgegeben). Echte Prüfungsinhalte enthält die Demo nicht.

## Installation

1. **Python 3.12+ installieren** (empfohlen)
2. **Virtuelle Umgebung erstellen:**
   ```bash
   python3 -m venv .venv
   source .venv/bin/activate  # Linux/Mac
   # oder
   .venv\Scripts\activate     # Windows
   ```
3. **Abhängigkeiten installieren:**
   ```bash
   pip install -r requirements.txt   # oder mit uv: uv pip install -r requirements.txt
   ```

   `requirements.txt`: pandas, pyphen (deutsche Silbentrennung), icecream (Tracing). Tkinter gehört zu Python (Linux: `python3-tk`). Es gibt keine Bibliotheken für das Netz: Das Programm arbeitet vollständig offline.

## Verwendung

1. **Anwendung starten:**
   ```bash
   python3 PoT_34aGWO.py
   ```

   **Hilfe:** Der Link „Hilfe (F1)“ rechts in der Reiterleiste (in der englischen Oberfläche „Help (F1)“, in der russischen „Справка (F1)“) oder die Taste **F1** öffnet `help/PointOfTests_Hilfe.html` (Deutsch, Russisch, Englisch, mit Screenshots). **F11** schaltet den Vollbildmodus um, **Esc** verlässt ihn.

2. **Reiter „Schriftliche Tests“:**
   - Wähle ein oder mehrere Themen, um die Multiple-Choice-Fragen zu filtern.
   - Beantworte die Fragen, indem du die passenden Kontrollkästchen markierst, und klicke auf „OK“, um die Antwort zu prüfen.
   - Mit „Zurück“ und „Weiter“ wechselst du zwischen den Fragen.

3. **Reiter „Mündliche Tests“ / „Lernkarten“:**
   - Übe einzelne Fragen (Datei `oral_tests.tsv`, Themen wählbar): „Bekannt“ zählt als richtig; „Unbekannt“ deckt die Antwort auf (zählt als falsch), ein zweiter Klick geht weiter.
   - Die Checkbox „FlashCards-modus“ schaltet den Reiter auf Karten um: Basiswörterbuch und dein Wörterbuch zusammen, ohne Themenauswahl.
   - Navigiere mit „Zurück“, „Weiter“, „Bekannt“ und „Unbekannt“.

4. **Reiter „Basic Wörterbuch“:**
   - Ansicht des schreibgeschützten Basiswortschatzes.
   - Ein Doppelklick auf einen Eintrag öffnet ein Fenster mit dem vollständigen, mehrzeiligen Inhalt dieses Eintrags.

5. **Reiter „Dein Wörterbuch“:**
   - Ansehen und Verwalten deines eigenen Wörterbuchs.
   - Ein Doppelklick auf einen vorhandenen Eintrag öffnet ein Fenster, in dem du ihn bearbeiten kannst.
   - Die Schaltfläche „Neuer Eintrag“ öffnet ein leeres Fenster, um einen neuen Eintrag anzulegen.
   - „Speichern“ und „Abbrechen“ zum Bearbeiten liegen in diesem Fenster.

## Sprache der Oberfläche

Alle Texte der Oberfläche (Reiter, Schaltflächen, Meldungen, Statistikzeile, Begrüßungstext, Spaltenüberschriften der Wörterbuchtabellen) stehen nicht im Code, sondern in drei Dateien: `ui_texts/ui_de.json`, `ui_texts/ui_ru.json` und `ui_texts/ui_en.json`. Die Sprache wird beim Start mit der Umgebungsvariablen `POT_LANG` gewählt (`de`, `ru` oder `en`; Standard `de`):

```bash
POT_LANG=ru python3 PoT_34aGWO.py          # Linux/Mac
set POT_LANG=ru&& python PoT_34aGWO.py     # Windows (cmd)
```

- Die Schlüssel sind gruppiert (`buttons.back`, `tabs.oral`, …). Manche Texte enthalten Platzhalter wie `{correct}`: Sie müssen in einer Übersetzung gleich bleiben. Ein langer Text (der Begrüßungstext) steht als Liste von Zeilen.
- Fehlt die Übersetzung eines Schlüssels, gilt Deutsch; fehlt er auch dort, wird der Schlüssel selbst angezeigt. Das Programm bleibt deshalb nicht stehen.
- Eine neue Sprache: `ui_de.json` nach `ui_xx.json` kopieren, die Werte übersetzen und `xx` in `LANGUAGES` in `modules/pot_i18n.py` eintragen.
- Der Test `unit_tests/test_i18n.py` prüft, dass alle Sprachen dieselben Schlüssel, keine leeren Texte und dieselben Platzhalter haben und dass jeder im Code verwendete Schlüssel in den Dateien vorkommt.
- Nicht übersetzt werden die internen Themennamen, mit denen der Themenfilter arbeitet (`Alle Gemischt`, `Bonus Fragen`), sowie Themen, Fragen, Antworten und Wörterbücher der Datensätze. Die Hilfe ist eine Datei in drei Sprachen.

## Statistik

Jede Sitzung erhält eine Zeile in `results/achievements.tsv` mit den Spalten `Datum, Zeit, SessionType, Uebungsdauer, Richtig, Falsch, Durchschnittliche Reaktionszeit, Antworten` (Datum, Uhrzeit, Art der Sitzung, Übungsdauer, richtig, falsch, durchschnittliche Reaktionszeit, gegebene Antworten). In der veröffentlichten Datei steht nur die Kopfzeile: Die Ergebnisse sind persönliche Daten des Autors.

## Tests und Debug-Protokoll

Die Logik ist durch 56 Unit-Tests abgedeckt (`unit_tests/`: Sitzungsmanager, Testsitzungsmanager, Wörterbuchmanager, Statistik, Texte der Oberfläche):

```bash
pip install pytest && python3 -m pytest
```

Während des Betriebs schreibt das Programm ein Debug-Protokoll `fullscreen_debug.log` in den Arbeitsordner. Es dient nur der Fehlersuche.

## Lizenz

Dieses Projekt steht unter der [MIT-Lizenz](https://opensource.org/licenses/MIT).
