import unittest
import os
import pandas as pd
from datetime import datetime

# Adjust the import path as necessary for your project structure
from modules.pot_training_statistics import (
    create_new_session, update_session_statistics, get_question_stats,
    load_last_session_answers, get_last_session_stats_by_type,
    save_achievements_to_disk
)
from modules.pot_config import StatisticsConfig, DictionaryConfig

class TestStatistics(unittest.TestCase):

    def setUp(self):
        """Set up a temporary achievements file for testing."""
        import modules.pot_training_statistics
        modules.pot_training_statistics._achievements_df_cache = None
        self.test_dir = "test_results"
        os.makedirs(self.test_dir, exist_ok=True)
        self.test_file = os.path.join(self.test_dir, "34a_GWO_tarining_achievements.tsv")
        if os.path.exists(self.test_file):
            os.remove(self.test_file)
        # Temporarily override the ACHIEVEMENTS_FILE for testing
        self.original_achievements_file = StatisticsConfig.ACHIEVEMENTS_FILE
        StatisticsConfig.ACHIEVEMENTS_FILE = self.test_file
        self.dict_config = DictionaryConfig() # Initialize DictionaryConfig
        self._create_empty_achievements_file()

    def tearDown(self):
        """Clean up the temporary achievements file and directory."""
        import modules.pot_training_statistics
        modules.pot_training_statistics._achievements_df_cache = None
        # Restore original ACHIEVEMENTS_FILE
        StatisticsConfig.ACHIEVEMENTS_FILE = self.original_achievements_file
        if os.path.exists(self.test_file):
            os.remove(self.test_file)
        if os.path.exists(self.test_dir):
            os.rmdir(self.test_dir)

    def _create_empty_achievements_file(self):
        """Helper to create an empty achievements file with headers."""
        df = pd.DataFrame(columns=StatisticsConfig.STATS_COLUMNS)
        df.to_csv(self.test_file, index=False, sep='\t')

    def test_create_new_session(self):
        create_new_session(session_type="test_type_1", file_path=self.test_file, session_start_time=datetime.now())
        save_achievements_to_disk(self.test_file)
        df = pd.read_csv(self.test_file, sep='\t')
        self.assertFalse(df.empty)
        self.assertEqual(len(df), 1)
        self.assertEqual(df.iloc[0]['Richtig'], 0)
        self.assertEqual(df.iloc[0]['Falsch'], 0)
        self.assertEqual(df.iloc[0]['SessionType'], "test_type_1")

    def test_update_session_statistics(self):
        start_time = datetime.now()
        create_new_session(session_type="test_type_1", file_path=self.test_file, session_start_time=start_time)

        stats_dict = {
            'session_type': "test_type_1",
            'correct': 2,
            'incorrect': 0,
            'session_duration': 3.5,
            'avg_time': 1.75,
            'antworten': "t1:1;t2:2.3" # New format
        }
        update_session_statistics(stats_dict, file_path=self.test_file, session_start_datetime=start_time)
        save_achievements_to_disk(self.test_file)

        df = pd.read_csv(self.test_file, sep='\t')
        self.assertEqual(len(df), 1)
        self.assertEqual(df.iloc[0]['Richtig'], 2)
        self.assertEqual(df.iloc[0]['Falsch'], 0)
        self.assertAlmostEqual(float(df.iloc[0][StatisticsConfig.REACTION_TIME_COLUMN]), 1.7500)
        self.assertAlmostEqual(float(df.iloc[0]['Uebungsdauer']), 3.5)
        self.assertIn("t1:1;t2:2.3", df.iloc[0]['Antworten']) # Updated assertion
        self.assertEqual(df.iloc[0]['SessionType'], "test_type_1")

    def test_get_question_stats(self):
        # As get_question_stats is now deprecated and returns an empty dict,
        # this test should reflect that behavior.
        stats = get_question_stats()
        self.assertEqual(stats, {})

    def test_load_last_session_answers(self):
        start_time = datetime.now()
        create_new_session(session_type="test_type_1", file_path=self.test_file, session_start_time=start_time)
        stats_dict = {
            'session_type': "test_type_1",
            'correct': 2, 'incorrect': 0, 'session_duration': 3.5, 'avg_time': 1.75,
            'antworten': "t1:1;t2:2.3" # New format
        }
        update_session_statistics(stats_dict, file_path=self.test_file, session_start_datetime=start_time)
        save_achievements_to_disk(self.test_file)

        loaded_answers = load_last_session_answers(file_path=self.test_file)
        self.assertEqual(loaded_answers, {'1': ['1'], '2': ['2', '3']})


    def test_get_last_session_stats_by_type(self):
        # Create a session for text_test
        start_time_text = datetime.now()
        create_new_session(session_type="text_test", file_path=self.test_file, session_start_time=start_time_text)
        stats_dict_text = {
            'session_type': "text_test",
            'correct': 5, 'incorrect': 1, 'session_duration': 10.0, 'avg_time': 2.0
        }
        update_session_statistics(stats_dict_text, file_path=self.test_file, session_start_datetime=start_time_text)
        save_achievements_to_disk(self.test_file)

        # Create a session for oral_test
        start_time_oral = datetime.now()
        create_new_session(session_type="oral_test", file_path=self.test_file, session_start_time=start_time_oral)
        stats_dict_oral = {
            'session_type': "oral_test",
            'correct': 3, 'incorrect': 2, 'session_duration': 8.0, 'avg_time': 0.0
        }
        update_session_statistics(stats_dict_oral, file_path=self.test_file, session_start_datetime=start_time_oral)
        save_achievements_to_disk(self.test_file)

        # Retrieve stats for text_test
        text_stats = get_last_session_stats_by_type(session_type="text_test", file_path=self.test_file)
        self.assertEqual(text_stats['correct'], 5)
        self.assertEqual(text_stats['incorrect'], 1)
        self.assertAlmostEqual(text_stats['duration'], 10.0)
        self.assertEqual(text_stats['session_type'], "text_test")

        # Retrieve stats for oral_test
        oral_stats = get_last_session_stats_by_type(session_type="oral_test", file_path=self.test_file)
        self.assertEqual(oral_stats['correct'], 3)
        self.assertEqual(oral_stats['incorrect'], 2)
        self.assertAlmostEqual(oral_stats['duration'], 8.0)
        self.assertEqual(oral_stats['session_type'], "oral_test")

        # Test for a session type that doesn't exist
        non_existent_stats = get_last_session_stats_by_type(session_type="non_existent", file_path=self.test_file)
        self.assertIsNone(non_existent_stats)

if __name__ == '__main__':
    unittest.main()
