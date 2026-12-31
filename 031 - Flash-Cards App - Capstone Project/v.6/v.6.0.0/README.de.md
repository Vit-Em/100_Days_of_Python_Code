# FlashCards v.6.0.0: Neustart in Kotlin und Jetpack Compose

*[English](README.md) · [Русский](README.ru.md)*

Kotlin · Jetpack Compose · Material 3 · Room · vollständig offline

**FlashCards** ist ein Vokabeltrainer für Android, gemacht für Russischsprachige, die **Deutsch** oder **Englisch** (britisch oder amerikanisch) lernen.
Du drehst Karten um, zeigst der App, welche Wörter du kennst, und sie sorgt dafür, dass die unbekannten Wörter so lange wiederkommen, bis sie sitzen. Nebenbei
sammelst du Punkte, steigst durch 101 Stufen mit eigenen scherzhaften Abzeichen (Badges) auf, verfolgst deinen Fortschritt in einem Diagramm und testest dich in vier kleinen Testspielen.

Die gesamte Funktionalität arbeitet offline: keine Konten, keine Bezahlung, keine Werbung, kein Tracking. Die App hat keine Internetberechtigung.

## Woher das kommt und wie weit es gekommen ist

FlashCards begann als Abschlussprojekt eines Python-Kurses („Tag 31“) und ging durch Tkinter, Kivy und einen Prüfungstrainer (die [Übersicht aller Versionen](../../README.de.md)). Man fragte mich regelmäßig nach einer App fürs Smartphone, aber der Versuch mit Kivy auf dem Handy (v.0.6.0 und v.0.6.1) zeigte, dass Python für eine mobile Oberfläche zu schwerfällig war, deshalb startet v.6 das Projekt nativ neu: Kotlin, Jetpack Compose, Room und Material 3. Die Lösungen, die ich in den früheren Versionen von FlashCards gefunden hatte, lebten in v.6 weiter: Wischgesten, ein Gewicht für jedes Wort, Schalter in einer Seitenleiste, Statistik in der unteren Zeile.

Und selbst nachdem ich in Kotlin angefangen hatte, geriet das Projekt dieser Version ausgerechnet wegen der Oberfläche ins Stocken. Meine kläglichen Versuche, die grafischen Elemente zu zeichnen, nahmen mir für 10 Monate die Lust. Als ich von der neuen Version von NanoBanana hörte, versuchte ich mit schwerem Herzen, die Flaggen und Abzeichen mit diesem Dienst neu zu zeichnen. Die Wirkung glich einer Explosion in der Buntfondant-Abteilung einer Süßwarenfabrik. Doch leuchtende, ausdrucksstarke Abzeichen mit richtig gezeichneten Zahlen weckten meinen leidenschaftlichen Wunsch wieder, FlashCards v.6 als in Google Play registrierte App fertigzustellen. In einer späten Phase des Projekts entschied ich mich nach langem Überlegen, meine Arbeit auch dem Dienst F-Droid anzubieten. Auf beiden Diensten ist meine App vorerst kostenlos. Deinen Dank kannst du frei mit der Schaltfläche „Buy Me Coffee“ ausdrücken.

<p><a href="https://buymeacoffee.com/vitem" target="_blank"><img src="https://img.shields.io/badge/Buy%20Me%20a%20Coffee-FFDD00?style=for-the-badge&logo=buymeacoffee&logoColor=black" alt="Buy Me A Coffee" height="32"></a></p>

## So lernst du

- **Auf die Karte tippen** dreht sie um und zeigt die Übersetzung. **Nochmal tippen** überspringt die Karte ohne Wertung.
- **Nach rechts wischen**, wenn du das Wort kennst, **nach links**, wenn nicht. Ein schneller Schwung zählt auch; ein kurzes, langsames Ziehen springt zurück.
- Unter jedem Wort steht seine **Wortart**, auf beiden Seiten. Ein `*` hinter einem Wort heißt: Das Wörterbuch hat es auf mehreren Karten mit anderer
  Übersetzung oder Wortart; alle sind gültige Bedeutungen.
