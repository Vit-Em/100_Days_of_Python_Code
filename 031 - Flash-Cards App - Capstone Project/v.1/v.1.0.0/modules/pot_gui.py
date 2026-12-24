# modules/pot_gui.py
"""
Main application GUI - PROPERLY SEPARATED with Performance Tracker
UI ONLY - All logic delegated to appropriate modules:
- Performance Tracker logic → pot_performance_tracker.py
- Stats UI component → pot_utils.py (StatsLineDisplay)
- Configuration → pot_config.py
"""

import os
import tkinter as tk
from .pot_tracing import write_log, ic


from .pot_config import (
    UIConfig, DictionaryConfig, StatisticsConfig
)
from .pot_dictionary_manager import DictionaryManager
from .pot_logic import PotLogic
from .pot_timer_manager import TimerManager
from .pot_performance_tracker import PerformanceTrackerLogic
from .pot_training_statistics import save_achievements_to_disk
from .pot_utils import resource_path, StatsLineDisplay
from .pot_written_tests_tab import WrittenTestsTab
from .pot_oral_tests_tab import OralTestsTab
from .pot_dictionaries_tabs import DictionaryTabs
from .pot_test_session_manager import SessionManager
from .pot_test_logic_strategies import WrittenTestLogic, OralTestLogic, FlashcardTestLogic

# Constants
BUTTON = '<Button-1>'





