# modules/pot_base_test_tab.py
"""
Abstract base class for all test tabs implementing the Template Method pattern.
COMPLETE VERSION: Ensures buttons and UI elements are created.
"""

import tkinter as tk
from abc import ABC, abstractmethod
from typing import Dict, List

from .pot_config import UIConfig, DictionaryConfig, StatisticsConfig
from .pot_dictionary_manager import DictionaryManager
from .pot_utils import create_tab_button, create_tab_header

try:
    from .pot_utils import ic
except ImportError:
    def ic(*args, **kwargs):
        # Fallback for icecream if not installed, acts as a no-op.
        pass


class BaseTestTab(ABC):
    """
    Base class for all test tabs. Implements:
    - Unified button controls via a flexible creation method
    - Template methods for session management
    """

    def __init__(
            self,
            master,
            ui_config: UIConfig,
            dict_config: DictionaryConfig,
            stats_config: StatisticsConfig,
            dictionary_manager: DictionaryManager,
            tab_headers_frame: tk.Frame,
            content_container: tk.Frame,
            tab_title: str,
            session_type: str
    ):
        self.master = master
        self.ui_config = ui_config
        self.dict_config = dict_config
        self.stats_config = stats_config
        self.dictionary_manager = dictionary_manager
        self.tab_headers_frame = tab_headers_frame
        self.content_container = content_container
        self.tab_title = tab_title
        self.session_type = session_type

        # UI components (created in _create_base_ui)
        self.header_frame = None
        self.button_frame = None
        self.control_buttons: Dict[str, tk.Button] = {}
        self.tab_content_frame = None

        # CRITICAL: Create UI elements using the template method pattern
        self._create_base_ui()
        self._create_specific_ui()

    # ========================================================================
    # TEMPLATE METHOD PATTERN: Base UI Creation
    # ========================================================================

    def _create_base_ui(self):
        """Creates the common UI elements for all test tabs."""
        self.header_frame, _ = create_tab_header(
            self.tab_headers_frame,
            self.tab_title,
            self.ui_config.INACTIVE_TAB_COLOR,
            tk.FLAT,
            self.ui_config
        )
        self.header_frame.pack(side=tk.LEFT)

        self.button_frame = tk.Frame(
            self.header_frame,
            bg=self.ui_config.INACTIVE_TAB_COLOR
        )
        self.button_frame.pack(side=tk.LEFT, padx=self.ui_config.TAB_BUTTON_FRAME_PADX)

        self.tab_content_frame = tk.Frame(
            self.content_container,
            bg=self.ui_config.BACKGROUND_COLOR
        )

    def _create_control_buttons(self, button_definitions: List[Dict]):
        """
        Creates and packs control buttons based on a list of definitions.
        Each definition is a dict with 'name', 'text', 'command', and 'layout' options.
        """
        for btn_def in button_definitions:
            name = btn_def['name']
            text = btn_def['text']
            command = btn_def['command']
            layout = btn_def.get('layout', {'side': tk.LEFT, 'padx': self.ui_config.TAB_BUTTON_PADX}) # Default layout

            button = create_tab_button(self.button_frame, text, command, self.ui_config)
            button.pack(**layout)
            self.control_buttons[name] = button

    # ========================================================================
    # ABSTRACT METHODS: To be implemented by subclasses
    # ========================================================================

    @abstractmethod
    def _create_specific_ui(self):
        """
        Create UI elements specific to this tab type.
        This method MUST call `_create_control_buttons()` to create the buttons.
        """
        pass

    @abstractmethod
    def _start_new_session(self):
        """Start a new test session."""
        pass

    @abstractmethod
    def _update_stats_display(self):
        """Update the statistics display area."""
        pass

    @abstractmethod
    def _on_back_action(self):
        """Handle the action for the 'back' button."""
        pass

    @abstractmethod
    def _on_middle_action(self):
        """Handle the action for the 'middle' button (e.g., OK, Show Answer)."""
        pass

    @abstractmethod
    def _on_forward_action(self):
        """Handle the action for the 'forward' button."""
        pass

    # ========================================================================
    # COMMON METHODS: Tab Lifecycle & Button Visibility
    # ========================================================================

    def on_tab_activated(self):
        """Called when this tab becomes active."""
        self._start_new_session()
        self.show_buttons()
        self._update_stats_display()

    def on_tab_deactivated(self):
        """Called when this tab is deactivated."""
        self.hide_buttons()
        if hasattr(self, 'session_manager'):
            self.session_manager.save_session_stats()
        ic(f"{self.tab_title} deactivated, session stats saved.")

    def show_buttons(self):
        """Shows the button frame for this tab."""
        self.button_frame.pack(side=tk.LEFT, padx=self.ui_config.TAB_BUTTON_FRAME_PADX)

    def hide_buttons(self):
        """Hides the button frame for this tab."""
        self.button_frame.pack_forget()

    def _get_session_stats_dict(self):
        """Provides the session stats dictionary to the main GUI for periodic updates."""
        if hasattr(self, 'session_manager'):
            return self.session_manager.get_session_stats()
        return {
            'correct': 0,
            'incorrect': 0,
            'session_duration': 0.0
        }
