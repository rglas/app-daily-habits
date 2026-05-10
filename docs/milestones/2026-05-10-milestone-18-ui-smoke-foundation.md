# Milestone 6: Emulator/UI Smoke Foundation (Template)

Date: 2026-05-10  
Repo: `android-appfactory-template`

## Findings-first Senior Review

1. Medium: CI cannot guarantee `connectedDebugAndroidTest` on every run because no emulator is provisioned by default.  
   Mitigation: the gate is explicitly optional (`APPFACTORY_RUN_UI_SMOKE=true`) and documented as optional infrastructure gate.
2. Low: Instrumentation smoke currently validates a minimal onboarding-to-home path only.  
   Mitigation: baseline test is intentionally narrow and stable; broaden scenarios in later milestones.

No critical architecture violations found.

## Implemented

- Added Compose instrumentation smoke test:
  - `apps/template-app/app/src/androidTest/kotlin/de/robertglas/apps/template/app/TemplateAppSmokeTest.kt`
- Added required androidTest dependencies in:
  - `apps/template-app/app/build.gradle.kts`
  - `gradle/libs.versions.toml`
- Added optional local smoke runner:
  - `tools/smoke/run_template_ui_smoke.sh`
- Added optional CI gate wiring:
  - `.github/workflows/ci.yml` (`APPFACTORY_RUN_UI_SMOKE`)
- Updated runbooks/docs:
  - `README.md`
  - `docs/CI_CD.md`
  - `docs/quality-gates.md`

## Verification

Executed on 2026-05-10:

- `./gradlew projects` ✅
- `./gradlew test` ✅
- `./gradlew :apps:template-app:app:assembleDebug` ✅
- `./gradlew appFactoryVerify` ✅
- `python3 -m unittest tools/app-generator/tests/test_generate_app.py` ✅
- `bash tools/smoke/run_template_ui_smoke.sh` ✅ (skip: no running adb device)
- `git diff --check` ✅

## Remaining Gaps

- No mandatory emulator-backed UI smoke in default CI yet (intentional for CI safety).
- No screenshot baseline policy in this milestone (covered by next milestone).