class ExamPrepApp:
    """
    Main application - UI ONLY.
    All business logic delegated to appropriate modules.
    """

    def __init__(self, root):
        write_log("ExamPrepApp.__init__ called.")
        ic("=== ExamPrepApp initialization started ===")

        self.root = root
        self.ui_config = UIConfig()
        self.dict_config = DictionaryConfig()
        self.stats_config = StatisticsConfig()

        # Initialize logic modules
        self.dictionary_manager = DictionaryManager(self.dict_config)
        self.timer_manager = TimerManager()
        self.logic = PotLogic(self)
        self.tracker_logic = PerformanceTrackerLogic(self.stats_config.ACHIEVEMENTS_FILE)

        # Centralized Session Management
        self.session_managers = self._create_session_managers()

        # UI state
        self.welcome_active = True
        self.is_fullscreen = False
        self.content_container = None
        self.periodic_update_id = None
        self.current_tab_index = -1

        # Setup window and create UI
        self._setup_main_window()
        self._setup_stats_line_displays()
        self._create_tabs()

        self.welcome_frame = self.show_welcome_screen()
        ic("=== ExamPrepApp initialization complete ===")

    def _create_session_managers(self):
        """Creates and holds all session manager instances for the application's lifetime."""
        
        oral_logic = OralTestLogic(self.dict_config, self.logic)
        written_logic = WrittenTestLogic(self.dict_config, self.logic)
        flashcard_logic = FlashcardTestLogic(self.dict_config, self.logic)

        managers = {
            self.stats_config.SESSION_TYPE_TEXT: SessionManager(
                test_logic=written_logic,
                dictionary_manager=self.dictionary_manager,
                stats_config=self.stats_config,
                on_update_callback=lambda: self._update_tab_display(),
                session_type=self.stats_config.SESSION_TYPE_TEXT
            ),
            self.stats_config.SESSION_TYPE_ORAL: SessionManager(
                test_logic=oral_logic,
                dictionary_manager=self.dictionary_manager,
                stats_config=self.stats_config,
                on_update_callback=lambda: self._update_tab_display(),
                session_type=self.stats_config.SESSION_TYPE_ORAL
            ),
            self.stats_config.SESSION_TYPE_FLASHCARD: SessionManager(
                test_logic=flashcard_logic,
                dictionary_manager=self.dictionary_manager,
                stats_config=self.stats_config,
                on_update_callback=lambda: self._update_tab_display(),
                session_type=self.stats_config.SESSION_TYPE_FLASHCARD
            )
        }
        ic("Centralized session managers created.")
        return managers
    
    def _update_tab_display(self):
        """Generic callback to update the active tab's display."""
        if self.current_tab_index in [0, 1]:  # Only for test tabs
            tab_controller = self.tab_map[self.current_tab_index]['controller']
            if tab_controller and hasattr(tab_controller, '_update_display_from_session_manager'):
                tab_controller._update_display_from_session_manager()

    # ========================================================================
    # WINDOW SETUP
    # ========================================================================

    def _setup_main_window(self):
        """Configure main window properties and key bindings."""
        write_log("_setup_main_window called.")
        ic("Setting up main window")

        self.root.title("Point of Tests - v.1.0.0")
        self.root.geometry(self.ui_config.WINDOW_GEOMETRY)
        self.root.config(bg=self.ui_config.BACKGROUND_COLOR)
        self.root.protocol("WM_DELETE_WINDOW", self._on_closing)
        self.root.resizable(True, True)

        # Configure root grid
        self.root.grid_rowconfigure(1, weight=1)
        self.root.grid_columnconfigure(0, weight=1)

        # Bind fullscreen toggle keys
        self.root.bind("<F11>", self._toggle_fullscreen)
        self.root.bind("<Escape>", self._exit_fullscreen)
        self.root.bind("<F1>", self._open_help)
        write_log("F11 and Escape bindings established.")
        ic("Fullscreen bindings configured")

        self._set_window_icon()

    def _set_window_icon(self):
        """Load and set the window icon."""
        try:
            icon_path = resource_path(
                os.path.join(
                    self.dict_config.ICONS_DIR,
                    self.dict_config.PROGRAM_ICON
                )
            )
            self.root.iconphoto(False, tk.PhotoImage(file=icon_path))
            ic(f"Icon loaded successfully from: {icon_path}")
        except (tk.TclError, FileNotFoundError) as e:
            write_log(f"Warning: Could not load program icon: {e}")
            ic(f"Icon loading failed: {e}")

    def _open_help(self, event=None):
        """Open the HTML help (German, Russian, English) in the default browser."""
        import webbrowser
        path = os.path.join(DictionaryConfig.HELP_DIR, DictionaryConfig.HELP_FILE)
        webbrowser.open("file://" + os.path.abspath(path))

    def _toggle_fullscreen(self, event=None):
        """Toggle fullscreen mode on/off."""
        write_log(f"_toggle_fullscreen called. Current: {self.is_fullscreen}")
        self.is_fullscreen = not self.is_fullscreen
        self.root.attributes("-fullscreen", self.is_fullscreen)
        write_log(f"Fullscreen toggled to: {self.is_fullscreen}")
        ic(f"Fullscreen mode: {self.is_fullscreen}")
        return "break"

    def _exit_fullscreen(self, event=None):
        """Exit fullscreen mode when Escape is pressed."""
        write_log(f"_exit_fullscreen called. Current: {self.is_fullscreen}")
        if self.is_fullscreen:
            self.is_fullscreen = False
            self.root.attributes("-fullscreen", False)
            write_log("Fullscreen exited.")
            ic("Fullscreen exited")
        return "break"

    def _on_closing(self):
        """Handle application closing with proper stats persistence."""
        write_log("Application closing.")
        ic("=== Application closing sequence started ===")
        try:
            # Save current session before closing
            if self.current_tab_index != -1:
                tab_info = self.tab_map[self.current_tab_index]
                ic(f"Closing with active tab index: {self.current_tab_index}, is_test_tab: {tab_info['is_test_tab']}")
                if tab_info['is_test_tab']:
                    tab_obj = tab_info['controller']
                    if tab_obj and hasattr(tab_obj, 'on_tab_deactivated'):
                        ic("Calling on_tab_deactivated before close")
                        tab_obj.on_tab_deactivated()

            # Save all achievements to disk
            ic("Saving achievements to disk on close")
            save_achievements_to_disk()
            write_log("Achievements saved on close.")
            ic("Achievements saved successfully")
        except Exception as e:
            write_log(f"Error saving statistics on close: {e}")
            ic(f"ERROR on close: {e}")

        ic("=== Destroying root window ===")
        self.root.destroy()

    # ========================================================================
    # STATISTICS DISPLAY SETUP (UI ONLY)
    # ========================================================================

    def _setup_stats_line_displays(self):
        """Create the stats display UI component."""
        ic("Setting up stats line display container")
        self.main_stats_container = tk.Frame(
            self.root,
            bg=self.ui_config.BACKGROUND_COLOR,
            height=self.ui_config.STATS_BAR_HEIGHT
        )
        self.main_stats_container.pack_propagate(False)
        self.main_stats_container.grid(
            row=0, column=0,
            sticky="ew",
            padx=self.ui_config.STATS_FRAME_PADX,
            pady=self.ui_config.STATS_FRAME_PADY
        )

        # Create StatsLineDisplay UI component (from pot_utils)
        # Pass tracker_logic for formatting operations
        self.stats_line = StatsLineDisplay(
            self.main_stats_container,
            self.ui_config,
            self.tracker_logic
        )
        self.stats_line.frame.grid(row=0, column=0, sticky="nsew")
        ic("Stats line display setup complete")

    def update_current_stats_display(self, count=0, correct=0, incorrect=0, session_duration=0.0):
        """
        Updates the Performance Tracker with current session data.
        Validates data through logic layer, then updates UI.
        """
        ic(f"update_current_stats_display: count={count}, correct={correct}, incorrect={incorrect}, duration={session_duration:.1f}s")

        # Validate through logic layer
        validated = self.tracker_logic.validate_current_stats(count, correct, incorrect, session_duration)

        # Update UI with validated data
        self.stats_line.update_current_stats(
            validated['count'],
            validated['correct'],
            validated['incorrect'],
            validated['duration']
        )

    def _update_last_session_stats(self, session_type: str):
        """
        Fetches and updates last session statistics.
        Uses logic layer to retrieve data, UI layer to display.
        """
        ic(f"_update_last_session_stats called for session_type: {session_type}")

        # Get data from logic layer
        stats = self.tracker_logic.get_last_session_stats(session_type)
        ic(f"Retrieved last session stats: {stats}")

        # Update UI with retrieved data
        self.stats_line.update_last_stats(stats)

    # ========================================================================
    # TAB CREATION AND MANAGEMENT
    # ========================================================================

    def _create_tabs(self):
        """Create tabs using a data-driven approach and inject session managers."""
        ic("=== Creating tabs ===")
        self.tabs_container = tk.Frame(
            self.root,
            bg=self.ui_config.BACKGROUND_COLOR
        )
        self.tabs_container.grid(row=1, column=0, sticky="nsew")

        # Tab headers frame
        self.tab_headers_frame = tk.Frame(
            self.tabs_container,
            bg=self.ui_config.BACKGROUND_COLOR,
            height=self.ui_config.TAB_HEADER_HEIGHT
        )
        self.tab_headers_frame.pack(fill="x", pady=self.ui_config.TAB_HEADER_PADY)
        help_link = tk.Label(
            self.tab_headers_frame, text="Hilfe / Справка (F1)", font=self.ui_config.TAB_TITLE_FONT + ("underline",),
            fg=self.ui_config.HELP_LINK_COLOR, bg=self.ui_config.BACKGROUND_COLOR, cursor="hand2"
        )
        help_link.pack(side="right", padx=self.ui_config.TAB_TITLE_PADX)
        help_link.bind("<Button-1>", self._open_help)
        help_link.bind("<Enter>", lambda e: help_link.config(fg=self.ui_config.HELP_HOVER_COLOR))
        help_link.bind("<Leave>", lambda e: help_link.config(fg=self.ui_config.HELP_LINK_COLOR))

        # Content container
        self.content_container = tk.Frame(
            self.tabs_container,
            bg=self.ui_config.BACKGROUND_COLOR,
            relief=self.ui_config.RELIEF_SUNKEN,
            borderwidth=self.ui_config.CONTENT_CONTAINER_BORDERWIDTH
        )
        self.content_container.pack(fill="both", expand=True)

        # Instantiate tab controllers, injecting the appropriate session manager
        ic("Creating WrittenTestsTab")
        written_tests_tab = WrittenTestsTab(
            master=self,
            ui_config=self.ui_config,
            dict_config=self.dict_config,
            session_manager=self.session_managers[self.stats_config.SESSION_TYPE_TEXT],
            tab_headers_frame=self.tab_headers_frame,
            content_container=self.content_container,
            tab_title=self.ui_config.TESTS_TAB_TEXT_TITLE,
        )

        ic("Creating OralTestsTab")
        oral_tests_tab = OralTestsTab(
            master=self,
            ui_config=self.ui_config,
            dict_config=self.dict_config,
            session_managers=self.session_managers, # Pass the whole dict
            tab_headers_frame=self.tab_headers_frame,
            content_container=self.content_container,
            tab_title=self.ui_config.TESTS_TAB_ORAL_TITLE,
        )

        ic("Creating DictionaryTabs")
        dictionary_tabs = DictionaryTabs(
            self, self.ui_config, self.dict_config, self.stats_config,
            self.logic, self.tab_headers_frame, self.content_container
        )

        # Data-driven tab configuration
        self.tab_map = [
            {
                'controller': written_tests_tab,
                'header': written_tests_tab.header_frame,
                'content': written_tests_tab.tab_content_frame,
                'is_test_tab': True
            },
            {
                'controller': oral_tests_tab,
                'header': oral_tests_tab.header_frame,
                'content': oral_tests_tab.tab_content_frame,
                'is_test_tab': True
            },
            {
                'controller': dictionary_tabs,
                'header': dictionary_tabs.basic_dict_header,
                'content': dictionary_tabs.basic_dict_tab_content_frame,
                'is_test_tab': False
            },
            {
                'controller': dictionary_tabs,
                'header': dictionary_tabs.user_dict_header,
                'content': dictionary_tabs.user_dict_tab_content_frame,
                'is_test_tab': False
            }
        ]

        self.tabs = [t['content'] for t in self.tab_map]
        self.tab_headers = [t['header'] for t in self.tab_map]

        self._bind_tab_click_handlers()

        # Initially hide all buttons
        unique_controllers = {t['controller'] for t in self.tab_map}
        for controller in unique_controllers:
            if hasattr(controller, 'hide_buttons'):
                controller.hide_buttons()

        ic(f"Created {len(self.tab_map)} tabs successfully")

    def _bind_tab_click_handlers(self):
        """Binds click handlers to tab headers for tab switching."""
        ic("Binding tab click handlers")
        for idx, header in enumerate(self.tab_headers):
            title_label = header.winfo_children()[0]
            title_label.bind(
                BUTTON,
                lambda e, tab_idx=idx: self._switch_to_tab(tab_idx)
            )
            header.bind(
                BUTTON,
                lambda e, tab_idx=idx: self._switch_to_tab(tab_idx)
            )

    def _switch_to_tab(self, index):
        """Switch to the specified tab with proper stats persistence."""
        if self.current_tab_index == index:
            ic(f"Already on tab {index}, no switch needed")
            return

        ic(f"=== Tab Switch: {self.current_tab_index} -> {index} ===")

        self._cancel_periodic_update()
        self._hide_welcome_screen_if_active()

        # Deactivate previous tab and save stats
        if self.current_tab_index != -1:
            prev_tab_info = self.tab_map[self.current_tab_index]
            prev_tab_controller = prev_tab_info['controller']

            ic(f"Deactivating previous tab {self.current_tab_index}")
            if prev_tab_controller and hasattr(prev_tab_controller, 'on_tab_deactivated'):
                prev_tab_controller.on_tab_deactivated()

            # Save achievements when leaving a test tab
            if prev_tab_info['is_test_tab']:
                ic("Previous tab was a test tab - saving achievements to disk")
                save_achievements_to_disk()

        # Reset stats UI
        self.stats_line.reset()

        self._update_tab_visibility(index)
        self._activate_new_tab(index)

        ic(f"=== Tab switch to {index} complete ===")

    def _update_tab_visibility(self, new_index):
        """Shows the new tab content and hides others."""
        ic(f"Updating tab visibility to index {new_index}")
        for i, tab_info in enumerate(self.tab_map):
            content_frame = tab_info['content']
            if i == new_index:
                content_frame.pack(fill="both", expand=True)
            else:
                content_frame.pack_forget()
            self._update_tab_header_style(i, i == new_index)

        self.current_tab_index = new_index
        ic(f"Current tab index set to: {new_index}")

    def _activate_new_tab(self, index):
        """Activates the new tab with proper Performance Tracker management."""
        tab_info = self.tab_map[index]
        current_tab_obj = tab_info['controller']
        is_test_tab = tab_info['is_test_tab']

        ic(f"Activating tab {index}: is_test_tab={is_test_tab}")

        if is_test_tab:
            # Show stats bar for test tabs
            self.main_stats_container.grid()
            ic("Stats bar visible (test tab)")
            self._activate_test_tab(current_tab_obj)
        else:
            # Hide stats bar for dictionary tabs
            self.main_stats_container.grid_remove()
            ic("Stats bar hidden (dictionary tab)")
            if hasattr(current_tab_obj, 'on_tab_activated'):
                current_tab_obj.on_tab_activated()

    def _activate_test_tab(self, tab_obj):
        """Activates a test tab with proper stats initialization."""
        ic("_activate_test_tab called")

        if tab_obj and hasattr(tab_obj, 'on_tab_activated'):
            ic("Calling tab_obj.on_tab_activated()")
            tab_obj.on_tab_activated()

        # Load last session stats (constant "Score")
        session_type = self._get_session_type_for_tab(tab_obj)
        if session_type:
            ic(f"Loading last session stats for session_type: {session_type}")
            self._update_last_session_stats(session_type)
        else:
            ic("WARNING: No session_type found for tab")

        # Start periodic updates for current session (live "Leave Informer")
        ic("Scheduling periodic updates for live stats")
        self._schedule_periodic_update(tab_obj)

    def _get_session_type_for_tab(self, tab_obj):
        """Determines the session type for a given tab."""
        session_type = getattr(tab_obj, 'session_type', None)
        ic(f"Session type for tab: {session_type}")
        return session_type

    def _get_tab_object_by_index(self, index):
        """Helper to get tab controller instance by index."""
        if 0 <= index < len(self.tab_map):
            return self.tab_map[index]['controller']
        return None

    def _cancel_periodic_update(self):
        """Cancels any previously scheduled periodic updates."""
        if self.periodic_update_id:
            self.root.after_cancel(self.periodic_update_id)
            self.periodic_update_id = None
            ic("Periodic update cancelled")

    def _hide_welcome_screen_if_active(self):
        """Hides the welcome screen if currently active."""
        if self.welcome_frame:
            self.hide_welcome_screen(self.welcome_frame)
            self.welcome_frame = None
            ic("Welcome screen hidden")

    def _update_tab_header_style(self, tab_index, is_active):
        """Updates tab header background color based on active state."""
        bg_color = (
            self.ui_config.ACTIVE_TAB_COLOR
            if is_active
            else self.ui_config.INACTIVE_TAB_COLOR
        )
        self.tab_headers[tab_index].config(bg=bg_color)
        for child in self.tab_headers[tab_index].winfo_children():
            child.config(bg=bg_color)

    def _schedule_periodic_update(self, active_tab_instance):
        """
        Schedules periodic update of session duration and live stats.
        Gets data from tab, delegates to update_current_stats_display.
        """
        if hasattr(active_tab_instance, '_get_session_stats_dict'):
            stats = active_tab_instance._get_session_stats_dict()

            count = stats.get('count', 0)
            correct = stats.get('correct', 0)
            incorrect = stats.get('incorrect', 0)
            duration = stats.get('session_duration', 0.0)

            # Log every 10th update to avoid spam
            if not hasattr(self, '_update_counter'):
                self._update_counter = 0
            self._update_counter += 1

            if self._update_counter % 10 == 0:
                ic(f"Periodic update #{self._update_counter}: count={count}, correct={correct}, incorrect={incorrect}, duration={duration:.1f}s")

            self.update_current_stats_display(count, correct, incorrect, duration)
        else:
            ic("WARNING: active_tab_instance has no _get_session_stats_dict method")

        self.periodic_update_id = self.root.after(
            self.ui_config.STATS_TRACKER_UPDATE_INTERVAL,
            self._schedule_periodic_update,
            active_tab_instance
        )

    # ========================================================================
    # WELCOME SCREEN
    # ========================================================================

    def show_welcome_screen(self):
        """Display welcome instructions."""
        ic("Showing welcome screen")
        welcome_frame = tk.Frame(
            self.content_container,
            bg=self.ui_config.BACKGROUND_COLOR
        )
        welcome_frame.pack(fill="both", expand=True)

        title_label = tk.Label(
            welcome_frame,
            text=self.ui_config.WELCOME_TITLE,
            font=self.ui_config.WELCOME_TITLE_FONT,
            bg=self.ui_config.BACKGROUND_COLOR,
            fg=self.ui_config.WELCOME_TITLE_FG_COLOR
        )
        title_label.pack(pady=self.ui_config.WELCOME_TITLE_PADY)

        message_label = tk.Label(
            welcome_frame,
            text=self.ui_config.WELCOME_MESSAGE_MAIN,
            font=self.ui_config.WELCOME_MESSAGE_FONT,
            bg=self.ui_config.BACKGROUND_COLOR,
            justify=tk.LEFT
        )
        message_label.pack(
            pady=self.ui_config.WELCOME_MESSAGE_PADY,
            padx=self.ui_config.WELCOME_MESSAGE_PADX,
            anchor=tk.W
        )

        closing_label = tk.Label(
            welcome_frame,
            text=self.ui_config.WELCOME_MESSAGE_CLOSING,
            font=self.ui_config.WELCOME_TITLE_FONT,
            bg=self.ui_config.BACKGROUND_COLOR,
            fg=self.ui_config.WELCOME_TITLE_FG_COLOR
        )
        closing_label.pack(
            pady=(self.ui_config.WELCOME_MESSAGE_PADY, self.ui_config.WELCOME_TITLE_PADY),
            padx=self.ui_config.WELCOME_MESSAGE_PADX,
        )

        self.welcome_active = True
        return welcome_frame

    def hide_welcome_screen(self, welcome_frame):
        """Hide the welcome screen."""
        if welcome_frame and self.welcome_active:
            try:
                welcome_frame.pack_forget()
                self.welcome_active = False
            except tk.TclError as e:
                write_log(
                    f"Info: Attempted to hide a welcome screen "
                    f"that was already destroyed: {e}"
                )

    # ========================================================================
    # MAIN LOOP
    # ========================================================================

    def run(self):
        """Starts the Tkinter main loop."""
        write_log("Starting main loop.")
        ic("=== Starting Tkinter main loop ===")
        self.root.deiconify()  # Make the window visible after all setup is complete
        self.root.mainloop()