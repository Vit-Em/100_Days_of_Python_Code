# modules/pot_logic.py
"""
Core logic for the Flashcard Application.
Handles answer checking and other business logic.
"""
from typing import List, Dict, Any
import random
import pandas as pd
from .pot_tracing import ic

class PotLogic:
    def __init__(self, app):
        self.app = app
        self.ui_config = app.ui_config
        self.dict_config = app.dict_config
        self.dictionary_manager = app.dictionary_manager
        self.user_dictionary_data = []
        self.basic_dictionary_data = []

    def load_user_dictionary_data(self):
        """Loads user dictionary data into self.user_dictionary_data."""
        # Assuming 'de_ru' is the key for the user-editable dictionary in DICTIONARIES
        user_dict_type_key = 'de_ru' 
        self.user_dictionary_data = self.dictionary_manager.load_selected_dictionaries([user_dict_type_key])

    def load_basic_dictionary_data(self):
        """Loads basic dictionary data into self.basic_dictionary_data."""
        basic_dict_type_key = 'basic_dict'
        self.basic_dictionary_data = self.dictionary_manager.load_selected_dictionaries([basic_dict_type_key])


    def check_answers(self, selected_answers: List[int], correct_answers: List[int]) -> Dict[str, Any]:
        """
        Compares selected answers against correct answers and returns a structured result.

        Args:
            selected_answers (List[int]): A list of 1-based indices of answers selected by the user.
            correct_answers (List[int]): A list of 1-based indices of the correct answers.


        Returns:
            Dict[str, Any]: A dictionary containing:
                - 'is_correct': bool, True if all selected answers are correct and all correct answers are selected.
                - 'feedback': Dict[int, str], mapping original answer index to feedback ('correct', 'incorrect', 'missed').
                - 'correct_count': int, number of correctly selected answers.
                - 'incorrect_count': int, number of incorrectly selected answers.
                - 'missed_count': int, number of correct answers not selected.
        """
        selected_set = set(selected_answers)
        correct_set = set(correct_answers)

        feedback = {}
        correct_count = 0
        incorrect_count = 0
        missed_count = 0

        # Check selected answers
        for ans_index in selected_set:
            if ans_index in correct_set:
                feedback[ans_index] = 'correct'
                correct_count += 1
            else:
                feedback[ans_index] = 'incorrect'
                incorrect_count += 1

        # Check unselected correct answers
        for ans_index in correct_set:
            if ans_index not in selected_set:
                feedback[ans_index] = 'missed'
                missed_count += 1

        is_fully_correct = (selected_set == correct_set)

        return {
            'is_correct': is_fully_correct,
            'feedback': feedback,
            'correct_count': correct_count,
            'incorrect_count': incorrect_count,
            'missed_count': missed_count
        }

    def save_user_dictionary(self):
        """
        Saves the user dictionary data to its file, ensuring data consistency.
        This revised method builds a single DataFrame and cleans it to prevent data corruption.
        """
        if not self.user_dictionary_data:
            return False, "No data to save."

        try:
            # Create a DataFrame from the in-memory data in one step.
            df = pd.DataFrame(self.user_dictionary_data)

            # Drop rows where all elements are NA (or empty strings after conversion)
            # This is a more robust way to clean invalid/empty rows.
            df = df.dropna(how='all')
            
            # Exclude the 'source' column from being saved to the file, if it exists
            if 'source' in df.columns:
                df_to_save = df.drop(columns='source')
            else:
                df_to_save = df

            if df_to_save.empty:
                return False, "No valid data to save after sanitization."

            file_path = self.dict_config.DICTIONARIES['de_ru']['file']
            df_to_save.to_csv(file_path, index=False, sep=self.dict_config.DICTIONARY_SEPARATOR)
            
            # Crucially, update the in-memory data to match what was saved.
            self.user_dictionary_data = df.to_dict(orient='records')
            
            return True, self.ui_config.SAVE_SUCCESS_MSG.format(file_path)
        except Exception as e:
            # Catch potential errors during DataFrame creation or file I/O.
            ic(f"Error during save_user_dictionary: {e}")
            return False, f"An unexpected error occurred during save: {e}"

    def cancel_changes(self):
        self.load_user_dictionary_data() # Reload internal data
        return self.ui_config.SAVE_CANCEL_MSG

    def add_new_user_dictionary_entry(self, entry_data: Dict[str, str]):
        """Appends a new entry to the in-memory user dictionary."""
        self.user_dictionary_data.append(entry_data)

    def update_user_dictionary_entry(self, row_index: int, new_data: Dict[str, str]):
        """Updates an entire entry at a given index."""
        if 0 <= row_index < len(self.user_dictionary_data):
            self.user_dictionary_data[row_index].update(new_data)


    def load_flashcard_dictionary_data(self):
        """Loads and prepares data from all 'simple' type dictionaries for flashcard mode."""
        simple_dict_keys = [k for k, v in self.dict_config.DICTIONARIES.items() if v.get('type') == 'simple']
        
        if not simple_dict_keys:
            return []

        loaded_data = self.dictionary_manager.load_selected_dictionaries(simple_dict_keys)
        
        # Adapt the dictionary structure to the question/answer format
        flashcard_data = []
        for record in loaded_data:
            question = record.get(self.dict_config.USER_DICT_GERMAN_COL)
            answer = record.get(self.dict_config.USER_DICT_TRANSLATION_COL)
            if question and answer:
                flashcard_data.append({'question': question, 'answer_1': answer})

        random.shuffle(flashcard_data)
        return flashcard_data

    def get_column_mapping(self, column_name):
        mapping = {
            self.dict_config.USER_DICT_GERMAN_COL: self.dict_config.USER_DICT_GERMAN_COL,
            self.dict_config.PART_OF_SPEECH_DE_COLUMN: self.dict_config.PART_OF_SPEECH_DE_COLUMN,
            self.dict_config.USER_DICT_TRANSLATION_COL: self.dict_config.USER_DICT_TRANSLATION_COL,
            self.dict_config.PART_OF_SPEECH_TR_COLUMN: self.dict_config.PART_OF_SPEECH_TR_COLUMN
        }
        return mapping.get(column_name)

    def update_dictionary_data(self, row_index, column_name, new_value):
        config_key = self.get_column_mapping(column_name)
        if config_key and 0 <= row_index < len(self.user_dictionary_data):
            self.user_dictionary_data[row_index][config_key] = new_value
