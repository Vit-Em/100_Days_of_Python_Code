# modules/pot_question_display.py
"""
Component for displaying multiple-choice questions and answers on a canvas.
"""

import tkinter as tk
import random
from typing import List, Dict, Callable, Optional

from .pot_utils import process_text_for_display

try:
    from .pot_utils import ic
except ImportError:
    def ic(*args, **kwargs):
        # Fallback for icecream if not installed, acts as a no-op.
        pass


class QuestionDisplay:
    """
    Handles rendering of questions and multiple-choice answers on a canvas.
    Supports shuffling answers and providing visual feedback.
    """

    def __init__(
        self,
        canvas: tk.Canvas,
        parent_frame,
        ui_config,
        dict_config,
        on_checkbox_select: Optional[Callable[[List[int]], None]] = None
    ):
        self.canvas = canvas
        self.parent_frame = parent_frame
        self.ui_config = ui_config
        self.dict_config = dict_config
        self.on_checkbox_select = on_checkbox_select

        self.answer_widgets = []
        self.question_label = None
        self.feedback_labels = [] # Add this line

        self._current_wraplength = self.ui_config.MAX_TEXT_WIDTH # Initialize with max, will update dynamically
        self.canvas.bind("<Configure>", self._configure_canvas_wraplength)
        # Call once initially to set the correct wraplength based on initial canvas size
        self.canvas.after(0, self._configure_canvas_wraplength) 

    def _on_select(self):
        """Internal callback for when a checkbox is selected or deselected."""
        if self.on_checkbox_select:
            selected_indices = self.get_selected_answer_indices()
            self.on_checkbox_select(selected_indices)

    def _configure_canvas_wraplength(self, event=None):
        """
        Updates the wraplength for text widgets based on the canvas's current width.
        Called on <Configure> event and initially.
        """
        if self.canvas.winfo_width() > 1: # Avoid initial 1-pixel width
            new_wraplength = self.canvas.winfo_width() - (2 * self.ui_config.LEFT_ALIGN_X) - (2 * self.ui_config.CHECKBOX_PADX)
            if new_wraplength < 100: # Ensure minimum wraplength
                new_wraplength = 100
            self._current_wraplength = new_wraplength

            # Update already displayed widgets if any
            if self.question_label:
                self.question_label.config(wraplength=self._current_wraplength)
            for widget_data in self.answer_widgets:
                widget_data["checkbox"].config(wraplength=self._current_wraplength)

    def display_question_and_answers(self, card_data: Dict, clear_selections: bool = False, user_selections: Optional[List[int]] = None):
        """
        Displays a question and its shuffled answer options.

        Args:
            card_data: Dictionary containing question and answer data.
            clear_selections: If True, deselects all checkboxes.
            user_selections: A list of previously selected answer indices to restore.
        """
        self.clear_display()
        self._configure_canvas_wraplength() # Ensure wraplength is updated before creating widgets
        ic(f"QuestionDisplay: display_question_and_answers called with card_data: {card_data}")

        # Extract question text
        question_text = process_text_for_display(
            card_data.get(self.dict_config.QUESTION_COLUMN, "")
        )
        ic(f"QuestionDisplay: question_text: {question_text}, wraplength used: {self._current_wraplength}")
        ic(f"QuestionDisplay: question_text: {question_text}")

        # Create question label
        self.question_label = tk.Label(
            self.canvas,
            text=question_text,
            font=(
                self.ui_config.FONT_FAMILY,
                self.ui_config.QUESTION_FONT_SIZE,
                self.ui_config.QUESTION_FONT_WEIGHT
            ),
            bg=self.ui_config.BACKGROUND_COLOR,
            wraplength=self._current_wraplength,
            justify=tk.LEFT
        )
        self.canvas.create_window(
            self.ui_config.LEFT_ALIGN_X,
            50,
            window=self.question_label,
            anchor=tk.NW
        )
        ic(f"QuestionDisplay: question_label created: {self.question_label}")

        # Extract and shuffle answers
        answers = self._extract_answers(card_data)
        shuffled_answers = self._shuffle_answers(answers)
        ic(f"QuestionDisplay: answers extracted and shuffled. Count: {len(shuffled_answers)}")

        # Display answers
        y_offset = 120
        for idx, (original_idx, answer_text) in enumerate(shuffled_answers):
            checkbox_var = tk.IntVar(value=0)

            # If restoring a previous state, set the checkbox if it was selected
            if user_selections and original_idx in user_selections:
                checkbox_var.set(1)

            # Create a container frame for each checkbox for reliable coloring
            answer_frame = tk.Frame(self.canvas, bg=self.ui_config.BACKGROUND_COLOR)

            checkbox = tk.Checkbutton(
                answer_frame, # Parent is now the frame
                text=answer_text,
                variable=checkbox_var,
                font=(
                    self.ui_config.FONT_FAMILY,
                    self.ui_config.CHECKBOX_FONT_SIZE
                ),
                bg=self.ui_config.BACKGROUND_COLOR,
                anchor=tk.W,
                wraplength=self._current_wraplength,
                justify=tk.LEFT,
                command=self._on_select
            )
            checkbox.pack(fill=tk.BOTH, expand=True)

            self.canvas.create_window(
                self.ui_config.LEFT_ALIGN_X,
                y_offset,
                window=answer_frame,
                anchor=tk.NW
            )
            ic(f"QuestionDisplay: Checkbox and container frame created for answer '{answer_text}' (original_idx: {original_idx})")

            # Store widget references
            self.answer_widgets.append({
                "frame": answer_frame, # Store the frame
                "checkbox": checkbox,
                "variable": checkbox_var,
                "original_index": original_idx,
                "display_index": idx
            })

            # Force the canvas to update its layout to get the actual widget height
            self.canvas.update_idletasks()
            widget_height = answer_frame.winfo_reqheight()
            
            # Add the actual height plus some padding to the offset
            y_offset += widget_height + 5 # 5 pixels for padding

        if clear_selections and self.on_checkbox_select:
            self.on_checkbox_select([]) # Notify parent that selections are cleared

    def _extract_answers(self, card_data: Dict) -> List[str]:
        """Extracts answer strings from card data."""
        answers = []
        ic(f"QuestionDisplay: _extract_answers received card_data: {card_data}")
        # First, try to extract answers from a single 'answers' list key
        if 'answers' in card_data and isinstance(card_data['answers'], list):
            for answer_text in card_data['answers']:
                if answer_text is not None and str(answer_text).strip():
                    answers.append(process_text_for_display(str(answer_text)))
        else:
            # Fallback to individual answer_1 through answer_7 keys
            for i in range(1, 8):  # answer_1 through answer_7
                answer_key = f"answer_{i}"
                answer_text = card_data.get(answer_key, None)
                ic(f"QuestionDisplay: _extract_answers - checking answer_key: {answer_key}, retrieved text: {answer_text}")
                if answer_text is not None and str(answer_text).strip():
                    answers.append(process_text_for_display(str(answer_text)))
        ic(f"QuestionDisplay: _extract_answers - returning {len(answers)} answers.")
        return answers

    def _shuffle_answers(self, answers: List[str]) -> List[tuple]:
        """
        Shuffles answers while preserving original indices.

        Returns:
            List of tuples: (original_index, answer_text)
        """
        indexed_answers = list(enumerate(answers, start=1))
        random.shuffle(indexed_answers)
        return indexed_answers

    def display_answer_feedback(
            self,
            correct_answers: List[int],
            is_interactive: bool = True
    ):
        """
        Displays visual feedback for answers.

        Args:
            correct_answers: List of correct answer indices (1-based)
            is_interactive: If False, disable checkboxes and show colors
        """
        if not is_interactive:
            for widget_data in self.answer_widgets:
                original_idx = widget_data["original_index"]
                is_selected = widget_data["variable"].get() == 1
                
                if original_idx in correct_answers:
                    bg_color = self.ui_config.CORRECT_COLOR
                elif is_selected:  # This answer is selected AND it's not a correct answer
                    bg_color = self.ui_config.INCORRECT_COLOR
                else:
                    bg_color = self.ui_config.BACKGROUND_COLOR

                # Update container frame and checkbox background for reliable coloring
                widget_data["frame"].config(bg=bg_color)
                widget_data["checkbox"].config(
                    state=tk.DISABLED,
                    bg=bg_color,
                    activebackground=bg_color # Ensure active color also matches
                )

    def get_selected_answer_indices(self) -> List[int]:
        """
        Returns a list of selected answer indices (original, 1-based).
        """
        return [
            widget["original_index"]
            for widget in self.answer_widgets
            if widget["variable"].get() == 1
        ]

    def clear_display(self):
        """Clears all displayed elements from the canvas."""
        self.canvas.delete("all")
        for label in self.feedback_labels:
            label.destroy()
        self.feedback_labels = []
        self.answer_widgets = []
        self.question_label = None
