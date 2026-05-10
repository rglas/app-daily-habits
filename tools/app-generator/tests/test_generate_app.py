from __future__ import annotations

import argparse
import importlib.util
import json
import shutil
import subprocess
import tempfile
import unittest
from pathlib import Path


def load_generator_module():
    repo_root = Path(__file__).resolve().parents[3]
    module_path = repo_root / "tools" / "app-generator" / "generate-app.py"
    spec = importlib.util.spec_from_file_location("app_generator", module_path)
    assert spec and spec.loader
    module = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(module)
    return module


class GeneratorTests(unittest.TestCase):
    def setUp(self) -> None:
        self.module = load_generator_module()

    def test_validate_slug_accepts_valid(self) -> None:
        self.assertEqual("premium-counter", self.module.validate_slug("premium-counter"))

    def test_validate_slug_rejects_invalid(self) -> None:
        with self.assertRaises(argparse.ArgumentTypeError):
            self.module.validate_slug("PremiumCounter")

    def test_copy_and_rewrite_template_modules(self) -> None:
        with tempfile.TemporaryDirectory() as tmp_dir:
            root = Path(tmp_dir)
            template_dir = root / "apps" / "template-app"
            app_dir = root / "apps" / "premium-counter"
            kotlin_dir = template_dir / "app" / "src" / "main" / "kotlin" / "de" / "robertglas" / "apps" / "template" / "app"
            kotlin_dir.mkdir(parents=True, exist_ok=True)
            (template_dir / "app" / "build.gradle.kts").write_text(
                'namespace = "de.robertglas.apps.template.app"\n'
                'applicationId = "de.robertglas.apps.template"\n',
                encoding="utf-8",
            )
            (kotlin_dir / "MainActivity.kt").write_text(
                "package de.robertglas.apps.template.app\n",
                encoding="utf-8",
            )
            (template_dir / "config").mkdir(parents=True, exist_ok=True)
            (template_dir / "config" / "TemplateAppDefaults.kt").write_text(
                'appId = "template"\n'
                'displayName = "AppFactory Template"\n',
                encoding="utf-8",
            )

            self.module.copy_template_modules(template_dir, app_dir)
            self.module.replace_text_in_files(app_dir, "premium-counter", "com.roxxor.apps.premiumcounter")
            self.module.relocate_kotlin_package_dirs(app_dir, "com.roxxor.apps.premiumcounter")
            self.module.write_todo(app_dir, "premium-counter")

            new_kotlin_file = (
                app_dir
                / "app"
                / "src"
                / "main"
                / "kotlin"
                / "com"
                / "roxxor"
                / "apps"
                / "premiumcounter"
                / "app"
                / "MainActivity.kt"
            )
            self.assertTrue(new_kotlin_file.exists())
            self.assertIn("package com.roxxor.apps.premiumcounter.app", new_kotlin_file.read_text(encoding="utf-8"))

            gradle_text = (app_dir / "app" / "build.gradle.kts").read_text(encoding="utf-8")
            self.assertIn('namespace = "com.roxxor.apps.premiumcounter.app"', gradle_text)
            self.assertIn('applicationId = "com.roxxor.apps.premiumcounter"', gradle_text)

            defaults_text = (app_dir / "config" / "TemplateAppDefaults.kt").read_text(encoding="utf-8")
            self.assertIn('appId = "premium-counter"', defaults_text)
            self.assertIn('displayName = "Premium Counter"', defaults_text)

            todo_text = (app_dir / "TODO.md").read_text(encoding="utf-8")
            self.assertIn('include(":apps:premium-counter:app")', todo_text)
            self.assertIn("./gradlew :apps:premium-counter:app:assembleDebug", todo_text)
            self.assertIn("./gradlew :apps:premium-counter:app:updateDebugScreenshotTest", todo_text)
            self.assertIn("./gradlew :apps:premium-counter:app:validateDebugScreenshotTest", todo_text)

    def test_fixture_generation_from_real_template(self) -> None:
        repo_root = Path(__file__).resolve().parents[3]
        with tempfile.TemporaryDirectory() as tmp_dir:
            fixture_root = Path(tmp_dir) / "fixture-repo"
            (fixture_root / "apps").mkdir(parents=True, exist_ok=True)
            (fixture_root / "settings.gradle.kts").write_text(
                'rootProject.name = "fixture-repo"\n',
                encoding="utf-8",
            )
            shutil.copytree(repo_root / "tools", fixture_root / "tools")
            shutil.copytree(repo_root / "apps" / "template-app", fixture_root / "apps" / "template-app")

            result = subprocess.run(
                [
                    "python3",
                    str(fixture_root / "tools" / "app-generator" / "generate-app.py"),
                    "--settings-registration-mode",
                    "patch",
                    "--settings-file",
                    str(fixture_root / "settings.gradle.kts"),
                    "fixture-demo",
                    "com.roxxor.apps.fixturedemo",
                ],
                capture_output=True,
                text=True,
                check=False,
            )
            self.assertEqual(0, result.returncode, msg=result.stderr)

            generated_root = fixture_root / "apps" / "fixture-demo"
            expected_modules = {
                "app",
                "feature/onboarding",
                "feature/home",
                "feature/settings",
                "domain/model",
                "domain/usecase",
                "data/repository",
                "data/local",
                "navigation",
                "config",
            }
            for relative in expected_modules:
                self.assertTrue((generated_root / relative).exists(), relative)

            main_activity = (
                generated_root
                / "app"
                / "src"
                / "main"
                / "kotlin"
                / "com"
                / "roxxor"
                / "apps"
                / "fixturedemo"
                / "app"
                / "MainActivity.kt"
            )
            screenshot_test = (
                generated_root
                / "app"
                / "src"
                / "screenshotTest"
                / "kotlin"
                / "com"
                / "roxxor"
                / "apps"
                / "fixturedemo"
                / "app"
                / "TemplateAppPreviewScreenshotTest.kt"
            )
            self.assertTrue(main_activity.exists())
            self.assertTrue(screenshot_test.exists())
            self.assertFalse(
                (
                    generated_root
                    / "app"
                    / "src"
                    / "screenshotTest"
                    / "kotlin"
                    / "de"
                    / "robertglas"
                    / "apps"
                    / "template"
                ).exists(),
            )

            todo_text = (generated_root / "TODO.md").read_text(encoding="utf-8")
            for include_line in self.module.include_lines_for_slug("fixture-demo"):
                self.assertIn(include_line, todo_text)

            self.assertTrue((generated_root / "README.md").exists())
            self.assertIn("Created apps/fixture-demo", result.stdout)

            settings_text = (fixture_root / "settings.gradle.kts").read_text(encoding="utf-8")
            self.assertIn("// app-generator includes start", settings_text)
            self.assertIn("// app-generator includes end", settings_text)
            for include_line in self.module.include_lines_for_slug("fixture-demo"):
                self.assertIn(include_line, settings_text)

            appfactory_dir = generated_root / ".appfactory"
            metadata_file = appfactory_dir / "appfactory.json"
            manifest_file = appfactory_dir / "managed-files.txt"
            self.assertTrue(metadata_file.exists())
            self.assertTrue(manifest_file.exists())

            metadata = json.loads(metadata_file.read_text(encoding="utf-8"))
            self.assertEqual("fixture-demo", metadata["app_slug"])
            self.assertEqual("com.roxxor.apps.fixturedemo", metadata["package_name"])
            self.assertEqual(".appfactory/managed-files.txt", metadata["managed_files_manifest"])

    def test_patch_settings_registration_block_replaces_existing_block(self) -> None:
        include_lines = self.module.include_lines_for_slug("fixture-demo")
        with tempfile.TemporaryDirectory() as tmp_dir:
            settings_file = Path(tmp_dir) / "settings.gradle.kts"
            settings_file.write_text(
                "\n".join(
                    [
                        'rootProject.name = "fixture-repo"',
                        "",
                        "// app-generator includes start",
                        'include(":apps:legacy:app")',
                        "// app-generator includes end",
                    ],
                )
                + "\n",
                encoding="utf-8",
            )

            self.module.patch_settings_registration_block(settings_file, include_lines)
            text = settings_file.read_text(encoding="utf-8")
            self.assertNotIn('include(":apps:legacy:app")', text)
            for include_line in include_lines:
                self.assertIn(include_line, text)


if __name__ == "__main__":
    unittest.main()
