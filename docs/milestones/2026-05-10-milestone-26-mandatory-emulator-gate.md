# Milestone 26: Mandatory Emulator Gate

Date: 2026-05-10  
Repo: `android-appfactory-template`

## Findings-first Senior Review

1. Medium: the UI smoke wrapper only supported a soft skip/fail choice through a template-specific strict flag, which made the required-gate contract inconsistent with the incubator runner.
   Fix: added a shared `APPFACTORY_REQUIRE_EMULATOR_SMOKE=1` alias and documented the fail-closed behavior.
2. Medium: the CI and quality-gate docs did not explain how to switch template-side UI smoke into fail-closed mode for infra-backed runners.
   Fix: updated CI/CD and quality-gate docs to describe the required gate contract.

No architecture-rule violations detected.

## Implemented

- Updated UI smoke wrapper:
  - `tools/smoke/run_template_ui_smoke.sh`
- Added tests:
  - `tools/smoke/tests/test_run_template_ui_smoke.py`
- Updated docs:
  - `docs/quality-gates.md`
  - `docs/CI_CD.md`

## Verification

Executed on 2026-05-10:

```bash
python3 -m unittest tools/smoke/tests/test_run_template_ui_smoke.py
./gradlew appFactoryVerify
python3 -m unittest tools/app-generator/tests/test_generate_app.py
git diff --check
```

## Remaining Gaps

- The required mode is documented and testable, but template CI still runs the smoke gate as optional unless infra-backed runners set `APPFACTORY_REQUIRE_EMULATOR_SMOKE=1`.
- Emulator provisioning for a fully mandatory hosted gate remains a deployment concern, not just a script concern.
