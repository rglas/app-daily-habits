# Milestone 9: Static/Security/Dependency Gates

Date: 2026-05-10  
Repo: `android-appfactory-template`

## Findings-first Senior Review

1. High: no baseline secret scan existed in template CI, so accidental tracked secrets could bypass checks.  
   Fix: added tracked-file and content-pattern secret scan script and wired it into CI.
2. Medium: no dependency version policy automation existed for dynamic/snapshot versions.  
   Fix: added dependency version scan for `gradle/libs.versions.toml` and CI integration.
3. Low: dependency scan logic was untested.  
   Fix: added unit tests for dependency scan logic.

No critical architecture violations found.

## Implemented

- Added security/dependency scan scripts:
  - `tools/security/check_no_secrets.sh`
  - `tools/security/check_dependency_versions.py`
- Added tests:
  - `tools/security/tests/test_check_dependency_versions.py`
- Wired both scans into CI:
  - `.github/workflows/ci.yml`
- Updated docs:
  - `README.md`
  - `docs/CI_CD.md`
  - `docs/quality-gates.md`
  - `docs/security-baseline.md`

## Verification

Executed on 2026-05-10:

- `./gradlew projects` ✅
- `./gradlew test` ✅
- `./gradlew :apps:template-app:app:assembleDebug` ✅
- `./gradlew :apps:template-app:app:assembleRelease` ✅
- `./gradlew appFactoryVerify` ✅
- `python3 -m unittest tools/app-generator/tests/test_generate_app.py` ✅
- `python3 -m unittest tools/security/tests/test_check_dependency_versions.py` ✅
- `python3 tools/security/check_dependency_versions.py` ✅
- `bash tools/security/check_no_secrets.sh` ✅
- `git diff --check` ✅

## Remaining Gaps

- No SBOM generation gate yet.
- No third-party CVE feed integration yet.
