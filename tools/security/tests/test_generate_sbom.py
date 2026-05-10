from __future__ import annotations

import json
import subprocess
import tempfile
import unittest
from pathlib import Path

import sys

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))

from generate_sbom import build_sbom, catalog_components, find_policy_violations, load_catalog, load_policy  # noqa: E402


class GenerateSbomTest(unittest.TestCase):
    def test_loads_catalog_and_builds_components(self) -> None:
        with tempfile.TemporaryDirectory() as tmp_dir:
            repo_root = Path(tmp_dir)
            gradle_dir = repo_root / "gradle"
            gradle_dir.mkdir(parents=True, exist_ok=True)
            (gradle_dir / "libs.versions.toml").write_text(
                """
[versions]
alpha = "1.2.3"

[libraries]
demo-lib = { module = "com.acme:demo-lib", version.ref = "alpha" }

[plugins]
demo-plugin = { id = "com.acme.demo", version.ref = "alpha" }
""".strip()
                + "\n",
                encoding="utf-8",
            )

            catalog = load_catalog(gradle_dir / "libs.versions.toml")
            components = catalog_components(catalog)

            self.assertEqual(2, len(components))
            self.assertEqual("demo-lib", components[0].alias)
            self.assertEqual("com.acme", components[0].group)
            self.assertEqual("demo-lib", components[0].name)
            self.assertEqual("1.2.3", components[0].version)

            self.assertEqual("demo-plugin", components[1].alias)
            self.assertEqual("plugin", components[1].kind)
            self.assertEqual("com.acme.demo", components[1].name)

    def test_policy_finds_blocked_versions(self) -> None:
        with tempfile.TemporaryDirectory() as tmp_dir:
            repo_root = Path(tmp_dir)
            gradle_dir = repo_root / "gradle"
            gradle_dir.mkdir(parents=True, exist_ok=True)
            (gradle_dir / "libs.versions.toml").write_text(
                """
[versions]
blocked = "9.9.9"

[libraries]
blocked-lib = { module = "com.acme:blocked-lib", version.ref = "blocked" }
""".strip()
                + "\n",
                encoding="utf-8",
            )
            policy_path = repo_root / "docs" / "security-dependency-policy.json"
            policy_path.parent.mkdir(parents=True, exist_ok=True)
            policy_path.write_text(
                json.dumps(
                    {
                        "blockedGroups": ["com.acme"],
                        "blockedGroupPrefixes": [],
                        "blockedModules": ["com.acme:blocked-lib"],
                        "blockedVersions": ["9.9.9"],
                        "blockedVersionPrefixes": [],
                    },
                    indent=2,
                )
                + "\n",
                encoding="utf-8",
            )

            sbom = build_sbom(repo_root, policy_path)
            violations = find_policy_violations(
                [component for component in catalog_components(load_catalog(gradle_dir / "libs.versions.toml"))],
                load_policy(policy_path),
            )

            self.assertEqual(1, len(sbom["components"]))
            self.assertEqual(3, len(violations))
            self.assertEqual("blocked version 9.9.9", violations[-1]["reason"])

    def test_cli_writes_sbom_and_fails_on_policy_violation(self) -> None:
        with tempfile.TemporaryDirectory() as tmp_dir:
            repo_root = Path(tmp_dir)
            gradle_dir = repo_root / "gradle"
            gradle_dir.mkdir(parents=True, exist_ok=True)
            (gradle_dir / "libs.versions.toml").write_text(
                """
[versions]
safe = "1.0.0"

[libraries]
safe-lib = { module = "com.acme:safe-lib", version.ref = "safe" }
""".strip()
                + "\n",
                encoding="utf-8",
            )
            policy_path = repo_root / "docs" / "security-dependency-policy.json"
            policy_path.parent.mkdir(parents=True, exist_ok=True)
            policy_path.write_text(
                json.dumps(
                    {
                        "blockedGroups": [],
                        "blockedGroupPrefixes": [],
                        "blockedModules": ["com.acme:safe-lib"],
                        "blockedVersions": [],
                        "blockedVersionPrefixes": [],
                    },
                    indent=2,
                )
                + "\n",
                encoding="utf-8",
            )
            script = Path(__file__).resolve().parents[1] / "generate_sbom.py"
            output = repo_root / "build" / "reports" / "security" / "sbom.json"

            result = subprocess.run(
                [
                    "python3",
                    str(script),
                    "--repo-root",
                    str(repo_root),
                ],
                capture_output=True,
                text=True,
                check=False,
            )

            self.assertNotEqual(0, result.returncode)
            self.assertTrue(output.exists())
            payload = json.loads(output.read_text(encoding="utf-8"))
            self.assertEqual(1, payload["schemaVersion"])
            self.assertEqual(1, len(payload["violations"]))


if __name__ == "__main__":
    unittest.main()
