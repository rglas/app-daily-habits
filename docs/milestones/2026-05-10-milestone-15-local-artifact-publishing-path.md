# Milestone 15 Checkpoint: Local Artifact Publishing Path

## Scope

- Add local Maven publishing for foundation/design-system/platform modules.
- Document how generated app repositories consume versioned platform artifacts.
- Keep external registry out of scope.

## Implemented

- Added publish configuration in root `build.gradle.kts` for:
  - `:foundation:*`
  - `:design-system:*`
  - `:platform:*`
- Added aggregate task:
  - `publishPlatformArtifactsToLocalMaven`
  - target repo: `build/local-maven-repo`
- Added coordinate model:
  - `groupId = de.robertglas.appfactory.platform`
  - `artifactId = <module-path with ':' replaced by '-'>`
  - `version = appFactoryPlatformVersion` (default: `0.1.0-local-SNAPSHOT`)
- Updated `build-logic/src/main/kotlin/AndroidLibraryConventionPlugin.kt`:
  - enables `publishing.singleVariant("release")` + sources jar for Android library components.
- Added docs:
  - `docs/artifact-publishing.md`
  - README and architecture/CI documentation references.

## Review Findings (Ordered by Severity)

1. Initial publish implementation failed because Android library `release` software components were not exposed for publication.
- Impact: no publishable AAR publications despite `maven-publish` configuration.
- Fix: enable `singleVariant("release")` in shared Android library convention.

2. Generated app consumption path for versioned platform artifacts was previously only architectural intent.
- Impact: teams could not validate artifact-based integration without external infra.
- Fix: local Maven repo path, aggregate publish task, and explicit consumer snippets in docs.

## Verification

Executed successfully:

```bash
./gradlew publishPlatformArtifactsToLocalMaven
./gradlew projects
./gradlew test
./gradlew :apps:template-app:app:assembleDebug
./gradlew appFactoryVerify
python3 -m unittest tools/app-generator/tests/test_generate_app.py
git diff --check
```

Evidence:

- published artifacts exist under `build/local-maven-repo/de/robertglas/appfactory/platform/**`.

## Remaining Gaps

- This milestone does not include external registry publishing, signing, retention, or artifact promotion workflows.
- Generated app repos still need automated artifact-consumption fixture checks (candidate follow-up).
