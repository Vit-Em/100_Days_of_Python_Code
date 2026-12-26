# ./v.0.6.0/modules/flashcard_dictionary_data_handler.py
import csv
import os

from kivy.clock import Clock

from .flashcard_config import FlashCardConfig
from side_programs.icecream_logger import debug_log


class DictionaryDataHandler:
    """Feeds the cards of the active dictionaries from the local copy (FlashCardConfig.DICTIONARY_DIR).

    Downloading dictionaries from the network was judged destructive and is switched off; fetch_from_network is the
    reserved place for it (FlashCardConfig.NETWORK_DICTIONARIES_ENABLED).
    """

    def __init__(self, logic_instance, on_packet_loaded_callback, status_callback=None):
        self.logic = logic_instance
        self.callback = on_packet_loaded_callback
        self.status_callback = status_callback
        self.use_cache = FlashCardConfig.DEFAULT_CACHE_ENABLED  # kept for the settings switch; nothing is cached any more
        self.dictionaries = {name: os.path.join(FlashCardConfig.DICTIONARY_DIR, fn)
                             for name, fn in FlashCardConfig.DICTIONARY_FILES.items()}
        print(f"[DataHandler] Local dictionaries: {FlashCardConfig.DICTIONARY_DIR}")
        self.dict_states = {
            name: {"byte_offset": 0, "active": False, "buffer": "", "headers": None, "loaded": False}
            for name in self.dictionaries
        }

    @debug_log
    def set_active_dictionaries(self, active_names_list):
        for name in self.dictionaries:
            self.dict_states[name]["active"] = name in active_names_list
            if self.dict_states[name]["active"] and not self.dict_states[name]["loaded"]:
                self.load_local(name)

    @debug_log
    def start_drip_feed(self):
        """Kept for Flash_Cards_v.0.6.0.py: the local copy is loaded whole on activation, there is nothing to feed."""
        if FlashCardConfig.NETWORK_DICTIONARIES_ENABLED:
            for name, state in self.dict_states.items():
                if state["active"]:
                    self.fetch_from_network(name)

    @debug_log
    def load_local(self, dict_name):
        """Reads one dictionary file of the local copy and hands its cards to the logic."""
        path = self.dictionaries[dict_name]
        if self.status_callback:
            Clock.schedule_once(lambda dt: self.status_callback(True), 0)
        try:
            with open(path, encoding="utf-8") as f:
                self._process_chunk(dict_name, f.read())
            self.dict_states[dict_name]["loaded"] = True
        except OSError as e:
            print(f"[DataHandler] {dict_name}: local dictionary not readable ({path}): {e}")
        finally:
            if self.status_callback:
                Clock.schedule_once(lambda dt: self.status_callback(False), 0)

    def fetch_from_network(self, dict_name):
        """Reserved: loading dictionaries from the network. Switched off by decision (destructive); not implemented."""
        print(f"[DataHandler] {dict_name}: network dictionaries are switched off (reserved function)")
        return None

    # @debug_log
    def _process_chunk(self, dict_name, text_chunk):
        if "<!doctype html>" in text_chunk.lower() or "<html" in text_chunk.lower():
            print(f"[DataHandler] Error: Received HTML from GitHub for {dict_name}.")
            return
        state = self.dict_states[dict_name]
        full_text = state["buffer"] + text_chunk
        lines = full_text.splitlines()
        if full_text.endswith("\n"):
            state["buffer"] = ""
        else:
            if lines:
                state["buffer"] = lines.pop()

        start_idx = 0
        if state["byte_offset"] == 0 and lines:
            state["headers"] = [h.strip() for h in lines[0].split(",")]
            start_idx = 1
            print(f"[DataHandler] {dict_name} Headers: {state['headers']}")

        parsed_data = []
        reader = csv.reader(lines[start_idx:])
        for row in reader:
            if not row:
                continue
            entry = self._map_row(row, state["headers"])
            if entry:
                parsed_data.append(entry)

        if parsed_data:
            Clock.schedule_once(
                lambda dt: self.logic.add_packet(parsed_data, dict_name), 0
            )
            Clock.schedule_once(lambda dt: self.callback(dict_name), 0)

    # @debug_log
    def _map_row(self, row, headers):
        """Maps a CSV row to a vocabulary entry dictionary."""
        if not row or len(row) < 2:
            return None

        try:
            if headers and "Word_1" in headers and "Word_2" in headers:
                entry = self._map_with_headers(row, headers)
            else:
                entry = self._map_fallback(row)

            return entry if entry and entry.get("word") else None
        except (ValueError, IndexError) as e:
            print(f"[DataHandler] Row mapping error: {e}")
            return None

    # @debug_log
    def _map_with_headers(self, row, headers):
        """Extracts data from row using provided headers."""
        idx1 = headers.index("Word_1")
        idx2 = headers.index("Word_2")

        if len(row) <= max(idx1, idx2):
            return None

        weight = 1.0
        if "Weight" in headers:
            w_idx = headers.index("Weight")
            if len(row) > w_idx:
                try:
                    weight = float(row[w_idx])
                except ValueError:
                    pass

        return {"word": row[idx1], "def": row[idx2], "weight": weight}

    # @debug_log
    def _map_fallback(self, row):
        """Fallback mapping for headerless or differently formatted rows."""
        if not row:
            return None  # Ensure row exists

        # Check if first column is weight
        if row[0].replace(".", "", 1).isdigit():
            return {
                "weight": float(row[0]),
                "word": row[1] if len(row) > 1 else "Unknown",
                "def": row[2] if len(row) > 2 else "?",
            }
        return {"weight": 1.0, "word": row[0], "def": row[1] if len(row) > 1 else "?"}
