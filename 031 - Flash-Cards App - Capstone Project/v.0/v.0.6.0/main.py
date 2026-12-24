# main.py
import os
import json
import importlib
from datetime import datetime

# Logging Redirection BEFORE Kivy imports
LOG_DIR = os.path.join(os.path.dirname(os.path.abspath(__file__)), "_logs")
os.makedirs(LOG_DIR, exist_ok=True)

from kivy.config import Config
Config.set("kivy", "log_dir", LOG_DIR)
Config.set("kivy", "log_name", "flashcards_%y-%m-%d_%_.log")
Config.set("kivy", "log_level", "debug")

from kivy.logger import Logger
from kivy.core.window import Window
from kivy.clock import Clock
from kivy.utils import platform
from kivy.properties import (
    DictProperty,
    BooleanProperty,
    StringProperty,
    ColorProperty,
    NumericProperty,
)
from kivy.lang import Builder

# Base KivyMD imports
from kivymd.app import MDApp

# Import local modules
from modules.flashcard_config import FlashCardConfig  # noqa: E402
from modules.flashcard_mobile_gui import MainScreen, FlashCard  # noqa: E402
from modules.flashcard_logic import FlashcardLogic  # noqa: E402
from modules.flashcard_dictionary_data_handler import DictionaryDataHandler  # noqa: E402
from side_programs.icecream_logger import debug_log  # noqa: E402


