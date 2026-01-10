# ./v.0.6.0/modules/flashcard_logic.py
import random
import time
from .flashcard_config import FlashCardConfig
from side_programs.icecream_logger import debug_log


class FlashcardLogic:
    """
    Business Logic for Flash Cards.
    - Manages the vocabulary list.
    - Handles weighted random selection.
    - Tracks session statistics including reaction time.
    """

    def __init__(self):
        # Master list of all loaded words
        self.vocabulary = []
        # Index to track which words belong to which dictionary source
        self.source_map = {}
        self.active_sources = set()
        # Set for O(1) lookup of existing words
        self.existing_words_set = set()

        self.current_card = None
        self.card_load_time = 0.0

        # Statistics
        self.total_viewed = 0
        self.known_count = 0
        self.unknown_count = 0
        self.reaction_times = []
        self.use_weighted_random = FlashCardConfig.DEFAULT_WEIGHTED_RANDOM

    # @debug_log
    def add_packet(self, packet_data, source_id):
        """
        Injects a new packet of words into the vocabulary.
        packet_data: list of dicts {'word':..., 'def':..., 'weight':...}
        source_id: string identifier for the dictionary (e.g. 'British')
        """
        new_entries = []
        for card in packet_data:
            key = (card["word"], source_id)
            if key not in self.existing_words_set:
                self.existing_words_set.add(key)
                card["source_id"] = source_id
                new_entries.append(card)

        if new_entries:
            self.vocabulary.extend(new_entries)
            print(
                f"[Logic] Added {len(new_entries)} new words from {source_id}. Total unique: {len(self.vocabulary)}"
            )

    @debug_log
    def set_active_sources(self, active_source_ids):
        """Updates the set of active dictionaries."""
        self.active_sources = set(active_source_ids)
        print(f"[Logic] Active Sources: {self.active_sources}")

    @debug_log
    def get_weighted_card(self):
        """
        Returns a random card based on weights, filtered by currently active dictionaries.
        """
        # Filter candidates based on active sources
        current_vocab = list(self.vocabulary)

        candidates = [
            card
            for card in current_vocab
            if card.get("source_id") in self.active_sources
        ]

        if not candidates:
            return None

        if self.use_weighted_random:
            weights = [card["weight"] for card in candidates]
            selection = random.choices(candidates, weights=weights, k=1)[0]
        else:
            selection = random.choice(candidates)

        self.current_card = selection
        self.card_load_time = time.time()  # Mark timestamp
        return selection

    @debug_log
    def update_weight(self, card, is_known):
        """Updates the weight of the card based on user feedback."""
        if not card:
            return

        # Calculate Reaction Time
        if self.card_load_time > 0:
            delta = time.time() - self.card_load_time
            # Filter unrealistic times (e.g. user left app open for hour)
            if delta < FlashCardConfig.REACTION_TIME_THRESHOLD_SEC:
                self.reaction_times.append(delta)

        # Simple algorithm:
        # Known -> decrease weight (less likely)
        # Unknown -> increase weight (more likely)
        if is_known:
            card["weight"] = max(
                FlashCardConfig.WEIGHT_MIN,
                card["weight"] * FlashCardConfig.WEIGHT_DECREASE_FACTOR,
            )
            self.known_count += 1
        else:
            card["weight"] = min(
                FlashCardConfig.WEIGHT_MAX,
                card["weight"] * FlashCardConfig.WEIGHT_INCREASE_FACTOR,
            )
            self.unknown_count += 1

        self.total_viewed += 1

    @property
    def mean_reaction_time(self):
        if not self.reaction_times:
            return 0.0
        return sum(self.reaction_times) / len(self.reaction_times)

    @debug_log
    def get_stats_line(self, tr):
        """Returns a localized and formatted statistics string."""
        v = tr.get("stat_viewed", "Viewed")
        k = tr.get("stat_known", "Known")
        u = tr.get("stat_unknown", "Unknown")
        return f"{v}: {self.total_viewed} | {k}: {self.known_count} | {u}: {self.unknown_count}"
