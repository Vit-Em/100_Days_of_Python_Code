# Point of Tests v.1.0.0
Author: Vitali Emelianov

**Point of Tests v.1.0.0** is a specialized learning tool for test preparation, featuring multiple-choice questions and flashcard modes. This version includes a refactored architecture and updated UI components.

### ✨ Key Features
- **Training Modes**:
  - **Written Tests**: Multiple-choice questions for exam practice.
  - **Oral Tests**: Individual questions with hide/show answer functionality.
  - **Flashcards**: Dictionary-based flashcard training, integrated into the Oral Tests tab via a checkbox.
- **Code Architecture**:
  - **Strategy Pattern**: Test logic is handled by a `SessionManager` that uses `TestLogic` strategies (`WrittenTestLogic`, `OralTestLogic`, `FlashcardTestLogic`). This separates the rules for each test type from the session's state management.
  - **UI/Logic Separation**: Test tab classes (`WrittenTestsTab`, `OralTestsTab`) are now responsible only for UI presentation. All session logic is delegated to the centralized `SessionManager`.
  - **Persistent Sessions**: The main application maintains a separate, persistent session for each test tab, so progress is not lost when switching between them.
- **Dictionary Functionality**:
  - **Popup Viewer/Editor**: Double-clicking a dictionary entry now opens a `Toplevel` popup window. The basic dictionary opens a read-only viewer, while the user dictionary opens a window for editing.
  - **New Entry Button**: The user dictionary tab has a "Neuer Eintrag" button to open the editor popup for creating a new record. The "Save" and "Cancel" buttons have been moved from the tab into this popup.
- **User Interface**:
  - **Performance Tracker**: The top statistics bar now displays two sets of information concurrently:
    - **Live Data**: A live-updating view of the current session's statistics (the current system date and time, viewed questions, correct/incorrect, answer duration).
    - **Last Session Data**: A static view of the final results from the last preceded session of the same test type.
  - **Tabbed Interface**: A multi-tab layout for navigating between different training modes and dictionaries.
  - **Dynamic Text Rendering**: Questions and answers with multi-line content are rendered correctly and adapt to window resizing.
- **Data Management**:
  - Session statistics (correct/incorrect answers, reaction time, session duration) are saved to `results/achievements.tsv`.

## 📂 Project File Structure (`v.1.0.0/`)

```
v.1.0.0/
├── PoT_34aGWO.py                  # Main module: program entry point
├── modules/                        # Folder for individual modules
│   ├── pot_gui.py                  # Main application class, orchestrates UI and holds session managers.
│   ├── pot_config.py               # Configuration: All constants and settings.
│   ├── pot_dictionary_manager.py   # Handles loading, combining, and saving of all dictionary/test data.
│   ├── pot_logic.py                # Core application logic (e.g., dictionary data manipulation).
│   ├── pot_test_session_manager.py # Manages a test session's state, delegating logic to a strategy.
│   ├── pot_test_logic_strategies.py # Contains the logic strategies (Written, Oral, Flashcard) for the SessionManager.
│   ├── pot_written_tests_tab.py    # UI class for the Written Tests tab.
│   ├── pot_oral_tests_tab.py       # UI class for the Oral Tests / Flashcards tab.
│   ├── pot_dictionaries_tabs.py    # UI class managing both dictionary tabs and their popups.
│   ├── pot_performance_tracker.py  # Logic for retrieving and formatting statistics for the top bar.
│   ├── pot_utils.py                # Utility functions and the StatsLineDisplay UI component.
│   └── ...                         # Other helper modules.
├── results/                        # Folder for statistics
│   └── achievements.tsv            # Learning statistics (session data)
├── images/                         # Folder for application icons and images
├── help/PointOfTests_Hilfe.html    # Help (DE/RU/EN)
├── unit_tests/                     # pytest tests (52)
├── requirements.txt                # Python dependencies
└── README.md                       # Project description
```

## Data

