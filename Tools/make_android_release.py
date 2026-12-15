#!/usr/bin/env python3
"""Validate a signed DriveCast APK and prepare its public assets and update.json."""
from __future__ import annotations

import argparse
import hashlib
import json
import os
from pathlib import Path
import re
import shutil
import subprocess

APPLICATION_ID = "com.cyrin.drivecast"


def android_tools(sdk: Path) -> tuple[Path, Path]:
    versions = [p for p in (sdk / "build-tools").iterdir() if p.is_dir() and re.fullmatch(r"[0-9.]+", p.name)]
    directory = max(versions, key=lambda p: tuple(int(x) for x in p.name.split(".")))
    return directory / ("aapt.exe" if os.name == "nt" else "aapt"), directory / ("apksigner.bat" if os.name == "nt" else "apksigner")


def metadata(apk: Path, sdk: Path) -> dict:
    aapt, apksigner = android_tools(sdk)
    badging = subprocess.check_output([str(aapt), "dump", "badging", str(apk)], text=True, encoding="utf-8")
    package = re.search(r"^package: name='([^']+)' versionCode='(\d+)' versionName='([^']+)'", badging, re.M)
    if not package or package[1] != APPLICATION_ID:
        raise ValueError("APK application ID must be " + APPLICATION_ID)
    if "application-debuggable" in badging:
        raise ValueError("Public release APK must not be debuggable")
    version, code = package[3], int(package[2])
    if not re.fullmatch(r"\d+\.\d+\.\d+", version) or code < 1:
        raise ValueError("Invalid version name or versionCode")
    sdk_match = re.search(r"^sdkVersion:'(\d+)'", badging, re.M)
    minimum = int(sdk_match[1]) if sdk_match else 0
    if minimum < 26:
        raise ValueError("DriveCast requires Android API 26 or newer")
    verified = subprocess.check_output([str(apksigner), "verify", "--verbose", "--print-certs", str(apk)],
                                       text=True, encoding="utf-8", errors="replace")
    certificates = re.findall(r"certificate SHA-256 digest: ([0-9a-fA-F]{64})", verified)
    if len(certificates) != 1 or "CN=Android Debug" in verified:
        raise ValueError("Public APK must use exactly one dedicated release signing certificate")
    with apk.open("rb") as stream:
        sha256 = hashlib.file_digest(stream, "sha256").hexdigest()
    return dict(schemaVersion=1, product="DriveCast", platform="android", applicationId=APPLICATION_ID,
                versionName=version, versionCode=code, buildNumber=code - 1, minSdk=minimum,
                releaseTag="android-v" + version, apkName=f"DriveCast-Android-{version}.apk",
                size=apk.stat().st_size, sha256=sha256,
                certificateSha256=certificates[0].lower())


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("apk", type=Path)
    parser.add_argument("--notes", type=Path, required=True)
    parser.add_argument("--notes-en", type=Path)
    parser.add_argument("--output-dir", type=Path, required=True)
    parser.add_argument("--sdk", type=Path, default=os.environ.get("ANDROID_HOME") or os.environ.get("ANDROID_SDK_ROOT"))
    parser.add_argument("--tag", help="Optional expected Git tag, checked against the final APK")
    args = parser.parse_args()
    if not args.sdk:
        parser.error("Set ANDROID_HOME or pass --sdk")
    info = metadata(args.apk, args.sdk)
    if args.tag and args.tag != info["releaseTag"]:
        parser.error("Git tag does not match the APK version")
    info["notes"] = args.notes.read_text(encoding="utf-8").strip()
    if not info["notes"]:
        parser.error("Release notes must not be empty")
    if args.notes_en:
        info["notesEn"] = args.notes_en.read_text(encoding="utf-8").strip()
    args.output_dir.mkdir(parents=True, exist_ok=True)
    target = args.output_dir / info["apkName"]
    if args.apk.resolve() != target.resolve():
        shutil.copyfile(args.apk, target)
    (args.output_dir / "update.json").write_text(json.dumps(info, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    (args.output_dir / (info["apkName"] + ".sha256")).write_text(
        f"{info['sha256']}  {info['apkName']}\n", encoding="ascii")
    (args.output_dir / "signing-certificate-sha256.txt").write_text(
        f"Application ID: {APPLICATION_ID}\nCertificate SHA-256: {info['certificateSha256']}\n", encoding="ascii")
    print(f"Prepared {info['releaseTag']}, build {info['buildNumber']}, versionCode {info['versionCode']}")
    print(f"APK SHA-256: {info['sha256']}")


if __name__ == "__main__":
    main()
