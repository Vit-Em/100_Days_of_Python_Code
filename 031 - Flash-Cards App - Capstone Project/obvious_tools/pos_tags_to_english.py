"""v.0 pipeline: formats the English word counts and replaces part-of-speech tags by English names."""
import pandas as pd
import os
import sys

# Path to the file
sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), "common"))  # -I drops the script dir
from data_paths import WORK  # noqa: E402

W = str(WORK)  # inputs and outputs of the pipeline (031/.env FLASHCARDS_WORK)
csv_file_path = os.path.join(W, "english_word_counts.txt")

# Dictionaries for POS tag mapping
pos_tags_en = {
    "CC": "Coordinating conjunction",
    "CD": "Cardinal number",
    "DT": "Determiner",
    "EX": "Existential there",
    "FW": "Foreign word",
    "IN": "Preposition or subordinating conjunction",
    "JJ": "Adjective",
    "JJR": "Adjective, comparative",
    "JJS": "Adjective, superlative",
    "LS": "List item marker",
    "MD": "Modal",
    "NN": "Noun, singular or mass",
    "NNS": "Noun, plural",
    "NNP": "Proper noun, singular",
    "NNPS": "Proper noun, plural",
    "PDT": "Predeterminer",
    "POS": "Possessive ending",
    "PRP": "Personal pronoun",
    "PRP$": "Possessive pronoun",
    "RB": "Adverb",
    "RBR": "Adverb, comparative",
    "RBS": "Adverb, superlative",
    "RP": "Particle",
    "SYM": "Symbol",
    "TO": "to",
    "UH": "Interjection",
    "VB": "Verb, base form",
    "VBD": "Verb, past tense",
    "VBG": "Verb, gerund or present participle",
    "VBN": "Verb, past participle",
    "VBP": "Verb, non-3rd person singular present",
    "VBZ": "Verb, 3rd person singular present",
    "WDT": "Wh-determiner",
    "WP": "Wh-pronoun",
    "WP$": "Possessive wh-pronoun",
    "WRB": "Wh-adverb",
}

pos_tags_ru = {
    "CC": "Координационный союз",
    "CD": "Количественное числительное",
    "DT": "Определитель",
    "EX": "Экзистенциальное 'there'",
    "FW": "Иностранное слово",
    "IN": "Предлог или подчинительный союз",
    "JJ": "Прилагательное",
    "JJR": "Прилагательное, сравнительная степень",
    "JJS": "Прилагательное, превосходная степень",
    "LS": "Маркер элемента списка",
    "MD": "Модальный глагол",
    "NN": "Существительное, единственное число или неисчисляемое",
    "NNS": "Существительное, множественное число",
    "NNP": "Имя собственное, единственное число",
    "NNPS": "Имя собственное, множественное число",
    "PDT": "Предопределитель",
    "POS": "Притяжательное окончание",
    "PRP": "Личное местоимение",
    "PRP$": "Притяжательное местоимение",
    "RB": "Наречие",
    "RBR": "Наречие, сравнительная степень",
    "RBS": "Наречие, превосходная степень",
    "RP": "Частица",
    "SYM": "Символ",
    "TO": "'to'",
    "UH": "Междометие",
    "VB": "Глагол, инфинитив",
    "VBD": "Глагол, прошедшее время",
    "VBG": "Глагол, герундий или причастие настоящего времени",
    "VBN": "Глагол, причастие прошедшего времени",
    "VBP": "Глагол, настоящее время, не 3-е лицо единственного числа",
    "VBZ": "Глагол, настоящее время, 3-е лицо единственного числа",
    "WDT": "Вопросительный определитель",
    "WP": "Вопросительное местоимение",
    "WP$": "Притяжательное вопросительное местоимение",
    "WRB": "Вопросительное наречие",
}


# Function to replace acronyms (unchanged)
def replace_acronyms(df):
    df["POS_TAG_EN"] = df["POS_TAG"].map(pos_tags_en).fillna("Unknown")
    df["POS_TAG_RU"] = df["POS_TAG"].map(pos_tags_ru).fillna("Unknown")
    return df


# Check if the file exists
if not os.path.isfile(csv_file_path):
    print(f"Error: The file '{csv_file_path}' was not found.")
    exit()


# Read the file
try:
    df = pd.read_csv(
        csv_file_path,
        sep="\t",
        encoding="utf-8",
        header=None,
        names=["word", "word_copy", "POS_TAG", "frequency"],
    )
except Exception as e:
    print(f"Error reading the file: {e}")
    exit()

# Replace acronyms
df = replace_acronyms(df)

# Save the file with the correct column order
new_csv_file = os.path.join(W, "english_word_counts_formatted.csv")
df[["frequency", "word", "POS_TAG_EN", "POS_TAG_RU"]].to_csv(
    new_csv_file, index=False, encoding="utf-8"
)

print(
    f"The table was successfully supplemented with translated parts of speech and saved in '{new_csv_file}'."
)

# import pandas as pd
# import os
#
# # Path to the file
# csv_file_path = os.path.join(W, "english_word_counts_formatted.csv")
#
# # Function to check for encoding errors in any word
# def has_encoding_error(row):
#     for word in row:
#         if '�' in str(word):
#             return True
#     return False
#
# # Check if the file exists
# if not os.path.isfile(csv_file_path):
#     print(f"Error: The file '{csv_file_path}' was not found.")
#     exit()
#
# # Read the file
# try:
#     df = pd.read_csv(csv_file_path, encoding="utf-8")
# except Exception as e:
#     print(f"Error reading the file: {e}")
#     exit()
#
# # Remove rows with encoding errors in any column
# df = df[~df.apply(has_encoding_error, axis=1)]
#
# # Save the cleaned DataFrame back to the same CSV file (overwrites the original file)
# df.to_csv(csv_file_path, index=False, encoding="utf-8")
#
# print(f"The table was cleaned and saved to '{csv_file_path}'.")
