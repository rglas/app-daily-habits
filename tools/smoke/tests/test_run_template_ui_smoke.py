from __future__ import annotations

import os
import subprocess
import tempfile
import unittest
from pathlib import Path


SCRIPT_PATH = Path(__file__).resolve().parents[1] / "run_template_ui_smoke.sh"


class TemplateUiSmokeScriptTest(unittest.TestCase):
    def test_optional_mode_skips_when_adb_is_missing(self) -> None:
        with tempfile.TemporaryDirectory() as tmp:
            base = Path(tmp)
            repo_dir = base / "repo"
            repo_dir.mkdir()
            artifact_dir = base / "artifacts"
            artifact_dir.mkdir()

            env = os.environ.copy()
            env["PATH"] = str(base)
            env.pop("APPFACTORY_REQUIRE_EMULATOR_SMOKE", None)
            env.pop("APPFACTORY_UI_SMOKE_STRICT", None)

            result = subprocess.run(
                ["/bin/bash", str(SCRIPT_PATH), str(repo_dir), str(artifact_dir), "demo-app"],
                cwd=repo_dir,
                env=env,
                capture_output=True,
                text=True,
                check=False,
            )

            self.assertEqual(0, result.returncode)
            self.assertIn("UI smoke skipped: adb not found on PATH.", result.stdout)

    def test_required_mode_fails_when_adb_is_missing(self) -> None:
        with tempfile.TemporaryDirectory() as tmp:
            base = Path(tmp)
            repo_dir = base / "repo"
            repo_dir.mkdir()

            env = os.environ.copy()
            env["PATH"] = str(base)
            env["APPFACTORY_REQUIRE_EMULATOR_SMOKE"] = "1"

            result = subprocess.run(
                ["/bin/bash", str(SCRIPT_PATH), str(repo_dir), str(base / "artifacts"), "demo-app"],
                cwd=repo_dir,
                env=env,
                capture_output=True,
                text=True,
                check=False,
            )

            self.assertNotEqual(0, result.returncode)
            self.assertIn("UI smoke failed: adb not found on PATH.", result.stdout)
