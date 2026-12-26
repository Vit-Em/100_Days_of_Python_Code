# main.py: the entry point that Buildozer / python-for-android requires. The app itself is Flash_Cards_v.0.6.0.py.
import os
import runpy

runpy.run_path(os.path.join(os.path.dirname(os.path.abspath(__file__)), "Flash_Cards_v.0.6.0.py"), run_name="__main__")
