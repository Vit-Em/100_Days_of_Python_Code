# modules/pot_training_statistics.py
import pandas as pd
import os
from datetime import datetime
from .pot_config import StatisticsConfig, DevConfig

if DevConfig.ENABLE_ICECREAM:
    from .pot_utils import ic
else:
    def ic(*args):
        return args

# In-memory cache for the achievements dataframe
_achievements_df_cache = None

def save_achievements_to_disk(file_path=None):
    """
    Saves the in-memory achievements dataframe to a TSV file.
    Should be called on application exit or tab switch.
    """
    global _achievements_df_cache
    stats_config = StatisticsConfig()
    if file_path is None:
        file_path = stats_config.ACHIEVEMENTS_FILE

    ic(f"save_achievements_to_disk called. Cache exists: {_achievements_df_cache is not None}. Cache empty: {_achievements_df_cache.empty if _achievements_df_cache is not None else 'N/A'}")

    if _achievements_df_cache is not None and not _achievements_df_cache.empty:
        try:
            dir_name = os.path.dirname(file_path)
            if dir_name:
                os.makedirs(dir_name, exist_ok=True)
            
            _achievements_df_cache.to_csv(file_path, index=False, sep='\t', columns=stats_config.STATS_COLUMNS)
            ic(f"Successfully saved achievements to {file_path}. Cache shape: {_achievements_df_cache.shape}")
        except Exception as e:
            ic(f"Error saving achievements to {file_path}: {e}")
    else:
        ic("No achievements data to save or cache is empty.")

def _load_dataframe(file_path):
    """
    Helper function to load dataframe from file path, using a cache.
    """
    global _achievements_df_cache
    if _achievements_df_cache is not None:
        ic("Loading dataframe from cache.")
        return _achievements_df_cache

    stats_config = StatisticsConfig()
    ic(f"Cache is empty or None. Attempting to load dataframe from file: {file_path}")
    try:
        df = pd.read_csv(
            file_path, sep='\t', on_bad_lines='skip', engine='python', encoding='utf-8',
            dtype={
                stats_config.REACTION_TIME_COLUMN: float, 'Antworten': str,
                'Uebungsdauer': float, 'Richtig': int, 'Falsch': int
            }
        )
        if 'SessionType' not in df.columns:
            df['SessionType'] = 'unknown'
        df['SessionType'] = df['SessionType'].fillna('unknown')
        _achievements_df_cache = df
        ic(f"Successfully loaded dataframe from file. Shape: {_achievements_df_cache.shape}")
        return df
    except (pd.errors.EmptyDataError, FileNotFoundError):
        ic(f"File not found or empty: {file_path}. Initializing with empty DataFrame.")
        _achievements_df_cache = pd.DataFrame(columns=stats_config.STATS_COLUMNS)
        ic(f"Cache shape after empty init: {_achievements_df_cache.shape}")
        return _achievements_df_cache
    except Exception as e:
        ic(f"Unexpected error reading {file_path}: {e}")
        _achievements_df_cache = pd.DataFrame(columns=stats_config.STATS_COLUMNS)
        ic(f"Cache shape after error init: {_achievements_df_cache.shape}")
        return _achievements_df_cache

def create_new_session(session_type: str, session_start_time: datetime, file_path=None):
    """
    Creates a new session entry in the in-memory achievements dataframe.
    """
    stats_config = StatisticsConfig()
    if file_path is None:
        file_path = stats_config.ACHIEVEMENTS_FILE

    # Ensure the dataframe is loaded into cache
    df = _load_dataframe(file_path)

    date = session_start_time.strftime("%d.%m.%Y")
    time_str = session_start_time.strftime("%H:%M:%S")

    new_row = {
        "Datum": date,
        "Zeit": time_str,
        "SessionType": session_type,
        "Uebungsdauer": 0.0,
        "Richtig": 0,
        "Falsch": 0,
        stats_config.REACTION_TIME_COLUMN: 0.0,
        "Antworten": ""
    }
    ic(f"Creating new session. SessionType: {session_type}, StartTime: {session_start_time}. New row data: {new_row}")
    # Add the new row by using .loc with a new index
    df.loc[len(df.index)] = new_row
    ic(f"Cache shape after adding new session: {df.shape}")


