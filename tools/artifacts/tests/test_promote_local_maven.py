from __future__ import annotations

import json
import subprocess
import tempfile
import unittest
from pathlib import Path

import sys

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))

from promote_local_maven import build_provenance_manifest, discover_artifacts, sha256_for_file  # noqa: E402


class PromoteLocalMavenTest(unittest.TestCase):
    def test_discovers_artifacts_and_hashes_files(self) -> None:
        with tempfile.TemporaryDirectory() as tmp_dir:
            repo_root = Path(tmp_dir)
            maven_repo = repo_root / "build" / "local-maven-repo"
            artifact_dir = maven_repo / "de" / "robertglas" / "appfactory" / "platform" / "foundation-config" / "1.2.3"
            artifact_dir.mkdir(parents=True, exist_ok=True)
            aar = artifact_dir / "foundation-config-1.2.3.aar"
            pom = artifact_dir / "foundation-config-1.2.3.pom"
            aar.write_bytes(b"aar-bytes")
            pom.write_text("<project />\n", encoding="utf-8")
            (artifact_dir / "foundation-config-1.2.3.aar.sha256").write_text("ignored\n", encoding="utf-8")

            artifacts = discover_artifacts(maven_repo)

            self.assertEqual(1, len(artifacts))
            artifact = artifacts[0]
            self.assertEqual("de.robertglas.appfactory.platform", artifact.group_id)
            self.assertEqual("foundation-config", artifact.artifact_id)
            self.assertEqual("1.2.3", artifact.version)
            self.assertEqual(
                [
                    "de/robertglas/appfactory/platform/foundation-config/1.2.3/foundation-config-1.2.3.aar",
                    "de/robertglas/appfactory/platform/foundation-config/1.2.3/foundation-config-1.2.3.pom",
                ],
                [file.path for file in artifact.files],
            )
            self.assertEqual(sha256_for_file(aar), artifact.files[0].sha256)
            self.assertEqual(sha256_for_file(pom), artifact.files[1].sha256)

    def test_builds_and_writes_provenance_manifest(self) -> None:
        with tempfile.TemporaryDirectory() as tmp_dir:
            repo_root = Path(tmp_dir)
            maven_repo = repo_root / "build" / "local-maven-repo"
            artifact_dir = maven_repo / "de" / "robertglas" / "appfactory" / "platform" / "design-system-components" / "9.9.9"
            artifact_dir.mkdir(parents=True, exist_ok=True)
            (artifact_dir / "design-system-components-9.9.9.aar").write_bytes(b"component-bytes")
            output = repo_root / "build" / "reports" / "artifacts" / "promotion-provenance.json"

            manifest = build_provenance_manifest(
                template_commit="abc123def456",
                platform_version="9.9.9",
                source_repo="https://github.com/rglas/android-appfactory-template",
                maven_repo=maven_repo,
            )
            output.parent.mkdir(parents=True, exist_ok=True)
            output.write_text(json.dumps(manifest, indent=2) + "\n", encoding="utf-8")

            loaded = json.loads(output.read_text(encoding="utf-8"))
            self.assertEqual(1, loaded["schemaVersion"])
            self.assertEqual("abc123def456", loaded["templateCommit"])
            self.assertEqual("9.9.9", loaded["platformVersion"])
            self.assertEqual("https://github.com/rglas/android-appfactory-template", loaded["sourceRepo"])
            self.assertEqual(str(maven_repo), loaded["mavenRepository"])
            self.assertEqual(1, len(loaded["artifacts"]))
            self.assertEqual("design-system-components", loaded["artifacts"][0]["artifactId"])

    def test_cli_writes_provenance_manifest(self) -> None:
        with tempfile.TemporaryDirectory() as tmp_dir:
            repo_root = Path(tmp_dir)
            maven_repo = repo_root / "build" / "local-maven-repo"
            artifact_dir = maven_repo / "de" / "robertglas" / "appfactory" / "platform" / "platform-entitlement" / "1.0.0"
            artifact_dir.mkdir(parents=True, exist_ok=True)
            (artifact_dir / "platform-entitlement-1.0.0.pom").write_text("<project />\n", encoding="utf-8")
            script = Path(__file__).resolve().parents[1] / "promote_local_maven.py"
            output = repo_root / "build" / "reports" / "artifacts" / "promotion-provenance.json"

            result = subprocess.run(
                [
                    "python3",
                    str(script),
                    "--repo-root",
                    str(repo_root),
                    "--template-commit",
                    "feedface1234",
                    "--source-repo",
                    "https://github.com/rglas/android-appfactory-template",
                ],
                capture_output=True,
                text=True,
                check=False,
            )

            self.assertEqual(0, result.returncode, msg=result.stderr or result.stdout)
            self.assertTrue(output.exists())
            payload = json.loads(result.stdout)
            self.assertTrue(payload["ok"])
            self.assertEqual(str(output), payload["output"])


if __name__ == "__main__":
    unittest.main()
