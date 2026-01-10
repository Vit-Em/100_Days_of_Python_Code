# ./v.0.6.0/modules/flashcard_cloud_data_handler.py
import requests
import threading
import csv
from kivy.clock import Clock
import os
from .flashcard_config import FlashCardConfig
from side_programs.icecream_logger import debug_log


class CloudDataHandler:
    def __init__(self, logic_instance, on_packet_loaded_callback, status_callback=None):
        self.logic = logic_instance

        self.callback = on_packet_loaded_callback

        self.status_callback = status_callback

        self.use_cache = FlashCardConfig.DEFAULT_CACHE_ENABLED

        self.cache_dir = FlashCardConfig.CACHE_DIR

        os.makedirs(self.cache_dir, exist_ok=True)

        # Dictionary ID -> URL Mapping (Direct GitHub Raw)

        self.dictionaries = {
            "British": FlashCardConfig.URL_OXFORD,
            "American": FlashCardConfig.URL_ANC,
            "German": FlashCardConfig.URL_DEU,
        }

        print(f"[DataHandler] URLs loaded: {self.dictionaries}")

        # State management for each dictionary

        self.dict_states = {
            name: {"byte_offset": 0, "active": False, "buffer": "", "headers": None}
            for name in self.dictionaries
        }

        self.is_fetching = False

        self.chunk_size = FlashCardConfig.CHUNK_SIZE

    @debug_log
    def set_active_dictionaries(self, active_names_list):
        for name in self.dictionaries:
            should_be_active = name in active_names_list

            was_active = self.dict_states[name]["active"]

            self.dict_states[name]["active"] = should_be_active

            # Trigger immediate fetch if activated and not already fetching

            if should_be_active and (
                not was_active or self.dict_states[name]["byte_offset"] == 0
            ):
                if not self.is_fetching:
                    print(f"[DataHandler] Activating/Resuming {name}...")

                    threading.Thread(target=self._fetch_packet, args=(name,)).start()

    @debug_log
    def start_drip_feed(self):
        Clock.schedule_interval(
            self._background_tick, FlashCardConfig.DRIP_FEED_INTERVAL
        )

    @debug_log
    def _background_tick(self, dt):
        if self.is_fetching:
            return

        for name, state in self.dict_states.items():
            if state["active"]:
                threading.Thread(target=self._fetch_packet, args=(name,)).start()

                return

    @debug_log
    def _fetch_packet(self, dict_name):
        if self.is_fetching:
            return

        self.is_fetching = True

        if self.status_callback:
            Clock.schedule_once(lambda dt: self.status_callback(True), 0)

        state = self.dict_states[dict_name]

        url = self.dictionaries[dict_name]

        try:
            headers = {
                "Range": f"bytes={state['byte_offset']}-{state['byte_offset'] + self.chunk_size}",
                "Accept-Encoding": "identity",
            }

            resp = requests.get(
                url, headers=headers, timeout=FlashCardConfig.TIMEOUT_SECONDS
            )

            if resp.status_code in [200, 206]:
                content_chunk = resp.content.decode("utf-8", errors="ignore")

                if not content_chunk:
                    print(f"[DataHandler] {dict_name} EOF reached.")

                    return

                if self.use_cache:
                    self._write_chunk_to_cache(dict_name, content_chunk)

                self._process_chunk(dict_name, content_chunk)

                state["byte_offset"] += len(resp.content)

            else:
                print(f"[DataHandler] Error {resp.status_code} fetching {dict_name}")

        except Exception as e:
            print(f"[DataHandler] Exception fetching {dict_name}: {e}")

        finally:
            self.is_fetching = False

            if self.status_callback:
                Clock.schedule_once(lambda dt: self.status_callback(False), 0)

    @debug_log
    def _write_chunk_to_cache(self, dict_name, content_chunk):
        """Writes a downloaded data chunk to the local CSV cache."""
        cache_file = os.path.join(self.cache_dir, f"{dict_name.replace(' ', '_')}.csv")
        mode = "a" if os.path.exists(cache_file) else "w"
        try:
            with open(cache_file, mode, encoding="utf-8") as f:
                f.write(content_chunk)
        except Exception as e:
            print(f"[DataHandler] Cache write error: {e}")

    @debug_log
    def load_cached_data(self, dict_name):
        cache_file = os.path.join(self.cache_dir, f"{dict_name.replace(' ', '_')}.csv")
        if os.path.exists(cache_file):
            print(f"[DataHandler] Loading {dict_name} from cache...")
            try:
                with open(cache_file, "r", encoding="utf-8") as f:
                    content = f.read()
                    self._process_chunk(dict_name, content)
            except Exception as e:
                print(f"[DataHandler] Cache read error: {e}")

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
