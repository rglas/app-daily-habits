# Milestone 14 Checkpoint: Generator Hardening

## Scope

- Add a safe settings registration mode for generated app includes.
- Make `.appfactory` metadata/manifest expectations explicit and testable in generator output.

## Implemented

- Extended `tools/app-generator/generate-app.py` with `--settings-registration-mode`:
  - `manual` (default): prints include lines for review.
  - `patch`: updates `settings.gradle.kts` inside a bounded marker block:
    - `// app-generator includes start`
    - `// app-generator includes end`
- Added `patch_settings_registration_block(...)` to safely replace only the managed include block.
- Generator now writes `.appfactory` seed files into each generated app folder:
  - `.appfactory/appfactory.json`
  - `.appfactory/managed-files.txt`
- Updated generator TODO output and `tools/app-generator/README.md` to document the hardened workflow.
- Expanded `tools/app-generator/tests/test_generate_app.py`:
  - fixture E2E now validates patch-mode settings registration and `.appfactory` files,
  - added focused test for replacement behavior of existing settings marker blocks.

## Review Findings (Ordered by Severity)

1. Manual include copy-paste had no deterministic, bounded registration path.
- Impact: duplicated/partial include edits in `settings.gradle.kts` were easy to introduce.
- Fix: add marker-scoped patch mode that only rewrites a clearly owned block.

2. Generator did not materialize `.appfactory` metadata expectations in output.
- Impact: generated app scaffolds lacked direct, testable contract hints for downstream publish/sync metadata.
- Fix: emit `.appfactory` seed metadata/manifest files and verify them in tests.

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

- Seed `.appfactory` files are scaffold-level contracts; publish-time metadata enrichment and managed-file manifests remain owned by the incubator publish path.
- Generated-app isolated Gradle build fixture is currently structural plus generator execution; dedicated generated-fixture build orchestration can be expanded in later milestones.
