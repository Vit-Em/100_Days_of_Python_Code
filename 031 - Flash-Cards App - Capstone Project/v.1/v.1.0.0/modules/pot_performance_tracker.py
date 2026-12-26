# modules/pot_performance_tracker.py
"""
Performance Tracker Logic Module
Handles all business logic for the performance tracking system.
NO UI ELEMENTS - only logic and data management.
"""

from typing import Dict, Optional

from .pot_config import DevConfig

# Configure icecream
if DevConfig.ENABLE_ICECREAM:
    try:
        def ic(*args):
            return args[0] if len(args) == 1 else args
    except ImportError:
        def ic(*args):
            return args[0] if len(args) == 1 else args
else:
    def ic(*args):
        return args[0] if len(args) == 1 else args


class PerformanceTrackerLogic:
    """
    Core logic for Performance Tracker.
    Manages data retrieval, formatting, and state management.
    NO UI COMPONENTS.
    """

    def __init__(self, achievements_file: str):
        """
        Initialize Performance Tracker logic.

        Args:
            achievements_file: Path to achievements.tsv file
        """
        self.achievements_file = achievements_file
        ic(f"PerformanceTrackerLogic initialized with file: {achievements_file}")

        # Session type mapping from achievements.tsv
        self.session_type_map = {
            't': 'text_test',
            'o': 'oral_test',
            'c': 'flashcard',
            'text_test': 'text_test',
            'oral_test': 'oral_test',
            'flashcard': 'flashcard'
        }

    def get_last_session_stats(self, session_type: str) -> Optional[Dict]:
        """
        CRITICAL: Retrieves the last session statistics for a given session type.

        Parses achievements.tsv with columns:
        Datum, Zeit, SessionType, Uebungsdauer, Richtig, Falsch, Durchschnittliche Reaktionszeit, Antworten

        Args:
            session_type: One of 'text_test', 'oral_test', 'flashcard'

        Returns:
            Dict with keys: date, time, correct, incorrect, duration, session_type
            Or None if no matching session found
        """
        ic(f"get_last_session_stats called for: {session_type}")

        import os
        if not os.path.exists(self.achievements_file):
            ic(f"Achievements file not found: {self.achievements_file}")
            return None

        try:
            with open(self.achievements_file, 'r', encoding='utf-8') as f:
                lines = f.readlines()

            ic(f"Read {len(lines)} lines from achievements file")

            if len(lines) < 2:  # Need header + at least one data row
                ic("Not enough lines in achievements file")
                return None

            # Skip header line
            data_lines = lines[1:]

            # Reverse to find most recent matching session
            for line in reversed(data_lines):
                line = line.strip()
                if not line:
                    continue

                # Split by tab
                parts = line.split('\t')

                if len(parts) < 6:
                    ic(f"Skipping line with insufficient columns: {len(parts)}")
                    continue

                # Extract data
                date_str = parts[0]  # Datum (DD.MM.YYYY)
                time_str = parts[1]  # Zeit (HH:MM:SS)
                session_type_raw = parts[2]  # SessionType
                duration_str = parts[3]  # Uebungsdauer (float seconds)
                correct_str = parts[4]  # Richtig (int)
                incorrect_str = parts[5]  # Falsch (int)

                # Map session type
                mapped_type = self.session_type_map.get(session_type_raw, session_type_raw)

                # Check if this matches our target session type
                if mapped_type != session_type:
                    continue

                # Parse numeric values
                try:
                    duration = float(duration_str)
                    correct = int(correct_str)
                    incorrect = int(incorrect_str)
                except ValueError as e:
                    ic(f"Failed to parse numeric values: {e}")
                    continue

                # Found a matching session!
                result = {
                    'date': date_str,
                    'time': time_str,
                    'correct': correct,
                    'incorrect': incorrect,
                    'duration': duration,
                    'session_type': mapped_type
                }

                ic(f"Found matching session: {result}")
                return result

            ic(f"No matching session found for type: {session_type}")
            return None

        except Exception as e:
            ic(f"ERROR reading achievements file: {e}")
            return None

    def format_last_session_text(self, stats: Optional[Dict], no_data_text: str) -> str:
        """
        Formats the last session statistics text with date/time.
        Format: "DD.MM.YYYY HH:MM | Anzahl: X | Richtig: Y | Falsch: Z | Dauer: T.Ts"

        Args:
            stats: Stats dictionary from get_last_session_stats
            no_data_text: Text to display when no data available

        Returns:
            Formatted string for display
        """
        if not stats:
            ic("No stats data available for formatting")
            return no_data_text

        # Extract data
        date_str = stats.get('date', '')
        time_str = stats.get('time', '')
        correct = stats.get('correct', 0)
        incorrect = stats.get('incorrect', 0)
        total = correct + incorrect
        duration = stats.get('duration', 0.0)

        ic(f"Formatting last session - Date: {date_str}, Time: {time_str}, Correct: {correct}, Incorrect: {incorrect}, Duration: {duration}")

        # Format date/time (already in DD.MM.YYYY HH:MM:SS format from tsv)
        if date_str and time_str:
            # Combine date and time, remove seconds for display
            datetime_str = f"{date_str} {time_str[:5]}"  # Take only HH:MM
        else:
            datetime_str = "Unbekannt"

        # NEW FORMAT: Same as current stats, but with last session data
        formatted = (
            f"{datetime_str} | "
            f"Anzahl: {total} | "
            f"Richtig: {correct} | "
            f"Falsch: {incorrect} | "
            f"Dauer: {duration:.1f}s"
        )

        ic(f"Formatted last session text: {formatted}")
        return formatted

    def validate_current_stats(self, count: int, correct: int, incorrect: int, duration: float) -> Dict:
        """
        Validates and normalizes current session stats.

        Args:
            count: Total questions viewed
            correct: Correct answers
            incorrect: Incorrect answers
            duration: Session duration in seconds

        Returns:
            Dictionary with validated stats
        """
        # Ensure non-negative values
        count = max(0, count)
        correct = max(0, correct)
        incorrect = max(0, incorrect)
        duration = max(0.0, duration)

        return {
            'count': count,
            'correct': correct,
            'incorrect': incorrect,
            'duration': duration
        }