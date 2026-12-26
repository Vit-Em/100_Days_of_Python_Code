# FlashCards

**[English](#english)** · **[Deutsch](#deutsch)** · **[Русский](#русский)**

---

## English

**FlashCards** is a vocabulary trainer for Android, made for Russian speakers who learn **German** or **English** (British or American).
You flip cards, show the app which words you know, and it makes sure the words you don't know come back until they stick. Along the way
you earn points, climb through 101 levels with their own badges, follow your progress on a chart and test yourself in four small test games.

Everything works offline: no accounts, no ads, no tracking, and the app has no internet permission.

### How you study

- **Tap the card** to flip it and see the translation. **Tap again** to skip the card without scoring.
- **Swipe right** if you know the word, **left** if you don't. A quick flick counts too; a short, slow drag snaps back.
- Under every word you see its **part of speech**, on both sides. A `*` after a word means the dictionary has it on several cards with a
  different translation or part of speech; all of them are valid meanings.
- **Listen:** a button speaks the word aloud. You can choose the voice, and if your phone has no offline voice for the language, the app tells you
  how to install one.
- **Mother tongue / foreign:** show the foreign word first, or the Russian one.

<p><img src="docs/v6_1_card.webp" width="240" alt="Flipping and swiping cards"></p>

### Three dictionaries

| Dictionary | Words | Cards |
|---|---:|---:|
| German → Russian | 200 | 200 |
| British English → Russian | 200 | 200 |
| American English → Russian | 200 | 200 |

A word can have several cards (another translation or part of speech; that is the `*` after the word).The numbers are counted from the dictionary file of this build.
Switch any of them on or off with the flag icons at the top, in any combination.

Words come in packs of 500, **the most frequent words first**, so you always learn what matters most. When you have answered most of a pack,
the next one opens; words of the earlier pack that you didn't know yet keep coming back. With **weighted selection** on, the words you marked
*unknown* appear more often and the ones you know appear less often. With it off, cards come in random order.

An optional switch, **Acronyms / abbreviations**, works from the first level; every abbreviation appears at its own level (A1 to C1). It shows the acronym cards that are hidden otherwise (20 in German, 20 in British, 20 in American English).

**Cards from beyond the pack.** Up to 30 % of the cards do not come from the pack you are in: the abbreviation decks (at most 15 %) and a random pick of words from further down the frequency list that match your level (A1 to C1). Words you already know and words already shown in the session are skipped. A word of the open step that is rare still gets its chance.

<p><img src="docs/v6_8_dictionary-switch.webp" width="240" alt="Switching the dictionary"></p>

### Points, levels and badges

Every word you know is **one point**; every ten points raise your level. There are **101 levels, from 0 *Tabula Rasa* to 100 *Professor of Linguistics***, in ten
tiers (the Awakening, the Survivalist, the Student, the Conversationalist … the Legend). Each level has its own badge. A ring around the badge fills as you
approach the next level; tap the badge to open the **collection of all 101 badges**.

The first two levels (0 and 1) are free. From then on every second level (2, 4, 6 …) opens after a short **knowledge check**, played as one of the games below; the level after it opens at once. If it
doesn't work out, you can practise once or twice more, or try again at once with other words; nothing is taken away. Every dictionary has its own level and points.

### Staying motivated

- **Word rounds:** up to 50 words you have just answered come back three times in the same session, after a handful, a few dozen and a few
  hundred cards, until they are firmly in your head.
- **A time bar** above the footer shows the time left, when you use *auto card flip* or the optional **challenge timer**, which gives you about twice your
  usual reaction time per card, with no penalty. The same bar is part of the game *Master’s Word*.
- **Vibration** on every swipe, if you like it. You can switch it off.

### Games

Short games open as you level up, and each one is harder than the one before. Games never change your score; they only test your knowledge and open the next levels.

| Game | What you do | Opens at |
|---|---|---|
| **Guess the translation** | A word comes with a translation: the right one or a look-alike trap (*affect* / *effect*). Swipe right if it is correct, left if not. | level 1 |
| **Guess the part of speech** | Noun, verb, adjective …? Swipe the same way. Played entirely in the language of the dictionary. | level 10 |
| **Master's Word** | Your own hardest words: pick the right translation out of three. A clock you set yourself (3 s by default). Guess the word or its part of speech. Passing the check: 8 of 10. | level 30 |
| **What’s it short for?** | Decode abbreviations and acronyms (federal states of Germany, districts of Austria, car codes, NASA …): each question asks one field, the abbreviation or the Russian translation. Hint 1 shows the number of letters; hint 2 and “Expected” mean the answer does not count. Passing the check: 9 of 10. | level 40 |

Open **Games** in the top bar and tap the name of a game; **Rules** next to it explains it. The game is played in the dictionary of the card on the screen. There are no points in games: they test your knowledge. A passed knowledge check opens the next level with new words; otherwise you train with the words of the previous level (no points) and can repeat the check at any time. At the end of a round you see the list of your answers: the task in black, right answers in green, wrong ones in red.

<p><img src="docs/v6_7_guess-translation.webp" width="240" alt="Game: Guess the translation"> <img src="docs/v6_3_masters-word.webp" width="240" alt="Game: Master's Word"></p>

### Your progress

Tap the footer to open the **progress screen**: your total score and level, and bars per day coloured by language. Choose between *known answers* and *mastered words*,
between time spent per session and your mean reaction time, and between 7 days, 30 days and everything. The footer itself shows the date and time, the length
of the session, your mean reaction time and how many cards you viewed, knew and didn't know. This information is for your self-control and for your pride in the words
you have learned in the current session. A button on the left **shares a screenshot** with friends.

### Settings

Language (English, Deutsch, Русский) · night mode · mother tongue / foreign · weighted selection · auto card flip with the seconds you like (1 to 10) · save learning
progress (turn it off and the app forgets the words when you close it; your total score is always kept) · vibration · voice · acronyms / abbreviations ·
*reset statistics*, which asks twice and keeps a backup copy on the phone first.

<p><img src="docs/v6_5_themes-languages.webp" width="240" alt="Night mode"></p>

### Get it running

Find **FlashCards** in Google Play and install it on your phone. Open it and enjoy!

**Screen:** phones from 360 × 640 dp work (game windows scroll when the room is short or the keyboard is open); for comfortable play of all games a height of about 800 dp or more is recommended (for example 411 × 914 dp). Font scale up to 1.3 is supported.

The databases with the dictionaries are prepared separately and linked through `flashcards.data` in `local.properties`; without them the build uses a small working sample.

### Quality, measured on a real phone

First card after a fresh install: **0.53 s**. Answering a card: **2.6 ms** (median of 26 answers). Slow frames: **under 2 %** in every measuring window. Measured on a Xiaomi Mi 9T Pro (Android 11), test build with the complete database, 25 Dec 2026; the build is **7.7 MB**.

### Credits

The order of the words is computed from open data: Leipzig Corpora Collection (CC BY 4.0), Google Books Ngram (CC BY 3.0) and Tatoeba (CC BY 2.0 FR). Parts of speech
were tagged with spaCy (MIT); abbreviations use own proofreading and Wikidata (CC0). The full attribution is in the app's Help screen and in [NOTICE](NOTICE).
Licences: the dictionaries are open data under [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/), the source code is under the MIT licence.

---

## Deutsch

**FlashCards** ist ein Vokabeltrainer für Android, gemacht für Russischsprachige, die **Deutsch** oder **Englisch** (britisch oder amerikanisch) lernen.
Du drehst Karten um, zeigst der App, welche Wörter du kennst, und sie sorgt dafür, dass die unbekannten Wörter so lange wiederkommen, bis sie sitzen. Nebenbei
sammelst du Punkte, steigst durch 101 Stufen mit eigenen Abzeichen auf, verfolgst deinen Fortschritt in einem Diagramm und testest dich in vier kleinen Testspielen.

Alles funktioniert offline: keine Konten, keine Werbung, kein Tracking, und die App hat keine Internetberechtigung.

### So lernst du

- **Auf die Karte tippen** dreht sie um und zeigt die Übersetzung. **Nochmal tippen** überspringt die Karte ohne Wertung.
- **Nach rechts wischen**, wenn du das Wort kennst, **nach links**, wenn nicht. Ein schneller Schwung zählt auch; ein kurzes, langsames Ziehen springt zurück.
- Unter jedem Wort steht seine **Wortart**, auf beiden Seiten. Ein `*` hinter einem Wort heißt: Das Wörterbuch hat es auf mehreren Karten mit anderer
  Übersetzung oder Wortart; alle sind gültige Bedeutungen.
- **Zuhören:** Eine Taste spricht das Wort aus. Du kannst die Stimme wählen; fehlt auf deinem Handy eine Offline-Stimme für die Sprache, sagt die App, wie man eine installiert.
- **Muttersprache / Fremdsprache:** zuerst das fremde Wort zeigen oder das russische.

<p><img src="docs/v6_1_card.webp" width="240" alt="Karten umdrehen und wischen"></p>

### Drei Wörterbücher

| Wörterbuch | Wörter | Karten |
|---|---:|---:|
| Deutsch → Russisch | 200 | 200 |
| Britisches Englisch → Russisch | 200 | 200 |
| Amerikanisches Englisch → Russisch | 200 | 200 |

Ein Wort kann mehrere Karten haben (andere Übersetzung oder Wortart; das ist das `*` hinter dem Wort).Die Zahlen sind aus der Wörterbuchdatei dieses Builds gezählt.
Mit den Flaggen oben schaltest du jedes davon ein oder aus, in beliebiger Kombination.

Die Wörter kommen in Paketen zu 500, **die häufigsten zuerst**, damit du immer das Wichtigste lernst. Hast du das meiste eines Pakets beantwortet, öffnet sich
das nächste; Wörter des vorigen Pakets, die du noch nicht kanntest, kommen weiter wieder. Bei eingeschalteter **gewichteter Auswahl** erscheinen die als *unbekannt*
markierten Wörter öfter und die bekannten seltener. Ist sie aus, kommen die Karten in zufälliger Reihenfolge.

Ein optionaler Schalter, **Akronyme / Abkürzungen**, gilt ab der ersten Stufe; jede Abkürzung erscheint auf ihrer eigenen Stufe (A1 bis C1). Er zeigt die sonst verborgenen Akronym-Karten (20 im Deutschen, 20 im Britischen, 20 im Amerikanischen).

**Karten von außerhalb des Pakets.** Bis zu 30 % der Karten stammen nicht aus deinem aktuellen Paket: die Abkürzungslisten (höchstens 15 %) und eine Zufallsauswahl von Wörtern weiter hinten in der Häufigkeitsliste, passend zu deiner Stufe (A1 bis C1). Bereits bekannte Wörter und schon gezeigte Wörter der Sitzung werden übersprungen.

<p><img src="docs/v6_8_dictionary-switch.webp" width="240" alt="Wörterbuch wechseln"></p>

### Punkte, Stufen und Abzeichen

Jedes gewusste Wort ist **ein Punkt**; alle zehn Punkte steigt deine Stufe. Es gibt **101 Stufen, von 0 *Tabula Rasa* bis 100 *Professor der Linguistik***, in zehn
Rängen (der Erwachende, der Überlebende, der Student, der Plauderer … die Legende). Jede Stufe hat ihr eigenes Abzeichen. Ein Ring um das Abzeichen füllt sich, je näher
du der nächsten Stufe kommst; tippe auf das Abzeichen, um die **Sammlung aller 101 Abzeichen** zu öffnen.

Die ersten zwei Stufen (0 und 1) sind frei. Danach öffnet sich jede zweite Stufe (2, 4, 6 …) nach einer kurzen **Wissensprüfung**, die als eines der Spiele unten gespielt wird; die Stufe danach öffnet sich sofort. Klappt es
nicht, kannst du ein- oder zweimal weiter üben oder es sofort mit anderen Wörtern noch einmal versuchen; nichts wird weggenommen. Jedes Wörterbuch hat seine eigene Stufe und eigene Punkte.

### Motiviert bleiben

- **Wortrunden:** Bis zu 50 gerade beantwortete Wörter kommen in derselben Sitzung dreimal wieder, nach einer Handvoll, einigen Dutzend und einigen hundert Karten, bis sie fest sitzen.
- **Ein Zeitbalken** über der Fußzeile zeigt die verbleibende Zeit, wenn du das *automatische Umdrehen* oder die optionale **Zeit-Herausforderung** nutzt, die dir etwa die
  doppelte übliche Reaktionszeit pro Karte gibt, ohne Strafe. Derselbe Balken gehört zum Spiel *Masterwort*.
- **Vibration** bei jedem Wisch, wenn du magst. Sie lässt sich ausschalten.

### Spiele

Kurze Spiele öffnen sich mit deinen Stufen, und jedes ist schwerer als das vorige. Spiele ändern nie deine Punkte; sie prüfen nur dein Wissen und öffnen die nächsten Stufen.

| Spiel | Was du tust | Öffnet bei |
|---|---|---|
| **Übersetzung erraten** | Ein Wort kommt mit einer Übersetzung: der richtigen oder einer ähnlich aussehenden Falle (*affect* / *effect*). Nach rechts wischen, wenn sie stimmt, nach links, wenn nicht. | Stufe 1 |
| **Wortart erraten** | Substantiv, Verb, Adjektiv …? Gewischt wird genauso. Gespielt wird ganz in der Sprache des Wörterbuchs. | Stufe 10 |
| **Masterwort** | Deine eigenen schwersten Wörter: die richtige Übersetzung aus drei Antworten wählen. Eine Uhr, die du selbst einstellst (standardmäßig 3 s). Das Wort oder seine Wortart erraten. Wissensprüfung bestanden: 8 von 10. | Stufe 30 |
| **Worum geht’s?** | Abkürzungen und Akronyme entschlüsseln (Bundesländer, österreichische Bezirke, Kfz-Kennzeichen, NASA …): jede Frage verlangt ein Feld, die Abkürzung oder die russische Übersetzung. Hinweis 1 zeigt die Buchstabenzahl; Hinweis 2 und „Erwartet“ lassen die Antwort nicht zählen. Wissensprüfung bestanden: 9 von 10. | Stufe 40 |

Öffne **Spiele** in der oberen Leiste und tippe auf den Namen eines Spiels; **Regeln** daneben erklärt es. Gespielt wird im Wörterbuch der Karte auf dem Bildschirm. In den Spielen gibt es keine Punkte: Sie prüfen dein Wissen. Eine bestandene Wissensprüfung öffnet die nächste Stufe mit neuen Wörtern; sonst trainierst du mit den Wörtern der vorherigen Stufe (ohne Punkte) und können die Prüfung jederzeit wiederholen. Am Ende einer Runde siehst du die Liste deiner Antworten: die Aufgabe in Schwarz, richtige Antworten in Grün, falsche in Rot.

<p><img src="docs/v6_7_guess-translation.webp" width="240" alt="Spiel: Übersetzung erraten"> <img src="docs/v6_3_masters-word.webp" width="240" alt="Spiel: Masterwort"></p>

### Dein Fortschritt

Tippe auf die Fußzeile, um den **Fortschrittsbildschirm** zu öffnen: deine Gesamtpunkte und Stufe sowie Balken pro Tag, nach Sprache gefärbt. Du wählst zwischen *gewussten Antworten* und
*gemeisterten Wörtern*, zwischen der Lernzeit pro Sitzung und deiner mittleren Reaktionszeit sowie zwischen 7 Tagen, 30 Tagen und allem. Die Fußzeile selbst zeigt Datum und Uhrzeit, die Dauer der
Sitzung, deine mittlere Reaktionszeit und wie viele Karten du gesehen, gewusst und nicht gewusst hast. Diese Angaben dienen deiner Selbstkontrolle und deinem Stolz auf die Wörter,
die du in der aktuellen Sitzung gelernt hast. Eine Taste links **teilt einen Screenshot** mit Freunden.

### Einstellungen

Sprache (English, Deutsch, Русский) · Nachtmodus · Muttersprache / Fremdsprache · gewichtete Auswahl · automatisches Umdrehen mit den gewünschten Sekunden (1 bis 10) · Lernfortschritt
speichern (aus: Die App vergisst die Wörter beim Schließen; deine Gesamtpunkte bleiben immer) · Vibration · Stimme · Akronyme / Abkürzungen ·
*Statistik zurücksetzen*: fragt zweimal nach und legt vorher eine Sicherungskopie auf dem Handy an.

<p><img src="docs/v6_5_themes-languages.webp" width="240" alt="Nachtmodus"></p>

### Zum Laufen bringen

Suche **FlashCards** in Google Play und installiere die App auf deinem Handy. Starte sie und viel Freude!

**Bildschirm:** Handys ab 360 × 640 dp funktionieren (die Spielfenster scrollen, wenn der Platz knapp ist oder die Tastatur offen ist); für bequemes Spielen aller Spiele empfehlen wir eine Höhe von etwa 800 dp oder mehr (zum Beispiel 411 × 914 dp). Schriftgröße bis 1,3 wird unterstützt.

Die Datenbanken mit den Wörterbüchern werden getrennt vorbereitet und über `flashcards.data` in `local.properties` eingebunden; ohne sie nutzt der Build ein kleines funktionsfähiges Beispiel.

### Qualität, gemessen auf einem echten Telefon

Erste Karte nach frischer Installation: **0,53 s**. Antwort auf eine Karte: **2,6 ms** (Median aus 26 Antworten). Langsame Frames: **unter 2 %** in jedem Messfenster. Gemessen auf einem Xiaomi Mi 9T Pro (Android 11), Testbuild mit der vollständigen Datenbank, 25.12.2026; der Build ist **7,7 MB** groß.

### Quellen

Die Wortreihenfolge wird aus offenen Daten berechnet: Leipzig Corpora Collection (CC BY 4.0), Google Books Ngram (CC BY 3.0) und Tatoeba (CC BY 2.0 FR). Die Wortarten wurden mit
spaCy (MIT) bestimmt; Abkürzungen stammen aus eigener Korrektur und Wikidata (CC0). Die vollständige Quellenangabe steht im Hilfebildschirm der App und in [NOTICE](NOTICE).
Lizenzen: Die Wörterbücher sind offene Daten unter [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/), der Quellcode steht unter der MIT-Lizenz.

---

## Русский

**FlashCards** — тренажёр словарного запаса для Android, сделанный для русскоговорящих, которые учат **немецкий** или **английский** (британский или американский).
Вы переворачиваете карточки, показываете приложению, какие слова знаете, а оно следит, чтобы незнакомые слова возвращались, пока не запомнятся. По пути вы
набираете очки, поднимаетесь по 101 уровню со своими значками, следите за прогрессом на диаграмме и проверяете себя в четырёх небольших играх-тестах.

Всё работает офлайн: без аккаунтов, рекламы и слежки, и у приложения нет разрешения на интернет.

### Как учиться

- **Коснитесь карточки**, чтобы перевернуть её и увидеть перевод. **Коснитесь ещё раз**, чтобы пропустить карточку без оценки.
- **Свайп вправо**, если слово вам знакомо, **влево**, если нет. Быстрый взмах тоже засчитывается; короткое медленное движение возвращается назад.
- Под каждым словом показана его **часть речи**, с обеих сторон. Знак `*` после слова значит: в словаре это слово есть на нескольких карточках с другим переводом
  или другой частью речи; все они — верные значения.
- **Послушать:** кнопка произносит слово вслух. Голос можно выбрать; если на телефоне нет офлайн-голоса для языка, приложение подскажет, как его установить.
- **Родной язык / иностранный:** сначала показывать иностранное слово или русское.

<p><img src="docs/v6_1_card.webp" width="240" alt="Переворот и свайп карточек"></p>

### Три словаря

| Словарь | Слов | Карточек |
|---|---:|---:|
| Немецкий → русский | 200 | 200 |
| Британский английский → русский | 200 | 200 |
| Американский английский → русский | 200 | 200 |

У слова может быть несколько карточек (другой перевод или часть речи; это `*` после слова).Числа посчитаны по файлу словарей этой сборки.
Флажки вверху включают и выключают любой из них, в любом сочетании.

Слова идут пакетами по 500, **самые частые первыми**, так что вы всегда учите самое нужное. Когда вы ответили на большую часть пакета, открывается следующий; слова
прежнего пакета, которые вы ещё не знали, продолжают возвращаться. При включённом **взвешенном выборе** слова, отмеченные как *незнакомые*, появляются чаще, а знакомые реже.
При выключенном карточки идут в случайном порядке.

Необязательный переключатель **Акронимы / сокращения** работает с первого уровня; каждое сокращение появляется на своём уровне (от A1 до C1). Он показывает скрытые в обычном режиме карточки с акронимами (20 в немецком, 20 в британском, 20 в американском).

**Карточки вне пакета.** До 30 % карточек приходят не из текущего пакета: колоды сокращений (не больше 15 %) и случайный выбор слов из более далёкой части частотного списка, подходящих вашему уровню (A1–C1). Слова, которые вы уже знаете, и уже показанные в этой сессии пропускаются.

<p><img src="docs/v6_8_dictionary-switch.webp" width="240" alt="Смена словаря"></p>

### Очки, уровни и значки

Каждое известное слово — **одно очко**; каждые десять очков поднимают уровень. Всего **101 уровень, от 0 *Tabula Rasa* до 100 *Профессор лингвистики***, в десяти
рангах (Пробуждение, Выживающий, Студент, Собеседник … Легенда). У каждого уровня свой значок. Кольцо вокруг значка заполняется по мере приближения к следующему уровню;
коснитесь значка, чтобы открыть **коллекцию всех 101 значков**.

Первые два уровня (0 и 1) открыты сразу. Дальше каждый второй уровень (2, 4, 6 …) открывается после короткой **проверки знаний**, которая проходит в виде одной из игр ниже; следующий за ним открывается сразу. Если не получилось,
можно ещё раз или два потренироваться или сразу попробовать снова с другими словами; ничего не отнимается. У каждого словаря свой уровень и свои очки.

### Как не терять мотивацию

- **Раунды слов:** до 50 только что отвеченных слов возвращаются в той же сессии трижды: через несколько единиц, несколько десятков и несколько сотен карточек, пока не закрепятся.
- **Полоса времени** над нижней панелью показывает оставшееся время когда включён *автопереворот* или необязательный **таймер решений**; он даёт примерно вдвое больше вашей обычной
  реакции на карточку, без штрафа. Такая же полоса есть и в игре «Слово мастера».
- **Вибрация** при каждом свайпе, если она вам нравится. Её можно отключить.

### Игры

Короткие игры открываются по мере роста уровня, и каждая сложнее предыдущей. Игры никогда не меняют ваши очки; они только проверяют ваши знания и открывают следующие уровни.

| Игра | Что делать | Открывается |
|---|---|---|
| **Угадай перевод** | Слово показано с переводом: верным или с ловушкой, похожей на верный (*affect* / *effect*). Свайп вправо, если перевод верный, влево, если нет. | уровень 1 |
| **Угадай часть речи** | Существительное, глагол, прилагательное …? Свайпы те же. Игра целиком на языке словаря. | уровень 10 |
| **Слово мастера** | Ваши собственные самые трудные слова: выберите верный перевод из трёх. Часы, которые вы задаёте сами (по умолчанию 3 с). Угадывайте слово или часть речи. Проверка знаний сдана при 8 верных из 10. | уровень 30 |
| **В чём суть?** | Расшифровать сокращения и акронимы (федеральные земли Германии, округа Австрии, номерные коды, NASA …): каждый вопрос спрашивает одно поле: сокращение или перевод на русский. Подсказка 1 показывает число букв; подсказка 2 и «Ожидалось» не засчитывают ответ. Проверка знаний сдана при 9 верных из 10. | уровень 40 |

Откройте **Игры** в шапке и коснитесь названия игры; рядом кнопка **Правила** объясняет её. Игра идёт в словаре карточки на экране. Очков в играх нет: они проверяют ваши знания. Сданная проверка знаний открывает следующий уровень с новыми словами; иначе вы тренируетесь на словах прежнего уровня (без очков) и можете повторить проверку в любой момент. В конце раунда вы видите список своих ответов: задание чёрным, верные ответы зелёным, неверные красным.

<p><img src="docs/v6_7_guess-translation.webp" width="240" alt="Игра «Угадай перевод»"> <img src="docs/v6_3_masters-word.webp" width="240" alt="Игра «Слово мастера»"></p>

### Ваш прогресс

Коснитесь нижней панели, чтобы открыть **экран прогресса**: общий счёт и уровень и столбцы по дням, окрашенные по языкам. Можно выбирать между *известными ответами* и *освоенными словами*,
между временем занятий за сессию и средней реакцией, а также между 7 днями, 30 днями и всем временем. Сама нижняя панель показывает дату и время, длительность сессии, среднюю реакцию и сколько
карточек вы просмотрели, узнали и не узнали. Эти сведения нужны для самоконтроля и для гордости за слова, выученные в текущей сессии. Кнопка слева **отправляет скриншот** друзьям.

### Настройки

Язык (English, Deutsch, Русский) · ночной режим · родной язык / иностранный · взвешенный выбор · автопереворот с нужным числом секунд (от 1 до 10) · сохранение прогресса обучения
(выключите, и приложение забудет слова при закрытии; общий счёт сохраняется всегда) · вибрация · голос · акронимы / сокращения · *сброс статистики*, который спрашивает дважды и заранее
делает резервную копию на телефоне.

<p><img src="docs/v6_5_themes-languages.webp" width="240" alt="Ночной режим"></p>

### Как запустить

В Google Play найдите FlashCards и установите на свой телефон. Запустите и наслаждайтесь!

**Экран:** телефоны от 360 × 640 dp работают (окна игр прокручиваются, если места мало или открыта клавиатура); для удобной игры во все игры рекомендуется высота около 800 dp и больше (например, 411 × 914 dp). Масштаб шрифта до 1,3 поддерживается.

Базы данных со словарями готовятся отдельно и подключаются через `flashcards.data` в `local.properties`; без них сборка использует небольшой функциональный пример.

### Качество, измеренное на настоящем телефоне

Первая карточка после свежей установки: **0,53 с**. Ответ на карточку: **2,6 мс** (медиана по 26 ответам). Медленные кадры: **меньше 2 %** в каждом окне измерения. Измерено на Xiaomi Mi 9T Pro (Android 11), тестовая сборка с полной базой, 25.12.2026; размер сборки **7,7 МБ**.

### Источники

Порядок слов вычислен по открытым данным: Leipzig Corpora Collection (CC BY 4.0), Google Books Ngram (CC BY 3.0) и Tatoeba (CC BY 2.0 FR). Части речи размечены с помощью
spaCy (MIT); сокращения — собственная вычитка и Wikidata (CC0). Полная атрибуция есть на экране «Помощь» в приложении и в файле [NOTICE](NOTICE).
Лицензии: словари — открытые данные под [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/), исходный код — под лицензией MIT.