The tests and dictionaries are not next to the code. The program takes each file from the first set that has it:
1. `$FLASHCARDS_DATA/v.1/` or `031/dictionaries_and_tools/dictionaries/v.1/`: the author's own exam questions and dictionaries (private, not published);
2. `$FLASHCARDS_DEMO/v.1/` or `031/demo_dictionaries/v.1/`: the public demo: a few general test questions, 40 terms with explanations (“Basic Wörterbuch”), 40 German-Russian words (“Dein Wörterbuch”); CC BY 4.0, written by `031/obvious_tools/make_dictionaries_v1.py`.

Put your own files with the same columns into a set of your own to train on your material.

## Installation

1. **Install Python 3.12+** (recommended)
2. **Create virtual environment** :
   ```bash
   python3 -m venv .venv
   source .venv/bin/activate  # Linux/Mac
   # or
   .venv\Scripts\activate     # Windows
   ```
3. **Install dependencies** :
   ```bash
   pip install -r requirements.txt
   ```

## Usage

1. **Start application** :
   ```bash
   python PoT_34aGWO.py
   ```

   **Help**: the link “Hilfe / Справка (F1)” at the right of the tab bar, or **F1**, opens `help/PointOfTests_Hilfe.html` (German, Russian, English, with screenshots). **F11** toggles full screen, **Esc** leaves it.

2. **"Written Tests" Tab** :
   - Select one or more topics to filter the multiple-choice questions.
   - Answer by selecting the appropriate checkboxes and click "OK" to check the answer.
   - Use the "Back" and "Next" buttons to navigate between questions.

3. **"Oral Tests" / "Flashcards" Tab** :
   - Practice individual questions: "Bekannt" counts as right; "Unbekannt" reveals the answer (counts as wrong), a second click goes on.
   - The "FlashCards-modus" checkbox switches to flashcard training using the dictionaries.
   - Navigate with "Back", "Next", "Known", and "Unknown" buttons.

4. **"Basic Dictionary" Tab** :
   - View the read-only basic vocabulary.
   - Double-click any entry to open a popup window that displays the full, multi-line content for that entry.

5. **"Your Dictionary" Tab** :
   - View and manage your custom dictionary.
   - Double-click an existing entry to open a popup window where you can edit its content.
   - Click the "Neuer Eintrag" (New Entry) button to open a blank popup window and create a new dictionary entry.
   - The "Save" and "Cancel" buttons for editing are located within the popup window.

## License

