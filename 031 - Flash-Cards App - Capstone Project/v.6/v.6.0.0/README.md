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

### Three dictionaries

| Dictionary | Words | Cards |
|---|---:|---:|
| German → Russian | 6,800 | 7,284 |
| British English → Russian | 7,230 | 10,763 |
| American English → Russian | 110,203 | 144,321 |

A word can have several cards (another translation or part of speech; that is the `*` after the word). On top come the decks of abbreviations: 1,016 German,
354 British and 288 American cards. The numbers are counted from the dictionary file that ships with the app.
Switch any of them on or off with the flag icons at the top, in any combination.

Words come in packs of 500, **the most frequent words first**, so you always learn what matters most. When you have answered most of a pack,
the next one opens; words of the earlier pack that you didn't know yet keep coming back. With **weighted selection** on, the words you marked
*unknown* appear more often and the ones you know appear less often. With it off, cards come in random order.

An optional switch, **Acronyms / abbreviations**, works from the first level; every abbreviation appears at its own level (A1 to C1). It shows the acronym cards that are hidden otherwise (51 in German, 87 in British, 5,055 in American English) and adds the decks of abbreviations: federal
states of Germany and Austria, districts of Austria, US states, UK postcode areas, car registration codes, airport codes, German and Austrian authorities, courts, laws, documents and common abbreviations in texts (z. B., usw.) and more.

**Cards from beyond the pack.** Up to 30 % of the cards do not come from the pack you are in: the abbreviation decks (at most 15 %) and a random pick of words from further down the frequency list that match your level (A1 to C1). Words you already know and words already shown in the session are skipped. A word of the open step that is rare still gets its chance.

### Points, levels and badges

Every word you know is **one point**; every ten points raise your level. There are **101 levels, from 0 *Tabula Rasa* to 100 *Professor of Linguistics***, in ten
tiers (the Awakening, the Survivalist, the Student, the Conversationalist … the Legend). Each level has its own badge. A ring around the badge fills as you
approach the next level; tap the badge to open the **collection of all 101 badges**.

The first two levels are "free": no check is needed. From then on, each new level opens after a short **knowledge check**, played as one of the games below. If it
doesn't work out, you can practise once or twice more, or try again at once with other words; nothing is taken away. Every dictionary has its own level and points.

### Staying motivated

- **Word rounds:** up to 50 words you have just answered come back three times in the same session, after a handful, a few dozen and a few
  hundred cards, until they are firmly in your head.
- **A time bar** above the footer shows the time left, when you use *auto card flip* or the optional **challenge timer**, which gives you about twice your
  usual reaction time per card, with no penalty. It is also one of the elements of the game *Master's Word*.
- **Vibration** on every swipe, if you like it. You can switch it off.

### Games

Short games open as you level up, and each one is harder than the one before. Games never change your score; they only test your knowledge and open the next levels.

| Game | What you do | Opens at |
|---|---|---|
| **Guess the translation** | A word comes with a translation: the right one or a look-alike trap (*affect* / *effect*). Swipe right if it is correct, left if not. | level 1 |
| **Guess the part of speech** | Noun, verb, adjective …? Swipe the same way. Played entirely in the language of the dictionary. | level 10 |
| **Master's Word** | Your own hardest words: pick the right translation out of three. A clock you set yourself (3 s by default). Guess the word or its part of speech. Passing the check: 8 of 10. | level 30 |
| **What's it short for?** | Decode abbreviations and acronyms (federal states of Germany, districts of Austria, car codes, NASA …): each question asks one field, the abbreviation or the Russian translation. Hint 1 shows the number of letters; hint 2 and "Expected" mean the answer does not count. Passing the check: 9 of 10. | level 40 |

Open **Games** in the top bar and tap the name of a game; **Rules** next to it explains it. The game is played in the dictionary of the card on the screen. There are no points in games: they test your knowledge. A passed knowledge check opens the next level with new words; otherwise you train with the words of the previous level (no points) and can repeat the check at any time. At the end of a round you see the list of your answers: the task in black, right answers in green, wrong ones in red.

### Your progress

