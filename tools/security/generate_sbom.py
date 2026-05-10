#!/usr/bin/env python3
from __future__ import annotations

import argparse
import json
import tomllib
from dataclasses import dataclass
from datetime import datetime, timezone
from pathlib import Path


DEFAULT_POLICY_PATH = Path("docs/security-dependency-policy.json")


@dataclass(frozen=True)
class Component:
    kind: str
    alias: str
    group: str
    name: str
    version: str

    @property
    def module(self) -> str:
        return f"{self.group}:{self.name}" if self.group else self.name


def load_catalog(path: Path) -> dict[str, object]:
    with path.open("rb") as fh:
        return tomllib.load(fh)


def resolve_version(entry: dict[str, object], versions: dict[str, str]) -> str:
    version = entry.get("version")
    if isinstance(version, str):
        return version
    if isinstance(version, dict):
        ref = str(version.get("ref", "")).strip()
        if ref:
            return versions.get(ref, "")
        value = str(version.get("require", "")).strip()
        if value:
            return value
    return ""


def catalog_components(catalog: dict[str, object]) -> list[Component]:
    versions_table = {str(key): str(value) for key, value in catalog.get("versions", {}).items()}
    components: list[Component] = []

    for alias, entry in catalog.get("libraries", {}).items():
        if not isinstance(entry, dict):
            continue
        module = str(entry.get("module", "")).strip()
        if ":" not in module:
            continue
        group, name = module.split(":", 1)
        components.append(
            Component(
                kind="library",
                alias=str(alias),
                group=group,
                name=name,
                version=resolve_version(entry, versions_table),
            ),
        )

    for alias, entry in catalog.get("plugins", {}).items():
        if not isinstance(entry, dict):
            continue
        plugin_id = str(entry.get("id", "")).strip()
        if not plugin_id:
            continue
        components.append(
            Component(
                kind="plugin",
                alias=str(alias),
                group="",
                name=plugin_id,
                version=resolve_version(entry, versions_table),
            ),
        )

    return sorted(components, key=lambda item: (item.kind, item.alias))


def load_policy(path: Path) -> dict[str, list[str]]:
    if not path.exists():
        return {
            "blockedGroups": [],
            "blockedGroupPrefixes": [],
            "blockedModules": [],
            "blockedVersions": [],
            "blockedVersionPrefixes": [],
        }
    data = json.loads(path.read_text(encoding="utf-8"))
    return {
        "blockedGroups": list(data.get("blockedGroups", [])),
        "blockedGroupPrefixes": list(data.get("blockedGroupPrefixes", [])),
        "blockedModules": list(data.get("blockedModules", [])),
        "blockedVersions": list(data.get("blockedVersions", [])),
        "blockedVersionPrefixes": list(data.get("blockedVersionPrefixes", [])),
    }


def find_policy_violations(components: list[Component], policy: dict[str, list[str]]) -> list[dict[str, str]]:
    violations: list[dict[str, str]] = []
    blocked_groups = set(policy.get("blockedGroups", []))
    blocked_group_prefixes = tuple(policy.get("blockedGroupPrefixes", []))
    blocked_modules = set(policy.get("blockedModules", []))
    blocked_versions = set(policy.get("blockedVersions", []))
    blocked_version_prefixes = tuple(policy.get("blockedVersionPrefixes", []))

    for component in components:
        if component.group in blocked_groups or any(component.group.startswith(prefix) for prefix in blocked_group_prefixes):
            violations.append({"kind": component.kind, "alias": component.alias, "reason": f"blocked group {component.group}"})
        if component.module in blocked_modules:
            violations.append({"kind": component.kind, "alias": component.alias, "reason": f"blocked module {component.module}"})
        if component.version and component.version in blocked_versions:
            violations.append({"kind": component.kind, "alias": component.alias, "reason": f"blocked version {component.version}"})
        if component.version and any(component.version.startswith(prefix) for prefix in blocked_version_prefixes):
            violations.append({"kind": component.kind, "alias": component.alias, "reason": f"blocked version prefix {component.version}"})
    return violations


def build_sbom(repo_root: Path, policy_path: Path) -> dict[str, object]:
    catalog = load_catalog(repo_root / "gradle" / "libs.versions.toml")
    components = catalog_components(catalog)
    if not components:
        raise FileNotFoundError("No components found in gradle/libs.versions.toml")
    policy = load_policy(policy_path)
    violations = find_policy_violations(components, policy)
    return {
        "schemaVersion": 1,
        "generatedAt": datetime.now(timezone.utc).isoformat(timespec="seconds"),
        "repoRoot": str(repo_root),
        "policyPath": str(policy_path),
        "components": [
            {
                "kind": component.kind,
                "alias": component.alias,
                "group": component.group,
                "name": component.name,
                "module": component.module,
                "version": component.version,
            }
            for component in components
        ],
        "policy": policy,
        "violations": violations,
    }


def write_sbom(output: Path, sbom: dict[str, object]) -> None:
    output.parent.mkdir(parents=True, exist_ok=True)
    output.write_text(json.dumps(sbom, indent=2) + "\n", encoding="utf-8")


def parse_args() -> argparse.Namespace:
    parser = argparse.ArgumentParser(description="Generate a simple SBOM and policy gate from gradle/libs.versions.toml")
    parser.add_argument("--repo-root", default=".", help="Repository root")
    parser.add_argument("--output", default="", help="SBOM JSON output path")
    parser.add_argument(
        "--policy",
        default="",
        help="Dependency policy JSON path; defaults to docs/security-dependency-policy.json",
    )
    parser.add_argument(
        "--fail-on-violations",
        action="store_true",
        default=True,
        help="Exit non-zero if the policy blocks any component",
    )
    parser.add_argument(
        "--no-fail-on-violations",
        dest="fail_on_violations",
        action="store_false",
        help="Write the SBOM but do not fail the process on policy violations",
    )
    return parser.parse_args()


def main() -> int:
    args = parse_args()
    repo_root = Path(args.repo_root).resolve()
    policy_path = Path(args.policy).resolve() if args.policy else repo_root / DEFAULT_POLICY_PATH
    output = Path(args.output).resolve() if args.output else repo_root / "build" / "reports" / "security" / "sbom.json"

    sbom = build_sbom(repo_root, policy_path)
    write_sbom(output, sbom)
    result = {
        "ok": not sbom["violations"] or not args.fail_on_violations,
        "output": str(output),
        "component_count": len(sbom["components"]),
        "violation_count": len(sbom["violations"]),
    }
    print(json.dumps(result))
    if args.fail_on_violations and sbom["violations"]:
        return 1
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
