import unittest
from unittest.mock import patch, mock_open
import pandas as pd

from modules.pot_dictionary_manager import DictionaryManager
# No longer import DictionaryConfig or ic directly, they are mocked or not used
# from modules.pot_tracing import ic # Removed

# Mock DictionaryConfig to control file paths for testing
class MockDictionaryConfig:
    DICTIONARIES = {
        "test_dict_1": {"file": "test_data/dict1.tsv", "delimiter": "\t", "type": "simple", "source": "dict1"},
        "test_dict_2": {"file": "test_data/dict2.tsv", "delimiter": "\t", "type": "training", "source": "dict2"},
        "missing_dict": {"file": "test_data/missing.tsv", "delimiter": "\t", "type": "simple", "source": "missing"},
        "malformed_dict": {"file": "test_data/malformed.tsv", "delimiter": "\t", "type": "simple", "source": "malformed"},
        "empty_dict": {"file": "test_data/empty.tsv", "delimiter": "\t", "type": "simple", "source": "empty"},
        "oral_tests": {"file": "test_data/oral_tests.tsv", "delimiter": "\t", "type": "training", "source": "oral_tests"},
        "text_tests": {"file": "test_data/text_tests.tsv", "delimiter": "\t", "type": "training", "source": "text_tests"}, # Added for context
    }
    TOPIC_ALL_MIXED = "Alle Gemischt"
    QUESTION_COLUMN = "question"
    TOPIC_1_COLUMN = "topic_1"
    BONUS_COLUMN = "bonus"
    CORRECT_ANSWERS_COLUMN = "correct_answers" # Added this missing attribute
    # Needed for _process_simple_dataframe
    WORD_1_COLUMN = "word_1"
    PART_1_COLUMN = "part_1"
    WORD_2_COLUMN = "word_2"
    PART_2_COLUMN = "part_2"
    USER_DICT_GERMAN_COL = "German"
    USER_DICT_TRANSLATION_COL = "Translation"
    PART_OF_SPEECH_DE_COLUMN = "Part of Speech (DE)"
    PART_OF_SPEECH_TR_COLUMN = "Part of Speech (TR)"
    SOURCE_COLUMN = "source"


