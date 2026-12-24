"""Checks a directory that is about to become a public repository (plan A32). Reads only. Usage: python3 -I check_publish.py <dir>
Exit code 1 if anything is found. APK/AAB are never allowed; data (databases, dictionaries) is allowed only in DATA_HOME (private) and DEMO_HOME (public demo set), also inside build folders."""
import pathlib
import re
import sys

NEVER = {".git", ".venv", "_archive.keep", ".buildozer", "dictionaries_and_tools"}  # not published at all (031/.gitignore; dictionaries_and_tools = private repository)
SKIP_DIRS = NEVER | {".gradle", "build", ".idea", "_archive.keep.ignore", "test_logs_smartphone", "__pycache__", ".age"}  # no content scan
DATA_HOME = "dictionaries_and_tools/dictionaries/"  # the only place of private data (gitignored)
DEMO_HOME = "demo_dictionaries/"  # public demo dictionaries: data allowed, names and sizes still checked
BAD_NAME = re.compile(r"password|passwort|secret|token|\.jks$|\.keystore$|keystore\.properties|local\.properties|\.env$|id_rsa", re.I)
DATA_EXT = {".db", ".sqlite", ".sqlite3", ".csv", ".tsv", ".ods", ".xlsx", ".apk", ".aab"}
BAD_CONTENT = re.compile(rb"ghp_[A-Za-z0-9]{20,}|github_pat_[A-Za-z0-9_]{20,}|AKIA[0-9A-Z]{16}|-----BEGIN [A-Z ]*PRIVATE KEY-----")
MAX_BYTES = 2_000_000

root = pathlib.Path(sys.argv[1]).resolve()
found = []
for p in sorted(root.rglob("*")):
    parts = p.relative_to(root).parts
    rel = p.relative_to(root).as_posix()
    if not p.is_file() or set(parts) & NEVER or (rel + "/").startswith(DATA_HOME):
        continue
    size = p.stat().st_size
    if p.suffix.lower() in {".apk", ".aab"}:  # a package carries its database, possibly the full private one
        found.append((rel, "Android package: never published (may contain the private dictionaries)"))
        continue
    if p.name.startswith("achievements.") and p.read_bytes().count(b"\n") <= 1:  # results file of an app: header only is fine
        continue
    if p.suffix.lower() in DATA_EXT and not rel.startswith(DEMO_HOME):  # checked in build folders too: generated chunks and APKs carry the dictionaries
        found.append((rel, f"data file ({size} bytes): data lives only in {DATA_HOME} or {DEMO_HOME}"))
        continue
    if set(parts) & SKIP_DIRS:
        continue
    if BAD_NAME.search(p.name):
        found.append((rel, "name looks like a secret or local file"))
    elif size > MAX_BYTES:
        found.append((rel, f"big file: {size} bytes"))
    elif size < 5_000_000:
        try:
            if BAD_CONTENT.search(p.read_bytes()):
                found.append((rel, "contains a token or a private key"))
        except OSError:
            pass
for rel, why in found:
    print(f"{rel}: {why}")
print(f"{len(found)} finding(s) in {root}")
sys.exit(1 if found else 0)
