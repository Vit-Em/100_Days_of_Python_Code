# Flash-Cards v.0.6.0: ein erster Versuch, eine Handy-App zu schaffen

![Demo-Animation](images/v0_6_0.webp)

*[English](README.md) · [Русский](README.ru.md)*

Python · Kivy · KivyMD · APK-Build mit Buildozer · Demo-Wörterbücher

> **Warnung: Das Buildozer-Setup nicht einfach so starten.**
> `buildozer android debug` lädt das Android-SDK, das NDK und python-for-android herunter und füllt die Festplatte mit
> **etwa 7 GB** (die Ordner `.buildozer/` und `bin/`). Nur mit Absicht und bei genug freiem Platz starten
> und danach den Cache löschen. Für einen schnellen Blick die App am PC starten (siehe unten).
> Die Folgeversion v.0.6.1 ist der Demo-Build desselben Programms: ohne Netz, ohne Docker-Dateien.

## Die Geschichte

Das war mein erster Versuch, die Sprachkarten vom Computer auf Geräte mit Touchscreen zu bringen. Trotz der einfachen und klaren Bedienung waren die früheren Versionen eher Präsentationsprogramme: Knöpfe und Menüs lenkten die Aufmerksamkeit vom Sprach-Lernen ab. Touchgeräte (Tablets und Smartphones) bedient man intuitiv, und die Aufmerksamkeit bleibt bei den Wörtern und den Sprachen.

Aber diese Version kamm in den neuer Grenzen ein. Das Tkinter-Fenster aus v.0.5.0 passt nicht zu einem Handy: es braucht große Tippflächen, Gesten und eine große Schrift. Also habe ich die Oberfläche in Kivy und KivyMD neu geschrieben, eine APK gebaut und sie auf einem echten Tablet laufen lassen. Dort habe ich gelernt, was ein Handy braucht: Karten blättert man mit dem Finger um, nicht mit Maustasten, die Einstellungen müssen griffbereit sein, und das Programm muss ohne Netz laufen.

Allerdings erwiesen sich die Python-Werkzeuge, auch mit Kivy und KivyMD, für mobile Apps als zu schwerfällig: Sie sind mehr auf Backend und Datenverarbeitung ausgerichtet, während bei mobilen Apps die Oberfläche eine besondere Rolle spielt. In diesem Projekt habe ich außerdem den Linter Ruff, zusätzliche Sicherheitsprüfungen mit SonarQube und einen Build in einem Docker-Container ausprobiert. Doch schon das einfache Übertragen eines fertigen Programms auf eine andere Plattform verbrauchte unverhältnismäßig viel Speicherplatz. All diese Mängel veranlassten mich, die mobile App zurückzustellen und gründlich über die Fortsetzung des Projekts nachzudenken.

Später habe ich das Projekt in Kotlin neu gestartet (v.6, Android, Jetpack Compose). Was ich hier gefunden habe — Gesten, das Gewicht eines Wortes nach jeder Antwort, Schalter in einer Seitenleiste, Statistik in der unteren Zeile — erwies sich als zu fremd für die Linie v.0.6.x und wurde in einem eigenen Zweig, v.6, neu gestaltet.

## Wie es aussieht und was es kann

Das Fenster ist für ein Handy im Hochformat gemacht (360 × 640).

- **Gesten statt Knöpfe.** Die Karte folgt dem Finger. Wischen nach rechts heißt „kenne ich“, nach links „kenne ich nicht“.
  Ein kurzes Tippen dreht die Karte um und zeigt die Übersetzung; ein zweites Tippen geht ohne Bewertung zur nächsten Karte.
- **Das Gewicht eines Wortes ändert sich nach jeder Antwort.** Ein bekanntes Wort kommt seltener dran (Gewicht × 0,8, nicht unter 0,1), ein unbekanntes
  öfter (Gewicht × 1,5, nicht über 5,0). Das lässt sich abschalten, dann wird gleichmäßig zufällig gewählt.
