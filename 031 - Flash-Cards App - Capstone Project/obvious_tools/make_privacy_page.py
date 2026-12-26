"""The privacy policy as one static page for GitHub Pages (served from the docs/ folder of the v.6 repository).
Source: materials/play_store/privacy_policy.md (the only text to edit). Output: docs/privacy.html (+ docs/.nojekyll).
Public address after publishing: https://<user>.github.io/<repo>/privacy.html — this goes into Play Console and the F-Droid metadata.
Run: python3 -I make_privacy_page.py"""
import html
import pathlib
import sys

import markdown
from markdown.extensions.toc import slugify_unicode

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parent / "common"))  # -I drops the script dir
from data_paths import APP  # noqa: E402

SRC = APP / "materials" / "play_store" / "privacy_policy.md"
DOCS = APP / "docs"

# day palette of the app (app/src/main/java/com/flashcards/ui/Color.kt): PaperLight, InkLight, SageCard, RightTextLight
PAGE = """<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>{title}</title>
<style>
  body {{ margin: 0; background: #FAF7F2; color: #262B28; font: 17px/1.55 system-ui, -apple-system, "Segoe UI", Roboto, sans-serif; }}
  main {{ max-width: 44rem; margin: 0 auto; padding: 1.5rem 1.25rem 3rem; }}
  h1 {{ font-size: 1.7rem; line-height: 1.2; }}
  h2 {{ margin-top: 2.5rem; padding-top: 1rem; border-top: 2px solid #C9D6C0; }}
  a {{ color: #345C40; }}
  li {{ margin: 0.4rem 0; }}
</style>
</head>
<body>
<main>
{body}
</main>
</body>
</html>
"""


def page(text):
    title = text.splitlines()[0].lstrip("# ").strip()
    body = markdown.markdown(text, extensions=["toc"], extension_configs={"toc": {"slugify": slugify_unicode}})
    return PAGE.format(title=html.escape(title), body=body)


def self_check(result):
    # the language links at the top must point to headings that exist on the page
    for anchor in ("datenschutzerklärung", "политика-конфиденциальности"):
        assert f'href="#{anchor}"' in result and f'id="{anchor}"' in result, anchor
    assert "Effective date" in result and "<script" not in result


def main():
    result = page(SRC.read_text(encoding="utf-8"))
    self_check(result)
    DOCS.mkdir(exist_ok=True)
    (DOCS / "privacy.html").write_text(result, encoding="utf-8")
    (DOCS / ".nojekyll").touch()  # GitHub Pages serves the folder as it is
    print(DOCS / "privacy.html", len(result), "bytes")


if __name__ == "__main__":
    main()
