# modules/pot_base_tab.py
import tkinter as tk
from tkinter import ttk
from abc import ABC, abstractmethod

# Conditional import for debugging
try:
    from .pot_utils import ic
except ImportError:
    def ic(*args, **kwargs):
        # Fallback for icecream if not installed, acts as a no-op.
        pass

class BaseTab(ABC):
    """
    Abstract Base Class for all application tabs.
    Provides common functionality for tab initialization, UI element creation,
    and lifecycle management (e.g., activation/deactivation).
    """
    def __init__(self, master, tab_control, config, dictionary_manager, logic, stats_config, tracing_enabled=False):
        """
        Initializes the base tab.

        Args:
            master (tk.Tk or ttk.Frame): The parent widget for this tab.
            tab_control (ttk.Notebook): The notebook widget this tab belongs to.
            config (object): The application configuration object.
            dictionary_manager (object): The dictionary manager instance.
            logic (object): The core application logic instance.
            stats_config (object): The statistics configuration object.
            tracing_enabled (bool): Whether tracing is enabled for debugging.
        """
        self.master = master
        self.tab_control = tab_control
        self.config = config
        self.dictionary_manager = dictionary_manager
        self.logic = logic
        self.stats_config = stats_config
        self.tracing_enabled = tracing_enabled

        self.tab_frame = ttk.Frame(tab_control)
        self.tab_control.add(self.tab_frame, text=self.tab_name)

        # Placeholder for header frame and content frame
        self.header_frame = None
        self.content_frame = None

        self._create_ui()

    @property
    @abstractmethod
    def tab_name(self):
        """Returns the display name of the tab."""
        ...

    def _create_ui(self):
        """Creates the main UI structure for the tab."""
        # This can be overridden by subclasses, but a common structure
        # might involve a header and a main content area.
        self.header_frame = ttk.Frame(self.tab_frame)
        self.header_frame.pack(side=tk.TOP, fill=tk.X, padx=5, pady=5)

        self.content_frame = ttk.Frame(self.tab_frame)
        self.content_frame.pack(side=tk.TOP, fill=tk.BOTH, expand=True, padx=5, pady=5)

        self._create_specific_ui(self.header_frame, self.content_frame)

    @abstractmethod
    def _create_specific_ui(self, header_frame, content_frame):
        """
        Abstract method to be implemented by concrete tabs for their specific UI elements.
        Args:
            header_frame (ttk.Frame): The frame designated for tab-specific header elements.
            content_frame (ttk.Frame): The frame designated for the main content of the tab.
        """
        ...

    def on_tab_activated(self):
        """
        Called when the tab becomes active.
        Subclasses should override this for tab-specific activation logic.
        """
        ic(f"{self.tab_name} tab activated.")


    def on_tab_deactivated(self):
        """
        Called when the tab becomes inactive.
        Subclasses should override this for tab-specific deactivation logic.
        """
        ic(f"{self.tab_name} tab deactivated.")

    @abstractmethod
    def show_buttons(self):
        """Shows the control buttons for the tab. To be implemented by subclasses if needed."""
        ...

    @abstractmethod
    def hide_buttons(self):
        """Hides the control buttons for the tab. To be implemented by subclasses if needed."""
        ...

    @abstractmethod
    def update_tab_content(self):
        """
        Updates the content displayed within the tab.
        To be implemented by subclasses.
        """
        ...

