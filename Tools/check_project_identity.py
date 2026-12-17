#!/usr/bin/env python3
"""Keep the inherited product name only in central third-party and license files."""
from __future__ import annotations

from pathlib import Path
import re
import subprocess

ROOT = Path(__file__).resolve().parents[1]

def main() -> None:
    notice = (ROOT / "android/THIRD_PARTY_NOTICES.md").read_text(encoding="utf-8")
    original_source = re.search(r"(?m)^\[original-app-source\]: https://github\.com/[^/]+/([^/\s]+)\s*$", notice)
    if not original_source:
        raise SystemExit("Third-party declaration is missing its original source reference")
    upstream_product = original_source[1]
    inherited_name = re.compile(re.escape(upstream_product), re.IGNORECASE)
    reference_urls = {
        "https://github.com/xmz28/" + upstream_product,
        "https://github.com/xxjtong/" + upstream_product.lower() + "-kove/tree/e4c86510ca153a6c58661fb8ad434fca511242ac",
    }
    names = subprocess.check_output(
        ["git", "ls-files", "--cached", "--others", "--exclude-standard", "-z"], cwd=ROOT
    ).decode("utf-8").split("\0")
    errors = []
    references = 0
    for name in sorted(set(names) - {""}):
        path = ROOT / name
        if not path.is_file():
            continue
        if inherited_name.search(name):
            errors.append(f"{name}: inherited product name in filename")
        data = path.read_bytes()
        if b"\0" in data:
            continue
        try:
            content = data.decode("utf-8-sig")
        except UnicodeDecodeError:
            continue
        for number, line in enumerate(content.splitlines(), 1):
            if not inherited_name.search(line):
                continue
            without_source_links = re.sub(
                r"https://[^\s)]+", lambda match: "" if match[0] in reference_urls else match[0], line
            ).replace(f"[{upstream_product}][original-app-source]", "")
            if name == "android/THIRD_PARTY_NOTICES.md" and not inherited_name.search(without_source_links):
                references += 1
            else:
                errors.append(f"{name}:{number}: inherited product name outside source/legal references")
    if errors:
        raise SystemExit("\n".join(errors))
    print(f"PASS: inherited product name appears only in {references} original-source citation lines; zero matches elsewhere")


if __name__ == "__main__":
    main()
