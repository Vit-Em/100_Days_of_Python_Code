"""v.0 pipeline: joins the English word list with its parts of speech into eng_words.csv, without duplicates."""
import csv
import re  # Regular expression module for data cleaning
import os
import sys

sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), "common"))  # -I drops the script dir
from data_paths import WORK  # noqa: E402

W = str(WORK)  # inputs and outputs of the pipeline (031/.env FLASHCARDS_WORK)

# File paths
input_file1 = os.path.join(W, "english_word_list.txt")
input_file2 = os.path.join(W, "english_word_list_pos.txt")
output_file = os.path.join(W, "eng_words.csv")


def clean_and_extract_words(input_path: str) -> list:
    """
    Reads an input text file, extracts unique words, and returns them as a list.

    Args:
        input_path (str): The path to the input text file.

    Returns:
        list: A list containing the unique words (lowercase).
    """
    unique_words = []
    try:
        with open(input_path, "r", encoding="utf-8") as file:
            for line in file:
                # Remove numerical prefixes and any leading/trailing whitespace
                cleaned_line = re.sub(r"^\s*\d+\)\s*", "", line).strip()

                # Split on spaces or hyphens to handle words like "middle-class"
                words = re.split(r"\s+|-", cleaned_line)

                for word in words:
                    # Ensure the word is not empty or whitespace
                    if word.strip():
                        unique_words.append(word.lower())
    except FileNotFoundError:
        print(f"Error: Input file not found at {input_path}.")
    except Exception as e:
        print(f"An error occurred while reading the file: {e}")

    return unique_words


def parse_words_with_parts_of_speech(input_path: str) -> list:
    """
    Reads an input text file, extracts word and part of speech pairs,
    and returns them as a list of tuples.

    Args:
        input_path (str): The path to the input text file.

    Returns:
        list: A list of tuples, where each tuple is (word, part_of_speech).
              The part_of_speech is a string with all parts of speech separated by commas.
    """
    words_with_pos = []
    try:
        with open(input_path, "r", encoding="utf-8") as file:
            for line in file:
                # Remove any leading/trailing whitespace
                cleaned_line = line.strip()

                # Skip empty or invalid lines
                if not cleaned_line:
                    continue

                # Extract word and part of speech using a whitespace-based split
                # Expected format: "word part_of_speech"
                # Example: "acid n., adj."
                match = re.match(r"^(.+?)\s+([a-z.,\s]+)$", cleaned_line)
                if match:
                    word, part_of_speech = match.groups()
                    # Clean up the part of speech by removing extra spaces and normalizing commas
                    part_of_speech = re.sub(r"\s*,\s*", ", ", part_of_speech.strip())
                    words_with_pos.append((word.lower(), part_of_speech))
                else:
                    print(f"Skipping invalid line: {cleaned_line}")
    except FileNotFoundError:
        print(f"Error: Input file not found at {input_path}.")
    except Exception as e:
        print(f"An error occurred while reading the file: {e}")

    return words_with_pos


def write_to_csv(output_path: str, data: list):
    """
    Writes words with their parts of speech to a CSV file.

    Args:
        output_path (str): File path of the output CSV file.
        data (list): A list of tuples, where each tuple is (word, part_of_speech).
    """
    try:
        with open(output_path, "w", newline="", encoding="utf-8") as csvfile:
            writer = csv.writer(csvfile)
            writer.writerow(["Word", "Part of Speech"])  # Write header

            for word, part_of_speech in data:
                writer.writerow([word, part_of_speech])  # Write word and part of speech
    except Exception as e:
        print(f"An error occurred while writing to the output file: {e}")