class FlashCardsApp(MDApp):
    tr = DictProperty({}, rebind=True)
    is_loading = BooleanProperty(False)
    main_color = ColorProperty(FlashCardConfig.MAIN_COLOR)
    current_language = StringProperty(FlashCardConfig.DEFAULT_LANGUAGE)
    scale = NumericProperty(1.0)
    lang_trigger = NumericProperty(0)
    drawer_mode = StringProperty("settings")
    current_time = StringProperty("")
    session_time_str = StringProperty("00:00:00")
    assets_dir = StringProperty(FlashCardConfig.ASSETS_DIR)
    flip_rate = NumericProperty(FlashCardConfig.DEFAULT_FLIP_RATE)

    # Reactive Stats Properties
    viewed_count = NumericProperty(0)
    known_count = NumericProperty(0)
    unknown_count = NumericProperty(0)
    mean_reaction_time = NumericProperty(0.0)
    stats_line = StringProperty("")

    # @debug_log
    def on_tr(self, instance, value):
        print(f"[Logic] TR property changed! Keys: {list(value.keys())[:3]}")

    def __init__(self, **kwargs):
        super().__init__(**kwargs)
        self.title = FlashCardConfig.APP_TITLE
        self.session_start_time = datetime.now()
        self.active_dictionaries = FlashCardConfig.DEFAULT_ACTIVE_DICTS.copy()
        self.auto_flip_enabled = FlashCardConfig.DEFAULT_AUTO_FLIP
        self.weighted_random = FlashCardConfig.DEFAULT_WEIGHTED_RANDOM
        self.current_card_widget = None
        self.logic = FlashcardLogic()
        self.data_handler = DictionaryDataHandler(
            self.logic,
            self.on_packet_loaded,
            status_callback=self._update_loading_status,
        )
        Window.bind(on_resize=self.recalculate_scale)
        self.recalculate_scale()
        # Bind stats to update stats_line
        self.bind(viewed_count=self._update_stats_line)
        self.bind(known_count=self._update_stats_line)
        self.bind(unknown_count=self._update_stats_line)
        self.bind(mean_reaction_time=self._update_stats_line)
        self.bind(tr=self._update_stats_line)

    def _update_stats_line(self, *args):
        """Reconstructs the stats line whenever numbers or language changes."""
        v = self.tr.get("stat_viewed", "Viewed")
        k = self.tr.get("stat_known", "Known")
        u = self.tr.get("stat_unknown", "Unknown")
        mrt = self.tr.get("stat_mrt", "MRT")
        self.stats_line = (
            f"{v}: {self.viewed_count} | {k}: {self.known_count} | "
            f"{u}: {self.unknown_count} | {mrt}: {self.mean_reaction_time:.2f}s"
        )

    def _update_loading_status(self, is_loading):
        """Callback to sync DataHandler status with App UI."""
        self.is_loading = is_loading

    @debug_log
    def recalculate_scale(self, *args):
        """
        Calculates UI scale based on reference width (360px).
        Ensures consistency across different mobile screen resolutions.
        """
        self.scale = max(1.0, Window.width / 360.0)

    # @debug_log
    def update_clock(self, dt):
        """Updates the real-time clock and session time."""
        now = datetime.now()
        self.current_time = now.strftime("%d.%m.%y %H:%M:%S")

        # Session Duration
        duration = now - self.session_start_time
        total_seconds = int(duration.total_seconds())
        hours, remainder = divmod(total_seconds, 3600)
        minutes, seconds = divmod(remainder, 60)
        self.session_time_str = f"{hours:02d}:{minutes:02d}:{seconds:02d}"

        # Ensure footer is updated
        if hasattr(self.root, "ids") and "info_label" in self.root.ids:
             self.root.ids.info_label.text = (
                f"{self.current_time} | {self.session_time_str} | {self.stats_line}"
            )

    @debug_log
    def build(self):
        self.theme_cls.primary_palette = "Teal"
        self.load_settings()

        if platform in ["win", "linux", "macosx"]:
            Window.size = (FlashCardConfig.WINDOW_WIDTH, FlashCardConfig.WINDOW_HEIGHT)

        Builder.load_string(FlashCardConfig.KV_DESIGN_STRING)
        return MainScreen()

    @debug_log
    def on_start(self):
        """Handle Android permissions and initialize UI/Data."""
        self._request_android_permissions()

        # Initialize Clock
        Clock.schedule_interval(self.update_clock, 1)

        self._sync_ui_with_settings()

        # Initialize data fetching
        self.data_handler.set_active_dictionaries(self.active_dictionaries)
        self.data_handler.start_drip_feed()

    @debug_log
    def _request_android_permissions(self):
        """Request necessary Android permissions."""
        if platform == "android":
            try:
                # Dynamic import via string to hide from IDE static analysis
                mod_name = "android.permissions"
                android_perms = importlib.import_module(mod_name)
                request_permissions = android_perms.request_permissions
                permission = android_perms.Permission

                request_permissions(
                    [permission.WRITE_EXTERNAL_STORAGE, permission.READ_EXTERNAL_STORAGE]
                )
            except Exception as e:
                print(f"[Android] Permissions error: {e}")

    @debug_log
    def _sync_ui_with_settings(self):
        """Sync UI elements with current settings."""
        if hasattr(self.root, "ids"):
            ids = self.root.ids
            if "drawer_manager" in ids:
                ids.drawer_manager.current = self.drawer_mode

            # Sync UI switches with loaded settings
            if "dark_mode_switch" in ids:
                ids.dark_mode_switch.active = self.theme_cls.theme_style == "Dark"
            if "weighted_switch" in ids:
                ids.weighted_switch.active = self.weighted_random
            if "auto_flip_switch" in ids:
                ids.auto_flip_switch.active = self.auto_flip_enabled
            if "cache_switch" in ids:
                ids.cache_switch.active = self.data_handler.use_cache
            if "flip_rate_input" in ids:
                ids.flip_rate_input.text = str(self.flip_rate)

            # Update Flags
            self._update_flag_ui()

    @debug_log
    def load_settings(self):
        """Loads settings with deep-merge for locales to ensure stability."""
        for d in [FlashCardConfig.CACHE_DIR, FlashCardConfig.SCREENSHOT_DIR]:
            if d:
                os.makedirs(d, exist_ok=True)

        target_path = FlashCardConfig.USER_SETTINGS_FILE
        source_path = FlashCardConfig.DEFAULT_SETTINGS_FILE

        try:
            # 1. Always load defaults first as baseline
            settings = {}
            if os.path.exists(source_path):
                with open(source_path, "r", encoding="utf-8") as f:
                    settings = json.load(f)
            
            # 2. Merge with user settings if they exist
            if os.path.exists(target_path) and target_path != source_path:
                with open(target_path, "r", encoding="utf-8") as f:
                    user_data = json.load(f)
                    locales_backup = settings.get("locales", {})
                    settings.update(user_data)
                    if "locales" not in settings or not settings["locales"]:
                        settings["locales"] = locales_backup

            self._settings_cache = settings
            
            # 3. Apply settings
            self.active_dictionaries = settings.get("active_dictionaries", self.active_dictionaries)
            self.flip_rate = settings.get("flip_rate", self.flip_rate)
            self.auto_flip_enabled = settings.get("auto_flip", self.auto_flip_enabled)
            self.weighted_random = settings.get("weighted_random", self.weighted_random)
            self.theme_cls.theme_style = settings.get("theme", FlashCardConfig.THEME_STYLE_DEFAULT)
            self.current_language = settings.get("language", self.current_language)
            self.data_handler.use_cache = settings.get("cache_enabled", False)
            
            self.logic.use_weighted_random = self.weighted_random
            self.logic.set_active_sources(self.active_dictionaries)
            
            # 4. Localization
            # Delegate to the robust loading method
            self.load_localization()
            print(f"[Config] Loaded language: {self.current_language} (Strings: {len(self.tr)})")
            
        except Exception as e:
            print(f"Critical error loading settings: {e}")

    @debug_log
    def save_settings(self):
        settings = getattr(self, "_settings_cache", {})
        settings.update({
            "active_dictionaries": self.active_dictionaries,
            "flip_rate": int(self.flip_rate),
            "auto_flip": self.auto_flip_enabled,
            "weighted_random": self.weighted_random,
            "theme": self.theme_cls.theme_style,
            "language": self.current_language,
            "cache_enabled": self.data_handler.use_cache
        })
        try:
            with open(FlashCardConfig.USER_SETTINGS_FILE, "w") as f:
                json.dump(settings, f, indent=2)
        except Exception as e:
            print(f"Error saving settings: {e}")

    @debug_log
    def load_localization(self):
        if hasattr(self, "_settings_cache"):
            locales = self._settings_cache.get("locales", {})
            # Assigning a new dictionary object forces Kivy to update bindings
            self.tr = dict(locales.get(self.current_language, {}))

    @debug_log
    def on_packet_loaded(self, source_name=None):
        if not self.current_card_widget:
            self.show_next_card()

    @debug_log
    def show_next_card(self):
        card_data = self.logic.get_weighted_card()
        if not card_data:
            return

        self.current_card_widget = FlashCard(
            word_text=card_data["word"], def_text=card_data["def"]
        )
        self.current_card_widget.bind(on_swipe_completed=self.handle_swipe_complete)

        if hasattr(self.root, "ids") and "card_container" in self.root.ids:
            self.root.ids.card_container.add_widget(self.current_card_widget)

    @debug_log
    def handle_swipe_complete(self, instance, is_known):
        if is_known is not None:
            self.logic.update_weight(self.logic.current_card, is_known)
            
            # Update Reactive Stats
            self.viewed_count = self.logic.total_viewed
            self.known_count = self.logic.known_count
            self.unknown_count = self.logic.unknown_count
            self.mean_reaction_time = self.logic.mean_reaction_time

        if hasattr(self.root, "ids") and "card_container" in self.root.ids:
            self.root.ids.card_container.remove_widget(instance)

        self.current_card_widget = None
        Clock.schedule_once(lambda dt: self.show_next_card(), 0.1)

    def _update_footer_stats(self):
        # Deprecated: Logic moved to update_clock and reactive binding
        pass

    @debug_log
    def _update_flag_ui(self):
        if hasattr(self.root, "ids"):
            ids = self.root.ids
            flag_map = {"German": "flag_de", "British": "flag_en", "American": "flag_us"}
            for dict_name, widget_id in flag_map.items():
                if widget_id in ids:
                    ids[widget_id].active = dict_name in self.active_dictionaries

    @debug_log
    def toggle_theme(self, is_dark):
        self.theme_cls.theme_style = "Dark" if is_dark else "Light"
        self.main_color = FlashCardConfig.MAIN_COLOR_DARK if is_dark else FlashCardConfig.MAIN_COLOR_LIGHT
        self.save_settings()

    @debug_log
    def toggle_weighted(self, is_active):
        self.weighted_random = self.logic.use_weighted_random = is_active
        self.save_settings()

    @debug_log
    def toggle_auto_flip(self, is_active):
        self.auto_flip_enabled = is_active
        self.save_settings()

    @debug_log
    def toggle_cache(self, is_active):
        self.data_handler.use_cache = is_active
        self.save_settings()

    @debug_log
    def toggle_dictionary(self, name):
        if name in self.active_dictionaries:
            self.active_dictionaries.remove(name)
        else:
            self.active_dictionaries.append(name)
        self.logic.set_active_sources(self.active_dictionaries)
        self.data_handler.set_active_dictionaries(self.active_dictionaries)
        self._update_flag_ui()
        self.save_settings()

    @debug_log
    def set_language(self, lang_code):
        self.current_language = lang_code
        self.load_localization()
        self._update_stats_line()
        self.save_settings()

    @debug_log
    def open_settings(self):
        if hasattr(self.root, "ids"):
            ids = self.root.ids
            if "nav_drawer" in ids:
                if "drawer_manager" in ids:
                    ids.drawer_manager.current = "settings"
                ids.nav_drawer.set_state("open")

    @debug_log
    def handle_drawer_ok(self):
        if hasattr(self.root, "ids"):
            ids = self.root.ids
            if "drawer_manager" in ids and ids.drawer_manager.current == "help":
                ids.drawer_manager.current = "settings"
            elif "nav_drawer" in ids:
                ids.nav_drawer.set_state("close")

    @debug_log
    def show_help_modal(self):
        if hasattr(self.root, "ids") and "drawer_manager" in self.root.ids:
            ids = self.root.ids
            ids.drawer_manager.current = "help"

    @debug_log
    def take_screenshot(self):
        os.makedirs(FlashCardConfig.SCREENSHOT_DIR, exist_ok=True)
        fn = f"screenshot_{datetime.now().strftime('%Y%m%d_%H%M%S')}.png"
        Window.screenshot(os.path.join(FlashCardConfig.SCREENSHOT_DIR, fn))


if __name__ == "__main__":
    FlashCardsApp().run()