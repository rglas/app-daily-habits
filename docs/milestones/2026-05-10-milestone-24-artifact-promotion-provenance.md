# Milestone 24: Artifact Promotion / Provenance

Date: 2026-05-10  
Repo: `android-appfactory-template`

## Findings-first Senior Review

1. High: local Maven publishing existed, but there was no structured provenance manifest that recorded what was published and from which template revision.
   Fix: added a promotion/provenance tool that scans `build/local-maven-repo`, hashes each published file, and emits a JSON manifest with `templateCommit`, `platformVersion`, `sourceRepo`, `publishedAt`, and module coordinates.
2. Medium: artifact publishing docs did not describe the promotion/provenance handoff path.
   Fix: documented the new provenance manifest output and command in artifact-publishing, CI/CD, and quality-gate docs.

No architecture-rule violations detected.

## Implemented

- Added provenance tool:
  - `tools/artifacts/promote_local_maven.py`
- Added tests:
  - `tools/artifacts/tests/test_promote_local_maven.py`
- Updated docs:
  - `docs/artifact-publishing.md`
  - `docs/CI_CD.md`
  - `docs/quality-gates.md`
  - `docs/architecture-readiness-review-2026-05-10-final-update.md`
  - `README.md`

## Verification

Executed on 2026-05-10:

```bash
./gradlew projects
./gradlew test
./gradlew :apps:template-app:app:assembleDebug
./gradlew appFactoryVerify
python3 -m unittest tools/app-generator/tests/test_generate_app.py
python3 -m unittest tools/artifacts/tests/test_promote_local_maven.py
git diff --check
```

## Remaining Gaps

- Provenance generation is local and file-based only; signed external promotion and release distribution remain open.
- SBOM/CVE gates are still the next major security milestone.