- **Zuhören:** Eine Taste spricht das Wort aus. Du kannst die Stimme wählen; fehlt auf deinem Handy eine Offline-Stimme für die Sprache, sagt die App, wie man eine installiert.
- **Muttersprache / Fremdsprache:** zuerst das fremde Wort zeigen oder das russische.
- **Über die App:** Tippe oben links auf den Namen „FlashCards“ (oder auf den Eintrag in der Seitenleiste): Es öffnet sich ein Fenster mit der Version der App, der Version und der Kartenzahl der Wörterbücher, dem Autor und einer E-Mail-Adresse für Kontakt. Die Schaltfläche „Hilfe und Quellen“ führt zu den Lizenzen.

<p><img src="docs/v6_1_card.webp" width="240" alt="Karten umdrehen und wischen"></p>

## Drei Wörterbücher

| Wörterbuch | Wörter | Karten |
|---|---:|---:|
| Deutsch → Russisch | 200 | 200 |
| Britisches Englisch → Russisch | 200 | 200 |
| Amerikanisches Englisch → Russisch | 200 | 200 |

Ein Wort kann mehrere Karten haben (andere Übersetzung oder Wortart; das ist das `*` hinter dem Wort).Die Zahlen sind aus der Wörterbuchdatei dieses Builds gezählt.
Mit den Doppelflaggen-Bildern oben schaltest du jedes davon ein oder aus, in beliebiger Kombination.

Die Wörter kommen in Paketen zu 500, **die häufigsten zuerst**, damit du immer das Wichtigste lernst. Hast du das meiste eines Pakets beantwortet, öffnet sich
das nächste; Wörter des vorigen Pakets, die du noch nicht kanntest, kommen weiter wieder. Bei eingeschalteter **gewichteter Auswahl** erscheinen die als *unbekannt*
markierten Wörter öfter und die bekannten seltener. Ist sie aus, kommen die Karten in zufälliger Reihenfolge.

Ein optionaler Schalter, **Akronyme / Abkürzungen**, gilt ab der ersten Stufe; jede Abkürzung erscheint auf ihrer eigenen Stufe (A1 bis C1). Er zeigt die sonst verborgenen Akronym-Karten (20 im Deutschen, 20 im Britischen, 20 im Amerikanischen).

**Karten von außerhalb des Pakets.** Bis zu 30 % der Karten stammen nicht aus deinem aktuellen Paket: die Abkürzungslisten (höchstens 15 %) und eine Zufallsauswahl von Wörtern weiter hinten in der Häufigkeitsliste, passend zu deiner Stufe (A1 bis C1). Bereits bekannte Wörter und schon gezeigte Wörter der Sitzung werden übersprungen.

<p><img src="docs/v6_8_dictionary-switch.webp" width="240" alt="Wörterbuch wechseln"></p>

## Punkte, Stufen und Abzeichen

Jedes gewusste Wort ist **ein Punkt**; alle zehn Punkte steigt deine Stufe. Es gibt **101 Stufen, von 0 *Tabula Rasa* bis 100 *Professor der Linguistik***, in zehn
Rängen (der Erwachende, der Überlebende, der Student, der Plauderer … die Legende). Jede Stufe hat ihr eigenes Abzeichen. Ein Ring um das Abzeichen füllt sich, je näher
du der nächsten Stufe kommst; tippe auf das Abzeichen, um die **Sammlung aller 101 Abzeichen** zu öffnen. Alle Stufen und Titel sind scherzhaft gemeint und gelten nur innerhalb der App. Sie zeigen aber anschaulich, wie weit du in deinem ernsthaften Training gekommen bist. Dieselben Angaben in Zahlen und Diagrammen kannst du jederzeit auf dem Bildschirm „Fortschritt“ verfolgen.

Die ersten zwei Stufen (0 und 1) sind frei. Danach öffnet sich jede zweite Stufe (2, 4, 6 …) nach einer kurzen **Wissensprüfung**, die als eines der Spiele unten gespielt wird; die Stufe danach öffnet sich sofort. Klappt es
nicht, kannst du ein- oder zweimal weiter üben oder es sofort mit anderen Wörtern noch einmal versuchen; nichts wird weggenommen. Jedes Wörterbuch hat seine eigene Stufe und eigene Punkte.

