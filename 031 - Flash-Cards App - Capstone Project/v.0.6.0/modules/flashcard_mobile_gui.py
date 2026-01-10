# ./v.0.6.0/modules/flashcard_mobile_gui.py
from kivy.properties import StringProperty, BooleanProperty
from kivy.animation import Animation
from kivy.uix.behaviors import ButtonBehavior
from kivymd.uix.card import MDCard
from kivymd.uix.screen import MDScreen
from kivymd.uix.boxlayout import MDBoxLayout
from .flashcard_config import FlashCardConfig

KV_DESIGN = FlashCardConfig.KV_DESIGN_STRING


class FlagButton(ButtonBehavior, MDBoxLayout):
    dict_id = StringProperty("")
    image_source = StringProperty("")
    active = BooleanProperty(False)


class FlashCard(MDCard):
    word_text = StringProperty("")
    def_text = StringProperty("")
    is_flipped = BooleanProperty(False)

    def __init__(self, **kwargs):
        super().__init__(**kwargs)
        self.register_event_type("on_swipe_completed")
        self.start_x = 0
        self.start_touch = None

    def on_swipe_completed(self, is_known):
        """Event fired when swipe animation completes."""
        pass

    def on_touch_down(self, touch):
        if self.collide_point(*touch.pos):
            self.start_x = touch.x
            self.start_touch = touch
            touch.grab(self)
            return True
        return super().on_touch_down(touch)

    def on_touch_move(self, touch):
        if touch.grab_current is self:
            from kivymd.app import MDApp

            app = MDApp.get_running_app()
            dx = touch.x - self.start_x
            # Responsive movement feedback (card follows finger 80% instead of 10%)
            self.x = self.parent.width * 0.05 + dx * (0.8 * app.scale)
            return True
        return super().on_touch_move(touch)

    def on_touch_up(self, touch):
        if touch.grab_current is not self:
            return super().on_touch_up(touch)

        from kivymd.app import MDApp

        app = MDApp.get_running_app()
        touch.ungrab(self)
        dx = touch.x - self.start_x

        swipe_limit = FlashCardConfig.SWIPE_THRESHOLD * app.scale
        if abs(dx) > swipe_limit:
            self._handle_swipe(dx)
        elif abs(dx) < FlashCardConfig.TAP_THRESHOLD * app.scale:
            self._handle_tap()
        else:
            # Movement too small for swipe, too large for tap - reset position
            Animation(x=self.parent.width * 0.05, duration=0.2).start(self)

        return True

    def _handle_swipe(self, dx):
        """Processes a swipe gesture."""
        self._animate_out(1 if dx > 0 else -1)

    def _handle_tap(self):
        """Processes a single tap gesture."""
        if not self.is_flipped:
            # First tap: Show translation
            self.is_flipped = True
        else:
            # Second tap (when flipped): Load next card (Neutral/Skip)
            self._animate_out(0)

    def _animate_out(self, direction):
        """
        Animates card off screen
        direction: 1 for right (known), -1 for left (unknown), 0 for skip (neutral)
        """
        if not self.parent:
            return

        # Target X depends on direction
        if direction == 1:
            target_x = self.parent.width * 1.5
        elif direction == -1:
            target_x = -self.parent.width * 0.5
        else:
            # Skip (upwards and fade)
            target_x = self.x

        anim = Animation(
            x=target_x,
            y=self.y + (self.height if direction == 0 else 0),
            opacity=0,
            duration=FlashCardConfig.ANIMATION_SWIPE_DURATION,
            t="in_quad",
        )

        # Dispatch completion event
        # is_known is None for neutral skip
        is_known = None if direction == 0 else (direction == 1)
        anim.bind(on_complete=lambda *x: self.dispatch("on_swipe_completed", is_known))
        anim.start(self)


class MainScreen(MDScreen):
    pass
