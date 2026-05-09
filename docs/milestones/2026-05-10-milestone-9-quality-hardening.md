# Milestone 9 Checkpoint: Quality Hardening

## Scope

- Add template UI/screenshot test coverage.
- Strengthen release/sync guardrail checks.

## Implemented

- Added Compose Preview screenshot test setup for `apps/template-app:app`:
  - `com.android.compose.screenshot` plugin via version catalog.
  - Screenshot dependencies in app module.
  - `src/screenshotTest` coverage for onboarding, home, settings, and app root previews.
- Added guardrail enforcement in Gradle:
  - New `verifyReleaseSyncGuardrails` task in root build.
  - Wired all JVM test tasks to depend on guardrail verification.
  - Guardrails validate sync-boundary and toolchain invariants in docs/build files.
- Hardened app-generator TODO guidance:
  - Uses generated app module assemble command (`:apps:<slug>:app:assembleDebug`).
  - Adds screenshot reference/update validation commands.
  - Kept managed-file manifest verification requirement.
- Extended app-generator unit test assertions for the new release/screenshot TODO checks.

## Review Findings (Ordered by Severity)

1. Configuration-cache break introduced by initial guardrail task wiring.
- Impact: `./gradlew test` failed when storing configuration cache.
- Fix: marked `verifyReleaseSyncGuardrails` as not configuration-cache compatible; build now succeeds and guardrails still execute.

2. Generated-app release verification guidance pointed at template module instead of generated app.
- Impact: easy to miss app-specific assemble failures before publish.
- Fix: TODO now references `:apps:<slug>:app:assembleDebug` and screenshot validation steps for generated app modules.

## Verification

Executed successfully:

```bash
./gradlew projects
./gradlew test
./gradlew :apps:template-app:app:assembleDebug
python3 -m unittest tools/app-generator/tests/test_generate_app.py
```

## Next Milestone

- Add missing foundation depth for generated-app scaling:
  - app-agnostic navigation foundation module
  - datastore-oriented foundation persistence abstraction
