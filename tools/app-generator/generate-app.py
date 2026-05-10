#!/usr/bin/env python3
from __future__ import annotations

import argparse
import re
import shutil
from pathlib import Path


APP_SLUG_PATTERN = re.compile(r"^[a-z0-9][a-z0-9-]{1,48}[a-z0-9]$")
PACKAGE_PATTERN = re.compile(r"^[a-zA-Z][A-Za-z0-9_]*(\.[A-Za-z][A-Za-z0-9_]*)+$")
TEMPLATE_BASE_PACKAGE = "de.robertglas.apps.template"
TEMPLATE_APP_ID = "template"
TEMPLATE_DISPLAY_NAME = "AppFactory Template"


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


def slug_to_display_name(slug: str) -> str:
    return " ".join(part.capitalize() for part in slug.split("-"))


def include_lines_for_slug(slug: str) -> list[str]:
    return [
        f'include(":apps:{slug}:app")',
        f'include(":apps:{slug}:feature:onboarding")',
        f'include(":apps:{slug}:feature:home")',
        f'include(":apps:{slug}:feature:settings")',
        f'include(":apps:{slug}:domain:model")',
        f'include(":apps:{slug}:domain:usecase")',
        f'include(":apps:{slug}:data:repository")',
        f'include(":apps:{slug}:data:local")',
        f'include(":apps:{slug}:navigation")',
        f'include(":apps:{slug}:config")',
    ]


def copy_template_modules(template_dir: Path, app_dir: Path) -> None:
    shutil.copytree(
        template_dir,
        app_dir,
        dirs_exist_ok=False,
        ignore=shutil.ignore_patterns("build", ".gradle", ".kotlin"),
    )


def replace_text_in_files(app_dir: Path, slug: str, package_name: str) -> None:
    display_name = slug_to_display_name(slug)
    replacements = {
        TEMPLATE_BASE_PACKAGE: package_name,
        f'appId = "{TEMPLATE_APP_ID}"': f'appId = "{slug}"',
        f'displayName = "{TEMPLATE_DISPLAY_NAME}"': f'displayName = "{display_name}"',
    }
    for path in app_dir.rglob("*"):
        if not path.is_file():
            continue
        if path.suffix not in {".kt", ".kts", ".xml", ".md", ".txt"}:
            continue
        text = path.read_text(encoding="utf-8")
        updated = text
        for old, new in replacements.items():
            updated = updated.replace(old, new)
        if updated != text:
            path.write_text(updated, encoding="utf-8")


def relocate_kotlin_package_dirs(app_dir: Path, package_name: str) -> None:
    old_parts = TEMPLATE_BASE_PACKAGE.split(".")
    new_parts = package_name.split(".")
    for src_dir in app_dir.rglob("src"):
        source_set_dirs = [path for path in src_dir.iterdir() if path.is_dir()]
        for source_set_dir in source_set_dirs:
            kotlin_root = source_set_dir / "kotlin"
            if not kotlin_root.exists():
                continue
            old_dir = kotlin_root.joinpath(*old_parts)
            if not old_dir.exists():
                continue
            new_dir = kotlin_root.joinpath(*new_parts)
            new_dir.parent.mkdir(parents=True, exist_ok=True)
            shutil.move(str(old_dir), str(new_dir))
            cleanup_dir = old_dir.parent
            while cleanup_dir != kotlin_root and cleanup_dir.exists() and not any(cleanup_dir.iterdir()):
                cleanup_dir.rmdir()
                cleanup_dir = cleanup_dir.parent


def write_app_readme(app_dir: Path, slug: str, package_name: str) -> None:
    app_dir.joinpath("README.md").write_text(
        "\n".join(
            [
                f"# {slug}",
                "",
                f"Package: `{package_name}`",
                "",
                "Generated from `apps/template-app/**`.",
                "",
            ],
        ),
        encoding="utf-8",
    )


def write_todo(app_dir: Path, slug: str) -> None:
    include_lines = include_lines_for_slug(slug)
    app_dir.joinpath("TODO.md").write_text(
        "\n".join(
            [
                "# App Generation TODO",
                "",
                "1. Add these module includes to `settings.gradle.kts`:",
                "",
                "```kotlin",
                *include_lines,
                "```",
                "",
                "2. Verify `applicationId`, display name, and app-specific copy.",
                "3. Add privacy links, support links, and release config.",
                (
                    "4. Run `./gradlew test`, "
                    f"`./gradlew :apps:{slug}:app:assembleDebug`, and "
                    f"`./gradlew :apps:{slug}:app:validateDebugScreenshotTest` "
                    f"after recording references with `./gradlew :apps:{slug}:app:updateDebugScreenshotTest`."
                ),
                "5. Verify managed-file manifest before publishing.",
                "",
            ],
        ),
        encoding="utf-8",
    )


def main() -> int:
    parser = argparse.ArgumentParser(description="Create a generated app folder from template modules")
    parser.add_argument("slug", type=validate_slug)
    parser.add_argument("package_name", type=validate_package)
    args = parser.parse_args()

    repo_root = Path(__file__).resolve().parents[2]
    template_dir = repo_root / "apps" / "template-app"
    if not template_dir.exists():
        raise SystemExit("Template app directory is missing: apps/template-app")

    app_dir = repo_root / "apps" / args.slug
    if app_dir.exists():
        raise SystemExit(f"Target app directory already exists: apps/{args.slug}")

    copy_template_modules(template_dir, app_dir)
    replace_text_in_files(app_dir, args.slug, args.package_name)
    relocate_kotlin_package_dirs(app_dir, args.package_name)
    write_app_readme(app_dir, args.slug, args.package_name)
    write_todo(app_dir, args.slug)

    includes = "\n".join(include_lines_for_slug(args.slug))
    print(f"Created {app_dir.relative_to(repo_root)}")
    print("Add module includes to settings.gradle.kts:")
    print(includes)
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
