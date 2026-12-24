# modules/pot_topic_selector.py
"""
Topic selector component with dropdown menu for selecting test topics.
"""

import tkinter as tk
from typing import Callable, List


class TopicSelector(tk.Frame):
    """
    A reusable component for selecting topics from a dropdown menu.
    Supports multiple selections via checkboxes.
    """

    def __init__(
            self,
            parent: tk.Frame,
            topics: List[str],
            on_change_callback: Callable,
            ui_config
    ):
        super().__init__(parent, bg=ui_config.INACTIVE_TAB_COLOR)

        self.topics = topics
        self.on_change_callback = on_change_callback
        self.ui_config = ui_config

        # Create IntVar for each topic
        self.topic_vars = {}
        for topic in topics:
            self.topic_vars[topic] = tk.IntVar(value=0)

        # Set default selection to "Alle Gemischt" if it exists
        if "Alle Gemischt" in self.topic_vars:
            self.topic_vars["Alle Gemischt"].set(1)

        self._create_ui()

    def _create_ui(self):
        """Creates the dropdown button and menu."""
        # Create menubutton
        self.menu_button = tk.Menubutton(
            self,
            text=self.ui_config.TOPICS_BUTTON_TEXT,
            relief=self.ui_config.TOPICS_BUTTON_RELIEF,
            font=self.ui_config.TAB_BUTTON_FONT,
            bg=self.ui_config.INACTIVE_TAB_COLOR
        )
        self.menu_button.pack(side=tk.LEFT)

        # Create menu
        self.menu = tk.Menu(self.menu_button, tearoff=0)
        self.menu_button.config(menu=self.menu)

        # Add checkbuttons for each topic
        for topic in self.topics:
            self.menu.add_checkbutton(
                label=topic,
                variable=self.topic_vars[topic],
                command=lambda t=topic: self._on_topic_toggled(t)
            )

    def _on_topic_toggled(self, topic: str):
        """Called when a topic checkbox is toggled."""
        if self.on_change_callback:
            self.on_change_callback(topic)

    def get_selected_topics(self) -> List[str]:
        """Returns a list of currently selected topics."""
        return [
            topic
            for topic, var in self.topic_vars.items()
            if var.get() == 1
        ]

    def disable(self):
        """Disables the topic selector."""
        self.menu_button.config(state=tk.DISABLED)

    def enable(self):
        """Enables the topic selector."""
        self.menu_button.config(state=tk.NORMAL)