"""v.0 pipeline: converts the raw English word counts (any encoding) to UTF-8."""
import os
import sys
import chardet
sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), "common"))  # -I drops the script dir
from data_paths import WORK  # noqa: E402

W = str(WORK)  # inputs and outputs of the pipeline (031/.env FLASHCARDS_WORK)

# Step 1: Define file paths
corpus_file = os.path.join(W, "english_word_counts_raw.txt")  # Input file
utf8_file = os.path.join(W, "english_word_counts.txt")  # Output file in UTF-8

# Step 2: Check if the input file exists
if not os.path.isfile(corpus_file):
    raise FileNotFoundError(f"The file {corpus_file} was not found.")

# Step 3: Detect the encoding and decode the file to UTF-8
try:
    # Open the file in binary mode and detect its encoding
    with open(corpus_file, "rb") as f:
        raw_data = f.read()
        detected = chardet.detect(raw_data)
        source_encoding = detected["encoding"]
        print(
            f"Detected encoding: {source_encoding} (confidence: {detected['confidence'] * 100:.2f}%)"
        )

        # Decode the content using the detected encoding
        decoded_content = raw_data.decode(source_encoding)

    # Step 4: Save the decoded content as UTF-8
    with open(utf8_file, "w", encoding="utf-8") as f:
        f.write(decoded_content)
        print(
            f"File has been successfully converted to UTF-8 and saved as {utf8_file}."
        )

except UnicodeDecodeError as e:
    print(f"Error decoding file: {e}")
except Exception as e:
    print(f"An unexpected error occurred: {e}")
