# modules/pot_test_logic_strategies.py
from abc import ABC, abstractmethod
from typing import List, Dict, Any
from .pot_config import DevConfig # Import DevConfig

if DevConfig.ENABLE_ICECREAM:
    from .pot_utils import ic
else:
    def ic(*args, **kwargs):
        # Fallback for icecream if not installed, acts as a no-op.
        pass

class TestLogic(ABC):
    """
    Abstract Base Class for defining test-type-specific logic strategies.
    Concrete implementations will handle how questions are processed,
    answers are checked, and results are formatted for different test types
    (e.g., written, oral, flashcard).
    """

    def __init__(self, config: Any, logic_core: Any): # config and logic_core will likely be needed by strategies
        self.config = config
        self.logic_core = logic_core

    @abstractmethod
    def process_questions(self, raw_questions: List[Dict]) -> List[Dict]:
        """
        Processes raw question data into a format suitable for the specific test type.
        May involve adding default columns, normalizing data, etc.
        """
        pass

    @abstractmethod
    def check_answer(self, question: Dict, user_answer: Any) -> Dict[str, Any]:
        """
        Checks the user's answer against the correct answer for a given question.
        Returns a dictionary with 'is_correct' (bool) and other relevant feedback.
        """
        pass

    @abstractmethod
    def get_session_type_prefix(self) -> str:
        """
        Returns a single-character prefix for the session type (e.g., 't', 'o', 'c')
        used in achievements.tsv.
        """
        pass

    @abstractmethod
    def format_answer_for_stats(self, question_index: int, is_correct: bool, user_answer: Any = None) -> str:
        """
        Formats the answer for statistics recording in achievements.tsv.
        Example: 't1:1' for text test, 'o1:1' for oral, 'c1:1' for flashcard.
        For text tests, user_answer might contain selected options.
        """
        pass

    @abstractmethod
    def get_display_data(self, question: Dict) -> Dict[str, Any]:
        """
        Extracts and formats data from a question dictionary for display purposes.
        """
        pass

    @abstractmethod
    def parse_answer_from_stats(self, answer_string: str) -> List[int]:
        """
        Parses the answer string from statistics into a list of integer indices.
        """
        pass


class OralTestLogic(TestLogic):
    def __init__(self, config: Any, logic_core: Any):
        super().__init__(config, logic_core)
        self.config = config # Ensure config is accessible for column names

    def process_questions(self, raw_questions: List[Dict]) -> List[Dict]:
        """
        Processes raw question data for oral tests.
        Ensures necessary keys are present for consistent handling.
        """
        processed = []
        for q in raw_questions:
            # Oral questions usually have a 'question' and 'answer_1'
            q_processed = q.copy()
            q_processed.setdefault(self.config.QUESTION_COLUMN, "")
            q_processed.setdefault(self.config.ANSWER_1_COLUMN, "")
            # Ensure other answer columns are empty if they don't exist
            for i in range(2, 8):
                q_processed.setdefault(f"answer_{i}", "")
            q_processed.setdefault(self.config.CORRECT_ANSWERS_COLUMN, "1") # Oral often has 1 correct answer (self-assessed)
            q_processed.setdefault(self.config.BONUS_COLUMN, 0)
            processed.append(q_processed)
        return processed

    def check_answer(self, question: Dict, user_answer: Any) -> Dict[str, Any]:
        """
        For oral tests, the answer is self-assessed by the user ('known'/'unknown').
        'user_answer' will be a boolean (True for known, False for unknown).
        """
        is_correct = bool(user_answer) # True if known, False if unknown
        return {"is_correct": is_correct}

    def get_session_type_prefix(self) -> str:
        return 'o'

    def format_answer_for_stats(self, question_index: int, is_correct: bool, user_answer: Any = None) -> str:
        """
        Formats the answer for statistics recording. 'user_answer' is ignored here.
        """
        status_char = '1' if is_correct else '0'
        return f"{self.get_session_type_prefix()}{question_index + 1}:{status_char}"

    def get_display_data(self, question: Dict) -> Dict[str, Any]:
        """
        Extracts and formats question and answer for display in oral test tab.
        """
        return {
            "question": question.get(self.config.QUESTION_COLUMN, ""),
            "answer": question.get(self.config.ANSWER_1_COLUMN, "")
        }

    def parse_answer_from_stats(self, answer_string: str) -> List[int]:
        """For oral tests, '1' means known. We don't need to restore a specific selection."""
        return [1] if answer_string == '1' else []

