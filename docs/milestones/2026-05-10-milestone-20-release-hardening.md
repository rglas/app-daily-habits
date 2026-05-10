# Milestone 8: Release Hardening

Date: 2026-05-10  
Repo: `android-appfactory-template`

## Findings-first Senior Review

1. High: baseline verification allowed passing with debug-only artifacts, which does not prove release readiness.  
   Fix: `appFactoryVerify` now includes `:apps:template-app:app:assembleRelease`.
2. Medium: release-readiness expectation was documented loosely, without an explicit anti-pattern statement.  
   Fix: quality gates now explicitly state that debug-only success is insufficient.
3. Low: release-readiness wording was not enforced by the guardrail task.  
   Fix: release-readiness snippet is now checked by `verifyReleaseSyncGuardrails`.

No critical architecture regressions found.

## Implemented

- Enforced release build in baseline verification:
  - `build.gradle.kts` (`appFactoryVerify` now depends on `:apps:template-app:app:assembleRelease`)
- Extended release/sync guardrails:
  - `build.gradle.kts` (`VerifyReleaseSyncGuardrailsTask` checks release-readiness quality-gate text)
- Updated docs:
  - `docs/quality-gates.md`
  - `docs/CI_CD.md`

## Verification

Executed on 2026-05-10:

- `./gradlew :apps:template-app:app:assembleRelease` ✅
- `./gradlew projects` ✅
- `./gradlew test` ✅
- `./gradlew :apps:template-app:app:assembleDebug` ✅
- `./gradlew appFactoryVerify` ✅
- `python3 -m unittest tools/app-generator/tests/test_generate_app.py` ✅
- `git diff --check` ✅

## Remaining Gaps

- No signed release publishing pipeline in this repository (expected; template seed only).
- No app-incubator-side release artifact promotion policy yet.