Tap the footer to open the **progress screen**: your total score and level, and bars per day coloured by language. Choose between *known answers* and *mastered words*,
between time spent per session and your mean reaction time, and between 7 days, 30 days and everything. The footer itself shows the date and time, the length
of the session, your mean reaction time and how many cards you viewed, knew and didn't know. This information is for your self-control and for your pride in the words
you have learned in the current session. A button on the left **shares a screenshot** with friends.

### Settings

Language (English, Deutsch, Русский) · night mode · mother tongue / foreign · weighted selection · auto card flip with the seconds you like (1 to 10) · save learning
progress (turn it off and the app forgets the words when you close it; your total score is always kept) · vibration · voice · acronyms / abbreviations ·
*reset statistics*, which asks twice and keeps a backup copy on the phone first.

### Get it running

Find **FlashCards** in Google Play and install it on your phone. Open it and enjoy!

**Screen:** phones from 360 × 640 dp work (game windows scroll when the room is short or the keyboard is open); for comfortable play of all games a height of about 800 dp or more is recommended (for example 411 × 914 dp). Font scale up to 1.3 is supported.

The databases with the dictionaries are prepared separately and linked through `flashcards.data` in `local.properties`; without them the build uses a small working sample.

### Quality, measured on a real phone

Cold start to the first card: **0.34 s** (median of 11 starts, Xiaomi Mi 9T Pro, release build, 20 Dec 2026). Answering a card: **1.5 ms** (median), slow frames: **0.3 %** (95th percentile), saving progress: under **3 ms**, running in the background. The installed test build is **8.4 MB**.

### Credits

The order of the words is computed from open data: Leipzig Corpora Collection (CC BY 4.0), Google Books Ngram (CC BY 3.0) and Tatoeba (CC BY 2.0 FR). Parts of speech
were tagged with spaCy (MIT); abbreviations use own proofreading and Wikidata (CC0). The full attribution is in the app's Help screen.

---

## Deutsch

**FlashCards** ist ein Vokabeltrainer für Android, gemacht für Russischsprachige, die **Deutsch** oder **Englisch** (britisch oder amerikanisch) lernen.
Sie drehen Karten um, zeigen der App, welche Wörter Sie kennen, und sie sorgt dafür, dass die unbekannten Wörter so lange wiederkommen, bis sie sitzen. Nebenbei
sammeln Sie Punkte, steigen durch 101 Stufen mit eigenen Abzeichen auf, verfolgen Ihren Fortschritt in einem Diagramm und testen sich in vier kleinen Testspielen.

Alles funktioniert offline: keine Konten, keine Werbung, kein Tracking, und die App hat keine Internetberechtigung.

### So lernen Sie

- **Auf die Karte tippen** dreht sie um und zeigt die Übersetzung. **Nochmal tippen** überspringt die Karte ohne Wertung.
- **Nach rechts wischen**, wenn Sie das Wort kennen, **nach links**, wenn nicht. Ein schneller Schwung zählt auch; ein kurzes, langsames Ziehen springt zurück.
- Unter jedem Wort steht seine **Wortart**, auf beiden Seiten. Ein `*` hinter einem Wort heißt: Das Wörterbuch hat es auf mehreren Karten mit anderer
  Übersetzung oder Wortart; alle sind gültige Bedeutungen.
- **Zuhören:** Eine Taste spricht das Wort aus. Sie können die Stimme wählen; fehlt auf Ihrem Handy eine Offline-Stimme für die Sprache, sagt die App, wie man eine installiert.
- **Muttersprache / Fremdsprache:** zuerst das fremde Wort zeigen oder das russische.

### Drei Wörterbücher

| Wörterbuch | Wörter | Karten |
|---|---:|---:|
| Deutsch → Russisch | 6.800 | 7.284 |
| Britisches Englisch → Russisch | 7.230 | 10.763 |
| Amerikanisches Englisch → Russisch | 110.203 | 144.321 |

Ein Wort kann mehrere Karten haben (andere Übersetzung oder Wortart; das ist das `*` hinter dem Wort). Dazu kommen die Abkürzungslisten: 1.016 deutsche,
354 britische und 288 amerikanische Karten. Die Zahlen sind aus der Wörterbuchdatei gezählt, die mit der App ausgeliefert wird.
Mit den Flaggen oben schalten Sie jedes davon ein oder aus, in beliebiger Kombination.

