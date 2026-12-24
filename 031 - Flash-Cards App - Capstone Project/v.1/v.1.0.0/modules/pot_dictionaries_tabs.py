# modules/pot_dictionaries_tabs.py
import tkinter as tk
from tkinter import ttk

from .pot_config import UIConfig, DictionaryConfig, DevConfig, StatisticsConfig
from .pot_utils import process_text_for_display

if DevConfig.ENABLE_ICECREAM:
    from .pot_utils import ic
else:
    def ic(*args):
        return args

DOUBLE_CLICK_EVENT = '<Double-1>'
COPY_EVENT = '<Control-c>'
PASTE_EVENT = '<Control-v>'
BUTTON = '<Button-1>'


class DictionaryTabs:
    """
    Manages the "Basic Dictionary" and "Your Dictionary" tabs, including their UI and logic.
    """

    def __init__(self, parent_app, ui_config: UIConfig, dict_config: DictionaryConfig, stats_config: StatisticsConfig, logic, tab_headers_frame, content_container):
        self.parent_app = parent_app
        self.ui_config = ui_config
        self.dict_config = dict_config
        self.stats_config = stats_config
        self.logic = logic
        self.tab_headers_frame = tab_headers_frame
        self.content_container = content_container

        self.basic_dict_header = None
        self.basic_dict_btn_frame = None
        self.basic_dict_tab_content_frame = None
        self.basic_dict_tree = None

        self.user_dict_header = None
        self.user_dict_btn_frame = None
        self.user_dict_tab_content_frame = None
        self.user_dict_tree = None
        self.add_entry_button = None

        self._create_headers()
        self._create_content_frames()

    def _create_tab_button(self, parent, text, command, padx=6, pady=2):
        """Factory method for creating consistent tab buttons."""
        return tk.Button(
            parent,
            text=text,
            command=command,
            padx=padx,
            pady=pady,
            font=self.ui_config.TAB_BUTTON_FONT
        )

    def _create_tab_header(self, parent, title, bg_color, relief):
        """Create a tab header frame with title."""
        header = tk.Frame(parent, bg=bg_color, relief=relief, borderwidth=2)
        header.pack(side=tk.LEFT, padx=self.ui_config.TAB_HEADER_PADX)

        title_label = tk.Label(
            header,
            text=title,
            font=(self.ui_config.FONT_FAMILY, self.ui_config.BASE_FONT_SIZE, self.ui_config.FONT_WEIGHT_BOLD),
            bg=bg_color,
            padx=self.ui_config.TAB_TITLE_PADX,
            pady=self.ui_config.TAB_TITLE_PADY
        )
        title_label.pack(side=tk.LEFT)

        return header, title_label

    def _create_headers(self):
        """Creates the headers and buttons for both dictionary tabs."""
        # --- Basic Dictionary Header ---
        self.basic_dict_header, _ = self._create_tab_header(
            self.tab_headers_frame,
            self.ui_config.BASIC_DICT_TAB_TITLE,
            self.ui_config.INACTIVE_TAB_COLOR,
            tk.FLAT
        )
        self.basic_dict_btn_frame = tk.Frame(self.basic_dict_header, bg=self.ui_config.INACTIVE_TAB_COLOR)
        self.basic_dict_btn_frame.pack(side=tk.LEFT, padx=self.ui_config.TAB_BUTTON_FRAME_PADX)

        # --- User Dictionary Header ---
        self.user_dict_header, _ = self._create_tab_header(
            self.tab_headers_frame,
            self.ui_config.DEIN_DICT_TAB_TITLE,
            self.ui_config.INACTIVE_TAB_COLOR,
            tk.FLAT
        )
        self.user_dict_btn_frame = tk.Frame(self.user_dict_header, bg=self.ui_config.INACTIVE_TAB_COLOR)
        self.user_dict_btn_frame.pack(side=tk.LEFT, padx=self.ui_config.TAB_BUTTON_FRAME_PADX)

        self.add_entry_button = self._create_tab_button(
            self.user_dict_btn_frame,
            "Neuer Eintrag",
            self._on_add_new_entry_click
        )
        self.add_entry_button.pack(side=tk.LEFT, padx=self.ui_config.TAB_BUTTON_PADX)

    def _create_content_frames(self):
        self.basic_dict_tab_content_frame = tk.Frame(self.content_container, bg=self.ui_config.BACKGROUND_COLOR)
        self.user_dict_tab_content_frame = tk.Frame(self.content_container, bg=self.ui_config.BACKGROUND_COLOR)
        
        self._create_basic_dictionary_tab_content(self.basic_dict_tab_content_frame)
        self._create_user_dictionary_tab_content(self.user_dict_tab_content_frame)

    def _create_basic_dictionary_tab_content(self, tab):
        tree_frame = tk.Frame(tab, bg=self.ui_config.BACKGROUND_COLOR)
        tree_frame.pack(pady=self.ui_config.TREE_FRAME_PADY, padx=self.ui_config.TREE_FRAME_PADX, fill="both", expand=True)

        self.basic_dict_tree = ttk.Treeview(tree_frame)
        self.basic_dict_tree.pack(side="left", fill="both", expand=True)

        scrollbar = ttk.Scrollbar(tree_frame, orient="vertical", command=self.basic_dict_tree.yview)
        scrollbar.pack(side="right", fill="y")
        self.basic_dict_tree.configure(yscrollcommand=scrollbar.set)

        self.basic_dict_tree["columns"] = (
            self.dict_config.USER_DICT_GERMAN_COL,
            self.dict_config.PART_OF_SPEECH_DE_COLUMN,
            self.dict_config.USER_DICT_TRANSLATION_COL,
            self.dict_config.PART_OF_SPEECH_TR_COLUMN
        )

        self.basic_dict_tree.column("#0", width=self.ui_config.USER_DICT_TREE_COLUMN_WIDTHS["#0"], stretch=tk.NO)
        self.basic_dict_tree.column(self.dict_config.USER_DICT_GERMAN_COL, anchor=tk.W, width=self.ui_config.USER_DICT_TREE_COLUMN_WIDTHS[self.dict_config.USER_DICT_GERMAN_COL])
        self.basic_dict_tree.column(self.dict_config.PART_OF_SPEECH_DE_COLUMN, anchor=tk.W, width=self.ui_config.USER_DICT_TREE_COLUMN_WIDTHS[self.dict_config.PART_OF_SPEECH_DE_COLUMN])
        self.basic_dict_tree.column(self.dict_config.USER_DICT_TRANSLATION_COL, anchor=tk.W, width=self.ui_config.USER_DICT_TREE_COLUMN_WIDTHS[self.dict_config.USER_DICT_TRANSLATION_COL])
        self.basic_dict_tree.column(self.dict_config.PART_OF_SPEECH_TR_COLUMN, anchor=tk.W, width=self.ui_config.USER_DICT_TREE_COLUMN_WIDTHS[self.dict_config.PART_OF_SPEECH_TR_COLUMN])

        self.basic_dict_tree.heading("#0", text=self.ui_config.USER_DICT_TREE_HEADINGS["#0"], anchor=tk.W)
        self.basic_dict_tree.heading(self.dict_config.USER_DICT_GERMAN_COL, text=self.ui_config.USER_DICT_TREE_HEADINGS[self.dict_config.USER_DICT_GERMAN_COL], anchor=tk.W)
        self.basic_dict_tree.heading(self.dict_config.PART_OF_SPEECH_DE_COLUMN, text=self.ui_config.USER_DICT_TREE_HEADINGS[self.dict_config.PART_OF_SPEECH_DE_COLUMN], anchor=tk.W)
        self.basic_dict_tree.heading(self.dict_config.USER_DICT_TRANSLATION_COL, text=self.ui_config.USER_DICT_TREE_HEADINGS[self.dict_config.USER_DICT_TRANSLATION_COL], anchor=tk.W)
        self.basic_dict_tree.heading(self.dict_config.PART_OF_SPEECH_TR_COLUMN, text=self.ui_config.USER_DICT_TREE_HEADINGS[self.dict_config.PART_OF_SPEECH_TR_COLUMN], anchor=tk.W)

        self.basic_dict_tree.bind(DOUBLE_CLICK_EVENT, self._on_basic_treeview_double_click)


    def _create_user_dictionary_tab_content(self, tab):
        tree_frame = tk.Frame(tab, bg=self.ui_config.BACKGROUND_COLOR)
        tree_frame.pack(pady=self.ui_config.TREE_FRAME_PADY, padx=self.ui_config.TREE_FRAME_PADX, fill="both", expand=True)

        self.user_dict_tree = ttk.Treeview(tree_frame)
        self.user_dict_tree.pack(side="left", fill="both", expand=True)

        scrollbar = ttk.Scrollbar(tree_frame, orient="vertical", command=self.user_dict_tree.yview)
        scrollbar.pack(side="right", fill="y")
        self.user_dict_tree.configure(yscrollcommand=scrollbar.set)

        self.user_dict_tree.bind(DOUBLE_CLICK_EVENT, self._on_treeview_double_click)
        self.user_dict_tree.bind(COPY_EVENT, self._on_treeview_copy)
        self.user_dict_tree.bind(PASTE_EVENT, self._on_treeview_paste)

    def _create_viewer_popup(self, row_data):
        """Creates a Toplevel window for read-only multi-line viewing."""
        viewer = tk.Toplevel(self.parent_app.root)
        viewer.title("View Entry")
        
        # Ensure the window is fully created before setting transient/grab
        viewer.withdraw() # Hide initially to avoid flicker
        viewer.transient(self.parent_app.root)
        
        text_widget = tk.Text(viewer, wrap="word", font=(self.ui_config.FONT_FAMILY, 10), height=15, width=80)
        text_widget.pack(padx=10, pady=10, fill="both", expand=True)

        text_widget.tag_configure("bold", font=(self.ui_config.FONT_FAMILY, 10, "bold"))

        headers = {
            "german": self.ui_config.USER_DICT_TREE_HEADINGS.get("German", "German"),
            "pos_de": self.ui_config.USER_DICT_TREE_HEADINGS.get(self.dict_config.PART_OF_SPEECH_DE_COLUMN, "Wortart (DE)"),
            "translation": self.ui_config.USER_DICT_TREE_HEADINGS.get("Translation", "Translation"),
            "pos_tr": self.ui_config.USER_DICT_TREE_HEADINGS.get(self.dict_config.PART_OF_SPEECH_TR_COLUMN, "Wortart (TR)"),
        }

        content = {
            "german": process_text_for_display(row_data.get(self.dict_config.USER_DICT_GERMAN_COL, "")),
            "pos_de": process_text_for_display(row_data.get(self.dict_config.PART_OF_SPEECH_DE_COLUMN, "")),
            "translation": process_text_for_display(row_data.get(self.dict_config.USER_DICT_TRANSLATION_COL, "")),
            "pos_tr": process_text_for_display(row_data.get(self.dict_config.PART_OF_SPEECH_TR_COLUMN, "")),
        }

        for key, value in content.items():
            if value:
                text_widget.insert(tk.END, f"{headers[key]}: ", "bold")
                text_widget.insert(tk.END, f"{value}\n\n")

        text_widget.config(state=tk.DISABLED)

        ok_btn = tk.Button(viewer, text="OK", command=viewer.destroy, width=10)
        ok_btn.pack(pady=5)

        # Center the popup and show it
        viewer.update_idletasks()
        x = self.parent_app.root.winfo_x() + (self.parent_app.root.winfo_width() // 2) - (viewer.winfo_width() // 2)
        y = self.parent_app.root.winfo_y() + (self.parent_app.root.winfo_height() // 2) - (viewer.winfo_height() // 2)
        viewer.geometry(f"+{x}+{y}")
        
        viewer.deiconify() # Show the window
        try:
            viewer.wait_visibility()
            viewer.grab_set()
            ok_btn.focus_set()
        except tk.TclError:
            pass # Window might have been closed immediately

    def _open_entry_editor(self, row_data=None, item_id=None):
        """Creates a Toplevel window for editing or adding a new dictionary entry."""
        editor = tk.Toplevel(self.parent_app.root)
        editor.title("Neuer Eintrag" if row_data is None else "Eintrag bearbeiten")
        
        # Ensure the window is fully created before setting transient/grab
        editor.withdraw()
        editor.transient(self.parent_app.root)
        
        is_new_entry = row_data is None

        # Define fields
        fields = {
            self.dict_config.USER_DICT_GERMAN_COL: "German",
            self.dict_config.PART_OF_SPEECH_DE_COLUMN: "Wortart (DE)",
            self.dict_config.USER_DICT_TRANSLATION_COL: "Translation",
            self.dict_config.PART_OF_SPEECH_TR_COLUMN: "Wortart (TR)",
        }

        text_widgets = {}
        for field, label_text in fields.items():
            frame = tk.Frame(editor)
            frame.pack(fill="x", padx=10, pady=5)
            label = tk.Label(frame, text=f"{label_text}:", width=15, anchor='w')
            label.pack(side="left")
            
            text_widget = tk.Text(frame, wrap="word", height=2, width=50, font=(self.ui_config.FONT_FAMILY, 10))
            text_widget.pack(side="left", fill="x", expand=True)
            text_widgets[field] = text_widget
            
            if not is_new_entry:
                text_widget.insert(1.0, row_data.get(field, ""))

        btn_frame = tk.Frame(editor)
        btn_frame.pack(pady=10)

        def on_save():
            new_data = {field: widget.get(1.0, tk.END).strip() for field, widget in text_widgets.items()}
            
            if is_new_entry:
                if self.logic.user_dictionary_data:
                    new_data['source'] = self.logic.user_dictionary_data[0].get('source', 'de_ru')
                else:
                    new_data['source'] = 'de_ru'
                self.logic.add_new_user_dictionary_entry(new_data)
            else:
                row_index = self.user_dict_tree.index(item_id)
                self.logic.update_user_dictionary_entry(row_index, new_data)

            self.logic.save_user_dictionary()
            self.load_user_dictionary_data()
            editor.destroy()

        save_btn = tk.Button(btn_frame, text=self.ui_config.SAVE_BUTTON_TEXT, command=on_save)
        save_btn.pack(side="left", padx=5)

        cancel_btn = tk.Button(btn_frame, text=self.ui_config.CANCEL_BUTTON_TEXT, command=editor.destroy)
        cancel_btn.pack(side="left", padx=5)

        # Center the popup and show it
        editor.update_idletasks()
        x = self.parent_app.root.winfo_x() + (self.parent_app.root.winfo_width() // 2) - (editor.winfo_width() // 2)
        y = self.parent_app.root.winfo_y() + (self.parent_app.root.winfo_height() // 2) - (editor.winfo_height() // 2)
        editor.geometry(f"+{x}+{y}")
        
        editor.deiconify()
        try:
            editor.wait_visibility()
            editor.grab_set()
            list(text_widgets.values())[0].focus_set()
        except tk.TclError:
            pass

    def _on_basic_treeview_double_click(self, event):
        """Handle double-click on basic dictionary to show viewer popup."""
        try:
            item_id = self.basic_dict_tree.identify_row(event.y)
            if not item_id:
                return
                
            row_index = self.basic_dict_tree.index(item_id)
            if not self.logic.basic_dictionary_data or row_index >= len(self.logic.basic_dictionary_data):
                self.logic.load_basic_dictionary_data()

            row_data = self.logic.basic_dictionary_data[row_index]
            self._create_viewer_popup(row_data)
        except tk.TclError as e:
            ic(f"Error in basic dictionary double-click: {e}")

    def _on_treeview_double_click(self, event):
        """ Handle double-click event on the user dictionary to open the row editor. """
        try:
            item_id = self.user_dict_tree.identify_row(event.y)
            if not item_id:
                return

            row_index = self.user_dict_tree.index(item_id)
            row_data = self.logic.user_dictionary_data[row_index]
            self._open_entry_editor(row_data=row_data, item_id=item_id)
        except tk.TclError as e:
            ic(f"Error in user dictionary double-click: {e}")

    def _on_treeview_copy(self, event):
        """Placeholder for future implementation of copy functionality."""
        pass

    def _on_treeview_paste(self, event):
        """Placeholder for future implementation of paste functionality."""
        pass

    def show_buttons(self, index):
        ic(f"DictionaryTabs: show_buttons called for index {index}")
        if index == 2:
            self.basic_dict_btn_frame.pack(side=tk.LEFT, padx=self.ui_config.TAB_BUTTON_FRAME_PADX)
        elif index == 3:
            self.user_dict_btn_frame.pack(side=tk.LEFT, padx=self.ui_config.TAB_BUTTON_FRAME_PADX)

    def hide_buttons(self):
        ic("DictionaryTabs: hide_buttons called.")
        self.basic_dict_btn_frame.pack_forget()
        self.user_dict_btn_frame.pack_forget()

    def load_basic_dictionary_data(self):
        """Loads basic dictionary data into the basic_dict_tree."""
        for item in self.basic_dict_tree.get_children():
            self.basic_dict_tree.delete(item)

        self.logic.load_basic_dictionary_data()
        basic_dict_data = self.logic.basic_dictionary_data
        
        for row in basic_dict_data:
            values = (
                str(row.get(self.dict_config.USER_DICT_GERMAN_COL, "")).replace('\n', ' '),
                str(row.get(self.dict_config.PART_OF_SPEECH_DE_COLUMN, "")).replace('\n', ' '),
                str(row.get(self.dict_config.USER_DICT_TRANSLATION_COL, "")).replace('\n', ' '),
                str(row.get(self.dict_config.PART_OF_SPEECH_TR_COLUMN, "")).replace('\n', ' ')
            )
            self.basic_dict_tree.insert("", tk.END, values=values)

    def load_user_dictionary_data(self):
        """
        Dynamically loads user dictionary data into the user_dict_tree.
        """
        for item in self.user_dict_tree.get_children():
            self.user_dict_tree.delete(item)
        self.user_dict_tree["columns"] = []
        
        self.logic.load_user_dictionary_data()
        user_dict_data = self.logic.user_dictionary_data

        if not user_dict_data:
            columns = [
                self.dict_config.USER_DICT_GERMAN_COL,
                self.dict_config.PART_OF_SPEECH_DE_COLUMN,
                self.dict_config.USER_DICT_TRANSLATION_COL,
                self.dict_config.PART_OF_SPEECH_TR_COLUMN
            ]
        else:
            columns = [col for col in user_dict_data[0].keys() if col.lower() != 'source']

        self.user_dict_tree["columns"] = columns

        for col in columns:
            width = self.ui_config.USER_DICT_TREE_COLUMN_WIDTHS.get(col, 150)
            self.user_dict_tree.column(col, anchor=tk.W, width=width)
            heading_text = self.ui_config.USER_DICT_TREE_HEADINGS.get(col, col.replace("_", " ").title())
            self.user_dict_tree.heading(col, text=heading_text, anchor=tk.W)

        self.user_dict_tree.column("#0", width=self.ui_config.USER_DICT_TREE_COLUMN_WIDTHS.get("#0", 40), stretch=tk.NO)
        self.user_dict_tree.heading("#0", text=self.ui_config.USER_DICT_TREE_HEADINGS.get("#0", "Nr."), anchor=tk.W)

        for i, row in enumerate(user_dict_data):
            values = [str(row.get(col, "")).replace('\n', ' ') for col in columns]
            self.user_dict_tree.insert("", tk.END, text=str(i + 1), values=values)

    def _on_add_new_entry_click(self):
        """Handles the 'New Entry' button click by opening an editor for a new entry."""
        self._open_entry_editor()

    def on_tab_activated(self):
        ic("DictionaryTabs: on_tab_activated called.")
        current_tab_index = self.parent_app.current_tab_index
        if current_tab_index == 2:
            self.load_basic_dictionary_data()
        elif current_tab_index == 3:
            self.load_user_dictionary_data()
        self.show_buttons(current_tab_index)

    def on_tab_deactivated(self):
        self.hide_buttons()
        ic("DictionaryTabs: on_tab_deactivated called, buttons hidden.")