class FlashcardTestLogic(TestLogic):
    def __init__(self, config: Any, logic_core: Any):
        super().__init__(config, logic_core)
        self.config = config # Ensure config is accessible for column names

    def process_questions(self, raw_questions: List[Dict]) -> List[Dict]:
        """
        Processes raw word pair data for flashcards.
        Ensures necessary keys (e.g., German, Translation) are present.
        """
        processed = []
        for q in raw_questions:
            q_processed = q.copy()
            q_processed.setdefault(self.config.USER_DICT_GERMAN_COL, "")
            q_processed.setdefault(self.config.USER_DICT_TRANSLATION_COL, "")
            q_processed.setdefault(self.config.PART_OF_SPEECH_DE_COLUMN, "")
            q_processed.setdefault(self.config.PART_OF_SPEECH_TR_COLUMN, "")
            processed.append(q_processed)
        return processed

    def check_answer(self, question: Dict, user_answer: Any) -> Dict[str, Any]:
        """
        For flashcards, the answer is self-assessed by the user ('known'/'unknown').
        'user_answer' will be a boolean (True for known, False for unknown).
        """
        is_correct = bool(user_answer) # True if known, False if unknown
        return {"is_correct": is_correct}

    def get_session_type_prefix(self) -> str:
        return 'c'

    def format_answer_for_stats(self, question_index: int, is_correct: bool, user_answer: Any = None) -> str:
        """
        Formats the answer for statistics recording. 'user_answer' is ignored here.
        """
        status_char = '1' if is_correct else '0'
        return f"{self.get_session_type_prefix()}{question_index + 1}:{status_char}"

    def get_display_data(self, question: Dict) -> Dict[str, Any]:
        """
        Extracts and formats front and back data for display on a flashcard.
        """
        return {
            "front": question.get(self.config.USER_DICT_GERMAN_COL, ""),
            "back": question.get(self.config.USER_DICT_TRANSLATION_COL, ""),
            "part_of_speech_de": question.get(self.config.PART_OF_SPEECH_DE_COLUMN, ""),
            "part_of_speech_tr": question.get(self.config.PART_OF_SPEECH_TR_COLUMN, "")
        }

    def parse_answer_from_stats(self, answer_string: str) -> List[int]:
        """For flashcards, '1' means known. We don't need to restore a specific selection."""
        return [1] if answer_string == '1' else []

class WrittenTestLogic(TestLogic):
    def __init__(self, config: Any, logic_core: Any):
        super().__init__(config, logic_core)
        self.config = config

    def process_questions(self, raw_questions: List[Dict]) -> List[Dict]:
        """
        Processes raw question data for written tests.
        Ensures necessary question, answer, and metadata columns are present.
        """
        processed = []
        for q in raw_questions:
            q_processed = q.copy()
            q_processed.setdefault(self.config.QUESTION_COLUMN, "")
            # Ensure all 7 answer columns exist
            for i in range(1, 8):
                q_processed.setdefault(f"answer_{i}", "")
            q_processed.setdefault(self.config.CORRECT_ANSWERS_COLUMN, "")
            q_processed.setdefault(self.config.BONUS_COLUMN, 0)
            processed.append(q_processed)
        return processed

    def check_answer(self, question: Dict, user_answer: Any) -> Dict[str, Any]:
        """
        Checks the user's selected answers against the correct answers for a written test question.
        'user_answer' is expected to be a list of 1-based indices selected by the user.
        """
        correct_answers_str = str(question.get(self.config.CORRECT_ANSWERS_COLUMN, ""))
        try:
            # Parse comma-separated correct answers into a set of integers
            correct_answers = {int(ans.strip()) for ans in correct_answers_str.split(',') if ans.strip()}
        except ValueError:

            correct_answers = set()

        # Convert user_answer (list of 1-based indices) to a set for comparison
        user_selected = set(user_answer)

        is_correct = (user_selected == correct_answers)
        return {"is_correct": is_correct}

    def get_session_type_prefix(self) -> str:
        return 't'

    def format_answer_for_stats(self, question_index: int, is_correct: bool, user_answer: Any = None) -> str:
        """
        Formats the answer for statistics recording, using the new format.
        For written tests, user_answer is the list of selected options.
        Example: 't1:1.3.5'
        """
        if user_answer is None:
            user_answer = []
        
        # Ensure answers are strings, then sort for consistent formatting
        sorted_answers = sorted(map(str, user_answer))

        return f"{self.get_session_type_prefix()}{question_index + 1}:{'.'.join(sorted_answers)}"

    def get_display_data(self, question: Dict) -> Dict[str, Any]:
        """
        Extracts and formats question and answer options for display in a written test tab.
        """
        answers = []
        for i in range(1, 8):
            answer_text = question.get(f"answer_{i}", "")
            if answer_text: # Only include non-empty answer options
                answers.append(answer_text)

        return {
            "question": question.get(self.config.QUESTION_COLUMN, ""),
            "answers": answers
        }

    def parse_answer_from_stats(self, answer_string: str) -> List[int]:
        """For written tests, parses a dot-separated string of indices."""
        if not answer_string:
            return []
        return [int(a) for a in answer_string.split('.') if a.isdigit()]
