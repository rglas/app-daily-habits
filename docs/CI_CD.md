# CI/CD

## CI Goals

- Build and test every change.
- Keep toolchain versions explicit and centralized.
- Fail fast on architecture and quality gate regressions.

## Baseline Pipeline

1. Validate environment (`java -version`, `./gradlew --version`).
2. Run platform checks:
   - `./gradlew appFactoryVerify`
   - `python3 -m unittest tools/app-generator/tests/test_generate_app.py`
   - `python3 -m unittest tools/artifacts/tests/test_promote_local_maven.py`
   - `python3 -m unittest tools/security/tests/test_generate_sbom.py`
   - `python3 -m unittest tools/security/tests/test_check_dependency_versions.py`
   - `python3 tools/security/check_dependency_versions.py`
   - `python3 tools/security/generate_sbom.py`
   - `bash tools/security/check_no_secrets.sh`
   - (`appFactoryVerify` includes `:apps:template-app:app:assembleRelease` and `:apps:template-app:app:validateDebugScreenshotTest`)
3. Upload `build/reports/guardrails/release-sync-guardrails.json` for release/sync audit visibility.
4. Optional static checks when configured (`lint`, `detekt`, `ktlintCheck`).
5. Optional emulator/UI smoke gate via `bash tools/smoke/run_template_ui_smoke.sh` when a running device/emulator is available.

Screenshot baseline update policy is documented in [Screenshot Baseline Policy](screenshot-baselines.md).

## Repository CI Workflow

The repo-local GitHub Actions workflow lives at `.github/workflows/ci.yml`.

It configures JDK 21, installs Android SDK 36 packages, runs `./gradlew appFactoryVerify`,
runs app-generator tests (including cross-repo dry-run compatibility against the incubator companion repo when available), runs artifact provenance tests, runs SBOM/CVE policy tests and generation, runs dependency/secret baseline scans, optionally runs template UI smoke when `APPFACTORY_RUN_UI_SMOKE=true`, and can be switched to fail-closed emulator gating with `APPFACTORY_REQUIRE_EMULATOR_SMOKE=1` on runner-backed profiles. It uploads the guardrail report artifact.

## Publish and Fleet Lifecycle

- Local platform artifact publishing is available via `./gradlew publishPlatformArtifactsToLocalMaven` (output: `build/local-maven-repo`) for generated-app integration tests without external registries.
- Generated app repos are published from the live app-incubator service.
- Sync updates are PR-based and scoped by `.appfactory/managed-files.txt`.
- Fleet orchestration tracks per-app sync outcomes and supports resume.

## Required Secrets and Access

- No secrets are stored in this repository.
- GitHub PAT for sync PR creation must include:
  - Repository contents access required for branch pushes
  - `Pull requests: Read and write` for PR creation

## Release Guardrails

- Do not silently change compileSdk/targetSdk/minSdk or JDK/Kotlin/AGP without doc updates.
- Keep `docs/platform-version-floor.properties` aligned with intentional toolchain upgrades.
- Preserve app-specific code boundaries during sync (`apps/<slug>/**` excluded from managed updates).
- Guardrail run outputs machine-readable report: `build/reports/guardrails/release-sync-guardrails.json`.
