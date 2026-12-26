# modules/pot_test_session_manager.py
#
# Copyright (C) 2025

"""
Manages the state and logic for a test session using a TestLogic strategy.
"""

import random
import time
from datetime import datetime
from typing import List, Dict, Any, Optional

from .pot_test_logic_strategies import TestLogic
from .pot_dictionary_manager import DictionaryManager
from .pot_config import StatisticsConfig
from .pot_training_statistics import create_new_session, update_session_statistics

try:
    from .pot_utils import ic
except ImportError:
    def ic(*args, **kwargs):
        # Fallback for icecream if not installed, acts as a no-op.
        pass

class SessionManager:
    """
    Encapsulates the logic for managing a test session using a TestLogic strategy.
    This manager handles question loading, navigation, and state tracking
    in a test-type-agnostic manner.
    """
    def __init__(self, test_logic: TestLogic, dictionary_manager: DictionaryManager, stats_config: StatisticsConfig, on_update_callback, session_type: str):
        self.test_logic = test_logic
        self.dictionary_manager = dictionary_manager
        self.stats_config = stats_config
        self.on_update_callback = on_update_callback
        self.session_type = session_type

        self.all_questions: List[Dict] = []
        self.session_queue: List[Dict] = []
        self.current_question_index = -1
        self.answer_shown = False
        self.session_start_time: float = 0.0
        self.correct_count = 0
        self.incorrect_count = 0
        self.session_answers_data: List[str] = []
        self.highest_question_index_viewed: int = -1
        
        self.question_start_time: float = 0.0
        self.all_reaction_times: List[float] = []
        self.session_start_datetime: Optional[datetime] = None

    def start_session(self, selected_topics: List[str], raw_question_source_keys: List[str]):
        """Starts a new test session."""
        self.session_start_datetime = datetime.now()
        create_new_session(self.session_type, self.session_start_datetime)

        self._load_and_process_data(selected_topics, raw_question_source_keys)

        self.session_start_time = time.perf_counter()
        self.correct_count = 0
        self.incorrect_count = 0
        self.answer_shown = False
        self.session_answers_data = []
        self.question_start_time = time.perf_counter()
        self.all_reaction_times = []
        self.highest_question_index_viewed = -1

        if not self.all_questions:
            self.session_queue = []
            self.current_question_index = -1
            ic("No questions to start a session.")
            self.on_update_callback()
        else:
            random.shuffle(self.all_questions)
            self.session_queue = self.all_questions.copy()
            self.current_question_index = -1
            self.next_question_logic()

    def _load_and_process_data(self, selected_topics: List[str], raw_question_source_keys: List[str]):
        """Loads raw data using DictionaryManager and processes it using the TestLogic strategy."""
        raw_data = self.dictionary_manager.load_selected_dictionaries(
            raw_question_source_keys, topics=selected_topics
        )
        self.all_questions = self.test_logic.process_questions(raw_data)
        ic(f"SessionManager: Loaded and processed {len(self.all_questions)} questions.")

    def previous_question(self):
        """Navigate to the previous question."""
        if self.current_question_index > 0:
            self.current_question_index -= 1
            self._reset_state_for_current_question()
            self.on_update_callback()
            self.save_session_stats()

    def submit_answer(self, user_answer: Any):
        """Processes an answer for the current question using the TestLogic strategy."""
        if self.is_session_complete():
            return

        current_question_data = self.get_raw_current_question_data()
        if not current_question_data:
            ic("submit_answer called with no current question data.")
            return

        check_result = self.test_logic.check_answer(current_question_data, user_answer)
        is_correct = check_result.get("is_correct", False)
        
        prefix = self.test_logic.get_session_type_prefix()
        entry_id = f"{prefix}{self.current_question_index + 1}:"
        answer_already_recorded = any(entry.startswith(entry_id) for entry in self.session_answers_data)
        
        if not answer_already_recorded:
            reaction_time = time.perf_counter() - self.question_start_time
            self.all_reaction_times.append(reaction_time)
            
            if is_correct:
                self.correct_count += 1
            else:
                self.incorrect_count += 1
                self.answer_shown = True
            
            formatted_answer = self.test_logic.format_answer_for_stats(
                self.current_question_index, is_correct, user_answer
            )
            self.session_answers_data.append(formatted_answer)
        
        self.on_update_callback()
        self.save_session_stats()

    def next_question_logic(self):
        """Core logic to advance to the next question."""
        if self.current_question_index < len(self.session_queue) - 1:
            self.current_question_index += 1
            self.highest_question_index_viewed = max(self.highest_question_index_viewed, self.current_question_index)
            self._reset_state_for_current_question()
            self.question_start_time = time.perf_counter()
        else:
            self.current_question_index += 1
            ic("Session Completed. Stats updated in file.")
        
        self.save_session_stats()
        self.on_update_callback()

    def get_answer_status_for_current_question(self) -> Optional[str]:
        """Returns 'correct', 'incorrect', or None if the current question has not been answered."""
        if not self.session_answers_data:
            return None
        
        prefix = self.test_logic.get_session_type_prefix()
        entry_number = self.current_question_index + 1
        
        for answer_entry in self.session_answers_data:
            if answer_entry.startswith(f"{prefix}{entry_number}:"):
                status_char = answer_entry.split(':')[-1]
                return 'correct' if status_char == '1' else 'incorrect'
        return None

    def get_user_answer_for_current_question(self) -> Optional[List[int]]:
        """Returns the user's submitted answer for the current question, if it exists."""
        if not self.session_answers_data:
            return None
        
        prefix = self.test_logic.get_session_type_prefix()
        entry_number = self.current_question_index + 1
        
        for answer_entry in self.session_answers_data:
            if answer_entry.startswith(f"{prefix}{entry_number}:"):
                answer_part = answer_entry.split(':')[-1]
                return self.test_logic.parse_answer_from_stats(answer_part)
        return None

    def _reset_state_for_current_question(self):
        """Resets state for the new question or restores for answered ones."""
        self.answer_shown = self.get_answer_status_for_current_question() is not None

    def get_current_question_display_data(self) -> Optional[Dict[str, Any]]:
        """Returns the data for the current question, formatted for UI display."""
        raw_current_q_data = self.get_raw_current_question_data()
        return self.test_logic.get_display_data(raw_current_q_data) if raw_current_q_data else None

    def get_raw_current_question_data(self) -> Optional[Dict[str, Any]]:
        """Returns the raw processed question data for the current question."""
        if not self.is_session_complete() and self.session_queue:
            return self.session_queue[self.current_question_index]
        return None

    def is_session_complete(self):
        """Check if the session is over."""
        return self.current_question_index >= len(self.session_queue)

    def is_active(self) -> bool:
        """Check if a session is currently active."""
        return self.session_start_time > 0.0

    def get_session_stats(self) -> Dict[str, Any]:
        """Returns a dictionary of the current session statistics."""
        session_duration = time.perf_counter() - self.session_start_time if self.session_start_time else 0.0
        
        return {
            'session_type': self.session_type,
            'count': self.correct_count + self.incorrect_count,
            'correct': self.correct_count,
            'incorrect': self.incorrect_count,
            'avg_time': sum(self.all_reaction_times) / len(self.all_reaction_times) if self.all_reaction_times else 0.0,
            'session_duration': session_duration,
            'antworten': ";".join(self.session_answers_data)
        }

    def save_session_stats(self):
        """Saves the final session stats to the achievements file."""
        if not self.session_start_datetime:
            ic("Cannot save session stats without a start datetime.")
            return
        stats_to_save = self.get_session_stats()
        update_session_statistics(stats_to_save, self.session_start_datetime)