#!/usr/bin/env python3
"""Check DriveCast support identity, document navigation and generated references."""
from __future__ import annotations

import json
from pathlib import Path
import re
import subprocess
import sys
from urllib.parse import unquote, urlsplit

ROOT = Path(__file__).resolve().parents[1]
REPOSITORY = "https://github.com/CyrinZhou/DriveCast"


def main() -> None:
    errors: list[str] = []
    root_readmes = {"README.md", "README.en.md"}
    for path in ROOT.glob("*.md"):
        if path.name not in root_readmes:
            errors.append(f"Detailed Markdown belongs under docs/: {path.name}")
    excluded = ("Vendor/", "Sources/", "ThirdParty/", ".local/", ".git/", ".openidea/")
    documents = [p for p in ROOT.rglob("*.md")
                 if not p.relative_to(ROOT).as_posix().startswith(excluded)
                 and not any(part in {"build", ".gradle", ".kotlin", ".idea"} for part in p.parts)]
    for path in documents:
        text = re.sub(r"(?ms)^```.*?^```[^\n]*", "", path.read_text(encoding="utf-8"))
        for match in re.finditer(r'\[[^\]\n]*\]\(([^\s)]+)(?:\s+[^)]*)?\)|(?:src|href)="([^"\n]+)"', text):
            target = next(value for value in match.groups() if value).strip("<>")
            local = unquote(target.split("#", 1)[0])
            if local and ":" not in local and not (path.parent / local).exists():
                errors.append(f"{path.relative_to(ROOT)}: missing local target {local}")

    # These are navigation/data endpoints, not original code or license attributions.
    active = [".github/FUNDING.yml", "App/AppReleaseService.swift", "App/SupporterDirectory.swift",
              "App/ReceiverViewController.swift", "App/SupportViews.swift",
              "android/app/src/main/java/com/cyrin/drivecast/AndroidUpdates.kt",
              "android/app/src/main/java/com/cyrin/drivecast/ProjectionContent.kt"]
    for name in active:
        text = (ROOT / name).read_text(encoding="utf-8")
        for url in re.findall(r'https://[^\s"<>]+', text):
            parsed = urlsplit(url)
            if parsed.netloc in {"github.com", "api.github.com", "raw.githubusercontent.com"}:
                if "/CyrinZhou/DriveCast" not in parsed.path and "\\(login)" not in url:
                    errors.append(f"{name}: foreign project navigation/data URL {url}")

    funding = (ROOT / ".github/FUNDING.yml").read_text(encoding="utf-8")
    if REPOSITORY + "/blob/master/docs/SUPPORT.md" not in funding:
        errors.append("GitHub Sponsor must use the current support guide")
    support = (ROOT / "App/SupportViews.swift").read_text(encoding="utf-8")
    if 'static let email = "cyrin.zhou@foxmail.com"' not in support or "qr.alipay.com/" in support:
        errors.append("Inherited support views must use the current email and bundled supplied codes")
    directory = json.loads((ROOT / "App/Support/supporters.json").read_text(encoding="utf-8"))
    if directory.get("product") != "DriveCast" or directory.get("schema_version") != 2:
        errors.append("Supporter data must declare the DriveCast product")
    for person in directory.get("supporters", []):
        if set(person) != {"id", "name", "color"}:
            errors.append("Public supporter entries must contain only id, name and color")
    for name in ["USER-GUIDE.md", "FAQ.md", "PERMISSIONS.md", "SUPPORT.md"]:
        if name not in (ROOT / "docs/README.md").read_text(encoding="utf-8"):
            errors.append("Documentation index is missing " + name)

    if errors:
        raise SystemExit("\n".join(errors))
    subprocess.run([sys.executable, str(ROOT / "Tools/check_project_identity.py")], check=True)
    subprocess.run([sys.executable, str(ROOT / "Tools/sync_vehicle_docs.py"), "--check"], check=True)
    print(f"PASS: {len(documents)} Markdown documents, current support endpoints and independent supporter data")


if __name__ == "__main__":
    main()