def remove_duplicates_from_csv(csv_path: str):
    """
    Reads a CSV file, removes duplicate entries based on the "Word" column,
    and overwrites the file with the cleaned data.

    Args:
        csv_path (str): The path to the CSV file.
    """
    unique_entries = {}
    try:
        # Read the CSV file and store unique entries
        with open(csv_path, "r", encoding="utf-8") as csvfile:
            reader = csv.reader(csvfile)
            header = next(reader)  # Read the header
            for row in reader:
                word, part_of_speech = row
                if word not in unique_entries:
                    unique_entries[word] = part_of_speech
                else:
                    # If the word already exists, combine parts of speech
                    existing_parts = unique_entries[word]
                    if part_of_speech not in existing_parts:
                        unique_entries[word] = existing_parts + ", " + part_of_speech

        # Write the unique entries back to the CSV file
        with open(csv_path, "w", newline="", encoding="utf-8") as csvfile:
            writer = csv.writer(csvfile)
            writer.writerow(header)  # Write the header
            for word, part_of_speech in unique_entries.items():
                writer.writerow([word, part_of_speech])

        print(
            f"Successfully removed duplicates and saved the cleaned data to {csv_path}."
        )
    except FileNotFoundError:
        print(f"Error: CSV file not found at {csv_path}.")
    except Exception as e:
        print(f"An error occurred while processing the CSV file: {e}")


import ast  # For safely evaluating the dictionary string from the file


def update_csv_with_new_words(new_words_path: str, csv_path: str):
    """
    Reads a dictionary of words and their parts of speech from a text file,
    and updates the "Part of Speech" column in a CSV file if it is empty.

    Args:
        new_words_path (str): Path to the text file containing the dictionary.
        csv_path (str): Path to the CSV file to be updated.
    """
    try:
        # Step 1: Read the dictionary from the new_words.txt file
        with open(new_words_path, "r", encoding="utf-8") as file:
            new_words_dict = ast.literal_eval(
                file.read()
            )  # Safely evaluate the dictionary string

        # Step 2: Read the CSV file and update the "Part of Speech" column
        updated_rows = []
        with open(csv_path, "r", encoding="utf-8") as csvfile:
            reader = csv.DictReader(csvfile)
            fieldnames = reader.fieldnames  # Get the header (column names)

            for row in reader:
                word = row["Word"].lower()  # Normalize the word to lowercase
                part_of_speech = row["Part of Speech"]

                # If the "Part of Speech" column is empty and the word exists in the dictionary, update it
                if not part_of_speech and word in new_words_dict:
                    row["Part of Speech"] = new_words_dict[word]

                updated_rows.append(row)

        # Step 3: Write the updated rows back to the CSV file
        with open(csv_path, "w", newline="", encoding="utf-8") as csvfile:
            writer = csv.DictWriter(csvfile, fieldnames=fieldnames)
            writer.writeheader()  # Write the header
            writer.writerows(updated_rows)  # Write the updated rows

        print(
            f"Successfully updated {csv_path} with new parts of speech from {new_words_path}."
        )

    except FileNotFoundError:
        print(f"Error: File not found at {new_words_path} or {csv_path}.")
    except Exception as e:
        print(f"An error occurred while updating the CSV file: {e}")


# Example usage in the main process
if __name__ == "__main__":
    # Paths to the files
    new_words_file = os.path.join(W, "new_words.txt")  # File containing the dictionary of new words and parts of speech
    eng_words_csv = os.path.join(W, "eng_words.csv")  # CSV file to be updated

    # Call the function to update the CSV file
    update_csv_with_new_words(new_words_file, eng_words_csv)
    # # Step 1: Parse words from input_file1
    # words_from_file1 = clean_and_extract_words(input_file1)
    #
    # # Step 2: Parse words with parts of speech from input_file2
    # words_with_pos_from_file2 = parse_words_with_parts_of_speech(input_file2)
    #
    # # Step 3: Combine words from both files
    # combined_data = []
    #
    # # Add words from file1 with empty part of speech
    # for word in words_from_file1:
    #     combined_data.append((word, ""))
    #
    # # Add words from file2 with their parts of speech
    # combined_data.extend(words_with_pos_from_file2)
    #
    # # Step 4: Write combined data to output_file
    # if combined_data:
    #     write_to_csv(output_file, combined_data)
    #     print(f"Successfully wrote {len(combined_data)} entries to {output_file}.")
    # else:
    #     print("No data to write to the output file.")
    #
    # # Step 5: Remove duplicates from the CSV file
    remove_duplicates_from_csv(output_file)