Die Wörter kommen in Paketen zu 500, **die häufigsten zuerst**, damit Sie immer das Wichtigste lernen. Haben Sie das meiste eines Pakets beantwortet, öffnet sich
das nächste; Wörter des vorigen Pakets, die Sie noch nicht kannten, kommen weiter wieder. Bei eingeschalteter **gewichteter Auswahl** erscheinen die als *unbekannt*
markierten Wörter öfter und die bekannten seltener. Ist sie aus, kommen die Karten in zufälliger Reihenfolge.

Ein optionaler Schalter, **Akronyme / Abkürzungen**, gilt ab der ersten Stufe; jede Abkürzung erscheint auf ihrer eigenen Stufe (A1 bis C1). Er zeigt die sonst verborgenen Akronym-Karten (51 im Deutschen, 87 im Britischen, 5.055 im Amerikanischen) und fügt die Abkürzungslisten hinzu:
Bundesländer Deutschlands und Österreichs, österreichische Bezirke, US-Staaten, britische Postleitzahlbezirke, Kfz-Kennzeichen, Flughafencodes, deutsche und österreichische Behörden, Gerichte, Gesetze, Dokumente und gängige Abkürzungen in Texten (z. B., usw.) und mehr.

**Karten von außerhalb des Pakets.** Bis zu 30 % der Karten stammen nicht aus Ihrem aktuellen Paket: die Abkürzungslisten (höchstens 15 %) und eine Zufallsauswahl von Wörtern weiter hinten in der Häufigkeitsliste, passend zu Ihrer Stufe (A1 bis C1). Bereits bekannte Wörter und schon gezeigte Wörter der Sitzung werden übersprungen.

### Punkte, Stufen und Abzeichen

Jedes gewusste Wort ist **ein Punkt**; alle zehn Punkte steigt Ihre Stufe. Es gibt **101 Stufen, von 0 *Tabula Rasa* bis 100 *Professor der Linguistik***, in zehn
Rängen (der Erwachende, der Überlebende, der Student, der Plauderer … die Legende). Jede Stufe hat ihr eigenes Abzeichen. Ein Ring um das Abzeichen füllt sich, je näher
Sie der nächsten Stufe kommen; tippen Sie auf das Abzeichen, um die **Sammlung aller 101 Abzeichen** zu öffnen.

Die ersten zwei Stufen sind „frei“: Es ist kein Test nötig. Danach öffnet sich jede neue Stufe nach einem kurzen **Wissenstest**, der als eines der Spiele unten gespielt wird. Klappt es
nicht, können Sie ein- oder zweimal weiter üben oder es sofort mit anderen Wörtern noch einmal versuchen; nichts wird weggenommen. Jedes Wörterbuch hat seine eigene Stufe und eigene Punkte.

### Motiviert bleiben

- **Wortrunden:** Bis zu 50 gerade beantwortete Wörter kommen in derselben Sitzung dreimal wieder, nach einer Handvoll, einigen Dutzend und einigen hundert Karten, bis sie fest sitzen.
- **Ein Zeitbalken** über der Fußzeile zeigt die verbleibende Zeit, wenn Sie das *automatische Umdrehen* oder den optionalen **Herausforderungs-Timer** nutzen, der Ihnen etwa die
  doppelte übliche Reaktionszeit pro Karte gibt, ohne Strafe. Er ist auch eines der Elemente im Spiel *Masterwort*.
- **Vibration** bei jedem Wisch, wenn Sie möchten. Sie lässt sich ausschalten.

### Spiele

Kurze Spiele öffnen sich mit Ihren Stufen, und jedes ist schwerer als das vorige. Spiele ändern nie Ihre Punkte; sie prüfen nur Ihr Wissen und öffnen die nächsten Stufen.

