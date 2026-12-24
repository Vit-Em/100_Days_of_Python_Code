# ./v.0.6.0/modules/flashcard_config.py
import os
from kivy.utils import platform
import importlib

# Path Resolution
# modules/flashcard_config.py is inside 'modules/'
BASE_DIR = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))

# Default Data Directory
DATA_DIR = BASE_DIR
CACHE_DIR = os.path.join(BASE_DIR, "tempt")
SCREENSHOT_DIR = os.path.join(BASE_DIR, "screenshots")

if platform == "android":
    try:
        # Dynamic import to satisfy IDEs/Static Analysis
        storage = importlib.import_module("android.storage")
        jnius = importlib.import_module("jnius")
        autoclass = jnius.autoclass
        
        DATA_DIR = storage.app_storage_path()
        
        # System Cache
        PythonActivity = autoclass('org.kivy.android.PythonActivity')
        Context = PythonActivity.mActivity
        CACHE_DIR = os.path.join(Context.getCacheDir().getAbsolutePath(), "tempt")
        
        # System DCIM
        Environment = autoclass('android.os.Environment')
        SYSTEM_DCIM_DIR = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DCIM).getAbsolutePath()
        SCREENSHOT_DIR = os.path.join(SYSTEM_DCIM_DIR, "Screenshots")
    except Exception as e:
        print(f"[Config] Android import fallback: {e}")

def dictionary_dir(root, version):
    """Dictionaries live outside the code: the full set (<FLASHCARDS_DATA or 031/dictionaries_and_tools/dictionaries>,
    private) if it is there, otherwise the public demo set (<FLASHCARDS_DEMO or 031/demo_dictionaries>); <set>/v.0/<version>/data."""
    sets = (os.environ.get("FLASHCARDS_DATA"), os.path.join(root, "dictionaries_and_tools", "dictionaries"),
            os.environ.get("FLASHCARDS_DEMO"), os.path.join(root, "demo_dictionaries"))
    dirs = [os.path.abspath(os.path.join(s, "v.0", version, "data")) for s in sets if s]
    return next((d for d in dirs if os.path.isfile(os.path.join(d, "De_Ru.csv"))), dirs[-1])


