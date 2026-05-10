# CI/CD

## CI Goals

- Build and test every change.
- Keep toolchain versions explicit and centralized.
- Fail fast on architecture and quality gate regressions.

## Baseline Pipeline

1. Validate environment (`java -version`, `./gradlew --version`).
2. Run platform checks:
   - `./gradlew projects`
   - `./gradlew test`
   - `./gradlew :apps:template-app:app:assembleDebug`
3. Optional static checks when configured (`lint`, `detekt`, `ktlintCheck`).

## Publish and Fleet Lifecycle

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
