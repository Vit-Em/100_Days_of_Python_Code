import unittest
from unittest.mock import MagicMock, patch
import time

# Adjust the import path as necessary
from modules.pot_test_session_manager import SessionManager
from modules.pot_config import StatisticsConfig, DictionaryConfig
from modules.pot_logic import PotLogic
from modules.pot_dictionary_manager import DictionaryManager
from modules.pot_test_logic_strategies import TestLogic # Import TestLogic for mocking

class TestSessionManager(unittest.TestCase):
    """
    Unit tests for the SessionManager class, focusing on its interaction
    with OralTestsTab-like logic and session statistics.
    """

    def setUp(self):
        self.stats_config = StatisticsConfig()
        self.dict_config = DictionaryConfig()
        self.logic = MagicMock(spec=PotLogic) # Still mocking PotLogic if needed elsewhere
        self.dictionary_manager = MagicMock(spec=DictionaryManager)
        self.on_update_callback = MagicMock()
        
        # Example oral test questions (defined here for the test class)
        self.mock_oral_questions = [
            {"question": "Q1", "answer_1": "A1"},
            {"question": "Q2", "answer_1": "A2"},
            {"question": "Q3", "answer_1": "A3"}
        ]

        # Mock TestLogic for SessionManager
        self.mock_test_logic = MagicMock(spec=TestLogic)
        self.mock_test_logic.get_session_type_prefix.return_value = "o" # Default prefix for tests
        # Mock check_answer and format_answer_for_stats for submit_answer tests
        self.mock_test_logic.check_answer.return_value = {"is_correct": True}
        self.mock_test_logic.format_answer_for_stats.return_value = "o1:1"
        self.mock_test_logic.process_questions.return_value = self.mock_oral_questions # For start_session

        self.manager = SessionManager(
            session_type="oral_test",
            test_logic=self.mock_test_logic,
            dictionary_manager=self.dictionary_manager,
            stats_config=self.stats_config,
            on_update_callback=self.on_update_callback
        )

        # Mock create_new_session and update_session_statistics from pot_training_statistics
        self.patcher_create_session = patch('modules.pot_test_session_manager.create_new_session')
        self.mock_create_new_session = self.patcher_create_session.start()
        self.patcher_update_stats = patch('modules.pot_test_session_manager.update_session_statistics')
        self.mock_update_session_statistics = self.patcher_update_stats.start()
        
        # SessionManager expects dictionary_manager to load these
        self.dictionary_manager.load_selected_dictionaries.return_value = self.mock_oral_questions

    def tearDown(self):
        self.patcher_create_session.stop()
        self.patcher_update_stats.stop()

    # --- Initialization Tests ---
    def test_initialization(self):
        self.assertEqual(self.manager.current_question_index, -1)
        self.assertIsInstance(self.manager.test_logic, MagicMock) # Check the mock test_logic
        self.assertEqual(self.manager.correct_count, 0)
        self.assertEqual(self.manager.incorrect_count, 0)
        self.assertEqual(self.manager.session_answers_data, [])
        self.assertEqual(self.manager.session_start_time, 0.0)


    # --- start_session Tests ---
    def test_start_session_with_questions(self):
        selected_topics = ["TopicA"]
        self.manager.start_session(selected_topics, raw_question_source_keys=['oral_tests']) # Corrected call
        
        self.dictionary_manager.load_selected_dictionaries.assert_called_once_with(['oral_tests'], topics=selected_topics)
        self.mock_create_new_session.assert_called()
        
        self.assertEqual(self.manager.current_question_index, 0)
        self.assertEqual(self.manager.session_queue, self.mock_oral_questions)
        self.on_update_callback.assert_called_once()
        self.assertIsNotNone(self.manager.session_start_time)

    def test_start_session_no_questions(self):
        selected_topics = []
        self.mock_test_logic.process_questions.return_value = [] # Mock no questions
        
        self.manager.start_session(selected_topics, raw_question_source_keys=['oral_tests']) # Corrected call
        
        self.assertEqual(self.manager.session_queue, [])
        self.assertEqual(self.manager.current_question_index, -1)
        self.mock_create_new_session.assert_called()
        self.on_update_callback.assert_called_once()


    def test_start_session_resets_previous_session(self):
        # Simulate a previous session
        self.manager.correct_count = 1
        self.manager.incorrect_count = 1
        self.manager.session_answers_data = ["o1:1"]
        self.manager.session_start_time = time.perf_counter()
        
        selected_topics = ["TopicA"]
        self.manager.start_session(selected_topics, raw_question_source_keys=['oral_tests']) # Corrected call
        
        self.assertEqual(self.manager.correct_count, 0)
        self.assertEqual(self.manager.incorrect_count, 0)
        self.assertEqual(self.manager.session_answers_data, [])
        self.assertIsNotNone(self.manager.session_start_time)

    # --- next_question_logic Tests ---
    def test_next_question_advances(self):
        selected_topics = ["TopicA"]
        self.manager.start_session(selected_topics, raw_question_source_keys=['oral_tests']) # Q1 (index 0)
        self.assertEqual(self.manager.current_question_index, 0) # After start_session, it's 0

        self.manager.next_question_logic() # Q2 (index 1)
        self.assertEqual(self.manager.current_question_index, 1)
        self.on_update_callback.assert_called() # Check if it was called

    def test_next_question_completes_session(self):
        selected_topics = ["TopicA"]
        # Start session with only one question
        self.mock_test_logic.process_questions.return_value = [self.mock_oral_questions[0]] # Only one question
        self.manager.start_session(selected_topics, raw_question_source_keys=['oral_tests'])
        self.assertEqual(self.manager.current_question_index, 0)

        # We need to simulate an answer before completing to avoid incomplete session
        self.manager.submit_answer(True) # Answer the first question
        self.manager.next_question_logic() # Explicitly advance

        self.assertTrue(self.manager.is_session_complete())
        self.mock_update_session_statistics.assert_called()
        self.on_update_callback.assert_called()

    # --- previous_question Tests ---
    def test_previous_question_goes_back(self):
        selected_topics = ["TopicA"]
        self.manager.start_session(selected_topics, raw_question_source_keys=['oral_tests']) # Q1 (index 0)
        self.manager.next_question_logic() # Q2 (index 1)
        self.manager.previous_question() # Q1 (index 0)
        self.assertEqual(self.manager.current_question_index, 0)
        self.on_update_callback.assert_called()

    def test_previous_question_at_start_stays(self):
        selected_topics = ["TopicA"]
        self.manager.start_session(selected_topics, raw_question_source_keys=['oral_tests']) # Q1 (index 0)
        self.manager.previous_question() # Stays at Q1
        self.assertEqual(self.manager.current_question_index, 0)
        self.on_update_callback.assert_called()

    # --- submit_answer Tests ---
    def test_submit_answer_records_correct(self):
        selected_topics = ["TopicA"]
        self.manager.start_session(selected_topics, raw_question_source_keys=['oral_tests']) # current_question_index = 0
        
        self.manager.submit_answer(True) # is_known=True, current_question_index advances to 1
        self.assertEqual(self.manager.correct_count, 1)
        self.assertEqual(self.manager.incorrect_count, 0)
        self.assertEqual(self.manager.session_answers_data, ["o1:1"])
        self.on_update_callback.assert_called()

    def test_submit_answer_records_incorrect_first_click(self):
        selected_topics = ["TopicA"]
        self.manager.start_session(selected_topics, raw_question_source_keys=['oral_tests']) # current_question_index = 0
        
        self.mock_test_logic.check_answer.return_value = {"is_correct": False}
        self.mock_test_logic.format_answer_for_stats.return_value = "o1:0" # Explicitly set for incorrect answer

        self.manager.submit_answer(False) # is_known=False (first click), current_question_index remains 0
        self.assertTrue(self.manager.answer_shown) # Assert answer_shown here
        self.manager.next_question_logic()
        self.assertEqual(self.manager.incorrect_count, 1)
        self.assertEqual(self.manager.correct_count, 0)
        self.assertEqual(self.manager.session_answers_data, ["o1:0"])
        self.on_update_callback.assert_called()

    def test_submit_answer_records_incorrect_second_click_advances(self):
        selected_topics = ["TopicA"]
        self.manager.start_session(selected_topics, raw_question_source_keys=['oral_tests']) # current_question_index = 0
        
        self.mock_test_logic.check_answer.return_value = {"is_correct": False}

        self.manager.submit_answer(False) # First click: marks incorrect, shows answer, current_question_index remains 0
        self.manager.next_question_logic() # Second click: advances current_question_index to 1

        self.assertEqual(self.manager.incorrect_count, 1) # Only counted once
        self.assertEqual(self.manager.current_question_index, 1) # Should have advanced
        self.on_update_callback.assert_called()


    # --- get_current_question_data Tests ---
    def test_get_current_question_data_valid_index(self):
        selected_topics = ["TopicA"]
        self.manager.start_session(selected_topics, raw_question_source_keys=['oral_tests'])
        # get_current_question_data now calls test_logic.get_display_data
        self.mock_test_logic.get_display_data.return_value = self.mock_oral_questions[0]
        question = self.manager.get_current_question_display_data()
        self.assertEqual(question, self.mock_oral_questions[0])

    def test_get_current_question_data_invalid_index(self):
        question = self.manager.get_current_question_display_data() # Session not started
        self.assertIsNone(question)

    # --- get_session_stats Tests ---
    def test_get_session_stats_empty(self):
        stats = self.manager.get_session_stats()
        self.assertEqual(stats['correct'], 0)
        self.assertEqual(stats['incorrect'], 0)
        self.assertEqual(stats['avg_time'], 0.0)
        self.assertAlmostEqual(stats['session_duration'], 0.0)
        self.assertEqual(stats['antworten'], "")

    def test_get_session_stats_with_data(self):
        selected_topics = ["TopicA"]
        self.manager.start_session(selected_topics, raw_question_source_keys=['oral_tests'])
        
        # Patch time.perf_counter for the duration calculation
        with patch('time.perf_counter') as mock_perf_counter:
            # Set session_start_time to a specific value
            self.manager.session_start_time = 50.0 # Directly set it
            
            # Simulate answers
            self.mock_test_logic.check_answer.return_value = {"is_correct": True}
            self.mock_test_logic.format_answer_for_stats.return_value = "o1:1"
            self.manager.submit_answer(True)  # Q1 correct
            self.manager.next_question_logic()
            
            self.mock_test_logic.check_answer.return_value = {"is_correct": False}
            self.mock_test_logic.format_answer_for_stats.return_value = "o2:0"
            self.manager.submit_answer(False) # Q2 incorrect (first click)
            self.manager.next_question_logic() # Q2 advance
            
            self.mock_test_logic.check_answer.return_value = {"is_correct": True}
            self.mock_test_logic.format_answer_for_stats.return_value = "o3:1"
            self.manager.submit_answer(True)  # Q3 correct
            self.manager.next_question_logic()
            # Set the 'current' time when get_session_stats calls perf_counter
            mock_perf_counter.return_value = 100.0 

            stats = self.manager.get_session_stats()
        
        self.assertEqual(stats['correct'], 2)
        self.assertEqual(stats['incorrect'], 1)
        self.assertAlmostEqual(stats['session_duration'], 50.0) # 100.0 - 50.0
        self.assertEqual(stats['antworten'], "o1:1;o2:0;o3:1")

    # --- get_answer_status_for_current_question Tests ---
    def test_get_answer_status_not_answered(self):
        selected_topics = ["TopicA"]
        self.manager.start_session(selected_topics, raw_question_source_keys=['oral_tests'])
        status = self.manager.get_answer_status_for_current_question()
        self.assertIsNone(status)

    def test_get_answer_status_answered_correct(self):
        selected_topics = ["TopicA"]
        self.manager.start_session(selected_topics, raw_question_source_keys=['oral_tests'])
        
        self.manager.submit_answer(True)
        
        # To check the status of Q0, we need to temporarily set current_question_index back to 0
        original_index = self.manager.current_question_index
        self.manager.current_question_index = 0
        status = self.manager.get_answer_status_for_current_question()
        self.assertEqual(status, 'correct')
        self.manager.current_question_index = original_index # Restore index


    def test_get_answer_status_answered_incorrect(self):
        selected_topics = ["TopicA"]
        self.manager.start_session(selected_topics, raw_question_source_keys=['oral_tests'])
        
        # Simulate answering Q0 incorrectly (first click)
        self.mock_test_logic.check_answer.return_value = {"is_correct": False}
        self.mock_test_logic.format_answer_for_stats.return_value = "o1:0"
        self.manager.submit_answer(False)

        status = self.manager.get_answer_status_for_current_question()
        self.assertEqual(status, 'incorrect')


    # --- is_session_complete Tests ---
    def test_is_session_complete_initially_false(self):
        selected_topics = ["TopicA"]
        self.manager.start_session(selected_topics, raw_question_source_keys=['oral_tests'])
        self.assertFalse(self.manager.is_session_complete())

    def test_is_session_complete_after_last_question(self):
        selected_topics = ["TopicA"]
        self.mock_test_logic.process_questions.return_value = [self.mock_oral_questions[0]] # Only one question
        self.manager.start_session(selected_topics, raw_question_source_keys=['oral_tests'])
        
        # submit_answer (correct) will advance past the last question and mark session complete
        self.mock_test_logic.check_answer.return_value = {"is_correct": True}
        self.mock_test_logic.format_answer_for_stats.return_value = "o1:1"
        self.manager.submit_answer(True)
        self.manager.next_question_logic()
        self.assertTrue(self.manager.is_session_complete())


if __name__ == '__main__':
    unittest.main()
