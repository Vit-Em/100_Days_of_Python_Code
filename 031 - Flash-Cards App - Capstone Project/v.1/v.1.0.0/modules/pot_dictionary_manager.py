# modules/pot_dictionary_manager.py
"""
Dictionary management service for the Flashcard Application.
Handles loading, combining, and managing multiple dictionary sources.
"""

import pandas as pd

from .pot_config import DictionaryConfig
from .pot_utils import resource_path, ic

ENABLE_PROGRESSIVE_LOADING = False

# Fix for python:S7498 - Use dictionary literal
TSV_KWARGS = {
    'engine': 'python',
    'on_bad_lines': 'skip',
    'quotechar': '"'
}


class DictionaryManager:
    """Manages dictionary loading, source detection, and data combination."""

    def __init__(self, config=None):
        self.config = config or DictionaryConfig()

    def load_selected_dictionaries(self, selected_types, topics=None):
        ic(f"DictionaryManager: load_selected_dictionaries called. selected_types: {selected_types}, topics: {topics}")
        if topics:
            return self.load_questions_by_topic(topics)

        ic({"loader": "legacy", "selected": selected_types})
        result = self._load_with_legacy_system(selected_types)
        ic(f"DictionaryManager: load_selected_dictionaries returning {len(result)} items.")
        return result

    def _process_training_dataframe(self, df: pd.DataFrame, dict_info: dict) -> list[dict]:
        """
        Process DataFrame for training/test questions.
        Handles both text_tests and oral_tests formats.
        """
        df_processed = df.copy()

        # Normalize column names to lowercase for robust matching
        df_processed.columns = df_processed.columns.str.lower()


        # Check for required columns (case-insensitive)
        question_col = self.config.QUESTION_COLUMN.lower()

        if question_col not in df_processed.columns:
            ic(f"FATAL: Missing question column. Expected '{question_col}', found: {list(df_processed.columns)}")
            raise ValueError(f"Missing required column '{self.config.QUESTION_COLUMN}' in {dict_info['file']}")

        # Add source column
        if self.config.SOURCE_COLUMN.lower() not in df_processed.columns:
            df_processed[self.config.SOURCE_COLUMN.lower()] = dict_info["source"]

        # Ensure all answer columns exist (for text tests with multiple answers)
        for i in range(1, 8):
            answer_col = f"answer_{i}"
            if answer_col not in df_processed.columns:
                df_processed[answer_col] = ""

        # Add optional columns if missing
        optional_cols = [
            self.config.CORRECT_ANSWERS_COLUMN.lower(),
            self.config.BONUS_COLUMN.lower(),
            self.config.TOPIC_1_COLUMN.lower()
        ]

        for col in optional_cols:
            if col not in df_processed.columns:
                df_processed[col] = ""

        processed_records = df_processed.to_dict(orient="records")
        ic(f"Processed training data: {len(processed_records)} records from {dict_info['source']}")
        return processed_records

    def _process_simple_dataframe(self, df: pd.DataFrame, dict_info: dict) -> list[dict]:
        """
        Process DataFrame for simple dictionary format (word pairs).
        Maps German-Turkish or German-Russian word pairs.
        """
        df_processed = df.copy()
        df_processed.columns = df_processed.columns.str.lower()

        if dict_info['source'] == 'basic_dict':
            rename_map = {
                self.config.WORD_1_COLUMN.lower(): self.config.USER_DICT_GERMAN_COL,
                self.config.PART_1_COLUMN.lower(): self.config.PART_OF_SPEECH_DE_COLUMN,
                self.config.WORD_2_COLUMN.lower(): self.config.USER_DICT_TRANSLATION_COL,
                self.config.PART_2_COLUMN.lower(): self.config.PART_OF_SPEECH_TR_COLUMN
            }
        else:
            # Rename map for user dictionaries (matching TSV header)
            rename_map = {
                self.config.USER_DICT_GERMAN_COL.lower(): self.config.USER_DICT_GERMAN_COL,
                self.config.PART_OF_SPEECH_DE_COLUMN.lower(): self.config.PART_OF_SPEECH_DE_COLUMN,
                self.config.USER_DICT_TRANSLATION_COL.lower(): self.config.USER_DICT_TRANSLATION_COL,
                self.config.PART_OF_SPEECH_TR_COLUMN.lower(): self.config.PART_OF_SPEECH_TR_COLUMN
            }

        df_processed.rename(columns=rename_map, inplace=True)

        # Add source if not present
        if self.config.SOURCE_COLUMN not in df_processed.columns:
            df_processed[self.config.SOURCE_COLUMN] = dict_info["source"]

        processed_records = df_processed.to_dict(orient="records")
        ic(f"Processed simple dictionary: {len(processed_records)} records from {dict_info['source']}")
        return processed_records

    def _load_with_legacy_system(self, selected_types):
        """
        Load dictionaries using the legacy full-loading system.
        Handles both training (tests) and simple (word pairs) formats.
        """
        data = []
        for dict_type in selected_types:
            if dict_type not in self.config.DICTIONARIES:
                ic(f"Warning: Unknown dictionary type '{dict_type}'")
                continue

            dict_info = self.config.DICTIONARIES[dict_type]
            file_path = resource_path(dict_info["file"])
            ic(f"Attempting to read file: {file_path}")

            try:
                df = pd.read_csv(
                    file_path,
                    sep=dict_info.get("delimiter", "\t"),
                    **TSV_KWARGS
                )
                ic(f"DataFrame loaded with {len(df)} rows from {dict_info['file']}")

                # Determine processing method based on type
                dict_type_key = dict_info.get('type', 'simple')

                if dict_type_key == 'training':
                    # Process as test/question data
                    processed_records = self._process_training_dataframe(df, dict_info)
                    data.extend(processed_records)
                else:
                    # Process as simple word pair dictionary
                    processed_data = self._process_simple_dataframe(df, dict_info)
                    data.extend(processed_data)

            except FileNotFoundError as e:
                ic(f"File not found: {file_path}")
                raise FileNotFoundError(f"Error: Dictionary file not found at {file_path}") from e
            except (ValueError, KeyError) as e:
                ic({"legacy_error": str(e), "file": file_path, "type": type(e).__name__})
                raise ValueError(f"Data processing error while loading {file_path}: {e}") from e

        ic(f"Legacy load complete: {len(data)} total entries from {len(selected_types)} sources")
        return data

    def load_questions_by_topic(self, topics):
        ic(f"DictionaryManager: load_questions_by_topic called. topics: {topics}")
        dict_type = 'text_tests' # Assume 'text_tests' for now
        if dict_type not in self.config.DICTIONARIES:
            ic(f"Warning: {dict_type} not found in DICTIONARIES config")
            return []

        dict_info = self.config.DICTIONARIES[dict_type]
        file_path = resource_path(dict_info["file"])

        try:
            df = pd.read_csv(
                file_path,
                sep=dict_info.get("delimiter", "\t"),
                **TSV_KWARGS
            )

            ic(f"Loaded {len(df)} rows for topic filtering from {file_path}")

            all_questions = self._process_training_dataframe(df, dict_info)
            ic(f"Total questions available after processing: {len(all_questions)}")

            # Return all if "Alle Gemischt" is selected
            if self.config.TOPIC_ALL_MIXED in topics or not topics:
                ic("Returning all questions (no topic filter)")
                return all_questions

            # Filter by specific topics and/or bonus questions
            topic_col = self.config.TOPIC_1_COLUMN.lower()
            bonus_col = self.config.BONUS_COLUMN.lower()
            
            is_bonus_filter_active = "Bonus Fragen" in topics
            other_topics = [t for t in topics if t != "Bonus Fragen"]
            
            filtered_questions = []
            
            for q in all_questions:
                is_bonus_question = q.get(bonus_col) == 1
                
                topic_value = q.get(topic_col, "")
                topic_code = topic_value.split('[')[-1].split(']')[0] if '[' in topic_value else topic_value
                in_selected_topic = topic_code in other_topics
                
                if (is_bonus_filter_active and is_bonus_question) or (other_topics and in_selected_topic):
                    filtered_questions.append(q)

            ic(f"Filtered to {len(filtered_questions)} questions for topics: {topics}")
            return filtered_questions

        except FileNotFoundError as e:
            ic(f"File not found: {file_path}")
            raise FileNotFoundError(f"Error: Dictionary file not found at {file_path}") from e
        except (ValueError, KeyError) as e:
            ic({"topic_load_error": str(e), "file": file_path, "type": type(e).__name__})
            raise ValueError(f"Data processing error while filtering topics from {file_path}: {e}") from e

    def get_dictionary_file_paths(self, selected_types):
        """Get file paths for selected dictionary types."""
        return [
            self.config.DICTIONARIES[dt]["file"]
            for dt in selected_types
            if dt in self.config.DICTIONARIES
        ]

    def get_source_type(self, file_path):
        """Determine source type from file path."""
        for info in self.config.DICTIONARIES.values():
            if info["file"] == file_path:
                return info["source"]
        return "deutsch"

    def get_dictionary_info(self, dict_type):
        """Get configuration info for a dictionary type."""
        return self.config.DICTIONARIES.get(dict_type)

    def get_all_dictionary_types(self):
        """Get list of all available dictionary types."""
        return list(self.config.DICTIONARIES.keys())

    def get_default_checked_types(self):
        """Get list of dictionary types that should be checked by default."""
        return [
            k for k, v in self.config.DICTIONARIES.items()
            if v.get("default_checked", False)
        ]