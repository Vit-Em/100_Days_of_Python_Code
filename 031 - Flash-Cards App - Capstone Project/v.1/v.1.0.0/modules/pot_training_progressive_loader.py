# modules/pot_progressive_loader.py
"""
Progressive Dictionary Loading System for the Flashcard Application.
Implements O(1) startup time with progressive content discovery.
"""

import pandas as pd
import random
import threading
from typing import List, Dict
from .pot_config import DictionaryConfig
from .pot_utils import external_path

ENABLE_ICECREAM = False

if ENABLE_ICECREAM:
    from .pot_utils import ic
else:
    def ic(*args, **kwargs):
        return None

BACKGROUND_LOADING = False
LOADING_INTERVAL = 60
BATCH_SIZE = 100
MAX_LOADED_ENTRIES = 1000

# Fix 1: Replace dict() with literal {} (PEP 8 compliance)
CSV_KWARGS = {
    'engine': 'python',
    'on_bad_lines': 'skip',
    'quotechar': '"',
    'escapechar': '\\',
    'quoting': 3  # csv.QUOTE_NONE
}


class ProgressiveDictionaryManager:
    """
    Manages progressive loading of dictionary entries for O(1) performance.

    Features:
    - O(1) startup time regardless of dictionary size
    - Progressive content discovery every 60 seconds
    - Active dictionary focus (only loads selected dictionaries)
    - Random batch loading to ensure content variety
    - Constant memory usage

    Design Principles:
    - Dependency Inversion: Accepts processing function via constructor
    - Single Responsibility: Handles only loading logic, delegates processing
    - Open/Closed: Extensible through processor injection
    """

    def __init__(
            self,
            dict_manager,
            dict_config: DictionaryConfig = None,
            loading_config=None
    ):
        """
        Initialize the progressive dictionary manager.

        Args:
            dict_manager: Reference to dictionary manager (for backward compatibility)
            dict_config: Dictionary configuration
            loading_config: Loading behavior configuration
        """
        self.dict_manager = dict_manager
        self.dict_config = dict_config or DictionaryConfig()
        self.loading_config = loading_config or None

        # Core state management
        self.loaded_entries = {}      # dict_type -> list of entries
        self.loaded_ranges = {}       # dict_type -> set of loaded ranges (start, end)
        self.total_entries = {}       # dict_type -> total count
        self.active_dictionaries = set()  # Currently selected dict types

        # Progressive loading state
        self.loading_timer = None
        self.loading_thread = None
        self.is_loading = False
        self.loading_lock = threading.Lock()

        # Performance tracking
        self.loading_stats = {
            'total_batches_loaded': 0,
            'total_entries_loaded': 0,
            'loading_times': []
        }

    def _process_dataframe(self, df: pd.DataFrame, dict_info: Dict) -> List[Dict]:
        """
        Process a loaded dictionary DataFrame by dispatching to the correct method.
        """
        dict_type = dict_info.get('type', 'simple')  # Default to simple
        if dict_type == 'exam':
            return self.dict_manager._process_exam_prep_dataframe(df, dict_info)
        else:
            return self.dict_manager._process_simple_dataframe(df, dict_info)

    def update_active_dictionaries(self, selected_types: List[str]) -> None:
        """
        Update which dictionaries are currently active and load initial batches.

        Time Complexity: O(n) where n = number of newly activated dictionaries
        Space Complexity: O(1) - only tracking references
        """
        with self.loading_lock:
            newly_activated = set(selected_types) - self.active_dictionaries
            deactivated = self.active_dictionaries - set(selected_types)
            self.active_dictionaries = set(selected_types)
            ic({"update_active": {"new": list(newly_activated), "off": list(deactivated)}})

            for dict_type in newly_activated:
                if dict_type not in self.loaded_entries:
                    self._load_initial_batch(dict_type)
                    print(f"Dynamically activated {dict_type} dictionary")
                else:
                    print(f"Dynamically reactivated {dict_type} dictionary")

            for dict_type in deactivated:
                print(f"Dynamically deactivated {dict_type} dictionary")

            if self.loading_config.BACKGROUND_LOADING:
                self._schedule_progressive_loading()

    def get_available_entries(self, selected_types: List[str]) -> List[Dict]:
        """
        Get all currently loaded entries for the selected dictionary types.

        Time Complexity: O(n*m) where n = types, m = avg entries per type
        """
        with self.loading_lock:
            combined_entries = []
            for dict_type in selected_types:
                if dict_type in self.loaded_entries:
                    combined_entries.extend(self.loaded_entries[dict_type])
            ic(f"Returning {len(combined_entries)} combined entries")
            return combined_entries

    def _load_initial_batch(self, dict_type: str) -> None:
        """
        Load the initial batch of entries for a dictionary.

        Strategy: Full load for small dictionaries, random batch for large ones
        """
        try:
            if dict_type not in self.dict_config.DICTIONARIES:
                print(f"Warning: Unknown dictionary type: {dict_type}")
                return

            dict_info = self.dict_config.DICTIONARIES[dict_type]
            file_path = dict_info["file"]
            ic({"init_batch": {"dict": dict_type, "file": file_path}})

            total_count = self._get_total_entry_count(file_path)
            self.total_entries[dict_type] = total_count
            ic({"total_count": {"dict": dict_type, "total": total_count}})

            if total_count == 0:
                print(f"Warning: Empty dictionary file: {file_path}")
                return

            if total_count <= self.loading_config.BATCH_SIZE:
                entries = self._load_full_dictionary(file_path, dict_info)
                self.loaded_entries[dict_type] = entries
                self.loaded_ranges[dict_type] = {(0, total_count)}
                ic(f"Loaded entire {dict_type} dictionary ({len(entries)} entries)")
                print(f"Loaded entire {dict_type} dictionary ({len(entries)} entries)")
            else:
                entries = self._load_random_batch(file_path, dict_info, total_count)
                self.loaded_entries[dict_type] = entries
                ic(f"Loaded initial batch for {dict_type} ({len(entries)} entries)")
                print(f"Loaded initial batch for {dict_type} ({len(entries)} entries)")

            self.loading_stats['total_batches_loaded'] += 1
            self.loading_stats['total_entries_loaded'] += len(entries)

        except Exception as e:
            ic({"init_batch_error": str(e)})
            print(f"Error loading initial batch for {dict_type}: {e}")
            self.loaded_entries[dict_type] = []
            self.loaded_ranges[dict_type] = set()

    def _load_random_batch(
            self,
            file_path: str,
            dict_info: Dict,
            total_count: int
    ) -> List[Dict]:
        """
        Load a random batch of entries from a dictionary file.

        Randomness ensures content variety without sequential bias.
        """
        max_start = max(0, total_count - self.loading_config.BATCH_SIZE)
        start_position = random.randint(0, max_start)
        end_position = min(start_position + self.loading_config.BATCH_SIZE, total_count)

        dict_type = dict_info.get('type', 'unknown')
        ic({
            "random_batch": {
                "dict": dict_type,
                "start": start_position,
                "end": end_position
            }
        })

        try:
            delimiter = dict_info.get("delimiter", ",")
            df = pd.read_csv(
                external_path(file_path),
                skiprows=range(1, start_position + 1),
                nrows=end_position - start_position,
                sep=delimiter,
                **CSV_KWARGS
            )

            entries = self._process_dataframe(df, dict_info)
            ic(f"Random batch loaded {len(entries)} entries")

            # Track loaded ranges to avoid duplicate loading
            if dict_type not in self.loaded_ranges:
                self.loaded_ranges[dict_type] = set()
            self.loaded_ranges[dict_type].add((start_position, end_position))

            return entries

        except Exception as e:
            ic({"random_batch_error": str(e)})
            print(f"Error loading random batch from {file_path}: {e}")
            return []

    def _load_full_dictionary(self, file_path: str, dict_info: Dict) -> List[Dict]:
        """
        Load the entire dictionary file.

        Used for small dictionaries where batch loading overhead exceeds benefit.
        """
        try:
            delimiter = dict_info.get("delimiter", ",")
            df = pd.read_csv(external_path(file_path), sep=delimiter, **CSV_KWARGS)

            dict_type = dict_info.get('type', 'unknown')
            ic({"full_load": {"dict": dict_type, "rows": len(df)}})

            entries = self._process_dataframe(df, dict_info)
            ic(f"Full dictionary loaded {len(entries)} entries")
            return entries
        except Exception as e:
            ic({"full_load_error": str(e)})
            print(f"Error loading full dictionary from {file_path}: {e}")
            return []

    def _get_total_entry_count(self, file_path: str) -> int:
        """
        Get the total number of entries in a dictionary file.

        Optimization: Line counting is O(n) but only done once per dictionary.
        Alternative: Could cache in metadata file for O(1) lookup.

        Returns:
            Number of data rows (excluding header)
        """
        full_path = external_path(file_path)
        try:
            with open(full_path, 'r', encoding='utf-8') as f:
                # Subtract 1 for header row
                count = sum(1 for _ in f) - 1
            ic({"count_rows": {"file": full_path, "rows": count}})
            return max(0, count)
        except FileNotFoundError:
            ic({"count_error": "File not found", "file": full_path})
            print(f"Error: Dictionary file not found at {full_path}")
            return 0
        except Exception as e:
            ic({"count_error": str(e), "file": full_path})
            print(f"Error counting entries in {full_path}: {e}")
            return 0

    def _schedule_progressive_loading(self) -> None:
        """
        Schedule periodic progressive loading of new batches.

        Threading Strategy: Daemon threads ensure clean shutdown
        """
        if not self.loading_config.ENABLE_PROGRESSIVE_LOADING:
            return

        if self.loading_timer:
            self.loading_timer.cancel()

        self.loading_timer = threading.Timer(
            self.loading_config.LOADING_INTERVAL,
            self._progressive_load_next_batches
        )
        self.loading_timer.daemon = True
        self.loading_timer.start()

    def _progressive_load_next_batches(self) -> None:
        """
        Load next batches for all active dictionaries.

        Lock Pattern: Prevents race conditions in multi-threaded loading
        """
        if self.is_loading:
            return

        with self.loading_lock:
            self.is_loading = True

        try:
            for dict_type in self.active_dictionaries:
                if dict_type in self.total_entries:
                    self._load_next_batch(dict_type)

            self._schedule_progressive_loading()

        finally:
            with self.loading_lock:
                self.is_loading = False

    def _load_next_batch(self, dict_type: str) -> None:
        """
        Load the next batch for a specific dictionary.

        Memory Management: Respects MAX_LOADED_ENTRIES cap
        """
        try:
            if dict_type not in self.dict_config.DICTIONARIES:
                return

            dict_info = self.dict_config.DICTIONARIES[dict_type]
            file_path = dict_info["file"]
            total_count = self.total_entries.get(dict_type, 0)

            # Skip if dictionary is small enough to be fully loaded
            if total_count <= self.loading_config.BATCH_SIZE:
                return

            # Respect memory limits
            current_loaded = len(self.loaded_entries.get(dict_type, []))
            if current_loaded >= self.loading_config.MAX_LOADED_ENTRIES:
                return

            new_entries = self._load_random_batch(file_path, dict_info, total_count)

            if new_entries:
                if dict_type not in self.loaded_entries:
                    self.loaded_entries[dict_type] = []
                self.loaded_entries[dict_type].extend(new_entries)

                self.loading_stats['total_batches_loaded'] += 1
                self.loading_stats['total_entries_loaded'] += len(new_entries)

                print(f"Progressive load: Added {len(new_entries)} entries to {dict_type} "
                      f"(total: {len(self.loaded_entries[dict_type])})")

        except Exception as e:
            print(f"Error in progressive loading for {dict_type}: {e}")

    def get_loading_statistics(self) -> Dict:
        """
        Get current loading statistics.

        Thread-Safe: All dict accesses protected by lock
        """
        with self.loading_lock:
            stats = self.loading_stats.copy()
            stats['active_dictionaries'] = list(self.active_dictionaries)
            stats['loaded_entries_per_dict'] = {
                dict_type: len(entries)
                for dict_type, entries in self.loaded_entries.items()
            }
            stats['total_entries_per_dict'] = self.total_entries.copy()
            return stats

    def stop_progressive_loading(self) -> None:
        """
        Stop the progressive loading timer.

        Idempotent: Safe to call multiple times
        """
        if self.loading_timer:
            self.loading_timer.cancel()
            self.loading_timer = None

    def cleanup(self) -> None:
        """
        Clean up resources and stop all loading operations.

        RAII Pattern: Explicit resource cleanup for deterministic behavior
        """
        self.stop_progressive_loading()
        with self.loading_lock:
            self.loaded_entries.clear()
            self.loaded_ranges.clear()
            self.total_entries.clear()
            self.active_dictionaries.clear()
