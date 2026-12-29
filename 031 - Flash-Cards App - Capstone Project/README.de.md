<div align="center">

[English](README.md) · [Русский](README.ru.md) · **Deutsch**

# 🃏 FlashCards: von einer Python-Kursaufgabe zur Android-App

**Eine Idee, alle Versionen in einem Repository: ein kleiner Karteikarten-Trainer in Python, der zum Prüfungstrainer und zu einer vollständigen Offline-Android-App wurde.**

`Python · Tkinter` → `Kivy` → `exam trainer` → `Kotlin · Jetpack Compose`

![code](https://img.shields.io/badge/code-MIT-2ea44f) ![demo data](https://img.shields.io/badge/demo%20data-CC%20BY%204.0-1f6feb) ![languages](https://img.shields.io/badge/UI-EN%20·%20DE%20·%20RU-8250df) ![offline](https://img.shields.io/badge/Android-100%25%20offline-f59e0b)

<a href="https://buymeacoffee.com/vitem" target="_blank"><img src="https://img.shields.io/badge/Buy%20Me%20a%20Coffee-FFDD00?style=for-the-badge&logo=buymeacoffee&logoColor=black" alt="Buy Me A Coffee" height="32"></a>

<!-- HERO GIF (8-12 s, 640 px): the same word on v.0.0.0 → v.0.8.0 → v.6.0.0, side by side. docs/hero.gif -->

</div>

---

## Die Geschichte in einer Minute

Tag 31 eines Python-Kurses verlangte eine Karteikarten-App: eine CSV, ein Fenster, ein ❌ und ein ✅. Dabei habe ich es nicht belassen.

<img src="FlashCards-Project.svg" alt="Der Versionsbaum des Projekts: v.0.0.0 bis v.6.0.0" width="100%">

Der Baum zeigt, woher jede Version stammt: die Desktop-Linie, die mobile Linie, der Abzweig zum Prüfungstrainer und der Neustart in Kotlin. Jeder Kasten ist ein Branch dieses Repositorys; die Tabelle darunter öffnet ihn.

| | Version | Was sich änderte | Ausprobieren |
|---|---|---|---|
| 🌱 | **v.0.0.0** | Das Abschlussprojekt des Kurses: Tkinter, eine CSV Deutsch→Russisch. | [lesen](v.0/README.de.md) |
| 🌿 | **v.0.0.2** | Mein erstes eigenes Programm: ein Fenster, Deutsch→Russisch, gewichtet nach Worthäufigkeit, Sitzungsstatistik. | [öffnen](https://github.com/Vit-Em/100_Days_of_Python_Code/tree/v.0.0.2/031%20-%20Flash-Cards%20App%20-%20Capstone%20Project/v.0/v.0.0.2) |
| 🧠 | **v.0.5.0** | Drei Wörterbücher (DE, Britisch, Amerikanisch → RU), gewichtete Zufallsauswahl, Lernstatistik. | [öffnen](https://github.com/Vit-Em/100_Days_of_Python_Code/tree/v.0.5.0/031%20-%20Flash-Cards%20App%20-%20Capstone%20Project/v.0/v.0.5.0) |
| 🧰 | **v.0.8.0** | Vier Wörterbücher, ein eigenes Wörterbuch (beliebige Frage-Antwort-Sammlung), schrittweises Laden, intelligenter Zeilenumbruch. | [open](https://github.com/Vit-Em/100_Days_of_Python_Code/tree/v.0.8.0/031%20-%20Flash-Cards%20App%20-%20Capstone%20Project/v.0/v.0.8.0) |
| 📱 | **v.0.6.0** | Erster mobiler Versuch: Kivy / KivyMD, eine APK. Lief auf einem echten Tablet und zeigte, was ein Handy braucht. | [open](https://github.com/Vit-Em/100_Days_of_Python_Code/tree/v.0.6.0/031%20-%20Flash-Cards%20App%20-%20Capstone%20Project/v.0/v.0.6.0) |
| 🧱 | **v.0.6.1** | Die ehrliche Sackgasse: derselbe Code, nur für den PC, als Lehrstück behalten. | [open](https://github.com/Vit-Em/100_Days_of_Python_Code/tree/v.0.6.1/031%20-%20Flash-Cards%20App%20-%20Capstone%20Project/v.0/v.0.6.1) |
| 🎓 | **v.1.0.0** | *Point of Tests*: ein Prüfungstrainer (schriftliche und mündliche Fragen) auf demselben Kern. | [open](https://github.com/Vit-Em/100_Days_of_Python_Code/tree/v.1.0.0/031%20-%20Flash-Cards%20App%20-%20Capstone%20Project/v.1/v.1.0.0) |
| 🚀 | **v.6.0.0** | Neuschreibung in Kotlin und Jetpack Compose: Stufen A1–C1, Minispiele, Abzeichen, Tag/Nacht, EN·DE·RU, ohne Netzwerk. | [open](https://github.com/Vit-Em/100_Days_of_Python_Code/tree/v.6.0.0/031%20-%20Flash-Cards%20App%20-%20Capstone%20Project/v.6/v.6.0.0) |

> Jede Version ist ein Branch dieses Repositorys: `git checkout v.0.5.0`, und das Programm läuft genau so, wie es war.

## Warum es mehr als ein Spielzeug ist

- **Die Wörter stammen aus Korpora, nicht aus einer Liste, die mir gefiel.** Die Reihenfolge der Karten wird aus offenen Daten berechnet: Leipzig Corpora Collection (CC BY 4.0), Google Books Ngram (CC BY 3.0) und Tatoeba (CC BY 2.0 FR).
- **Es lernt mit.** Jede Karte hat ein Gewicht, und die Gewichte bestimmen, was als Nächstes kommt (in der Android-App kehrt ein verfehltes Wort noch in derselben Sitzung zurück).
- **Es ist erwachsen geworden.** Die Android-App hält ein Fenster des Wortschatzes nach Häufigkeit, speichert den Fortschritt sicher im Hintergrund und wird von 121 Unit-Tests abgedeckt.
- **Ehrlich bei den Daten.** Dieses Repository enthält *Demo*-Wörterbücher (3 × 200 Karten). Die vollständigen Wörterbücher werden nicht veröffentlicht; ist `FLASHCARDS_DATA` gesetzt, nimmt jede Version den vollständigen Satz, sonst den Demo-Satz.

## Version wählen

- *Ich will es in 10 Sekunden sehen* → das GIF oben auf der Seite jeder Version.
- *Ich will es starten* → jede README hat einen dreizeiligen **Run**-Block.
- *Ich will den Code der Reise lesen* → erst v.0.0.2, dann v.0.5.0, dann v.0.8.0, dann v.6.

## Credits & Lizenz

Code: MIT. Demo-Wörterbücher: CC BY 4.0 (Quellen und Namensnennung in `demo_dictionaries/v.0/<Version>/data/README.md` und `NOTICE`).
Begonnen als Abschlussprojekt des Kurses *100 Days of Code: Python*, Tag 31.

---

<div align="center">

Gefällt dir die Reise? <a href="https://buymeacoffee.com/vitem" target="_blank"><img src="https://img.shields.io/badge/Buy%20Me%20a%20Coffee-FFDD00?style=for-the-badge&logo=buymeacoffee&logoColor=black" alt="Buy Me A Coffee" height="32"></a>

</div>