- **Drei Wörterbücher mit einem Fingertipp.** Die Flaggen in der Kopfzeile schalten Deutsch (DE), britisches (GB) und amerikanisches (US) Englisch ein und aus.
- **Eine Seitenleiste mit Einstellungen** (das Menü ⋮ oder ein schnelles Wischen vom rechten Rand): Tag/Nacht, Sprache der Oberfläche (Englisch, Deutsch, Russisch),
  gewichtete Auswahl, automatisches Umdrehen der Karte (standardmäßig aus; 5 Sekunden, einstellbar), Speichern der Wörter
  im lokalen Cache `tempt/`. Alle Einstellungen werden in `user_settings.json` gemerkt.
- **Eine untere Zeile:** angesehene, bekannte und unbekannte Karten, die durchschnittliche Reaktionszeit und eine Uhr.
- **Hilfe** in einem Dialog in drei Sprachen und eine **Screenshot-Taste**: Unter Android landet das Bild in `DCIM/Screenshots`, am PC in `screenshots/`.

## Start am PC

    python3 -m venv .venv && . .venv/bin/activate
    pip install -r requirements.txt
    python Flash_Cards_v.0.6.0.py

(Buildozer und python-for-android brauchen einen Einstiegspunkt namens `main.py`: eine kurze Hülle, die dasselbe Programm startet.)

## APK bauen

Empfohlen ist ein Docker-Container, damit der Build sauber und wiederholbar ist. Das Skript `scripts/build_in_docker.sh`
baut die APK für `arm64-v8a` und `x86_64` (Handys und Emulator). Die Build-Parameter stehen in `buildozer.spec`
(Android API 33, mindestens 29, Hochformat). Fertige APK- oder AAB-Dateien lege ich nicht ins Repository.

## Wörterbücher

Die ersten Recherchen und Versuche dieses Projekts liefen lokal mit den Wortlisten von Matthias Buchmeier, der Oxford-5000-Liste
und dem American National Corpus (ANC). Diese Materialien wurden entfernt und durch offene Quellen ersetzt: Leipzig Corpora Collection (CC BY 4.0),
Google Books Ngram (CC BY 3.0) und Tatoeba (CC BY 2.0 FR). Die deutsche Demo (`De_Ru.csv`, 200 Wörter: je 36 pro Niveau A1–C1 und 20 Abkürzungen) ist eine
handgeschriebene Liste mit geprüften Übersetzungen (CC BY-SA 4.0). Die Demo-Wörterbücher entstehen nur aus den offenen Quellen;
die ursprünglichen Materialien gehören nicht zu diesem Repository.

Die Wörterbücher liegen im gemeinsamen Datenbestand des Projekts, nicht neben dem Code. Die App nimmt den vollen Satz
(`$FLASHCARDS_DATA/v.0/v.0.6.0/data/` oder `031/dictionaries_and_tools/dictionaries/v.0/v.0.6.0/data/`, privat), wenn er da ist, sonst die
drei öffentlichen Demo-Wörterbücher mit je 200 Karten (`demo_dictionaries/v.0/v.0.6.0/data/` oder `$FLASHCARDS_DEMO/…`;
CC BY-SA 4.0, Quellen in deren `README.md`). Sie liest diese lokale Kopie (`FlashCardConfig.DICTIONARY_DIR`);
für die APK kopiert der Build sie nach `data/`, und Buildozer packt sie ein. Das Laden von Wörterbüchern aus dem Netz
habe ich für dieses Projekt als unverhältnismäßig gefährlich eingestuft und abgeschaltet: `DictionaryDataHandler.fetch_from_network` ist nur ein reservierter Platzhalter.
Die vollständigen Wörterbücher gehören nicht zu diesem Repository.

## Was drin ist

| | |
|---|---|
| `Flash_Cards_v.0.6.0.py` | die App (KivyMD), Einstellungen, Gesten, Screenshot |
| `main.py` | Einstiegspunkt für Buildozer, startet das obige Programm |
| `modules/` | Konfiguration, Auswahl- und Gewichtslogik, Laden der Wörterbücher, Oberfläche |
| `assets/` | App- und Flaggensymbole, Standardeinstellungen |
| `side_programs/` | das Debug-Log `icecream`: Teil des Programms, ohne es startet es nicht |
| `scripts/build_in_docker.sh`, `Dockerfile` | APK-Build im Container |
| `buildozer.spec` | Android-Build-Parameter |
