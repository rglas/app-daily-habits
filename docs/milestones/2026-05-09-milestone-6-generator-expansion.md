# Milestone 6 Checkpoint: Generator Expansion

## Scope

- Upgrade `tools/app-generator` from placeholder folder creation to real template-module scaffolding.
- Keep generator behavior safe and reviewable (no auto-edit of shared root settings file).

## Implemented

- `generate-app.py` now:
  - validates app slug and package name
  - copies `apps/template-app/**` into `apps/<slug>/**`
  - rewrites package references from `de.robertglas.apps.template` to target package
  - rewrites template config defaults (`appId`, display name)
  - relocates Kotlin package directories to the target package path
  - writes per-app `README.md` and `TODO.md`
  - prints required `settings.gradle.kts` include lines
- Added generator unit tests at `tools/app-generator/tests/test_generate_app.py`.
- Updated generator README with current behavior and safety boundary.

## Review Findings (Critical and Fixed)

1. Previous generator did not scaffold real modules.
- Fix: template module cloning and text/path rewrites added.

2. High-risk auto-edit behavior for root settings could break shared builds.
- Fix: generator emits include lines for manual review rather than mutating `settings.gradle.kts`.

## Verification

Executed successfully:

```bash
python3 -m unittest discover -s tools/app-generator/tests
./gradlew test
```

## Remaining Gaps After Milestone 6

- Root `settings.gradle.kts` registration remains manual.
- Bootstrap report, final delivery report, and full requested ADR set are still incomplete.

## Next Milestone

- Delivery artifacts and architecture records completion:
  - bootstrap/final delivery reports
  - missing ADR set
  - updated acceptance checklist against bootstrap target