## Motiviert bleiben

- **Wortrunden:** Bis zu 50 gerade beantwortete Wörter kommen in derselben Sitzung dreimal wieder, nach einer Handvoll, einigen Dutzend und einigen hundert Karten, bis sie fest sitzen.
- **Ein Zeitbalken** über der Fußzeile zeigt die verbleibende Zeit, wenn du das *automatische Umdrehen* oder die optionale **Zeit-Herausforderung** nutzt, die dir etwa die
  doppelte übliche Reaktionszeit pro Karte gibt, ohne Strafe. Derselbe Balken gehört zum Spiel *Masterwort*.
- **Vibration** bei jedem Wisch, wenn du magst. Sie lässt sich ausschalten.

## Spiele

Kurze Spiele öffnen sich mit deinen Stufen, und jedes ist schwerer als das vorige. Spiele ändern nie deine Punkte; sie prüfen nur dein Wissen und öffnen die nächsten Stufen.

| Spiel | Was du tust | Öffnet bei |
|---|---|---|
| **Übersetzung erraten** | Ein Wort kommt mit einer Übersetzung: der richtigen oder einer ähnlich aussehenden Falle (*affect* / *effect*). Nach rechts wischen, wenn sie stimmt, nach links, wenn nicht. | Stufe 1 |
| **Wortart erraten** | Substantiv, Verb, Adjektiv …? Gewischt wird genauso. Gespielt wird ganz in der Sprache des Wörterbuchs. | Stufe 10 |
| **Masterwort** | Deine eigenen schwersten Wörter: die richtige Übersetzung aus drei Antworten wählen. Eine Uhr, die du selbst einstellst (standardmäßig 3 s). Das Wort oder seine Wortart erraten. Wissensprüfung bestanden: 8 von 10. | Stufe 30 |
| **Worum geht’s?** | Abkürzungen und Akronyme entschlüsseln (Bundesländer, österreichische Bezirke, Kfz-Kennzeichen, NASA …): jede Frage verlangt ein Feld, die Abkürzung oder die russische Übersetzung. Hinweis 1 zeigt die Buchstabenzahl; Hinweis 2 und „Erwartet“ lassen die Antwort nicht zählen. Wissensprüfung bestanden: 9 von 10. | Stufe 40 |

Öffne **Spiele** in der oberen Leiste und tippe auf den Namen eines Spiels; **Regeln** daneben erklärt es. Gespielt wird im Wörterbuch der Karte auf dem Bildschirm. In den Spielen gibt es keine Punkte: Sie prüfen dein Wissen. Eine bestandene Wissensprüfung öffnet die nächste Stufe mit neuen Wörtern; sonst trainierst du mit den Wörtern der vorherigen Stufe (ohne Punkte) und können die Prüfung jederzeit wiederholen. Am Ende einer Runde siehst du die Liste deiner Antworten: die Aufgabe in Schwarz, richtige Antworten in Grün, falsche in Rot. Ich hoffe, du erreichst bessere Ergebnisse als ich. Öffnest du das Fenster „Über die App“ während eines Spiels oder einer Wissensprüfung, beginnt die Runde nach dem Schließen von vorn.

<p><img src="docs/v6_7_guess-translation.webp" width="240" alt="Spiel: Übersetzung erraten"> <img src="docs/v6_3_masters-word.webp" width="240" alt="Spiel: Masterwort"></p>

## Dein Fortschritt

Tippe auf die Fußzeile, um den **Fortschrittsbildschirm** zu öffnen: deine Gesamtpunkte und Stufe sowie Balken pro Tag, nach Sprache gefärbt. Du wählst zwischen *gewussten Antworten* und
*gemeisterten Wörtern*, zwischen der Lernzeit pro Sitzung und deiner mittleren Reaktionszeit sowie zwischen 7 Tagen, 30 Tagen und allem. Die Fußzeile selbst zeigt Datum und Uhrzeit, die Dauer der
Sitzung, deine mittlere Reaktionszeit und wie viele Karten du gesehen, gewusst und nicht gewusst hast. Diese Angaben dienen deiner Selbstkontrolle und deinem Stolz auf die Wörter,
die du in der aktuellen Sitzung gelernt hast. Eine Taste links **teilt einen Screenshot** mit Freunden.

