#!/usr/bin/env python3
from __future__ import annotations

import argparse
import re
from pathlib import Path


APP_SLUG_PATTERN = re.compile(r"^[a-z0-9][a-z0-9-]{1,48}[a-z0-9]$")
PACKAGE_PATTERN = re.compile(r"^[a-zA-Z][A-Za-z0-9_]*(\.[A-Za-z][A-Za-z0-9_]*)+$")


def validate_slug(value: str) -> str:
    if not APP_SLUG_PATTERN.fullmatch(value):
        raise argparse.ArgumentTypeError(
            "App slug must match ^[a-z0-9][a-z0-9-]{1,48}[a-z0-9]$",
        )
    return value


def validate_package(value: str) -> str:
    if not PACKAGE_PATTERN.fullmatch(value):
        raise argparse.ArgumentTypeError("Package name must be a dotted Java/Kotlin package")
    return value


def main() -> int:
    parser = argparse.ArgumentParser(description="Create a starter generated app folder")
    parser.add_argument("slug", type=validate_slug)
    parser.add_argument("package_name", type=validate_package)
    args = parser.parse_args()

    repo_root = Path(__file__).resolve().parents[2]
    app_dir = repo_root / "apps" / args.slug
    app_dir.mkdir(parents=True, exist_ok=False)
    (app_dir / "README.md").write_text(
        f"# {args.slug}\n\nPackage: `{args.package_name}`\n\nGenerated app placeholder.\n",
        encoding="utf-8",
    )
    (app_dir / "TODO.md").write_text(
        "\n".join(
            [
                "# App Generation TODO",
                "",
                "- Copy or instantiate template app modules once the module layout is finalized.",
                "- Set application ID and display name.",
                "- Add app-specific copy, branding, privacy links, and release config.",
                "- Verify managed-file manifest before publishing.",
                "",
            ],
        ),
        encoding="utf-8",
    )
    print(f"Created {app_dir.relative_to(repo_root)}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
