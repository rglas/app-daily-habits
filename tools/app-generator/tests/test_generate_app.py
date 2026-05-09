from __future__ import annotations

import argparse
import importlib.util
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


if __name__ == "__main__":
    unittest.main()
