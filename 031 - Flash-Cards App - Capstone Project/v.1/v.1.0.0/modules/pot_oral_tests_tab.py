# modules/pot_oral_tests_tab.py
"""
Oral Tests and FlashCards tab - Refactored to use BaseTestTab and SessionManager.
Delegates session management logic to SessionManager with OralTestLogic strategy.
"""

import tkinter as tk

from .pot_base_test_tab import BaseTestTab
from .pot_config import UIConfig, DictionaryConfig, StatisticsConfig
from .pot_topic_selector import TopicSelector
from .pot_utils import process_text_for_display, handle_topic_selection_logic

try:
    from .pot_utils import ic
except ImportError:
    def ic(*args, **kwargs):
        # Fallback for icecream if not installed, acts as a no-op.
        pass


class OralTestsTab(BaseTestTab):
    """
    Manages the UI for Oral Tests and FlashCards modes, delegating
    session and test-specific logic to SessionManager and TestLogic strategies.
    """

    def __init__(
            self,
            master,
            ui_config: UIConfig,
            dict_config: DictionaryConfig,
            session_managers: dict,  # Inject the dictionary of managers
            tab_headers_frame: tk.Frame,
            content_container: tk.Frame,
            tab_title: str
    ):
        self.oral_flashcard_mode_var = tk.BooleanVar(value=False)
        self.question_frame = None
        self.question_label = None
        self.answer_frame = None
        self.answer_label = None
        self.no_questions_label = None
        self.session_complete_label = None

        # Store all managers, and set the default one for oral tests
        self.session_managers = session_managers
        self.session_manager = self.session_managers[StatisticsConfig.SESSION_TYPE_ORAL]

        super().__init__(
            master=master,
            ui_config=ui_config,
            dict_config=dict_config,
            stats_config=None,
            dictionary_manager=None,
            tab_headers_frame=tab_headers_frame,
            content_container=content_container,
            tab_title=tab_title,
            session_type=StatisticsConfig.SESSION_TYPE_ORAL  # Set initial session type
        )

    # ========================================================================
    # IMPLEMENTATION: Abstract Methods from BaseTestTab
    # ========================================================================

    def _create_specific_ui(self):
        """Creates UI elements specific to oral tests/flashcards."""
        flashcard_cb = tk.Checkbutton(
            self.button_frame,
            text="FlashCards-modus",
            variable=self.oral_flashcard_mode_var,
            command=self._on_flashcard_mode_toggle,
            bg=self.ui_config.INACTIVE_TAB_COLOR
        )
        flashcard_cb.pack(side=tk.LEFT, padx=self.ui_config.TAB_BUTTON_PADX)

        oral_topics = self.dict_config.TOPICS + [self.ui_config.BONUS_QUESTIONS_TEXT]
        self.topic_selector = TopicSelector(
            self.button_frame,
            oral_topics,
            self._on_topic_selection_change,
            self.ui_config
        )
        self.topic_selector.pack(side=tk.LEFT, padx=self.ui_config.TAB_BUTTON_PADX)

        button_definitions = [
            {'name': 'back', 'text': self.ui_config.BACK_BUTTON_TEXT, 'command': self._on_back_action, 'layout': {'side': tk.LEFT, 'padx': self.ui_config.TAB_BUTTON_PADX}},
            {'name': 'unknown', 'text': self.ui_config.DONT_KNOW_BUTTON_TEXT, 'command': self._on_unknown_action, 'layout': {'side': tk.LEFT, 'padx': self.ui_config.TAB_BUTTON_PADX}},
            {'name': 'known', 'text': self.ui_config.KNOW_BUTTON_TEXT, 'command': self._on_known_action, 'layout': {'side': tk.LEFT, 'padx': self.ui_config.TAB_BUTTON_PADX}},
            {'name': 'forward', 'text': self.ui_config.NEXT_BUTTON_TEXT, 'command': self._on_forward_action, 'layout': {'side': tk.LEFT, 'padx': self.ui_config.TAB_BUTTON_PADX}},
        ]
        self._create_control_buttons(button_definitions)

        self.question_frame = tk.Frame(self.tab_content_frame, bg=self.ui_config.BACKGROUND_COLOR)
        self.question_frame.pack(pady=self.ui_config.ORAL_FRAME_PADY, padx=self.ui_config.ORAL_FRAME_PADX, fill="both", expand=True)

        self.question_label = tk.Label(self.question_frame, text="", font=self.ui_config.ORAL_QUESTION_FONT, bg=self.ui_config.BACKGROUND_COLOR, wraplength=700, justify=tk.LEFT)
        self.question_label.pack(pady=self.ui_config.ORAL_FRAME_PADY)

        self.answer_frame = tk.Frame(self.question_frame, bg=self.ui_config.BACKGROUND_COLOR)
        self.answer_frame.pack(pady=self.ui_config.ORAL_ANSWER_PADY, fill=tk.X)

        self.answer_label = tk.Label(self.answer_frame, text="", font=self.ui_config.ORAL_ANSWER_FONT, bg=self.ui_config.TEXT_FRAME_BACK, wraplength=700, justify=tk.LEFT, relief=self.ui_config.ORAL_ANSWER_RELIEF, borderwidth=self.ui_config.ORAL_ANSWER_BORDERWIDTH, padx=self.ui_config.ORAL_FRAME_PADX, pady=self.ui_config.ORAL_FRAME_PADY)
        self.answer_label.pack(fill=tk.X)

    def _start_new_session(self):
        """Starts a new session on the active manager if it's not already running."""
        if self.session_manager.is_active():
            ic("Oral/Flashcard tab: Session already active, not starting a new one.")
            self._update_display_from_session_manager()
            return
            
        is_flashcard_mode = self.oral_flashcard_mode_var.get()
        
        if is_flashcard_mode:
            selected_topics = []
            raw_source_keys = [k for k, v in self.dict_config.DICTIONARIES.items() if v.get('type') == 'simple']
        else:
            selected_topics = self.topic_selector.get_selected_topics()
            raw_source_keys = ['oral_tests']
        
        self.session_manager.start_session(selected_topics, raw_source_keys)
        ic("Oral/Flashcard session started via SessionManager.")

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
        ic("Oral/Flashcard 'Zurück' clicked.")

    def _on_middle_action(self):
        """No-op to satisfy abstract method, as this tab uses a 4-button layout."""
        pass

    def _on_forward_action(self):
        """Handles 'Vorwärts' button click, delegating to SessionManager."""
        self.session_manager.next_question_logic()
        ic("Oral/Flashcard 'Vorwärts' clicked.")
        self.session_manager.save_session_stats()

    # ========================================================================
    # UI EVENT HANDLERS
    # ========================================================================

    def _on_known_action(self):
        """Handles 'Bekannt' button click."""
        self.session_manager.submit_answer(user_answer=True)
        self.session_manager.next_question_logic()
        ic("Oral/Flashcard 'Bekannt' clicked.")
        self.session_manager.save_session_stats()

    def _on_unknown_action(self):
        """Handles 'Unbekannt' button click."""
        if not self.session_manager.answer_shown:
            self.session_manager.answer_shown = True
            self._update_display_from_session_manager()
            self.session_manager.submit_answer(user_answer=False)
            self.session_manager.save_session_stats()
            ic("Oral/Flashcard 'Unbekannt' (first click) - showing answer.")
        else:
            self.session_manager.answer_shown = False
            self.session_manager.next_question_logic()
            self.session_manager.save_session_stats()
            ic("Oral/Flashcard 'Unbekannt' (second click) - advancing.")

    def _on_topic_selection_change(self, topic):
        """Handle topic selection changes."""
        handle_topic_selection_logic(topic, self.topic_selector)
        # Force a restart by resetting the current manager
        self.session_manager.session_start_time = 0.0
        ic(f"Oral/Flashcard topic '{topic}' selection changed. Restarting session.")
        self._start_new_session()
    
    def _on_flashcard_mode_toggle(self):
        """Handle FlashCard mode toggle by switching the active session manager."""
        ic("Flashcard mode toggled.")
        if self.oral_flashcard_mode_var.get():
            self.topic_selector.disable()
            self.session_manager = self.session_managers[StatisticsConfig.SESSION_TYPE_FLASHCARD]
            self.session_type = StatisticsConfig.SESSION_TYPE_FLASHCARD
        else:
            self.topic_selector.enable()
            self.session_manager = self.session_managers[StatisticsConfig.SESSION_TYPE_ORAL]
            self.session_type = StatisticsConfig.SESSION_TYPE_ORAL
        
        # Activate the new mode. If the session for this mode was already active,
        # it will be resumed. Otherwise, a new one will start.
        self.master._activate_new_tab(self.master.current_tab_index)
        self._update_display_from_session_manager()

    # ========================================================================
    # UI Update Callback from SessionManager
    # ========================================================================

    def _update_display_from_session_manager(self):
        """Callback method to update the UI based on SessionManager's state."""
        self._clear_messages()
        if self.session_manager.is_session_complete():
            self._display_session_complete()
            self._update_button_states(session_complete=True)
            return

        current_display_data = self.session_manager.get_current_question_display_data()
        
        if not current_display_data:
            self._display_no_questions_message()
            self._update_button_states(session_complete=True)
            return

        question_text = process_text_for_display(current_display_data.get("question", current_display_data.get("front", "")))
        answer_text = process_text_for_display(current_display_data.get("answer", current_display_data.get("back", "")))
        
        self.question_label.config(text=question_text)
        self.answer_label.config(text=answer_text if self.session_manager.answer_shown else "")
        
        self._update_button_states(session_complete=False)
        if self.session_manager.answer_shown:
            self.control_buttons.get('unknown').config(text=self.ui_config.NEXT_BUTTON_TEXT)
        else:
            self.control_buttons.get('unknown').config(text=self.ui_config.DONT_KNOW_BUTTON_TEXT)
        self.control_buttons.get('known').config(text=self.ui_config.KNOW_BUTTON_TEXT)

        self._update_stats_display()

    def _update_button_states(self, session_complete: bool):
        """Helper to enable/disable buttons based on session state."""
        state = tk.DISABLED if session_complete else tk.NORMAL
        for button in self.control_buttons.values():
            button.config(state=state)

    def _clear_messages(self):
        """Clears any active session status messages."""
        if self.no_questions_label:
            self.no_questions_label.destroy()
        if self.session_complete_label:
            self.session_complete_label.destroy()
        self.no_questions_label = None
        self.session_complete_label = None

    def _display_no_questions_message(self):
        """Displays a message when no questions are available."""
        self.question_label.config(text=self.ui_config.NO_DATA_MESSAGE)
        self.answer_label.config(text="")
        self._clear_messages()
        self.no_questions_label = tk.Label(self.question_frame, text=self.ui_config.NO_DATA_MESSAGE, font=self.ui_config.SESSION_COMPLETE_FONT, bg=self.ui_config.BACKGROUND_COLOR)
        self.no_questions_label.pack(expand=True)

    def _display_session_complete(self):
        """Displays session complete message."""
        self.question_label.config(text=self.ui_config.SESSION_COMPLETE_TEXT)
        self.answer_label.config(text="")
        self._clear_messages()
        self.session_complete_label = tk.Label(self.question_frame, text=self.ui_config.SESSION_COMPLETE_TEXT, font=self.ui_config.SESSION_COMPLETE_FONT, bg=self.ui_config.BACKGROUND_COLOR)
        self.session_complete_label.pack(expand=True)
