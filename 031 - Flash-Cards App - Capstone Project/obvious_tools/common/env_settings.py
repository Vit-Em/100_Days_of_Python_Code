"""Settings and secrets of all tools from one file: 031/.env (template 031/.env.example). Knows no paths (see data_paths.py).

Real environment variables win over .env. Secret values are never printed.
  from env_settings import get, require
  python3 env_settings.py         self-check: lists which names of .env.example are set (not their values)
"""
import os
import pathlib
import sys

ROOT = next(p for p in pathlib.Path(__file__).resolve().parents if (p / ".env.example").exists())  # 031: first folder up with .env.example (project and repository) -> 031
ENV_FILE = pathlib.Path(os.environ.get("FLASHCARDS_ENV") or ROOT / ".env")
SECRET = ("KEY", "SECRET", "TOKEN", "PASSWORD")  # parts of names whose values are never printed


def parse(text):
    """KEY=VALUE lines; '#' comments and blank lines skipped; optional quotes around the value removed."""
    out = {}
    for line in text.splitlines():
        line = line.strip()
        if not line or line.startswith("#") or "=" not in line:
            continue
        k, v = line.split("=", 1)
        v = v.strip()
        if len(v) > 1 and v[0] == v[-1] and v[0] in "'\"":
            v = v[1:-1]
        out[k.strip()] = v
    return out


FILE = parse(ENV_FILE.read_text(encoding="utf-8")) if ENV_FILE.exists() else {}


def get(name, default=""):
    return os.environ.get(name) or FILE.get(name) or default


def require(name):
    value = get(name)
    if not value:
        sys.exit(f"{name} is not set: add it to {ENV_FILE} (see .env.example)")
    return value


def is_secret(name):
    return any(s in name.upper() for s in SECRET)


def _selfcheck():
    sample = parse("# c\n\nA=1\nB = 'x=y'\nC=\"q\"\nbad line\n")
    assert sample == {"A": "1", "B": "x=y", "C": "q"}, sample
    assert is_secret("DEEPL_AUTH_KEY") and not is_secret("GIT_TARGET_REPO")
    for name in parse((ROOT / ".env.example").read_text(encoding="utf-8")):
        print(f"{'set ' if get(name) else 'EMPTY'}  {name}")
    print(f"env file: {ENV_FILE} ({'found' if ENV_FILE.exists() else 'missing'})")


if __name__ == "__main__":
    _selfcheck()