## Einstellungen

Sprache (English, Deutsch, Русский) · Nachtmodus · Muttersprache / Fremdsprache · gewichtete Auswahl · automatisches Umdrehen mit den gewünschten Sekunden (1 bis 10) · Lernfortschritt
speichern (aus: Die App vergisst die Wörter beim Schließen; deine Gesamtpunkte bleiben immer) · Vibration · Stimme · Akronyme / Abkürzungen ·
*Statistik zurücksetzen*: fragt zweimal nach und legt vorher eine Sicherungskopie auf dem Handy an.

<p><img src="docs/v6_5_themes-languages.webp" width="240" alt="Nachtmodus"></p>

## Zum Laufen bringen

**FlashCards** ist auf dem Weg zu Google Play: Zuerst kommt ein geschlossener Test, danach die Veröffentlichung. Bis dahin kannst du die App selbst bauen (siehe unten).

**Bildschirm:** Handys ab 360 × 640 dp funktionieren (die Spielfenster scrollen, wenn der Platz knapp ist oder die Tastatur offen ist); für bequemes Spielen aller Spiele empfehlen wir eine Höhe von etwa 800 dp oder mehr (zum Beispiel 411 × 914 dp). Schriftgröße bis 1,3 wird unterstützt.


## Selbst bauen

Du brauchst Android Studio (mit eigenem JDK und dem Android-SDK) und ein Gerät oder einen Emulator mit Android 7.0 (API 24) oder neuer; die App wird für API 36 gebaut.

```bash
./gradlew :app:assembleDebug        # Debug-Build mit den offenen Demo-Wörterbüchern
./gradlew :app:testDebugUnitTest    # die Unit-Tests
```

Ein Release-Build wird mit der Datei `keystore.properties` des Autors signiert (sie wird nie eingecheckt). Ohne sie bleibt das Release-Paket unsigniert, so bauen ein sauberer Klon und F-Droid. Der Build-Typ `staging` ist der Release-Build, mit dem Debug-Schlüssel signiert, zum Ausprobieren. Fertige APK- und AAB-Dateien gehören nicht zum Repository.

## Projektstruktur

```
v.6.0.0/
├── app/
│   ├── build.gradle.kts                   # das einzige Modul; wie die Wörterbuch-Datenbank eingebunden wird
│   └── src/
│       ├── main/java/com/flashcards/
│       │   ├── mobile/MainActivity.kt     # die einzige Activity
│       │   ├── data/                      # Room-Datenbank der Wörterbücher, Einstellungen (DataStore), Modelle
│       │   ├── games/                     # die vier Spiele und die Stufenregeln (ohne Import der Oberfläche)
│       │   ├── ui/                        # Theme, Bildschirme (Composables: Karte, Abzeichen, Seitenleiste, Statistik), ViewModel
│       │   └── util/                      # Kartenauswahl, Speichern des Fortschritts, Stufen, Lokalisierung, Sprachausgabe …
│       ├── main/assets/                   # locales.json (Texte EN, DE, RU), achievements.json (Stufen)
│       └── test/                          # 139 Unit-Tests
├── docs/                                  # Datenschutzerklärung (privacy.html) und die Animationen dieser README
├── fastlane/metadata/                     # Texte der Store-Einträge
├── gradle/libs.versions.toml              # Versionen aller Bibliotheken
├── LICENSE · NOTICE · OFL_Lato.txt        # Lizenzen und Quellenangaben
├── DATA_LICENSE.md · CONTRIBUTING.md · LICENSES/   # Datenlizenz, Mitwirkung, Lizenztexte
└── README.md · README.ru.md · README.de.md
```

## Daten

