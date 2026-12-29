<div align="center">

[English](README.md) · **Русский** · [Deutsch](README.de.md)

# 🃏 FlashCards: от учебного задания на Python до приложения для Android

**Одна идея, все версии в одном репозитории: маленький тренажёр карточек на Python вырос в тренажёр экзаменов и полноценное офлайн-приложение для Android.**

`Python · Tkinter` → `Kivy` → `exam trainer` → `Kotlin · Jetpack Compose`

![code](https://img.shields.io/badge/code-MIT-2ea44f) ![demo data](https://img.shields.io/badge/demo%20data-CC%20BY%204.0-1f6feb) ![languages](https://img.shields.io/badge/UI-EN%20·%20DE%20·%20RU-8250df) ![offline](https://img.shields.io/badge/Android-100%25%20offline-f59e0b)

<a href="https://buymeacoffee.com/vitem" target="_blank"><img src="https://img.shields.io/badge/Buy%20Me%20a%20Coffee-FFDD00?style=for-the-badge&logo=buymeacoffee&logoColor=black" alt="Buy Me A Coffee" height="32"></a>

<!-- HERO GIF (8-12 s, 640 px): the same word on v.0.0.0 → v.0.8.0 → v.6.0.0, side by side. docs/hero.gif -->

</div>

---

## История за одну минуту

День 31 курса по Python: сделать приложение с карточками: один CSV, одно окно, кнопки ❌ и ✅. Я на этом не остановился.

<img src="FlashCards-Project.svg" alt="Дерево версий проекта: от v.0.0.0 до v.6.0.0" width="100%">

Дерево показывает, откуда выросла каждая версия: линия для ПК, линия для мобильных, ответвление в тренажёр экзаменов и перезапуск на Kotlin. Каждый блок — ветка этого репозитория; таблица ниже открывает её.

| | Версия | Что изменилось | Попробовать |
|---|---|---|---|
| 🌱 | **v.0.0.0** | Итоговый проект курса: Tkinter, один CSV «немецкий→русский». | [читать](v.0/README.ru.md) |
| 🌿 | **v.0.0.2** | Моя первая собственная программа: одно окно, «немецкий→русский», выбор с весами по частоте, статистика сессии. | [открыть](https://github.com/Vit-Em/100_Days_of_Python_Code/tree/v.0.0.2/031%20-%20Flash-Cards%20App%20-%20Capstone%20Project/v.0/v.0.0.2) |
| 🧠 | **v.0.5.0** | Три словаря (DE, британский, американский → RU), случайный выбор с весами, статистика обучения. | [открыть](https://github.com/Vit-Em/100_Days_of_Python_Code/tree/v.0.5.0/031%20-%20Flash-Cards%20App%20-%20Capstone%20Project/v.0/v.0.5.0) |
| 🧰 | **v.0.8.0** | Четыре словаря, свой словарь (любой набор «вопрос-ответ»), поэтапная загрузка, умный перенос текста. | [open](https://github.com/Vit-Em/100_Days_of_Python_Code/tree/v.0.8.0/031%20-%20Flash-Cards%20App%20-%20Capstone%20Project/v.0/v.0.8.0) |
| 📱 | **v.0.6.0** | Первая попытка для мобильных: Kivy / KivyMD, APK. Работало на реальном планшете и показало, что нужно телефону. | [open](https://github.com/Vit-Em/100_Days_of_Python_Code/tree/v.0.6.0/031%20-%20Flash-Cards%20App%20-%20Capstone%20Project/v.0/v.0.6.0) |
| 🧱 | **v.0.6.1** | Честный тупик: тот же код, только для ПК; оставлен как урок. | [open](https://github.com/Vit-Em/100_Days_of_Python_Code/tree/v.0.6.1/031%20-%20Flash-Cards%20App%20-%20Capstone%20Project/v.0/v.0.6.1) |
| 🎓 | **v.1.0.0** | *Point of Tests*: тренажёр экзаменов (письменные и устные вопросы) на том же движке. | [open](https://github.com/Vit-Em/100_Days_of_Python_Code/tree/v.1.0.0/031%20-%20Flash-Cards%20App%20-%20Capstone%20Project/v.1/v.1.0.0) |
| 🚀 | **v.6.0.0** | Переписано на Kotlin и Jetpack Compose: уровни A1–C1, мини-игры, значки, день/ночь, EN·DE·RU, без сети. | [open](https://github.com/Vit-Em/100_Days_of_Python_Code/tree/v.6.0.0/031%20-%20Flash-Cards%20App%20-%20Capstone%20Project/v.6/v.6.0.0) |

> Каждая версия — ветка этого репозитория: `git checkout v.0.5.0`, и программа запускается ровно такой, какой была.

## Почему это больше, чем игрушка

- **Слова берутся из корпусов, а не из списка, который мне понравился.** Порядок карточек вычислен по открытым данным: Leipzig Corpora Collection (CC BY 4.0), Google Books Ngram (CC BY 3.0) и Tatoeba (CC BY 2.0 FR).
- **Учится вместе с вами.** У каждой карточки есть вес, и веса решают, что вы увидите дальше (в Android-приложении пропущенное слово возвращается в той же сессии).
- **Оно выросло.** Android-приложение держит «окно» словаря по частоте, безопасно сохраняет прогресс в фоне и покрыто 121 модульным тестом.
- **Честно о данных.** В репозитории лежат *демо*-словари (3 × 200 карточек). Полные словари не публикуются; если задан `FLASHCARDS_DATA`, каждая версия берёт полный набор, иначе — демо.

## Выберите версию

- *Хочу увидеть за 10 секунд* → смотрите GIF вверху страницы каждой версии.
- *Хочу запустить* → в README каждой версии есть блок **Run** из трёх строк.
- *Хочу прочитать код этого пути* → начните с v.0.0.2, затем v.0.5.0, затем v.0.8.0, затем v.6.

## Авторство и лицензии

Код: MIT. Демо-словари: CC BY 4.0 (источники и атрибуция — в `demo_dictionaries/v.0/<версия>/data/README.md` и `NOTICE`).
Начато как итоговый проект курса *100 Days of Code: Python*, день 31.

---

<div align="center">

Понравился путь? <a href="https://buymeacoffee.com/vitem" target="_blank"><img src="https://img.shields.io/badge/Buy%20Me%20a%20Coffee-FFDD00?style=for-the-badge&logo=buymeacoffee&logoColor=black" alt="Buy Me A Coffee" height="32"></a>

</div>
