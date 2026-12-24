# unit_tests/test_test_session_manager.py

import unittest
from unittest.mock import MagicMock, patch
import os
import sys
import time

# Add the project root to the Python path
sys.path.insert(0, os.path.abspath(os.path.join(os.path.dirname(__file__), '..')))

from modules.pot_test_session_manager import SessionManager
from modules.pot_test_logic_strategies import TestLogic
from modules.pot_dictionary_manager import DictionaryManager # Added for spec in this file

# Mock data
mock_questions = [
    {'question': 'Q1', 'answer_1': 'A1'},
    {'question': 'Q2', 'answer_1': 'A2'},
    {'question': 'Q3', 'answer_1': 'A3'},
]

class TestSessionManager(unittest.TestCase):
    """Unit tests for the SessionManager class."""

    def setUp(self): # Passed by patch decorators
        """Set up test environment for each test."""
        # Manually start patchers
        self.patcher_create_session = patch('modules.pot_test_session_manager.create_new_session')
        self.mock_create_session = self.patcher_create_session.start()
        self.patcher_update_stats = patch('modules.pot_test_session_manager.update_session_statistics')
        self.mock_update_stats = self.patcher_update_stats.start()

        # Mock dependencies for SessionManager
        self.mock_test_logic = MagicMock(spec=TestLogic)
        self.mock_dictionary_manager = MagicMock(spec=DictionaryManager)
        self.mock_stats_config = MagicMock()
        self.mock_stats_config.SESSION_TYPE_ORAL = "o" # Use prefix 'o'
        self.mock_stats_config.SESSION_TYPE_FLASHCARD = "c" # Use prefix 'c'
        self.mock_on_update_callback = MagicMock()

        # Set return values for mock_test_logic
        self.mock_test_logic.get_session_type_prefix.return_value = self.mock_stats_config.SESSION_TYPE_ORAL # Default for oral tests
        self.mock_test_logic.process_questions.return_value = mock_questions # Assume process_questions returns mock_questions
        self.mock_test_logic.check_answer.return_value = {"is_correct": True} # Default check_answer to True
        self.mock_test_logic.format_answer_for_stats.return_value = "o1:1" # Default format for stats
        self.mock_test_logic.get_display_data.return_value = {"question": "Q1", "answer": "A1"} # Default for display

        self.manager = SessionManager(
            session_type="oral_test",
            test_logic=self.mock_test_logic,
            dictionary_manager=self.mock_dictionary_manager,
            stats_config=self.mock_stats_config,
            on_update_callback=self.mock_on_update_callback
        )

    def tearDown(self):
        """Tear down test environment after each test."""
        self.patcher_create_session.stop()
        self.patcher_update_stats.stop()

    def test_initialization(self):
        """Test that the manager initializes correctly."""
        self.assertEqual(self.manager.current_question_index, -1)
        self.assertEqual(self.manager.correct_count, 0)
        self.assertEqual(self.manager.incorrect_count, 0)
        self.assertEqual(self.manager.session_start_time, 0.0)
        self.assertEqual(self.manager.session_answers_data, [])

    def test_start_oral_session(self):
        """Test starting a new oral test session."""
        self.mock_dictionary_manager.load_selected_dictionaries.return_value = mock_questions
        self.mock_test_logic.get_session_type_prefix.return_value = self.mock_stats_config.SESSION_TYPE_ORAL # Ensure logic matches
        
        self.manager.start_session(selected_topics=['Topic1'], raw_question_source_keys=['oral_tests'])
        
        self.mock_dictionary_manager.load_selected_dictionaries.assert_called_with(['oral_tests'], topics=['Topic1'])
        self.mock_create_session.assert_called()
        self.assertEqual(len(self.manager.session_queue), 3)
        self.assertEqual(self.manager.current_question_index, 0)
        self.assertIsNotNone(self.manager.session_start_time)
        self.mock_on_update_callback.assert_called()

    def test_start_flashcard_session(self):
        """Test starting a new flashcard session."""
        self.mock_test_logic.get_session_type_prefix.return_value = self.mock_stats_config.SESSION_TYPE_FLASHCARD
        self.mock_dictionary_manager.load_selected_dictionaries.return_value = mock_questions

        self.manager.start_session(selected_topics=[], raw_question_source_keys=['flashcard_source'])

        self.mock_dictionary_manager.load_selected_dictionaries.assert_called_once_with(['flashcard_source'], topics=[])
        self.mock_create_session.assert_called()
        self.assertEqual(self.manager.current_question_index, 0)
        self.mock_on_update_callback.assert_called()

    def test_navigation_next_previous(self):
        """Test next and previous question navigation."""
        self.mock_dictionary_manager.load_selected_dictionaries.return_value = mock_questions
        self.manager.start_session(selected_topics=[], raw_question_source_keys=['oral_tests'])
        
        self.assertEqual(self.manager.current_question_index, 0)
        
        # Go to next by answering known
        self.manager.submit_answer(user_answer=True) # Use user_answer to avoid confusion with is_known
        self.manager.next_question_logic()
        self.assertEqual(self.manager.current_question_index, 1)
        
        # Go to previous
        self.manager.previous_question()
        self.assertEqual(self.manager.current_question_index, 0)
        
        # Previous at start does nothing
        self.manager.previous_question()
        self.assertEqual(self.manager.current_question_index, 0)

    def test_submit_known_answer(self):
        """Test the logic for a 'known' answer in any mode."""
        self.mock_test_logic.get_session_type_prefix.return_value = self.mock_stats_config.SESSION_TYPE_FLASHCARD
        self.mock_test_logic.format_answer_for_stats.return_value = "c1:1" # Set correct mock return
        self.mock_dictionary_manager.load_selected_dictionaries.return_value = mock_questions
        self.manager.start_session(selected_topics=[], raw_question_source_keys=['flashcard_source'])

        self.manager.submit_answer(user_answer=True) # Use user_answer
        self.manager.next_question_logic()

        self.assertEqual(self.manager.correct_count, 1)
        self.assertEqual(self.manager.incorrect_count, 0)
        self.assertEqual(self.manager.session_answers_data, ["c1:1"]) # Assert with correct prefix
        self.assertEqual(self.manager.current_question_index, 1) # Moved to next
        self.assertFalse(self.manager.answer_shown)

    def test_submit_unknown_answer(self):
        """Test the logic for an 'unknown' answer (2-click) in any mode."""
        self.mock_test_logic.get_session_type_prefix.return_value = self.mock_stats_config.SESSION_TYPE_FLASHCARD
        self.mock_test_logic.format_answer_for_stats.return_value = "c1:0" # Set correct mock return
        self.mock_dictionary_manager.load_selected_dictionaries.return_value = mock_questions
        self.manager.start_session(selected_topics=[], raw_question_source_keys=['flashcard_source']) # Q1
        
        self.mock_test_logic.check_answer.return_value = {"is_correct": False} # Simulate incorrect answer
    
        # 1st click on 'Unknown'
        self.manager.submit_answer(user_answer=False) # Use user_answer
        self.assertTrue(self.manager.answer_shown) # Assert answer_shown here
        
        self.assertEqual(self.manager.incorrect_count, 1)
        self.assertEqual(self.manager.correct_count, 0)
        self.assertEqual(self.manager.current_question_index, 0) # Stays on same question
        self.assertEqual(self.manager.session_answers_data, ["c1:0"]) # Assert with correct prefix

        # 2nd click on 'Unknown' (simulate advancing)
        self.manager.next_question_logic() # Explicitly advance
        self.assertEqual(self.manager.incorrect_count, 1) # No change
        self.assertEqual(self.manager.correct_count, 0)
        self.assertEqual(self.manager.current_question_index, 1) # Moves to next
        self.assertFalse(self.manager.answer_shown)

    def test_session_completion_and_stats_saving(self):
        """Test that the session completes and saves stats using the unified logic."""
        self.mock_dictionary_manager.load_selected_dictionaries.return_value = mock_questions
        self.manager.start_session(selected_topics=[], raw_question_source_keys=['oral_tests']) # On Q1

        self.manager.submit_answer(user_answer=True)  # On Q2, submits answer for Q1
        self.manager.next_question_logic()
        self.manager.submit_answer(user_answer=True)  # On Q3, submits answer for Q2
        self.manager.next_question_logic()

        # We are now on the last question. The session is not yet complete.
        self.assertFalse(self.manager.is_session_complete())

        # Submit the final answer
        self.manager.submit_answer(user_answer=True)  # Submits answer for Q3
        self.manager.next_question_logic()

        # NOW the session should be complete
        self.assertTrue(self.manager.is_session_complete())
        
        # Check that stats were saved
        self.mock_update_stats.assert_called()
        
        # Check the final score
        self.assertEqual(self.manager.correct_count, 3)

    def test_get_session_stats(self):
        """Test the get_session_stats method."""
        self.mock_dictionary_manager.load_selected_dictionaries.return_value = mock_questions
        self.manager.start_session(selected_topics=[], raw_question_source_keys=['oral_tests'])
        time.sleep(0.1) # Let some time pass

        stats = self.manager.get_session_stats()

        self.assertEqual(stats['session_type'], "oral_test")
        self.assertEqual(stats['correct'], 0)
        self.assertEqual(stats['incorrect'], 0)
        self.assertGreater(stats['session_duration'], 0.0)

if __name__ == '__main__':
    unittest.main()