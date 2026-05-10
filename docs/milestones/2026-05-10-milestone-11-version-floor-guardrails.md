# Milestone 11 Checkpoint: Version Floor Guardrails

## Scope

- Strengthen release hardening with explicit minimum version policy checks.
- Remove configuration-cache fragility from release/sync guardrail execution.

## Implemented

- Replaced ad-hoc root guardrail closure with typed Gradle task:
  - `VerifyReleaseSyncGuardrailsTask` in root build script.
  - File-based, deterministic checks suitable for configuration cache.
- Added explicit version floor policy file:
  - `docs/platform-version-floor.properties`.
  - Enforced keys for AGP, Kotlin, and expected SDK levels.
- Extended guardrail verification to enforce:
  - sync boundary documentation invariants
  - app-generator manifest/screenshot verification instructions
  - AGP/Kotlin minimum floors
  - compile/target/min SDK expected values in convention plugins
- Updated docs to reference the new policy artifact.

## Review Findings (Ordered by Severity)

1. Previous guardrail task used script closures that repeatedly discarded configuration cache entries.
- Impact: slower and noisier CI/local verification signal.
- Fix: typed task with declared file inputs replaced closure-based implementation.

## Verification

Executed successfully:

```bash
./gradlew projects
./gradlew test
./gradlew :apps:template-app:app:assembleDebug
```

## Next Milestone

- Improve release/sync reporting quality with machine-readable verification output artifacts.
