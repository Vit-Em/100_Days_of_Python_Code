"""v.0 pipeline: lists the words of eng_words.csv that have no part of speech."""
import csv
import os
import sys

sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), "common"))  # -I drops the script dir
from data_paths import WORK  # noqa: E402

W = str(WORK)  # inputs and outputs of the pipeline (031/.env FLASHCARDS_WORK)


def extract_words_with_missing_pos(csv_path: str) -> list:
    """
    Extracts words from a CSV file where the "Part of Speech" column is empty.

    Args:
        csv_path (str): The path to the CSV file.

    Returns:
        list: A list of words with missing parts of speech.
    """
    words_with_missing_pos = []
    try:
        with open(csv_path, "r", encoding="utf-8") as csvfile:
            reader = csv.reader(csvfile)
            next(reader)  # Skip the header
            for row in reader:
                word, part_of_speech = row
                if not part_of_speech.strip():  # Check if "Part of Speech" is empty
                    words_with_missing_pos.append(word)
    except FileNotFoundError:
        print(f"Error: CSV file not found at {csv_path}.")
    except Exception as e:
        print(f"An error occurred while processing the CSV file: {e}")

    return words_with_missing_pos


# Write the unique entries back to the CSV file


# Example usage
if __name__ == "__main__":
    missing_words = extract_words_with_missing_pos(os.path.join(W, "eng_words.csv"))
    print(f"Found {len(missing_words)} words with missing parts of speech.")
    print(missing_words[:-5])  # Print the first 10 words as a sample
