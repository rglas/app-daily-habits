# Milestone 7: Screenshot Baseline Validation

Date: 2026-05-10  
Repo: `android-appfactory-template`

## Findings-first Senior Review

1. Medium: Screenshot test source set existed, but validation was not part of the default verification contract.  
   Fix: `appFactoryVerify` now depends on `:apps:template-app:app:validateDebugScreenshotTest`.
2. Medium: No committed baseline policy existed, so baseline refresh could hide regressions.  
   Fix: added explicit governance and required update workflow in `docs/screenshot-baselines.md`.
3. Low: Existing design-system documentation still stated screenshot automation was missing.  
   Fix: docs updated to current state and linked to policy.

No critical architecture violations found.

## Implemented

- Captured and committed template screenshot baselines under:
  - `apps/template-app/app/src/screenshotTestDebug/reference/**`
- Added screenshot validation to baseline verification path:
  - `build.gradle.kts` (`appFactoryVerify` now depends on `validateDebugScreenshotTest`)
- Added governance doc:
  - `docs/screenshot-baselines.md`
- Updated related docs:
  - `docs/DESIGN_SYSTEM.md`
  - `docs/quality-gates.md`
  - `docs/CI_CD.md`
  - `README.md`

## Verification

Executed on 2026-05-10:

- `./gradlew :apps:template-app:app:updateDebugScreenshotTest` ✅
- `./gradlew :apps:template-app:app:validateDebugScreenshotTest` ✅
- `./gradlew projects` ✅
- `./gradlew test` ✅
- `./gradlew :apps:template-app:app:assembleDebug` ✅
- `./gradlew appFactoryVerify` ✅
- `python3 -m unittest tools/app-generator/tests/test_generate_app.py` ✅
- `git diff --check` ✅

## Remaining Gaps

- No per-PR visual diff artifact publishing yet (only local/CI report path).
- Generated-app screenshot baseline policy is not yet enforced in incubator pipelines.
