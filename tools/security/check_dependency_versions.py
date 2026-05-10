#!/usr/bin/env python3
from __future__ import annotations

import argparse
import re
import sys
import tomllib
from pathlib import Path
from typing import Any


DYNAMIC_VERSION_PATTERNS = (
    re.compile(r"\+"),
    re.compile(r"latest\.(release|integration)", re.IGNORECASE),
)


def _is_dynamic_or_snapshot(version: str) -> bool:
    if version.upper().endswith("-SNAPSHOT"):
        return True
    return any(pattern.search(version) for pattern in DYNAMIC_VERSION_PATTERNS)


def find_dependency_version_issues(data: dict[str, Any]) -> list[str]:
    issues: list[str] = []

    versions = data.get("versions", {})
    if isinstance(versions, dict):
        for name, raw in versions.items():
            if isinstance(raw, str) and _is_dynamic_or_snapshot(raw):
                issues.append(f"versions.{name} uses disallowed value: {raw}")

    libraries = data.get("libraries", {})
    if isinstance(libraries, dict):
        for name, cfg in libraries.items():
            if not isinstance(cfg, dict):
                continue
            version = cfg.get("version")
            if isinstance(version, str) and _is_dynamic_or_snapshot(version):
                issues.append(f"libraries.{name}.version uses disallowed value: {version}")

    plugins = data.get("plugins", {})
    if isinstance(plugins, dict):
        for name, cfg in plugins.items():
            if not isinstance(cfg, dict):
                continue
            version = cfg.get("version")
            if isinstance(version, str) and _is_dynamic_or_snapshot(version):
                issues.append(f"plugins.{name}.version uses disallowed value: {version}")

    return issues


def run(path: Path) -> int:
    data = tomllib.loads(path.read_text(encoding="utf-8"))
    issues = find_dependency_version_issues(data)
    if issues:
        print("Dependency version baseline scan failed:")
        for issue in issues:
            print(f"- {issue}")
        return 1

    print("Dependency version baseline scan passed.")
    return 0


def main() -> int:
    parser = argparse.ArgumentParser(description="Checks for dynamic or snapshot dependency versions.")
    parser.add_argument(
        "--versions-file",
        default="gradle/libs.versions.toml",
        help="Path to libs.versions.toml",
    )
    args = parser.parse_args()

    return run(Path(args.versions_file))


if __name__ == "__main__":
    sys.exit(main())
