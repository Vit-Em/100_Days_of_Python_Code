# modules/pot_written_tests_tab.py
"""
Written Tests tab - Refactored to use BaseTestTab and SessionManager.
Delegates session management logic to SessionManager with WrittenTestLogic strategy.
"""

import tkinter as tk
from typing import List

from .pot_base_test_tab import BaseTestTab
from .pot_config import UIConfig, DictionaryConfig
from .pot_topic_selector import TopicSelector
from .pot_utils import handle_topic_selection_logic
from .pot_question_display import QuestionDisplay
from .pot_test_session_manager import SessionManager

try:
    from .pot_utils import ic
except ImportError:
    def ic(*args, **kwargs):
        # Fallback for icecream if not installed, acts as a no-op.
        pass


class WrittenTestsTab(BaseTestTab):
    """
    Manages the UI for Written Tests (multiple-choice questions), delegating
    session and test-specific logic to SessionManager and WrittenTestLogic.
    """

    def __init__(
            self,
            master,
            ui_config: UIConfig,
            dict_config: DictionaryConfig,
            session_manager: SessionManager, # Accept an injected SessionManager
            tab_headers_frame: tk.Frame,
            content_container: tk.Frame,
            tab_title: str,
    ):
        self.question_answer_frame = None
        self.question_display = None
        self.no_questions_label = None
        self.session_complete_label = None
        
        # SessionManager is now injected, not created here.
        self.session_manager = session_manager
        
        # Initialize BaseTestTab. Note that some parameters are no longer needed
        # as they are managed by the centralized SessionManager.
        super().__init__(
            master=master,
            ui_config=ui_config,
            dict_config=dict_config,
            stats_config=None, # No longer needed
            dictionary_manager=None, # No longer needed
            tab_headers_frame=tab_headers_frame,
            content_container=content_container,
            tab_title=tab_title,
            session_type=session_manager.session_type # Get session_type from the manager
        )
        
        self.current_selected_answers = []

    # ========================================================================
    # IMPLEMENTATION: Abstract Methods from BaseTestTab
    # ========================================================================

    def _create_specific_ui(self):
        """Creates UI elements specific to written tests."""
        topics = self.dict_config.TOPICS + [self.ui_config.BONUS_QUESTIONS_TEXT]
        self.topic_selector = TopicSelector(
            self.button_frame,
            topics,
            self._on_topic_selection_change,
            self.ui_config
        )
        self.topic_selector.pack(side=tk.LEFT, padx=self.ui_config.TAB_BUTTON_PADX)

        button_definitions = [
            {'name': 'back', 'text': self.ui_config.BACK_BUTTON_TEXT, 'command': self._on_back_action, 'layout': {'side': tk.LEFT, 'padx': self.ui_config.TAB_BUTTON_PADX}},
            {'name': 'middle', 'text': self.ui_config.OK_BUTTON_TEXT, 'command': self._on_middle_action, 'layout': {'side': tk.LEFT, 'padx': self.ui_config.TAB_BUTTON_PADX}},
            {'name': 'forward', 'text': self.ui_config.NEXT_BUTTON_TEXT, 'command': self._on_forward_action, 'layout': {'side': tk.LEFT, 'padx': self.ui_config.TAB_BUTTON_PADX}},
        ]
        self._create_control_buttons(button_definitions)

        self.question_answer_frame = tk.Frame(
            self.tab_content_frame,
            bg=self.ui_config.BACKGROUND_COLOR
        )
        self.question_answer_frame.pack(
            pady=self.ui_config.QA_FRAME_PADY,
            padx=self.ui_config.QA_FRAME_PADX,
            fill=self.ui_config.FILL_BOTH,
            expand=self.ui_config.EXPAND_TRUE
        )

        question_canvas = tk.Canvas(
            self.question_answer_frame,
            bg=self.ui_config.BACKGROUND_COLOR,
            highlightthickness=0
        )
        question_canvas.pack(side="top", fill="both", expand=True)

        self.question_display = QuestionDisplay(
            question_canvas,
            None,
            self.ui_config,
            self.dict_config,
            on_checkbox_select=self._on_checkbox_selected
        )

    def _start_new_session(self):
        """Starts a new session only if one is not already active."""
        if self.session_manager.is_active():
            ic("WrittenTestsTab: Session already active, not starting a new one.")
            self._update_display_from_session_manager()
            return
            
        selected_topics = self.topic_selector.get_selected_topics()
        raw_source_key = [self.dict_config.DICTIONARIES['text_tests']['source']]
        ic(f"WrittenTestsTab: _start_new_session - selected_topics: {selected_topics}")
        ic(f"WrittenTestsTab: _start_new_session - raw_source_key: {raw_source_key}")
        self.session_manager.start_session(selected_topics, raw_source_key)
        ic("Written Test session started via SessionManager.")

    def _get_session_stats_dict(self):
        return self.session_manager.get_session_stats()

    def _update_stats_display(self):
        """Updates the statistics display from the SessionManager."""
        stats = self.session_manager.get_session_stats()
        self.master.update_current_stats_display(
            count=stats['count'],
            correct=stats['correct'],
            incorrect=stats['incorrect'],
            session_duration=stats['session_duration']
        )

    def _on_back_action(self):
        """Handles 'Zurück' button click, delegating to SessionManager."""
        self.session_manager.previous_question()
        self.session_manager.save_session_stats()
        ic("Written Test 'Zurück' clicked.")

    def _on_middle_action(self):
        """Handles 'OK' button click, delegating answer submission to SessionManager."""
        if not self.current_selected_answers:
            ic("No answers selected for OK action.")
            return

        self.session_manager.submit_answer(self.current_selected_answers)
        self.session_manager.save_session_stats()
        
        self.control_buttons['middle'].config(state=tk.DISABLED)
        ic(f"Written Test 'OK' clicked. Answers: {self.current_selected_answers}")

    def _on_forward_action(self):
        """Handles 'Vorwärts' button click, delegating to SessionManager."""
        self.session_manager.next_question_logic()
        self.session_manager.save_session_stats()
        ic("Written Test 'Vorwärts' clicked.")

    # ========================================================================
    # UI EVENT HANDLERS
    # ========================================================================
    
    def _on_checkbox_selected(self, selected_indices: List[int]):
        """Callback from QuestionDisplay when checkboxes are selected/deselected."""
        self.current_selected_answers = selected_indices
        if self.current_selected_answers:
            self.control_buttons['middle'].config(state=tk.NORMAL)
        else:
            self.control_buttons['middle'].config(state=tk.DISABLED)

    def _on_topic_selection_change(self, topic):
        """Handle topic selection changes, restarting session via SessionManager."""
        handle_topic_selection_logic(topic, self.topic_selector)
        ic(f"Written Test topic '{topic}' selection changed. Restarting session.")
        self._start_new_session()
    
    # ========================================================================
    # UI Update Callback from SessionManager
    # ========================================================================

    def _update_display_from_session_manager(self):
        """
        Callback method to update the UI based on SessionManager's state changes.
        """
        self._clear_messages()
        if self.session_manager.is_session_complete():
            self._display_session_complete()
            self.control_buttons['middle'].config(state=tk.DISABLED)
            ic("Written Test Session completed, UI updated.")
            return

        # Check if the question we are on has been answered
        answer_status = self.session_manager.get_answer_status_for_current_question()

        if answer_status:
            # This is a previously answered question.
            # We need to re-render the question and restore the user's selections.
            raw_current_question_data = self.session_manager.get_raw_current_question_data()
            current_question_data = self.session_manager.get_current_question_display_data()
            user_selections = self.session_manager.get_user_answer_for_current_question()

            # Display the question and restore the previously selected checkboxes
            self.question_display.display_question_and_answers(
                current_question_data,
                clear_selections=False,
                user_selections=user_selections
            )

            # Now that the checkboxes are in the correct state, apply the feedback
            correct_answers_str = raw_current_question_data.get(self.dict_config.CORRECT_ANSWERS_COLUMN, "")
            correct_answers = [int(ans.strip()) for ans in str(correct_answers_str).split(',') if ans.strip().isdigit()]
            self.question_display.display_answer_feedback(correct_answers, is_interactive=False)
            
            self.control_buttons['middle'].config(state=tk.DISABLED)
        else:
            # This is a new, unanswered question. Display it fresh.
            current_question_data = self.session_manager.get_current_question_display_data()
            if current_question_data:
                self.question_display.display_question_and_answers(
                    current_question_data,
                    clear_selections=True
                )
                self.control_buttons['middle'].config(state=tk.NORMAL)
                self.current_selected_answers = []
            else:
                self._display_no_questions_message()
                self.control_buttons['middle'].config(state=tk.DISABLED)
        
        self._update_stats_display()

    def _clear_messages(self):
        """Clears any active session status messages."""
        if self.no_questions_label:
            self.no_questions_label.destroy()
            self.no_questions_label = None
        if self.session_complete_label:
            self.session_complete_label.destroy()
            self.session_complete_label = None

    def _display_no_questions_message(self):
        """Displays a message when no questions are available."""
        self.question_display.clear_display()
        self._clear_messages()
        self.no_questions_label = tk.Label(
            self.question_answer_frame,
            text=self.ui_config.NO_DATA_MESSAGE,
            font=self.ui_config.SESSION_COMPLETE_FONT,
            bg=self.ui_config.BACKGROUND_COLOR
        )
        self.no_questions_label.pack(expand=True)

    def _display_session_complete(self):
        """Displays session complete message."""
        self.question_display.clear_display()
        self._clear_messages()
        self.session_complete_label = tk.Label(
            self.question_answer_frame,
            text=self.ui_config.SESSION_COMPLETE_TEXT,
            font=self.ui_config.SESSION_COMPLETE_FONT,
            bg=self.ui_config.BACKGROUND_COLOR
        )
        self.session_complete_label.pack(expand=True)