class FlashCardConfig:
    APP_TITLE = "Flash Cards v0.6.0"
    WINDOW_WIDTH = 360
    WINDOW_HEIGHT = 640
    
    # Paths
    ASSETS_DIR = os.path.join(BASE_DIR, "assets")
    USER_SETTINGS_FILE = os.path.join(DATA_DIR, "user_settings.json")
    DEFAULT_SETTINGS_FILE = os.path.join(ASSETS_DIR, "user_settings.json")
    CACHE_DIR = CACHE_DIR
    SCREENSHOT_DIR = SCREENSHOT_DIR
    LOG_DIR = os.path.join(DATA_DIR, "_logs") if platform != "android" else None

    # Logic Constants
    REACTION_TIME_THRESHOLD_SEC = 30.0
    WEIGHT_MIN = 0.1
    WEIGHT_MAX = 5.0
    WEIGHT_DECREASE_FACTOR = 0.8
    WEIGHT_INCREASE_FACTOR = 1.5

    # Colors
    MAIN_COLOR_LIGHT = [176 / 255, 223 / 255, 203 / 255, 1]
    MAIN_COLOR_DARK = [143 / 255, 188 / 255, 168 / 255, 1]
    MAIN_COLOR = MAIN_COLOR_LIGHT
    THEME_STYLE_DEFAULT = "Light"

    DEFAULT_ACTIVE_DICTS = ["German"]
    DEFAULT_FLIP_RATE = 5
    DEFAULT_WEIGHTED_RANDOM = True
    DEFAULT_AUTO_FLIP = False
    DEFAULT_CACHE_ENABLED = False
    DEFAULT_LANGUAGE = "en"

    # Dictionaries: a local copy only. Inside the APK they are packed into data/ (scripts/build_in_docker.sh copies them in);
    # on the desktop they come from outside the code: the full set if it is there, otherwise the demo set (dictionary_dir).
    PACKED_DICTIONARY_DIR = os.path.join(BASE_DIR, "data")
    HOST_DICTIONARY_DIR = dictionary_dir(os.path.join(BASE_DIR, "..", ".."), "v.0.6.1")
    DICTIONARY_DIR = PACKED_DICTIONARY_DIR if os.path.isdir(PACKED_DICTIONARY_DIR) else HOST_DICTIONARY_DIR
    DICTIONARY_FILES = {"British": "British_en.csv", "American": "American_en.csv", "German": "De_Ru.csv"}
    NETWORK_DICTIONARIES_ENABLED = False  # reserved: downloading dictionaries was judged destructive (see DictionaryDataHandler)


    ANIMATION_SLIDE_DURATION = 0.2
    ANIMATION_SWIPE_DURATION = 0.15
    SWIPE_THRESHOLD = 50
    TAP_THRESHOLD = 10

    KV_DESIGN_STRING = r"""
<BaseOkButton@MDRaisedButton>:
    size_hint: .8, None
    height: 52 * app.scale
    pos_hint: {"center_x": .5}
    font_size: 20 * app.scale
    md_bg_color: app.main_color
    theme_text_color: "Custom"
    text_color: 0, 0, 0, 1
    elevation: 0
    on_release: app.handle_drawer_ok()

<DrawerOkButton@BaseOkButton>:
    text: app.tr.get('btn_ok', 'OK')

<FlagButton>:
    size_hint: None, None
    size: 48 * app.scale, 48 * app.scale
    canvas.before:
        Color:
            rgba: (1, 1, 1, 1) if root.active else (0.5, 0.5, 0.5, 0.4)
        Ellipse:
            pos: self.pos
            size: self.size
            source: root.image_source

<FlashCard>:
    orientation: "vertical"
    size_hint: .9, .7
    pos_hint: {"center_x": .5, "center_y": .5}
    elevation: 2
    radius: [24 * app.scale,]
    md_bg_color: 1, 1, 1, 1
    AnchorLayout:
        anchor_y: "center"
        MDBoxLayout:
            orientation: "vertical"
            adaptive_height: True
            padding: 24 * app.scale
            spacing: 12 * app.scale
            MDLabel:
                text: root.word_text
                halign: "center"
                theme_text_color: "Custom"
                text_color: 0, 0, 0, 1
                font_size: 34 * app.scale
                adaptive_height: True
                text_size: self.width, None
            MDSeparator:
                height: 1 * app.scale
                opacity: 0.2 if root.is_flipped else 0
            MDLabel:
                text: root.def_text
                halign: "center"
                theme_text_color: "Custom"
                text_color: 0, 0, 0, 1
                font_size: 24 * app.scale
                opacity: 1 if root.is_flipped else 0
                adaptive_height: True
                text_size: self.width, None

<MainScreen>:
    MDNavigationLayout:
        MDScreenManager:
            MDScreen:
                name: "home"
                MDBoxLayout:
                    orientation: "vertical"
                    md_bg_color: app.theme_cls.bg_normal
                    
                    # Header: 64dp
                    MDBoxLayout:
                        size_hint_y: None
                        height: 64 * app.scale
                        padding: 8 * app.scale
                        spacing: 12 * app.scale
                        md_bg_color: app.main_color
                        MDBoxLayout:
                            id: flag_container
                            orientation: "horizontal"
                            size_hint_x: None
                            width: self.minimum_width
                            spacing: 12 * app.scale
                            FlagButton:
                                id: flag_de
                                image_source: app.assets_dir + "/GER-RUS_icon.png"
                                on_release: app.toggle_dictionary("German")
                            FlagButton:
                                id: flag_en
                                image_source: app.assets_dir + "/ENG-RUS_icon.png"
                                on_release: app.toggle_dictionary("British")
                            FlagButton:
                                id: flag_us
                                image_source: app.assets_dir + "/USA-RUS_icon.png"
                                on_release: app.toggle_dictionary("American")
                        Widget: 
                        MDIconButton:
                            icon: "dots-vertical"
                            theme_text_color: "Custom"
                            icon_color: 0, 0, 0, 1
                            user_font_size: 24 * app.scale
                            pos_hint: {"center_y": .5}
                            on_release: app.open_settings()
                    
                    # Content
                    MDFloatLayout:
                        id: card_container
                        MDSpinner:
                            id: loading_spinner
                            size_hint: None, None
                            size: 48 * app.scale, 48 * app.scale
                            pos_hint: {"center_x": .5, "center_y": .5}
                            active: app.is_loading
                            determinate: False
                            opacity: 1 if self.active else 0
                    
                    # Footer: 64dp
                    MDBoxLayout:
                        id: footer_bar
                        orientation: "horizontal"
                        size_hint_y: None
                        height: 64 * app.scale
                        padding: [4 * app.scale, 0, 4 * app.scale, 0]
                        spacing: 4 * app.scale
                        md_bg_color: app.theme_cls.bg_darkest
                        MDIconButton:
                            id: camera_btn
                            icon: "camera"
                            size_hint: None, None
                            size: 44 * app.scale, 44 * app.scale
                            user_font_size: 24 * app.scale
                            pos_hint: {"center_y": .5}
                            on_release: app.take_screenshot()
                            theme_text_color: "Custom"
                            icon_color: 0, 0, 0, 1
                        MDLabel:
                            id: info_label
                            text: f"{app.current_time} | {app.session_time_str} | {app.stats_line}"
                            theme_text_color: "Custom"
                            text_color: 0, 0, 0, 1
                            halign: "center"
                            valign: "center"
                            font_size: 11 * app.scale
                            size_hint_y: 1
                            text_size: self.width, self.height
                            max_lines: 3
                            shorten: False
                        Widget:
                            size_hint_x: None
                            width: 44 * app.scale

        MDNavigationDrawer:
            id: nav_drawer
            anchor: "right"
            size_hint_x: None
            width: 288 * app.scale
            radius: (16 * app.scale, 0, 0, 16 * app.scale)
            
            ScreenManager:
                id: drawer_manager
                
                Screen:
                    name: "settings"
                    MDBoxLayout:
                        orientation: "vertical"
                        padding: [0, 8 * app.scale, 0, 16 * app.scale]
                        spacing: 8 * app.scale
                        
                        MDBoxLayout:
                            orientation: "vertical"
                            padding: [16 * app.scale, 0, 16 * app.scale, 0]
                            size_hint_y: 1
                            MDScrollView:
                                MDBoxLayout:
                                    orientation: "vertical"
                                    adaptive_height: True
                                    spacing: 4 * app.scale
                                    
                                    # Buttons
                                    MDBoxLayout:
                                        orientation: "vertical"
                                        size_hint_y: None
                                        height: self.minimum_height
                                        MDFlatButton:
                                            text: app.tr.get('about_title', 'Help')
                                            font_size: 18 * app.scale
                                            size_hint_x: 1
                                            height: 48 * app.scale
                                            theme_text_color: "Custom"
                                            text_color: 0, 0, 0, 1
                                            on_release: app.show_help_modal()
                                        MDFlatButton:
                                            text: app.tr.get('lang_en', 'English')
                                            font_size: 18 * app.scale
                                            size_hint_x: 1
                                            height: 48 * app.scale
                                            theme_text_color: "Custom"
                                            text_color: 0, 0, 0, 1
                                            on_release: app.set_language("en")
                                        MDFlatButton:
                                            text: app.tr.get('lang_de', 'Deutsch')
                                            font_size: 18 * app.scale
                                            size_hint_x: 1
                                            height: 48 * app.scale
                                            theme_text_color: "Custom"
                                            text_color: 0, 0, 0, 1
                                            on_release: app.set_language("de")
                                        MDFlatButton:
                                            text: app.tr.get('lang_ru', 'Русский')
                                            font_size: 18 * app.scale
                                            size_hint_x: 1
                                            height: 48 * app.scale
                                            theme_text_color: "Custom"
                                            text_color: 0, 0, 0, 1
                                            on_release: app.set_language("ru")
                                    
                                    MDSeparator:
                                        height: 1 * app.scale
                                    
                                    # Switches
                                    MDBoxLayout:
                                        orientation: "vertical"
                                        adaptive_height: True
                                        spacing: 2 * app.scale
                                        
                                        MDBoxLayout:
                                            orientation: "horizontal"
                                            size_hint_y: None
                                            height: 44 * app.scale
                                            padding: [16 * app.scale, 0, 8 * app.scale, 0]
                                            MDLabel:
                                                text: app.tr.get('theme_dark', 'Night')
                                                font_size: 16 * app.scale
                                                theme_text_color: "Custom"
                                                text_color: 0, 0, 0, 1
                                                size_hint_x: 0.8
                                                halign: "left"
                                                shorten: True
                                                shorten_from: 'right'
                                            MDBoxLayout:
                                                size_hint_x: 0.2
                                                md_bg_color: app.theme_cls.bg_normal
                                                MDSwitch:
                                                    id: dark_mode_switch
                                                    pos_hint: {"center_y": .5, "center_x": .5}
                                                    thumb_color_active: app.main_color
                                                    thumb_color_inactive: .8, .8, .8, 1
                                                    track_color_active: app.main_color
                                                    on_active: app.toggle_theme(self.active)
                                                
                                        MDBoxLayout:
                                            orientation: "horizontal"
                                            size_hint_y: None
                                            height: 44 * app.scale
                                            padding: [16 * app.scale, 0, 8 * app.scale, 0]
                                            MDLabel:
                                                text: app.tr.get('weighted_selection', 'Weighted')
                                                font_size: 16 * app.scale
                                                theme_text_color: "Custom"
                                                text_color: 0, 0, 0, 1
                                                size_hint_x: 0.8
                                                halign: "left"
                                                shorten: True
                                                shorten_from: 'right'
                                            MDBoxLayout:
                                                size_hint_x: 0.2
                                                md_bg_color: app.theme_cls.bg_normal
                                                MDSwitch:
                                                    id: weighted_switch
                                                    pos_hint: {"center_y": .5, "center_x": .5}
                                                    thumb_color_active: app.main_color
                                                    thumb_color_inactive: .8, .8, .8, 1
                                                    track_color_active: app.main_color
                                                    on_active: app.toggle_weighted(self.active)
                                                
                                        MDBoxLayout:
                                            orientation: "horizontal"
                                            size_hint_y: None
                                            height: 44 * app.scale
                                            padding: [16 * app.scale, 0, 8 * app.scale, 0]
                                            MDLabel:
                                                text: app.tr.get('auto_flip', 'Auto Flip')
                                                font_size: 16 * app.scale
                                                theme_text_color: "Custom"
                                                text_color: 0, 0, 0, 1
                                                size_hint_x: 0.8
                                                halign: "left"
                                                shorten: True
                                                shorten_from: 'right'
                                            MDBoxLayout:
                                                size_hint_x: 0.2
                                                md_bg_color: app.theme_cls.bg_normal
                                                MDSwitch:
                                                    id: auto_flip_switch
                                                    pos_hint: {"center_y": .5, "center_x": .5}
                                                    thumb_color_active: app.main_color
                                                    thumb_color_inactive: .8, .8, .8, 1
                                                    track_color_active: app.main_color
                                                    on_active: app.toggle_auto_flip(self.active)
                                                
                                        MDBoxLayout:
                                            orientation: "vertical"
                                            adaptive_height: True
                                            padding: [16 * app.scale, 8 * app.scale]
                                            MDLabel:
                                                text: f"{app.tr.get('flip_rate', 'Rate')}: {int(app.flip_rate)}s"
                                                font_size: 16 * app.scale
                                                theme_text_color: "Custom"
                                                text_color: 0, 0, 0, 1
                                                halign: "left"
                                            MDSlider:
                                                id: flip_rate_slider
                                                min: 1
                                                max: 10
                                                value: app.flip_rate
                                                step: 1
                                                size_hint_y: None
                                                height: 48 * app.scale
                                                color: app.main_color
                                                on_value: app.flip_rate = self.value
                                                on_touch_up: if self.collide_point(*args[1].pos): app.save_settings()
                                                
                                        MDBoxLayout:
                                            orientation: "horizontal"
                                            size_hint_y: None
                                            height: 44 * app.scale
                                            padding: [16 * app.scale, 0, 8 * app.scale, 0]
                                            MDLabel:
                                                text: app.tr.get('mode_offline', 'Cache')
                                                font_size: 16 * app.scale
                                                theme_text_color: "Custom"
                                                text_color: 0, 0, 0, 1
                                                size_hint_x: 0.8
                                                halign: "left"
                                                shorten: True
                                                shorten_from: 'right'
                                            MDBoxLayout:
                                                size_hint_x: 0.2
                                                md_bg_color: app.theme_cls.bg_normal
                                                MDSwitch:
                                                    id: cache_switch
                                                    pos_hint: {"center_y": .5, "center_x": .5}
                                                    thumb_color_active: app.main_color
                                                    thumb_color_inactive: .8, .8, .8, 1
                                                    track_color_active: app.main_color
                                                    on_active: app.toggle_cache(self.active)
                        
                        # Footer Button for Settings
                        AnchorLayout:
                            anchor_x: "center"
                            size_hint_y: None
                            height: 64 * app.scale
                            DrawerOkButton:

                Screen:
                    name: "help"
                    MDBoxLayout:
                        orientation: "vertical"
                        padding: [0, 8 * app.scale, 0, 16 * app.scale]
                        spacing: 8 * app.scale
                        
                        MDBoxLayout:
                            orientation: "vertical"
                            padding: [16 * app.scale, 0, 16 * app.scale, 0]
                            size_hint_y: 1
                            MDScrollView:
                                MDLabel:
                                    text: app.tr.get("about_text", "")
                                    theme_text_color: "Custom"
                                    text_color: 0, 0, 0, 1
                                    font_size: 16 * app.scale
                                    halign: "left"
                                    valign: "top"
                                    adaptive_height: True
                                    text_size: self.width, None
                        
                        # Footer Button for Help
                        AnchorLayout:
                            anchor_x: "center"
                            size_hint_y: None
                            height: 64 * app.scale
                            DrawerOkButton:
"""