# -*- coding: utf-8 -*-
import sys
import os
import functools
from datetime import datetime
from icecream import ic

# --- Configuration ---

# Determine paths relative to this script
CURRENT_DIR = os.path.dirname(os.path.abspath(__file__))
PROJECT_ROOT = os.path.dirname(CURRENT_DIR)  # Parent of side_programs is v.0.6.0
LOG_DIR = os.path.join(PROJECT_ROOT, "_logs")

# Ensure log directory exists
os.makedirs(LOG_DIR, exist_ok=True)

# Generate a unique log filename based on the script start time
session_timestamp = datetime.now().strftime("%Y%m%d_%H%M%S")
LOG_FILE = os.path.join(LOG_DIR, f"icecream_log_{session_timestamp}.log")

def timestamped_logger(text):
    """
    Custom output function for icecream.
    Prepends a millisecond-precision timestamp to the output and writes
    it to both the console and the log file.
    """
    # Get current time with milliseconds
    now = datetime.now().strftime("%Y-%m-%d %H:%M:%S.%f")[:-3]
    
    # Ensure text ends with newline for file writing/console printing
    if not text.endswith('\n'):
        text += '\n'
    
    # Format the log entry
    entry = f"[{now}] {text}"
    
    # 1. Print to Console (end='' because text already has newline)
    print(entry, end='') 
    
    # 2. Append to Log File
    try:
        with open(LOG_FILE, "a", encoding="utf-8") as f:
            f.write(entry)
    except Exception as e:
        print(f"\n[Error] Could not write to log file: {e}", file=sys.stderr)

# Configure icecream to use our custom logger and include context (filename:line)
ic.configureOutput(
    prefix='ic| ',
    outputFunction=timestamped_logger,
    includeContext=True
)

# --- Decorator ---

def debug_log(func):
    """
    Decorator to log function entry, arguments, and return value 
    using the timestamped IceCream logger.
    """
    @functools.wraps(func)
    def wrapper(*args, **kwargs):
        # Format arguments for logging
        arg_strs = [repr(a) for a in args]
        kwarg_strs = [f"{k}={repr(v)}" for k, v in kwargs.items()]
        func_signature = f"{func.__name__}({', '.join(arg_strs + kwarg_strs)})"
        
        # Log Entry
        ic(f"ENTER: {func_signature}")
        
        try:
            # Execute the function
            result = func(*args, **kwargs)
            
            # Log Exit with Result
            ic(f"EXIT:  {func.__name__} returned {repr(result)}")
            return result
            
        except Exception as e:
            # Log Exception
            ic(f"ERROR: {func.__name__} raised {type(e).__name__}: {e}")
            raise
    return wrapper

# --- Demonstration / Test Logic ---

def run_icecream_test():
    """
    Executes a series of icecream calls to demonstrate the logging capability.
    """
    print("--- Starting IceCream Logger Test ---")
    print(f"Logs will be saved to: {LOG_FILE}\n")

    # 1. Direct Usage
    ic("Direct logging works as before")

    # 2. Decorator Usage
    @debug_log
    def calculate_hypotenuse(a, b):
        import math
        return math.sqrt(a**2 + b**2)

    @debug_log
    def divide(x, y):
        return x / y

    # Test decorated functions
    calculate_hypotenuse(3, 4)
    
    try:
        divide(10, 0)
    except ZeroDivisionError:
        pass  # Expected

    print(f"\n--- Test Complete. Check {LOG_FILE} ---")

if __name__ == "__main__":
    run_icecream_test()
