# PoT_34aGWO.py
import tkinter as tk
from tkinter import messagebox
import traceback

# Decouple logging from the GUI. Import tracing functions first.
from modules.pot_tracing import write_log, configure_icecream

# Now import the GUI
from modules.pot_gui import ExamPrepApp


def global_exception_handler(exc_type, exc_value, exc_traceback, *args):
    """Custom global exception handler for Tkinter and general exceptions."""
    try:
        exc_name = exc_type.__name__
    except AttributeError:
        exc_name = str(exc_type)
        
    error_message = f"An unexpected error occurred: {exc_value}\n\n" \
                    f"Please contact support with the following details:\n" \
                    f"Type: {exc_name}\n" \
                    f"Value: {exc_value}\n" \
                    f"A detailed log has been saved."
    
    # Log the full traceback, with a fallback for non-standard exceptions like TclError
    try:
        detailed_log = "".join(traceback.format_exception(exc_type, exc_value, exc_traceback))
    except AttributeError:
        detailed_log = f"Exception Type: {exc_name}\nValue: {exc_value}\n(No standard traceback available)"
    
    write_log(f"GLOBAL EXCEPTION CAUGHT:\n{detailed_log}")
    
    # Display error message to the user
    messagebox.showerror("Application Error", error_message)


if __name__ == "__main__":
    # Configure logging immediately, before any other part of the app runs.
    configure_icecream()
    
    # Create the root window FIRST and set the exception handler on it.
    root = tk.Tk()
    root.report_callback_exception = global_exception_handler
    root.withdraw()  # Hide the root window until the app is ready.

    try:
        app = ExamPrepApp(root)  # Pass the configured root to the app
        app.run()
    except Exception as e:
        # Catch any exceptions that occur outside the Tkinter event loop
        global_exception_handler(type(e), e, e.__traceback__)
