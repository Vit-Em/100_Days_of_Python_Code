# side_programs — debug logger of the app (v.0.6.1)

`icecream_logger.py` is part of the app, not a separate tool: it is imported at start by
`Flash_Cards_v.0.6.1.py`, `modules/flashcard_logic.py` and `modules/flashcard_cloud_data_handler.py`
(`from side_programs.icecream_logger import debug_log`). Without this folder the app does not start.
That is why it stays in the branch and is not collected into `dictionaries_and_tools/tools/`.

What it does: `debug_log` prints calls and values with the `icecream` package, each line with a millisecond
timestamp, to the console and to `_logs/icecream_log_<start time>.log` next to `Flash_Cards_v.0.6.1.py` (one file per session).

v.0.6.0 and v.0.6.1 hold the same file (byte-identical), because each branch must run on its own.

Fixed 23.12.2026 in v.0.6.0: its `buildozer.spec` no longer excludes `side_programs` and lists `icecream` with its dependencies.