class TestDictionaryManager(unittest.TestCase):
    """
    Unit tests for the DictionaryManager class, focusing on data loading,
    handling various file states, and topic filtering.
    """

    def setUp(self):
        # Patch DictionaryConfig globally for these tests
        self.config_patch = patch('modules.pot_dictionary_manager.DictionaryConfig', new=MockDictionaryConfig)
        self.mock_dict_config = self.config_patch.start()
        
        self.manager = DictionaryManager()

        # Mock os.path.exists for file existence checks
        self.patcher_exists = patch('os.path.exists')
        self.mock_exists = self.patcher_exists.start()
        self.mock_exists.side_effect = self._mock_os_path_exists

        # Mock pandas.read_csv
        self.patcher_read_csv = patch('pandas.read_csv')
        self.mock_read_csv = self.patcher_read_csv.start()
        self.mock_read_csv.side_effect = self._mock_pd_read_csv

        # Mock csv.reader for oral_tests (used by _load_with_legacy_system)
        self.patcher_csv_reader = patch('csv.reader')
        self.mock_csv_reader = self.patcher_csv_reader.start()

        # Mock itertools.zip_longest
        self.patcher_zip_longest = patch('itertools.zip_longest')
        self.mock_zip_longest = self.patcher_zip_longest.start()
        
        # Mock open for oral_tests (since it uses csv.reader with open)
        self.patcher_open = patch('builtins.open', mock_open())
        self.mock_open = self.patcher_open.start()

        # Patch resource_path to simply return the relative path, bypassing absolute path resolution
        self.patcher_resource_path = patch('modules.pot_dictionary_manager.resource_path', side_effect=lambda x: x)
        self.mock_resource_path = self.patcher_resource_path.start()


        # Example dataframes for mocking read_csv
        # Modified df_dict1_raw to match expected column names for _process_simple_dataframe (else branch)
        self.df_dict1_raw = pd.DataFrame({
            "German": ["val1a", "val1b"],
            "Part of Speech (DE)": ["p1a", "p1b"],
            "Translation": ["val2a", "val2b"],
            "Part of Speech (TR)": ["p2a", "p2b"]
        })
        # Expected processed form for simple dictionary - should be same as raw with source added
        self.df_dict1_processed = [
            {'German': 'val1a', 'Part of Speech (DE)': 'p1a', 'Translation': 'val2a', 'Part of Speech (TR)': 'p2a', 'source': 'dict1'},
            {'German': 'val1b', 'Part of Speech (DE)': 'p1b', 'Translation': 'val2b', 'Part of Speech (TR)': 'p2b', 'source': 'dict1'}
        ]

        self.df_oral_tests_raw = pd.DataFrame([
            {"question": "Q1", "topic_1": "BS", "bonus": 0},
            {"question": "Q2", "topic_1": "BGB", "bonus": 0},
            {"question": "Q3", "topic_1": "BS", "bonus": 1},
            {"question": "Q4", "topic_1": "DSGVO", "bonus": 0},
        ])
        # Expected processed form for training dictionary
        self.df_oral_tests_processed_full = [ # Assuming _process_training_dataframe logic adds default cols
            {"question": "Q1", "topic_1": "BS", "bonus": 0, "source": "oral_tests", "answer_1":"", "answer_2":"", "answer_3":"", "answer_4":"", "answer_5":"", "answer_6":"", "answer_7":"", "correct_answers":""},
            {"question": "Q2", "topic_1": "BGB", "bonus": 0, "source": "oral_tests", "answer_1":"", "answer_2":"", "answer_3":"", "answer_4":"", "answer_5":"", "answer_6":"", "answer_7":"", "correct_answers":""},
            {"question": "Q3", "topic_1": "BS", "bonus": 1, "source": "oral_tests", "answer_1":"", "answer_2":"", "answer_3":"", "answer_4":"", "answer_5":"", "answer_6":"", "answer_7":"", "correct_answers":""},
            {"question": "Q4", "topic_1": "DSGVO", "bonus": 0, "source": "oral_tests", "answer_1":"", "answer_2":"", "answer_3":"", "answer_4":"", "answer_5":"", "answer_6":"", "answer_7":"", "correct_answers":""},
        ]
        
        self.df_empty = pd.DataFrame(columns=["col1", "col2"])

    def tearDown(self):
        self.config_patch.stop()
        self.patcher_exists.stop()
        self.patcher_read_csv.stop()
        self.patcher_csv_reader.stop()
        self.patcher_zip_longest.stop()
        self.patcher_open.stop()
        self.patcher_resource_path.stop() # Stop the resource_path patch as well

    def _mock_os_path_exists(self, path):
        """Custom side_effect for os.path.exists."""
        # Now expects the relative path due to resource_path patch
        known_files = [
            "test_data/dict1.tsv",
            "test_data/dict2.tsv",
            "test_data/malformed.tsv", # For testing error handling
            "test_data/empty.tsv",
            "test_data/oral_tests.tsv",
            "test_data/text_tests.tsv", # For load_questions_by_topic
        ]
        return path in known_files

    def _mock_pd_read_csv(self, filepath_or_buffer, sep=None, **kwargs): # Changed delimiter to sep
        """Custom side_effect for pandas.read_csv."""
        # Now expects the relative path due to resource_path patch
        if filepath_or_buffer == "test_data/dict1.tsv":
            return self.df_dict1_raw
        elif filepath_or_buffer == "test_data/dict2.tsv":
            return pd.DataFrame({"question": ["Q5"], "topic_1": ["TOPIC2"], "bonus": [0]})
        elif filepath_or_buffer == "test_data/oral_tests.tsv":
            return self.df_oral_tests_raw
        elif filepath_or_buffer == "test_data/text_tests.tsv": # For load_questions_by_topic
            return self.df_oral_tests_raw.copy() # Use same data for now
        elif filepath_or_buffer == "test_data/empty.tsv":
            return self.df_empty
        elif filepath_or_buffer == "test_data/malformed.tsv":
            raise pd.errors.ParserError("Simulated malformed CSV")
        else:
            raise FileNotFoundError(f"Mocked FileNotFoundError: {filepath_or_buffer}")


    # --- Test Cases for load_selected_dictionaries (basic functionality) ---
    def test_load_selected_dictionaries_single_simple_type_success(self):
        dicts = self.manager.load_selected_dictionaries(["test_dict_1"])
        self.assertEqual(len(dicts), 2)
        # Check against the expected processed structure
        self.assertEqual(dicts, self.df_dict1_processed)

    def test_load_selected_dictionaries_missing_file_raises_error(self): # Changed test name
        with self.assertRaises(FileNotFoundError): # Expect DictionaryManager to re-raise
            self.manager.load_selected_dictionaries(["missing_dict"])
        # No assert_not_called for mock_read_csv because it *is* called and raises FileNotFoundError
        # The mock_exists is still relevant here. Removed its assertion because it's not called by production code.


    def test_load_selected_dictionaries_malformed_file_raises_error(self):
        with self.assertRaises(ValueError): # DictionaryManager catches and re-raises pd.errors.ParserError as ValueError
            self.manager.load_selected_dictionaries(["malformed_dict"])
        self.mock_read_csv.assert_called_once() # Should have tried to read it

    def test_load_selected_dictionaries_empty_file_returns_empty(self):
        dicts = self.manager.load_selected_dictionaries(["empty_dict"])
        self.assertEqual(len(dicts), 0) # Empty dataframe should result in empty list

    def test_load_selected_dictionaries_multiple(self):
        dicts = self.manager.load_selected_dictionaries(["test_dict_1", "test_dict_2"])
        # df_dict1_raw (processed to 2 records) + df_dict2 (processed to 1 record) = 3 records
        # Note: _process_training_dataframe will add default cols
        expected_dict2_processed_full = [
            {"question": "Q5", "topic_1": "TOPIC2", "bonus": 0, "source": "dict2", "answer_1":"", "answer_2":"", "answer_3":"", "answer_4":"", "answer_5":"", "answer_6":"", "answer_7":"", "correct_answers":""}
        ]
        expected_combined = self.df_dict1_processed + expected_dict2_processed_full
        self.assertEqual(len(dicts), 3) # 2 from dict1 + 1 from dict2
        self.assertEqual(dicts, expected_combined)


    def test_load_selected_dictionaries_no_selection(self):
        dicts = self.manager.load_selected_dictionaries([])
        self.assertEqual(len(dicts), 0)

    def test_load_selected_dictionaries_with_missing_and_malformed(self):
        # Should return only data from existing, well-formed dicts
        # Expecting df_dict1_processed
        # If any dict is missing, DictionaryManager re-raises FileNotFoundError immediately,
        # so this test should only include one missing/malformed file at a time or
        # adjust expectation based on internal processing order.
        # Given processing order is sequential, if "missing_dict" comes first, it will raise.
        # So we test for the raised FileNotFoundError from the first missing file.
        with self.assertRaises(FileNotFoundError): # missing_dict is processed first
            self.manager.load_selected_dictionaries(["missing_dict", "test_dict_1", "malformed_dict"])
        
        # If we want to test that it successfully loads test_dict_1 and *then* encounters missing/malformed
        # we would need a more complex mock_read_csv side_effect or separate tests.
        # For now, this tests the immediate FileNotFoundError.


    # --- Test Cases for load_selected_dictionaries (topic filtering) ---
    def test_load_selected_dictionaries_filter_single_topic(self):
        dicts = self.manager.load_selected_dictionaries(
            ["oral_tests"], topics=["BS"]
        )
        self.assertEqual(len(dicts), 2) # Q1 (BS), Q3 (BS, bonus)
        self.assertEqual(dicts[0]["question"], "Q1")
        self.assertEqual(dicts[1]["question"], "Q3")

    def test_load_selected_dictionaries_filter_multiple_topics(self):
        dicts = self.manager.load_selected_dictionaries(
            ["oral_tests"], topics=["BS", "BGB"]
        )
        self.assertEqual(len(dicts), 3) # Q1 (BS), Q2 (BGB), Q3 (BS, bonus)

    def test_load_selected_dictionaries_filter_all_mixed(self):
        dicts = self.manager.load_selected_dictionaries(
            ["oral_tests"], topics=[MockDictionaryConfig.TOPIC_ALL_MIXED]
        )
        self.assertEqual(len(dicts), 4) # All questions

    def test_load_selected_dictionaries_filter_bonus_only(self):
        # With the fixed logic, this should now return 1
        dicts = self.manager.load_selected_dictionaries(
            ["oral_tests"], topics=["Bonus Fragen"]
        )
        self.assertEqual(len(dicts), 1) # Corrected behavior
        self.assertEqual(dicts[0]["question"], "Q3")

    def test_load_selected_dictionaries_filter_topic_and_bonus(self):
        # With the fixed logic, this should now return 2 (BGB and bonus)
        dicts = self.manager.load_selected_dictionaries(
            ["oral_tests"], topics=["BGB", "Bonus Fragen"]
        )
        self.assertEqual(len(dicts), 2) # Corrected behavior
        self.assertCountEqual([d["question"] for d in dicts], ["Q2", "Q3"]) # Order doesn't matter


    def test_load_selected_dictionaries_filter_no_match(self):
        dicts = self.manager.load_selected_dictionaries(
            ["oral_tests"], topics=["NonExistentTopic"]
        )
        self.assertEqual(len(dicts), 0)

    # --- Test Cases for get_all_dictionary_types ---
    def test_get_all_dictionary_types(self):
        types = self.manager.get_all_dictionary_types()
        expected_types = list(MockDictionaryConfig.DICTIONARIES.keys())
        self.assertCountEqual(types, expected_types) # Compare irrespective of order

    # --- Test Cases for get_default_checked_types ---
    def test_get_default_checked_types(self):
        # Temporarily modify config for this test
        self.mock_dict_config.DICTIONARIES["test_dict_1"]["default_checked"] = True
        self.mock_dict_config.DICTIONARIES["test_dict_2"]["default_checked"] = False
        self.mock_dict_config.DICTIONARIES["oral_tests"]["default_checked"] = True

        default_types = self.manager.get_default_checked_types()
        self.assertCountEqual(default_types, ["test_dict_1", "oral_tests"])

    # --- Test Cases for get_dictionary_file_paths ---
    def test_get_dictionary_file_paths(self):
        paths = self.manager.get_dictionary_file_paths(["test_dict_1", "oral_tests"])
        expected_paths = ["test_data/dict1.tsv", "test_data/oral_tests.tsv"]
        self.assertCountEqual(paths, expected_paths)

    def test_get_dictionary_file_paths_invalid_type(self):
        paths = self.manager.get_dictionary_file_paths(["test_dict_1", "invalid"])
        expected_paths = ["test_data/dict1.tsv"]
        self.assertCountEqual(paths, expected_paths)

    # --- Test Cases for get_source_type ---
    def test_get_source_type(self):
        source = self.manager.get_source_type("test_data/dict1.tsv")
        self.assertEqual(source, "dict1")
        source = self.manager.get_source_type("non/existent/path.tsv")
        self.assertEqual(source, "deutsch") # Default fallback

    # --- Test Cases for get_dictionary_info ---
    def test_get_dictionary_info(self):
        info = self.manager.get_dictionary_info("test_dict_1")
        self.assertIn("file", info)
        self.assertEqual(info["file"], "test_data/dict1.tsv")
        info = self.manager.get_dictionary_info("non_existent")
        self.assertIsNone(info)

if __name__ == '__main__':
    unittest.main()