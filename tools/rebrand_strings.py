#!/usr/bin/env python3
"""Replace the Firefox name in user-visible Android strings.

Usage: rebrand_strings.py <firefox source dir> <app name>

Runs over every locale at apply time rather than living in a patch, so new
upstream strings are picked up automatically. Names of Mozilla's own services
(Firefox Suggest, Relay, ...) are left alone. Safe to run twice.
"""
import re
import sys
from pathlib import Path

ROOTS = ["mobile/android/fenix/app/src/main/res", "mobile/android/fenix/app/src/release/res",
         "mobile/android/android-components/components"]
SERVICES = r"Suggest|Relay|Focus|Labs|Sync|Account|Accounts|Terms|Nightly|Beta"
NAME = re.compile(rf"Firefox(?![\s\u00a0]+(?:{SERVICES})\b)")
# Comments and tags (which hold resource names) are kept; only text is edited.
MARKUP = re.compile(r"(<!--.*?-->|<!\[CDATA\[|\]\]>|<[^>]*>)", re.S)
ABOUT = re.compile(r'[ \t]*<string name="about_content"[^>]*>.*?</string>\n?', re.S)


def rebrand(text, app_name):
    parts = MARKUP.split(text)
    return "".join(p if i % 2 else NAME.sub(app_name, p) for i, p in enumerate(parts))


def main():
    src, app_name = Path(sys.argv[1]), sys.argv[2]
    changed = 0
    for root in ROOTS:
        for path in sorted((src / root).rglob("*strings.xml")):
            if "/res/values" not in path.as_posix() or "/src/test" in path.as_posix():
                continue
            before = path.read_text(encoding="utf-8")
            after = rebrand(before, app_name)
            # The translated "produced by Mozilla" credit is untrue for a fork;
            # drop it so all locales use the patched English text.
            if "/res/values-" in path.as_posix():
                after = ABOUT.sub("", after)
            if after != before:
                path.write_text(after, encoding="utf-8")
                changed += 1
    print(f"Rebranded strings in {changed} files")
    if not changed:
        print("  (nothing left to change)")


if __name__ == "__main__":
    main()
