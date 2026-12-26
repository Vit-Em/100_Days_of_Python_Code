# modules/pot_tracing.py
"""
Centralized tracing and debugging utility.
This module MUST NOT have any tkinter dependencies to ensure it can be
imported and used by the global exception handler before the GUI is initialized.
"""
import datetime
from .pot_config import DevConfig

LOG_FILE = "fullscreen_debug.log"

def write_log(message):
    """Writes a message to the debug log file."""
    try:
        timestamp = datetime.datetime.now().strftime("%Y-%m-%d %H:%M:%S")
        with open(LOG_FILE, "a", encoding="utf-8") as f:
            f.write(f"[{timestamp}] {message}\n")
    except Exception as e:
        print(f"FATAL: Could not write to log file {LOG_FILE}. Error: {e}")

def _ic_output_function(text):
    """Helper function for icecream output redirection to log file."""
    timestamp = datetime.datetime.now().strftime("%Y-%m-%d %H:%M:%S.%f")[:-3]
    with open(LOG_FILE, "a", encoding="utf-8") as f:
        f.write(f"[{timestamp}] ic | {text.strip()}\n")

def configure_icecream():
    """Configure icecream logging based on DevConfig settings."""
    if DevConfig.ENABLE_ICECREAM:
        try:
            from icecream import ic as _ic
            _ic.configureOutput(outputFunction=_ic_output_function, prefix='')
            write_log("icecream logging ENABLED and configured.")
            return _ic
        except ImportError:
            write_log("icecream not installed but ENABLE_ICECREAM is True. Using dummy function.")
            return lambda *args: args[0] if len(args) == 1 else args
    else:
        # This case is fallback, in case the log is not cleared.
        write_log("icecream logging DISABLED by DevConfig.")
        return lambda *args: args[0] if len(args) == 1 else args

# Initialize ic globally for other modules to import
ic = configure_icecream()