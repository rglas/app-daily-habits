#!/usr/bin/env python3
from __future__ import annotations

import argparse
import hashlib
import json
import os
from collections import defaultdict
from dataclasses import dataclass
from datetime import datetime, timezone
from pathlib import Path


CHECKSUM_SUFFIXES = {".sha1", ".sha256", ".md5"}


@dataclass(frozen=True)
class ArtifactFile:
    path: str
    sha256: str
    size: int


@dataclass(frozen=True)
class ArtifactCoordinates:
    group_id: str
    artifact_id: str
    version: str
    files: tuple[ArtifactFile, ...]


def sha256_for_file(path: Path) -> str:
    digest = hashlib.sha256()
    with path.open("rb") as fh:
        for chunk in iter(lambda: fh.read(65536), b""):
            digest.update(chunk)
    return digest.hexdigest()


def is_checksum_file(path: Path) -> bool:
    if path.suffix in CHECKSUM_SUFFIXES:
        return True
    return path.name.endswith(".asc")


def discover_artifacts(maven_repo: Path) -> list[ArtifactCoordinates]:
    grouped: dict[tuple[str, str, str], list[ArtifactFile]] = defaultdict(list)

    for path in sorted(maven_repo.rglob("*"), key=lambda item: item.as_posix()):
        if not path.is_file() or is_checksum_file(path):
            continue
        rel_parts = path.relative_to(maven_repo).parts
        if len(rel_parts) < 4:
            continue
        group_parts = rel_parts[:-3]
        artifact_id = rel_parts[-3]
        version = rel_parts[-2]
        group_id = ".".join(group_parts)
        if not group_id or not artifact_id or not version:
            continue
        grouped[(group_id, artifact_id, version)].append(
            ArtifactFile(
                path=path.relative_to(maven_repo).as_posix(),
                sha256=sha256_for_file(path),
                size=path.stat().st_size,
            ),
        )

    records: list[ArtifactCoordinates] = []
    for (group_id, artifact_id, version), files in sorted(grouped.items()):
        records.append(
            ArtifactCoordinates(
                group_id=group_id,
                artifact_id=artifact_id,
                version=version,
                files=tuple(sorted(files, key=lambda file: file.path)),
            ),
        )
    return records


def build_provenance_manifest(
    *,
    template_commit: str,
    platform_version: str,
    source_repo: str,
    maven_repo: Path,
) -> dict[str, object]:
    artifacts = discover_artifacts(maven_repo)
    if not artifacts:
        raise FileNotFoundError(f"No published artifacts found under {maven_repo}")
    return {
        "schemaVersion": 1,
        "publishedAt": datetime.now(timezone.utc).isoformat(timespec="seconds"),
        "templateCommit": template_commit,
        "platformVersion": platform_version,
        "sourceRepo": source_repo,
        "mavenRepository": str(maven_repo),
        "artifacts": [
            {
                "groupId": artifact.group_id,
                "artifactId": artifact.artifact_id,
                "version": artifact.version,
                "files": [
                    {
                        "path": file.path,
                        "sha256": file.sha256,
                        "size": file.size,
                    }
                    for file in artifact.files
                ],
            }
            for artifact in artifacts
        ],
    }


def write_provenance_manifest(output: Path, provenance: dict[str, object]) -> None:
    output.parent.mkdir(parents=True, exist_ok=True)
    output.write_text(json.dumps(provenance, indent=2) + "\n", encoding="utf-8")


def parse_args() -> argparse.Namespace:
    parser = argparse.ArgumentParser(
        description="Create a provenance manifest for artifacts published into build/local-maven-repo",
    )
    parser.add_argument("--repo-root", default=".", help="Repository root containing build/local-maven-repo")
    parser.add_argument(
        "--maven-repo",
        default="",
        help="Explicit Maven repository path; defaults to <repo-root>/build/local-maven-repo",
    )
    parser.add_argument(
        "--output",
        default="",
        help="Output provenance JSON path; defaults to <repo-root>/build/reports/artifacts/promotion-provenance.json",
    )
    parser.add_argument("--template-commit", required=True, help="Template commit used to produce the artifacts")
    parser.add_argument(
        "--platform-version",
        default=os.getenv("APPFACTORY_PLATFORM_VERSION", "0.1.0-local-SNAPSHOT"),
        help="Published platform version",
    )
    parser.add_argument("--source-repo", required=True, help="Repository URL for provenance")
    return parser.parse_args()


def main() -> int:
    args = parse_args()
    repo_root = Path(args.repo_root).resolve()
    maven_repo = Path(args.maven_repo).resolve() if args.maven_repo else repo_root / "build" / "local-maven-repo"
    output = Path(args.output).resolve() if args.output else repo_root / "build" / "reports" / "artifacts" / "promotion-provenance.json"

    provenance = build_provenance_manifest(
        template_commit=args.template_commit,
        platform_version=args.platform_version,
        source_repo=args.source_repo,
        maven_repo=maven_repo,
    )
    write_provenance_manifest(output, provenance)
    print(json.dumps({"ok": True, "output": str(output), "artifact_count": len(provenance["artifacts"])}))
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