Die Wörterbücher stehen nicht im Code: Die App liest eine fertige, schreibgeschützte Datenbank `dictionaries.db` (Room), die in die APK gepackt wird. Welche Datenbank der Build einpackt:
1. der Ordner aus der Umgebungsvariablen `FLASHCARDS_DATA` oder aus `flashcards.data` in `local.properties`: die vollständigen, privaten Wörterbücher (`<Ordner>/v.6/db`);
2. sonst die offene Demo-Datenbank dieses Repositorys, `demo_dictionaries/v.6/db` (zwei Ordner über dem Projekt; CC BY-SA 4.0). Damit baut ein sauberer Klon.

Dein Fortschritt wird getrennt von der Wörterbuchdatei gespeichert und beim Aktualisieren der Wörterbücher nicht ersetzt. Die Zahlen in der Tabelle „Drei Wörterbücher“ sind aus der Datenbank des Builds gezählt.

Jede `dictionaries.db` trägt ihre Identität in der Tabelle `meta` (Format, Version, Lizenz CC-BY-SA-4.0, Urheber, SHA-256 des Inhalts) und eine Signatur mit dem Release-Schlüssel des Autors. *Über die App → Wörterbücher prüfen* berechnet den Hash auf dem Telefon neu (etwa 5 s mit der kompletten Datenbank) und zeigt ein grünes „signiert“ oder ein rotes „nicht signiert“.

## Tests

139 Unit-Tests in `app/src/test/`: die Kartenauswahl (Fenster der Pakete, erweiterte Auswahl), das Speichern des Fortschritts, Stufen und Wissenstests, die vier Spiele, Statistik. `GamesArchitectureTest` verbietet den Spielen, die Oberfläche zu importieren; `DictionaryVersionTest` prüft die Demo-Datenbank.

```bash
./gradlew :app:testDebugUnitTest
```

## Qualität, gemessen auf einem echten Telefon

Erste Karte nach frischer Installation: **0,53 s**. Antwort auf eine Karte: **2,6 ms** (Median aus 26 Antworten). Langsame Frames: **unter 2 %** in jedem Messfenster. Gemessen auf einem Xiaomi Mi 9T Pro (Android 11), Testbuild mit der vollständigen Datenbank, 25.12.2026; der Build ist **7,7 MB** groß.

## Quellen

Die Wortreihenfolge wird aus offenen Daten berechnet: Leipzig Corpora Collection (CC BY 4.0), Google Books Ngram (CC BY 3.0) und Tatoeba (CC BY 2.0 FR). Die Wortarten wurden mit
spaCy (MIT) bestimmt; Abkürzungen stammen aus eigener Korrektur und Wikidata (CC0). Die vollständige Quellenangabe steht im Hilfebildschirm der App und in [NOTICE](NOTICE).
Lizenzen: Die Wörterbücher sind offene Daten unter [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/) (Einzelheiten: [DATA_LICENSE.md](DATA_LICENSE.md)), der Quellcode steht unter der MIT-Lizenz. Die Grafiken (Symbol, Abzeichen, Richtungssymbole) hat der Autor mit einem KI-Bildgenerator (Nano Banana) erstellt; sie stehen unter CC BY-SA 4.0 (Einzelheiten: [NOTICE](NOTICE)).

Prüfung der Grafiken (28.12.2026): Die Bilder stammen aus Googles Gemini (Nano Banana) und unterliegen den Nutzungsbedingungen von Google. Danach beansprucht Google kein Eigentum an erzeugten Inhalten; der Autor bleibt für Rechte Dritter verantwortlich und verschweigt die KI-Herkunft nicht. Ob rein KI-erzeugte Bilder urheberrechtlich geschützt sind, hängt vom Land ab und ist hier nicht geklärt. Eine umgekehrte Bildersuche (Google Cloud Vision, Web Detection, 106 Bilder) fand keine vollständige Übereinstimmung; die Teiltreffer waren allgemein (Kreise, Aufkleber, Tiere, Pflanzen). Markenregister und das unsichtbare SynthID-Zeichen wurden nicht geprüft.