| Spiel | Was Sie tun | Öffnet bei |
|---|---|---|
| **Übersetzung erraten** | Ein Wort kommt mit einer Übersetzung: der richtigen oder einer ähnlich aussehenden Falle (*affect* / *effect*). Nach rechts wischen, wenn sie stimmt, nach links, wenn nicht. | Stufe 1 |
| **Wortart erraten** | Substantiv, Verb, Adjektiv …? Gewischt wird genauso. Gespielt wird ganz in der Sprache des Wörterbuchs. | Stufe 10 |
| **Masterwort** | Ihre eigenen schwersten Wörter: die richtige Übersetzung aus drei Antworten wählen. Eine Uhr, die Sie selbst einstellen (standardmäßig 3 s). Das Wort oder seine Wortart erraten. Wissensprüfung bestanden: 8 von 10. | Stufe 30 |
| **Worum geht's?** | Abkürzungen und Akronyme entschlüsseln (Bundesländer, österreichische Bezirke, Kfz-Kennzeichen, NASA …): jede Frage verlangt ein Feld, die Abkürzung oder die russische Übersetzung. Hinweis 1 zeigt die Buchstabenzahl; Hinweis 2 und "Erwartet" lassen die Antwort nicht zählen. Wissensprüfung bestanden: 9 von 10. | Stufe 40 |

Öffnen Sie **Spiele** in der oberen Leiste und tippen Sie auf den Namen eines Spiels; **Regeln** daneben erklärt es. Gespielt wird im Wörterbuch der Karte auf dem Bildschirm. In den Spielen gibt es keine Punkte: Sie prüfen Ihr Wissen. Eine bestandene Wissensprüfung öffnet die nächste Stufe mit neuen Wörtern; sonst trainieren Sie mit den Wörtern der vorherigen Stufe (ohne Punkte) und können die Prüfung jederzeit wiederholen. Am Ende einer Runde sehen Sie die Liste Ihrer Antworten: die Aufgabe in Schwarz, richtige Antworten in Grün, falsche in Rot.

### Ihr Fortschritt

Tippen Sie auf die Fußzeile, um den **Fortschrittsbildschirm** zu öffnen: Ihre Gesamtpunkte und Stufe sowie Balken pro Tag, nach Sprache gefärbt. Sie wählen zwischen *gewussten Antworten* und
*gemeisterten Wörtern*, zwischen der Lernzeit pro Sitzung und Ihrer mittleren Reaktionszeit sowie zwischen 7 Tagen, 30 Tagen und allem. Die Fußzeile selbst zeigt Datum und Uhrzeit, die Dauer der
Sitzung, Ihre mittlere Reaktionszeit und wie viele Karten Sie gesehen, gewusst und nicht gewusst haben. Diese Angaben dienen Ihrer Selbstkontrolle und Ihrem Stolz auf die Wörter,
die Sie in der aktuellen Sitzung gelernt haben. Eine Taste links **teilt einen Screenshot** mit Freunden.

### Einstellungen

Sprache (English, Deutsch, Русский) · Nachtmodus · Muttersprache / Fremdsprache · gewichtete Auswahl · automatisches Umdrehen mit den gewünschten Sekunden (1 bis 10) · Lernfortschritt
speichern (aus: Die App vergisst die Wörter beim Schließen; Ihre Gesamtpunkte bleiben immer) · Vibration · Stimme · Akronyme / Abkürzungen ·
*Statistik zurücksetzen*: fragt zweimal nach und legt vorher eine Sicherungskopie auf dem Handy an.

### Zum Laufen bringen

Suchen Sie **FlashCards** in Google Play und installieren Sie die App auf Ihrem Handy. Starten Sie sie und viel Freude!

**Bildschirm:** Handys ab 360 × 640 dp funktionieren (die Spielfenster scrollen, wenn der Platz knapp ist oder die Tastatur offen ist); für bequemes Spielen aller Spiele empfehlen wir eine Höhe von etwa 800 dp oder mehr (zum Beispiel 411 × 914 dp). Schriftgröße bis 1,3 wird unterstützt.

Die Datenbanken mit den Wörterbüchern werden getrennt vorbereitet und über `flashcards.data` in `local.properties` eingebunden; ohne sie nutzt der Build ein kleines funktionsfähiges Beispiel.

### Qualität, gemessen auf einem echten Telefon