This project is licensed under the [MIT License](https://opensource.org/licenses/MIT).

---

# Flash Cards v.1.0.0 - Point of Tests

## Beschreibung

**Point of Tests v.1.0.0** ist ein spezialisiertes Lernwerkzeug zur Prüfungsvorbereitung, das Multiple-Choice-Fragen und Lernkartenmodi bietet. Diese Version umfasst eine refaktorierte Architektur und aktualisierte UI-Komponenten.

### ✨ Hauptmerkmale
- **Trainingsmodi**:
  - **Schriftliche Tests**: Multiple-Choice-Fragen zur Prüfungsvorbereitung.
  - **Mündliche Tests**: Individuelle Fragen mit Funktion zum Ein-/Ausblenden der Antwort.
  - **Flashcards**: Wörterbuch-basiertes Lernkartentraining, über eine Checkbox in den Tab "Mündliche Tests" integriert.
- **Code-Architektur**:
  - **Strategie-Muster**: Die Testlogik wird von einem `SessionManager` gehandhabt, der `TestLogic`-Strategien (`WrittenTestLogic`, `OralTestLogic`, `FlashcardTestLogic`) verwendet. Dies trennt die Regeln für jeden Testtyp von der Zustandsverwaltung der Sitzung.
  - **UI/Logik-Trennung**: Test-Tab-Klassen (`WrittenTestsTab`, `OralTestsTab`) sind nun nur noch für die UI-Darstellung verantwortlich. Die gesamte Sitzungslogik wird an den zentralisierten `SessionManager` delegiert.
  - **Persistente Sitzungen**: Die Hauptanwendung verwaltet eine separate, persistente Sitzung für jeden Test-Tab, sodass der Fortschritt beim Wechseln zwischen ihnen nicht verloren geht.
- **Wörterbuch-Funktionalität**:
  - **Popup-Viewer/-Editor**: Ein Doppelklick auf einen Wörterbucheintrag öffnet nun ein `Toplevel`-Popup-Fenster. Das Basis-Wörterbuch öffnet einen schreibgeschützten Viewer, während das Benutzerwörterbuch ein Fenster zum Bearbeiten öffnet.
  - **Schaltfläche für neuen Eintrag**: Der Benutzerwörterbuch-Tab hat eine Schaltfläche "Neuer Eintrag", um das Editor-Popup zum Erstellen eines neuen Eintrags zu öffnen. Die Schaltflächen "Speichern" und "Abbrechen" wurden aus dem Tab in dieses Popup verschoben.
- **Benutzeroberfläche**:
  - **Performance Tracker**: Die obere Statistikleiste zeigt nun gleichzeitig zwei Informationssätze an:
    - **Live-Daten**: Eine live aktualisierte Ansicht der Statistiken der aktuellen Sitzung (die aktuelle Systemzeit, angesehene Fragen, richtig/falsch, Antwort-Dauer).
    - **Zusammenfassung der letzten Sitzung**: Eine statische Ansicht der Endergebnisse der unmittelbar letzte Sitzung des gleichen Typs, die historischen Kontext bietet.
  - **Registerkarten-Oberfläche**: Ein Multi-Tab-Layout zur Navigation zwischen verschiedenen Trainingsmodi und Wörterbüchern.
  - **Dynamische Textdarstellung**: Fragen und Antworten mit mehrzeiligem Inhalt werden korrekt gerendert und passen sich dynamisch an die Fenstergröße an.
- **Datenverwaltung**:
  - Sitzungsstatistiken (Zeitstempel, richtige/falsche Antworten, Reaktionszeit, Sitzungsdauer) werden in `achievements.tsv` gespeichert.

## 📂 Projektdateistruktur (`v.1.0.0/`)

```
v.1.0.0/
├── PoT_34aGWO.py                  # Hauptmodul: Programmeinstiegspunkt
├── modules/                        # Ordner für einzelne Module
│   ├── pot_gui.py                  # Hauptanwendungsklasse, orchestriert die Benutzeroberfläche und verwaltet Sitzungsmanager.
│   ├── pot_config.py               # Konfiguration: Alle Konstanten und Einstellungen.
│   ├── pot_dictionary_manager.py   # Verwaltet das Laden, Kombinieren und Speichern aller Wörterbuch-/Testdaten.
│   ├── pot_logic.py                # Kernanwendungslogik (z.B. Wörterbuchdatenmanipulation).
│   ├── pot_test_session_manager.py # Verwaltet den Zustand einer Testsitzung und delegiert die Logik an eine Strategie.
│   ├── pot_test_logic_strategies.py # Enthält die Logikstrategien (Schriftlich, Mündlich, Lernkarten) für den SessionManager.
│   ├── pot_written_tests_tab.py    # UI-Klasse für den Tab "Schriftliche Tests".
│   ├── pot_oral_tests_tab.py       # UI-Klasse für den Tab "Mündliche Tests" / "Lernkarten".
│   ├── pot_dictionaries_tabs.py    # UI-Klasse zur Verwaltung beider Wörterbuch-Tabs und ihrer Popups.
│   ├── pot_performance_tracker.py  # Logik zum Abrufen und Formatieren von Statistiken für die obere Leiste.
│   ├── pot_utils.py                # Dienstprogrammfunktionen und die UI-Komponente StatsLineDisplay.
│   └── ...                         # Andere Hilfsmodule.
├── results/                        # Ordner für Statistiken
│   └── achievements.tsv            # Lernstatistiken (Sitzungsdaten)
├── images/                         # Ordner für Anwendungssymbole und Bilder
├── help/PointOfTests_Hilfe.html    # Hilfe (DE/RU/EN)
├── unit_tests/                     # pytest-Tests (52)
├── requirements.txt                # Python-Abhängigkeiten
└── README.md                       # Projektbeschreibung
```

## Daten

Tests und Wörterbücher liegen nicht neben dem Code. Das Programm nimmt jede Datei aus dem ersten Satz, der sie enthält:
1. `$FLASHCARDS_DATA/v.1/` oder `031/dictionaries_and_tools/dictionaries/v.1/`: die eigenen Prüfungsfragen und Wörterbücher des Autors (privat, nicht veröffentlicht);
2. `$FLASHCARDS_DEMO/v.1/` oder `031/demo_dictionaries/v.1/`: die öffentliche Demo: einige allgemeine Testfragen, 40 Begriffe mit Erklärungen („Basic Wörterbuch“), 40 Wörter Deutsch-Russisch („Dein Wörterbuch“); CC BY 4.0, erzeugt von `031/obvious_tools/make_dictionaries_v1.py`.

Eigene Dateien mit denselben Spalten in einem eigenen Satz ablegen, um mit eigenem Material zu üben.

## Installation

1. **Python 3.12+ installieren** (empfohlen)
2. **Virtuelle Umgebung erstellen** :
   ```bash
   python3 -m venv .venv
   source .venv/bin/activate  # Linux/Mac
   # oder
   .venv\Scripts\activate     # Windows
   ```
3. **Abhängigkeiten installieren** :
   ```bash
   pip install -r requirements.txt
   ```

## Verwendung

1. **Anwendung starten** :
   ```bash
   python PoT_34aGWO.py
   ```

   **Hilfe**: der Link „Hilfe / Справка (F1)“ rechts in der Reiterleiste oder **F1** öffnet `help/PointOfTests_Hilfe.html` (Deutsch, Russisch, Englisch, mit Screenshots). **F11** schaltet den Vollbildmodus um, **Esc** verlässt ihn.

2. **Registerkarte "Schriftliche Tests"** :
   - Wählen Sie ein oder mehrere Themen aus, um die Multiple-Choice-Fragen zu filtern.
   - Beantworten Sie die Fragen, indem Sie die entsprechenden Kontrollkästchen aktivieren, und klicken Sie auf "OK", um die Antwort zu überprüfen.
   - Verwenden Sie die Schaltflächen "Zurück" und "Weiter", um zwischen den Fragen zu navigieren.

3. **Registerkarte "Mündliche Tests" / "Flashcards"** :
   - Üben Sie einzelne Fragen: „Bekannt“ zählt als richtig; „Unbekannt“ deckt die Antwort auf (zählt als falsch), ein zweiter Klick geht weiter.
   - Die Checkbox "FlashCards-modus" schaltet auf Lernkarten-Training mittels der Wörterbücher um.
   - Navigieren Sie mit den Schaltflächen "Zurück", "Weiter", "Bekannt" und "Unbekannt".

4. **Registerkarte "Basic Wörterbuch (Grundwortschatz)"** :
   - Zeigt dem User den schreibgeschützten Grundwortschatz als eine Tabelle an.
   - Doppelklicken Sie auf einen beliebigen Eintrag, um ein Popup-Fenster zu öffnen, das den vollständigen, mehrzeiligen Inhalt dieses Eintrags anzeigt.

5. **Registerkarte "Dein Wörterbuch"** :
   - Zeigt und lässt verwalten dem User sein benutzerdefiniertes Wörterbuch.
   - Doppelklicken Sie auf einen vorhandenen Eintrag, um ein Popup-Fenster zu öffnen, in dem Sie den Inhalt bearbeiten können.
   - Klicken Sie auf die Schaltfläche "Neuer Eintrag", um ein leeres Popup-Fenster zu öffnen und einen neuen Wörterbucheintrag zu erstellen.
   - Die Schaltflächen "Speichern" und "Abbrechen" zum Bearbeiten befinden sich im Popup-Fenster.

## Lizenz

Dieses Projekt ist unter der [MIT-Lizenz](https://opensource.org/licenses/MIT) lizenziert.
---

# Место тестов v.1.0.0

**Место тестов v.1.0.0** — это специализированный обучающий инструмент для подготовки к тестам, включающий вопросы с множественным выбором и режимы флэш-карточек. Эта версия содержит переработанную архитектуру и обновленные компоненты пользовательского интерфейса.

### ✨ Ключевые особенности
- **Режимы обучения**:
  - **Письменные тесты**: Вопросы с множественным выбором для тренировки к экзаменам.
  - **Устные тесты**: Отдельные вопросы с функцией скрытия/показа ответа.
  - **Флэш-карточки**: Обучение с флэш-карточками на основе словаря, интегрированное во вкладку "Устные тесты" с помощью флажка чекбокса.
- **Архитектура кода**:
  - **Паттерн "Стратегия"**: Логика тестирования обрабатывается `SessionManager`, который использует стратегии `TestLogic` (`WrittenTestLogic`, `OralTestLogic`, `FlashcardTestLogic`). Это отделяет правила для каждого типа теста от управления состоянием сессии.
  - **Разделение UI и логики**: Классы вкладок тестов (`WrittenTestsTab`, `OralTestsTab`) теперь отвечают только за представление пользовательского интерфейса. Вся логика сессии делегируется централизованному `SessionManager`.
  - **Постоянные сессии**: Основное приложение поддерживает отдельную, постоянную сессию для каждой вкладки теста, поэтому прогресс не теряется при переключении между ними.
- **Функциональность словаря**:
  - **Всплывающее окно просмотра/редактирования**: Двойной щелчок по словарной записи теперь открывает всплывающее окно `Toplevel`. Базовый словарь открывает просмотрщик только для чтения, в то время как пользовательский словарь открывает окно для редактирования.
  - **Кнопка "Новая запись"**: Вкладка пользовательского словаря имеет кнопку "Neuer Eintrag" для открытия всплывающего редактора для создания новой записи. Кнопки "Сохранить" и "Отмена" были перемещены из вкладки в это всплывающее окно.
- **Пользовательский интерфейс**:
  - **Трекер производительности**: Верхняя панель статистики теперь отображает два набора информации одновременно:
    - **Данные в реальном времени**: Обновляемое в реальном времени представление статистики текущей сессии (текущее системное время, просмотренные вопросы, правильные/неправильные ответы, продолжительность ответа).
    - **Данные последней сессии**: Статическое представление окончательных результатов непосредственно предыдущей сессии того же типа.
  - **Интерфейс с вкладками**: Многовкладочный макет для навигации между различными режимами обучения и словарями.
  - **Динамическое отображение текста**: Вопросы и ответы с многострочным содержимым отображаются корректно и адаптируются к изменению размера окна.
- **Управление данными**:
  - Статистика сессии (правильные/неправильные ответы, время реакции, продолжительность сессии) сохраняется в `results/achievements.tsv`.

## 📂 Структура файлов проекта (`v.1.0.0/`)

```
v.1.0.0/
├── PoT_34aGWO.py                  # Основной модуль: точка входа в программу
├── modules/                        # Папка для отдельных модулей
│   ├── pot_gui.py                  # Основной класс приложения, организует пользовательский интерфейс и содержит менеджеры сессий.
│   ├── pot_config.py               # Конфигурация: Все константы и настройки.
│   ├── pot_dictionary_manager.py   # Обрабатывает загрузку, объединение и сохранение всех данных словарей/тестов.
│   ├── pot_logic.py                # Основная логика приложения (например, манипуляции с данными словаря).
│   ├── pot_test_session_manager.py # Управляет состоянием тестовой сессии, делегируя логику стратегии.
│   ├── pot_test_logic_strategies.py # Содержит стратегии логики (письменные, устные, карточки) для SessionManager.
│   ├── pot_written_tests_tab.py    # Класс пользовательского интерфейса для вкладки "Письменные тесты".
│   ├── pot_oral_tests_tab.py       # Класс пользовательского интерфейса для вкладки "Устные тесты" / "Карточки".
│   ├── pot_dictionaries_tabs.py    # Класс пользовательского интерфейса, управляющий обеими вкладками словарей и их всплывающими окнами.
│   ├── pot_performance_tracker.py  # Логика для получения и форматирования статистики для верхней панели.
│   ├── pot_utils.py                # Вспомогательные функции и компонент пользовательского интерфейса StatsLineDisplay.
│   └── ...                         # Другие вспомогательные модули.
├── results/                        # Папка для статистики
│   └── achievements.tsv            # Статистика обучения (данные сессий)
├── images/                         # Папка для иконок и изображений приложения
├── help/PointOfTests_Hilfe.html    # Справка (DE/RU/EN)
├── unit_tests/                     # тесты pytest (52)
├── requirements.txt                # Зависимости Python
└── README.md                       # Описание проекта
```

## Данные

Тесты и словари лежат не рядом с кодом. Программа берёт каждый файл из первого набора, где он есть:
1. `$FLASHCARDS_DATA/v.1/` или `031/dictionaries_and_tools/dictionaries/v.1/`: собственные экзаменационные вопросы и словари автора (приватные, не публикуются);
2. `$FLASHCARDS_DEMO/v.1/` или `031/demo_dictionaries/v.1/`: публичное демо: несколько общих тестовых вопросов, 40 понятий с объяснениями («Basic Wörterbuch»), 40 немецко-русских слов («Dein Wörterbuch»); CC BY 4.0, создаётся `031/obvious_tools/make_dictionaries_v1.py`.

Чтобы заниматься по своему материалу, положите свои файлы с теми же столбцами в собственный набор.

## Установка

1. **Установите Python 3.12+** (рекомендуется)
2. **Создайте виртуальное окружение** :
   ```bash
   python3 -m venv .venv
   source .venv/bin/activate  # Linux/Mac
   # или
   .venv\Scripts\activate     # Windows
   ```
3. **Установите зависимости** :
   ```bash
   pip install -r requirements.txt
   ```

## Использование

1. **Запустите приложение** :
   ```bash
   python PoT_34aGWO.py
   ```

   **Справка**: ссылка «Hilfe / Справка (F1)» справа в строке вкладок или **F1** открывает `help/PointOfTests_Hilfe.html` (немецкий, русский, английский, со скриншотами). **F11** — полноэкранный режим, **Esc** — выход из него.

2. **Вкладка "Письменные тесты"** :
   - Выберите одну или несколько тем для фильтрации вопросов с несколькими вариантами ответов.
   - Ответьте, выбрав соответствующие флажки, и нажмите "OK", чтобы проверить ответ.
   - Используйте кнопки "Назад" и "Далее" для навигации между вопросами.

3. **Вкладка "Устные тесты" / "Карточки"** :
   - Практикуйтесь в отдельных вопросах: «Bekannt» (знаю) — засчитывается как верно; «Unbekannt» (не знаю) открывает ответ (засчитывается как неверно), второе нажатие ведёт дальше.
   - Флажок "FlashCards-modus" переключает на тренировку с карточками с использованием словарей.
   - Навигация с помощью кнопок "Назад", "Знаю" и "Не знаю", "Далее".

4. **Вкладка "Базовый словарь"** :
   - Просмотр базового словаря только для чтения.
   - Дважды щелкните любую запись, чтобы открыть всплывающее окно, отображающее полное многострочное содержимое этой записи.

5. **Вкладка "Ваш словарь"** :
   - Просмотр и управление вашим пользовательским словарем.
   - Дважды щелкните существующую запись, чтобы открыть всплывающее окно, где вы можете редактировать ее содержимое.
   - Нажмите кнопку "Neuer Eintrag" (Новая запись), чтобы открыть пустое всплывающее окно и создать новую запись словаря.
   - Кнопки "Сохранить" и "Отмена" для редактирования расположены во всплывающем окне.

## Лицензия

Этот проект распространяется под [лицензией MIT](https://opensource.org/licenses/MIT).
