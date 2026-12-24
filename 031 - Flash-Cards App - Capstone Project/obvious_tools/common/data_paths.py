"""Where everything is: the one data host (all databases and dictionaries of all versions), the apps, the archive.

Data host: <DATA> = FLASHCARDS_DATA or 031/dictionaries_and_tools/dictionaries (private). Layout, the same for the
full data and the public demo <DEMO> = <DATA>/demo:
  <data>/v.0/<version>/data/*.csv     dictionaries of the old Kivy apps v.0.x
  <data>/v.1/{dictionaries,tests}/    data of v.1 (PoT 34a), incl. pos_categories.csv
  <data>/v.6/db/databases/dictionaries.db   the SQLite database of v.6 (Room createFromAsset)
  <data>/v.6/{sources,sources_new,review,filters}/   inputs of build_db.py
Settings and secrets: env_settings.py.
  from data_paths import DATA, DB, ...
  python3 data_paths.py NAME      prints one path of this file, or a non-secret setting of .env (for shell scripts)
"""
import pathlib
import sys

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parent))  # -I drops the script dir (CLI use)
from env_settings import ROOT, get, is_secret, require  # noqa: E402

DATA = pathlib.Path(get("FLASHCARDS_DATA") or ROOT / "dictionaries_and_tools" / "dictionaries")
DEMO = pathlib.Path(get("FLASHCARDS_DEMO") or ROOT / "demo_dictionaries")  # public demo set, in the open repository
APP = pathlib.Path(get("FLASHCARDS_APP") or ROOT / "v.6" / "v.6.0.0")  # Android Studio project of v.6
ARCHIVE = pathlib.Path(get("FLASHCARDS_ARCHIVE") or ROOT / "_archive.keep")  # backups of code (data backups: DATA/archive)
DB_ASSET = pathlib.PurePosixPath("databases/dictionaries.db")  # inside the app assets and inside <data>/v.6/db/


def db_of(data):
    """The v.6 database of a data folder (DATA or DEMO, same layout)."""
    return data / "v.6" / "db" / DB_ASSET


def v0_data(data, version):
    """The dictionary folder of an old app v.0.x in a data folder."""
    return data / "v.0" / version / "data"


V6 = DATA / "v.6"
SOURCES = V6 / "sources"
SOURCES_NEW = V6 / "sources_new"
REVIEW = V6 / "review"
CHUNKS = V6 / "chunks"
LISTS = SOURCES / "lists.csv"
DB = db_of(DATA)
DEMO_DB = db_of(DEMO)
WORD_FILTERS = pathlib.Path(get("FLASHCARDS_WORD_FILTERS") or V6 / "filters" / "word_filters.json")  # private content filter
POS_CATEGORIES = DATA / "v.1" / "pos_categories.csv"  # part-of-speech text -> categories (read by build_db.py)
RAW = DATA / "raw"
CORPUS = RAW / "freq2025"
DOWNLOADS = RAW / "downloads"
WORK = pathlib.Path(get("FLASHCARDS_WORK") or DATA / "v.0" / "work")  # inputs and outputs of the v.0 pipeline (see its README.md)
APK_STAGING = APP / "app" / "build" / "outputs" / "apk" / "staging" / "app-staging.apk"  # Gradle output, default of check_apk.py


def _cli(args):
    if len(args) != 1:
        sys.exit(__doc__)
    name = args[0]
    if is_secret(name):
        sys.exit(f"{name}: secrets are not printed")
    value = globals().get(name)
    print(value if isinstance(value, pathlib.PurePath) else require(name))


if __name__ == "__main__":
    _cli(sys.argv[1:])