Kaltstart bis zur ersten Karte: **0,34 s** (Median aus 11 Starts, Xiaomi Mi 9T Pro, Release-Build, 20.12.2026). Antwort auf eine Karte: **1,5 ms** (Median), langsame Frames: **0,3 %** (95. Perzentil), Speichern des Fortschritts: unter **3 ms**, im Hintergrund. Die getestete Build-Variante ist **8,4 MB** groß.

### Quellen

Die Wortreihenfolge wird aus offenen Daten berechnet: Leipzig Corpora Collection (CC BY 4.0), Google Books Ngram (CC BY 3.0) und Tatoeba (CC BY 2.0 FR). Die Wortarten wurden mit
spaCy (MIT) bestimmt; Abkürzungen stammen aus eigener Korrektur und Wikidata (CC0). Die vollständige Quellenangabe steht im Hilfebildschirm der App.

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

### Три словаря

| Словарь | Слов | Карточек |
|---|---:|---:|
| Немецко-русский | 6 800 | 7 284 |
| Британский английский — русский | 7 230 | 10 763 |
| Американский английский — русский | 110 203 | 144 321 |

У слова может быть несколько карточек (другой перевод или часть речи; это `*` после слова). Сверх того есть колоды сокращений: 1 016 немецких,
354 британских и 288 американских карточек. Числа посчитаны по файлу словарей, который входит в приложение.
Флажки вверху включают и выключают любой из них, в любом сочетании.

Слова идут пакетами по 500, **самые частые первыми**, так что вы всегда учите самое нужное. Когда вы ответили на большую часть пакета, открывается следующий; слова
прежнего пакета, которые вы ещё не знали, продолжают возвращаться. При включённом **взвешенном выборе** слова, отмеченные как *незнакомые*, появляются чаще, а знакомые реже.
При выключенном карточки идут в случайном порядке.

Необязательный переключатель **Акронимы / сокращения** работает с первого уровня; каждое сокращение появляется на своём уровне (от A1 до C1). Он показывает скрытые в обычном режиме карточки с акронимами (51 в немецком, 87 в британском, 5 055 в американском) и добавляет колоды сокращений:
федеральные земли Германии и Австрии, округа Австрии, штаты США, почтовые зоны Великобритании, номерные коды автомобилей, коды аэропортов, немецкие и австрийские ведомства, суды, законы, документы и обычные сокращения в текстах (z. B., usw.) и другое.

**Карточки вне пакета.** До 30 % карточек приходят не из текущего пакета: колоды сокращений (не больше 15 %) и случайный выбор слов из более далёкой части частотного списка, подходящих вашему уровню (A1–C1). Слова, которые вы уже знаете, и уже показанные в этой сессии пропускаются.

### Очки, уровни и значки

Каждое известное слово — **одно очко**; каждые десять очков поднимают уровень. Всего **101 уровень, от 0 *Tabula Rasa* до 100 *Профессор лингвистики***, в десяти
рангах (Пробуждение, Выживающий, Студент, Собеседник … Легенда). У каждого уровня свой значок. Кольцо вокруг значка заполняется по мере приближения к следующему уровню;
коснитесь значка, чтобы открыть **коллекцию всех 101 значков**.

Первые два уровня "бесплатные" - без очков. Дальше каждый новый уровень открывается после короткой **проверки знаний**, которая проходит в виде одной из игр ниже. Если не получилось,
можно еще раз или два потренироваться или сразу попробовать снова с другими словами; ничего не отнимается. У каждого словаря свой уровень и свои очки.

### Как не терять мотивацию 

- **Раунды слов:** до 50 только что отвеченных слов возвращаются в той же сессии трижды: через несколько единиц, несколько десятков и несколько сотен карточек, пока не закрепятся.
- **Полоса времени** над нижней панелью показывает оставшееся время при *автопереворачивании* или необязательном **таймере-вызове**, который даёт примерно вдвое больше вашей обычной
  реакции на карточку, без штрафа. Она появляется, как один из атрибутов и в игре "Слово мастера".
- **Вибрация** при каждом свайпе, если она вам нравится. Ее можно отключить.

