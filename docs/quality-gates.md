# Quality Gates

Quality gates keep generated apps aligned with the shared platform architecture.

## Before Merge

- Code compiles.
- Unit tests for changed behavior pass.
- Lint/static analysis pass where configured.
- Dependency version baseline scan passes (`tools/security/check_dependency_versions.py`).
- Secret baseline scan passes (`tools/security/check_no_secrets.sh`).
- New platform decisions that affect many apps have documentation and an ADR.
- New modules follow dependency rules from [Architecture](architecture.md).
- Provider SDKs are hidden behind platform abstractions for fleet-critical services.
- Toolchain changes are documented and keep versions centralized in `gradle/libs.versions.toml`.
- compileSdk, targetSdk, minSdk, AGP, Gradle, Kotlin, Compose, and JDK changes are never made silently.
- Template sync and generated-repo publishing changes must preserve app-specific code under `apps/<slug>/**`.
- Published app repos should carry `.appfactory/appfactory.json` and `.appfactory/managed-files.txt` as the sync boundary metadata.

## Toolchain Verification

Run these commands before reporting completion for build, SDK, or dependency work:

```bash
java -version
javac -version
./gradlew --version
./gradlew appFactoryVerify
python3 -m unittest tools/app-generator/tests/test_generate_app.py
git diff --check
git status
```

On Windows, use the same commands with `.\gradlew.bat`.

Expected policy:

- Gradle runtime JDK is 21.
- Java source/target compatibility is 17.
- Kotlin JVM target is 17.
- `compileSdk = 36`.
- `targetSdk = 36`.
- `minSdk = 26`.
- Version floors and expected SDK levels are enforced by `docs/platform-version-floor.properties`.
- Guardrail verification report is generated at `build/reports/guardrails/release-sync-guardrails.json`.
- If API 36 is missing, install `platforms;android-36` and `build-tools;36.0.0`.
- For template-sync work, verify that managed-file manifests exclude `apps/<slug>/**` and build outputs.

Cross-repo compatibility matrix gate:

```bash
python3 -m unittest tools/app-generator/tests/test_generate_app.py
```

- The generator test suite includes a cross-repo dry-run contract test that executes the incubator `sync_repo.py` script against a disposable app repo fixture.
- By default it resolves the incubator companion repo at `../appfactory`; use `APPFACTORY_INCUBATOR_REPO=<path>` to override.

Artifact promotion / provenance gate:

```bash
python3 -m unittest tools/artifacts/tests/test_promote_local_maven.py
```

- The artifact provenance manifest must record the template commit, platform version, source repo, module coordinates, and per-file SHA256 values.
- `build/reports/artifacts/promotion-provenance.json` is the expected local output path.

SBOM / CVE gate:

```bash
python3 -m unittest tools/security/tests/test_generate_sbom.py
```

- The SBOM generator must write `build/reports/security/sbom.json`.
- Policy violations are sourced from `docs/security-dependency-policy.json` and should fail closed when present.

## Before Release

- Release build succeeds.
- Debug-only build success is insufficient for release readiness.
- Smoke tests pass on supported API levels.
- Template UI smoke (`connectedDebugAndroidTest`) should run when emulator/device infrastructure is available; otherwise keep it as a documented optional gate. When runner infrastructure is provisioned, `APPFACTORY_REQUIRE_EMULATOR_SMOKE=1` makes it a fail-closed gate instead of a skip.
- Screenshot baselines validate successfully through `:apps:template-app:app:validateDebugScreenshotTest`.
- Privacy policy, terms, support, and data deletion access are reachable where required.
- Crash reporting and analytics behavior match consent policy.
- Release signing and Play Store metadata are verified.

## Billing / Premium Quality Gates

Before merge:

- Premium-gated features must have locked and unlocked tests.
- Premium-only use cases must enforce entitlement checks.
- UI-only premium hiding is not sufficient.
- No billing provider API may be called directly from Compose screens.
- Product IDs must come from app configuration.

Before release:

- Restore purchases path must be tested.
- Pending purchase state must be tested.
- Failed purchase state must be tested.
- Premium revoked/refunded state must be tested when supported.
- Paywall must not block legally required access to privacy policy, terms, support or data deletion.

## Screenshot Baseline Governance

- Baselines may be updated only for intentional UI/design-system/toolchain rendering changes.
- Every baseline update must run `updateDebugScreenshotTest`, then `validateDebugScreenshotTest`, then full verification.
- Baseline updates must include rationale in a milestone or review document.
