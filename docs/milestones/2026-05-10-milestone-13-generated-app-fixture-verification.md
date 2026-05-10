# Milestone 13 Checkpoint: Generated-App Fixture Verification

## Scope

- Run the app generator against a temporary workspace fixture.
- Verify generated module structure, package rewrite, include hints, and core generated files.
- Keep the fixture verification inside CI by extending existing app-generator tests.

## Implemented

- Added an end-to-end fixture test in `tools/app-generator/tests/test_generate_app.py`:
  - copies `tools/` and `apps/template-app/` into a temporary workspace,
  - runs `tools/app-generator/generate-app.py`,
  - verifies generated module tree for `apps/<slug>/**`,
  - verifies include hints and generated `README.md`/`TODO.md`,
  - verifies package rewrite and path relocation for both `main` and `screenshotTest` source sets.
- Hardened Kotlin package directory relocation in `tools/app-generator/generate-app.py`:
  - replaced fixed source-set list (`main`, `test`, `androidTest`) with dynamic discovery of all `src/<sourceSet>/kotlin` paths.

## Review Findings (Ordered by Severity)

1. Generator package-dir relocation skipped custom source sets (for example `screenshotTest`).
- Impact: generated source tree had stale `de/robertglas/apps/template/**` path segments in screenshot tests.
- Fix: dynamic source-set traversal in `relocate_kotlin_package_dirs`.

2. Existing generator tests did not execute the script against a real template snapshot in a disposable workspace.
- Impact: regressions in generated-app structure could slip through while unit-level helper tests still pass.
- Fix: add fixture integration test that executes the generator script in a temp repo layout.

## Verification

Executed successfully:

```bash
./gradlew projects
./gradlew test
./gradlew :apps:template-app:app:assembleDebug
./gradlew appFactoryVerify
python3 -m unittest tools/app-generator/tests/test_generate_app.py
git diff --check
```

## Remaining Gaps Before 100+ App Scale

- `.appfactory/appfactory.json` and `.appfactory/managed-files.txt` generation/validation is not yet enforced in generator output (Milestone 14 scope in this runbook order).
- Isolated generated-app Gradle build path still depends on include workflow and will be hardened further in next milestone.