### Игры

Короткие игры открываются по мере роста уровня, и каждая сложнее предыдущей. Игры никогда не меняют ваши очки; они только проверяют ваши знания и открывают следующие уровни.

| Игра | Что делать | Открывается |
|---|---|---|
| **Угадай перевод** | Слово с переводом: верным или похожей на него ловушкой (*affect* / *effect*). Свайп вправо, если перевод верный, влево, если нет. | уровень 1 |
| **Угадай часть речи** | Существительное, глагол, прилагательное …? Свайпы те же. Игра целиком на языке словаря. | уровень 10 |
| **Слово мастера** | Ваши собственные самые трудные слова: выберите верный перевод из трёх. Часы, которые вы задаёте сами (по умолчанию 3 с). Угадывайте слово или часть речи. Проверка знаний сдана при 8 верных из 10. | уровень 30 |
| **В чём суть?** | Расшифровать сокращения и акронимы (федеральные земли Германии, округа Австрии, номерные коды, NASA …): каждый вопрос спрашивает одно поле: сокращение или перевод на русский. Подсказка 1 показывает число букв; подсказка 2 и «Ожидалось» не засчитывают ответ. Проверка знаний сдана при 9 верных из 10. | уровень 40 |

Откройте **Игры** в шапке и коснитесь названия игры; рядом кнопка **Правила** объясняет её. Игра идёт в словаре карточки на экране. Баллов в играх нет: они проверяют ваши знания. Сданная проверка знаний открывает следующий уровень с новыми словами; иначе вы тренируетесь на словах прежнего уровня (без очков) и можете повторить проверку в любой момент. В конце раунда вы видите список своих ответов: задание чёрным, верные ответы зелёным, неверные красным.

### Ваш прогресс

Коснитесь нижней панели, чтобы открыть **экран прогресса**: общий счёт и уровень и столбцы по дням, окрашенные по языкам. Можно выбирать между *известными ответами* и *освоенными словами*,
между временем занятий за сессию и средней реакцией, а также между 7 днями, 30 днями и всем временем. Сама нижняя панель показывает дату и время, длительность сессии, среднюю реакцию и сколько
карточек вы просмотрели, узнали и не узнали. Эта информация для вашего самоконтроля и удостоверяет вашу гордость за выученные слова в текущей сессии. Кнопка слева **отправляет скриншот** друзьям.

### Настройки

Язык (English, Deutsch, Русский) · ночной режим · родной язык / иностранный · взвешенный выбор · автопереворот с нужным числом секунд (от 1 до 10) · сохранение прогресса обучения
(выключите, и приложение забудет слова при закрытии; общий счёт сохраняется всегда) · вибрация · голос · акронимы / сокращения · *сброс статистики*, который спрашивает дважды и заранее
делает резервную копию на телефоне.

### Как запустить

В Google Play найдите FlashCards и установите на свой телефон. Запустите и наслаждайтесь!

**Экран:** телефоны от 360 × 640 dp работают (окна игр прокручиваются, если места мало или открыта клавиатура); для удобной игры во все игры рекомендуется высота около 800 dp и больше (например, 411 × 914 dp). Масштаб шрифта до 1,3 поддерживается.

Базы данных со словарями готовятся отдельно и подключаются через `flashcards.data` в `local.properties`; без них сборка использует небольшой функциональный пример.

### Качество, измеренное на настоящем телефоне

Холодный старт до первой карточки: **0,34 с** (медиана 11 запусков, Xiaomi Mi 9T Pro, релизная сборка, 20.12.2026). Ответ на карточку: **1,5 мс** (медиана), медленные кадры: **0,3 %** (95-й процентиль), сохранение прогресса: меньше **3 мс** в фоне. Тестовая сборка занимает **8,4 МБ**.

### Источники

Порядок слов вычислен по открытым данным: Leipzig Corpora Collection (CC BY 4.0), Google Books Ngram (CC BY 3.0) и Tatoeba (CC BY 2.0 FR). Части речи размечены с помощью
spaCy (MIT); сокращения — собственная вычитка и Wikidata (CC0). Полная атрибуция есть на экране «Помощь» в приложении.