def update_session_statistics(stats_dict: dict, session_start_datetime: datetime, file_path=None):
    """
    Updates statistics for the current session in the in-memory dataframe.
    """
    global _achievements_df_cache
    stats_config = StatisticsConfig()
    if file_path is None:
        file_path = stats_config.ACHIEVEMENTS_FILE
    
    # Ensure the dataframe is loaded into cache
    df = _load_dataframe(file_path)

    session_type = stats_dict.get('session_type', 'unknown')
    date_str = session_start_datetime.strftime("%d.%m.%Y")
    time_str = session_start_datetime.strftime("%H:%M:%S")

    ic(f"Updating session stats. Stats: {stats_dict}. StartTime: {session_start_datetime}")
    ic(f"Matching with SessionType: {session_type}, Date: {date_str}, Time: {time_str}")

    # Find the index of the session to update.
    active_session_indices = df[
        (df['SessionType'] == session_type) & 
        (df['Datum'] == date_str) & 
        (df['Zeit'] == time_str)
    ].index
    ic(f"Found active_session_indices: {active_session_indices}")

    # Find the most recent entry among the matches.
    if not active_session_indices.empty:
        last_entry_idx = active_session_indices.max()
        df.loc[last_entry_idx, 'Uebungsdauer'] = stats_dict.get('session_duration', 0.0)
        df.loc[last_entry_idx, 'Richtig'] = stats_dict.get('correct', 0)
        df.loc[last_entry_idx, 'Falsch'] = stats_dict.get('incorrect', 0)
        df.loc[last_entry_idx, stats_config.REACTION_TIME_COLUMN] = stats_dict.get('avg_time', 0.0)
        df.loc[last_entry_idx, 'Antworten'] = stats_dict.get('antworten', "")
        ic(f"Successfully updated row {last_entry_idx}. Cache shape: {df.shape}")
    else:
        # This case should ideally not be hit if create_new_session is always called first.
        # But as a fallback, create a new entry.
        ic(f"No active session found for {session_type} at {date_str} {time_str} with Uebungsdauer=0. Creating new entry as fallback.")
        new_row = {
            "Datum": date_str, "Zeit": time_str, "SessionType": session_type,
            "Uebungsdauer": stats_dict.get('session_duration', 0.0),
            "Richtig": stats_dict.get('correct', 0),
            "Falsch": stats_dict.get('incorrect', 0),
            stats_config.REACTION_TIME_COLUMN: stats_dict.get('avg_time', 0.0),
            "Antworten": stats_dict.get('antworten', "")
        }
        df.loc[len(df.index)] = new_row
        ic(f"Fallback: Cache shape after adding new session: {df.shape}")

# Other functions remain unchanged, but will now use the cache via _load_dataframe

def _parse_session_answer_part(part: str):
    import re
    match = re.match(r"^[tco](\d+):([\d\.]*)$", part)
    if not match:
        return None, None
    q_num = int(match.group(1))
    answers_str = match.group(2)
    selected_answers = [ans for ans in answers_str.split('.') if ans.isdigit()] if answers_str else []
    return q_num, selected_answers

def get_question_stats():
    ic("get_question_stats is deprecated and will return an empty dict.")
    return {}

def load_last_session_answers(file_path=None):
    stats_config = StatisticsConfig()
    if file_path is None:
        file_path = stats_config.ACHIEVEMENTS_FILE
    df = _load_dataframe(file_path)
    if df.empty:
        return {}
    try:
        last_session = df.iloc[-1]
        antworten_string = last_session.get('Antworten', '')
        session_answers = {}
        if isinstance(antworten_string, str):
            for part in antworten_string.split(';'):
                q_num, selected_answers = _parse_session_answer_part(part)
                if q_num is not None:
                    session_answers[str(q_num)] = selected_answers
        return session_answers
    except (IndexError, KeyError):
        return {}

def get_last_session_stats_by_type(session_type: str, file_path=None):
    stats_config = StatisticsConfig()
    if file_path is None:
        file_path = stats_config.ACHIEVEMENTS_FILE
    df = _load_dataframe(file_path)
    if df.empty:
        return None

    filtered_df = df[df['SessionType'].astype(str).str.strip() == session_type]
    if filtered_df.empty:
        return None

    try:
        # Find the last session for this type, regardless of completion
        last_session = filtered_df.iloc[-1]
        return {
            'correct': last_session.get('Richtig', 0),
            'incorrect': last_session.get('Falsch', 0),
            'duration': float(last_session.get('Uebungsdauer', '0.0')),
            'session_type': session_type
        }
    except (IndexError, KeyError, ValueError) as e:
        ic(f"Error loading last session stats for type '{session_type}': {e}")
        return None