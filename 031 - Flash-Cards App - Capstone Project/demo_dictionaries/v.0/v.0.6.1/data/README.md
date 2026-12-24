# Demo dictionaries (200 cards each)

`De_Ru.csv`, `British_en.csv`, `American_en.csv`: 200 cards per dictionary (20 acronyms, 36 per CEFR level A1-C1 at equal rank
distances), picked by `make_demo.py` of the project; the complete dictionaries are not published. The files are packed into the APK; the app reads them locally (no network).

Origin: The first research and experiments of this project ran locally with the word lists of Matthias Buchmeier, the Oxford dictionary and the American National Corpus (ANC). Those materials were removed and replaced by open sources: Leipzig Corpora Collection (CC BY 4.0), Google Books Ngram (CC BY 3.0) and Tatoeba (CC BY 2.0 FR). The demo dictionaries in `data/` are built only from the open sources; the original materials are not part of this repository.

Licence of the data: CC BY 4.0. Sources of the word order (changed: counts turned into a rank order):
- Leipzig Corpora Collection (Goldhahn, Eckart, Quasthoff 2012), CC BY 4.0, commercial use confirmed in writing by the project (15.12.2026);
- Google Books Ngram, American English, version 20200217 (Michel et al., Science 2011), CC BY 3.0;
- Tatoeba word counts, CC BY 2.0 FR (https://tatoeba.org).
Russian translations (English dictionaries): made word by word with Google Translate and DeepL, proofread by the author.
The German demo (`De_Ru.csv`, 200 words: 36 per level A1–C1 and 20 abbreviations) is a hand-written list with checked translations (CC BY 4.0).
