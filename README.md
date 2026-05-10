# Android App Factory Template

Baseline repository for a scalable Android app platform that can generate and support many production Android apps from one foundation.

The platform direction is documented in [android_app_platform_architecture_battle.md](android_app_platform_architecture_battle.md). The accepted model is a hybrid architecture:

- A central platform repository with foundation modules, design system modules, Gradle convention plugins, generators, sample apps, architecture rules, and ADRs.
- Generated app repositories that consume shared foundation artifacts and convention plugins by version.
- A fleet registry that tracks app ownership, platform versions, release channels, signing mode, and critical feature flags.

## Current Repository State

This seed contains the first Android platform skeleton:

- Gradle Kotlin DSL root project.
- Version catalog at `gradle/libs.versions.toml`.
- Included `build-logic` convention plugins.
- Minimal foundation modules.
- Minimal design-system modules.
- Placeholder billing and entitlement API modules without real provider dependencies.
- Runnable `sample-app` Compose shell.
- Runnable modular template app under `apps/template-app/**` with app/domain/data/feature/navigation/config split.
- Generator/publisher workflow that can create, test, publish, and register generated app repos.

## Toolchain

The Milestone 1.5 standard is:

| Area | Value |
|---|---|
| Gradle runtime JDK | JDK 21 |
| Java source/target bytecode | 17 |
| Kotlin JVM target | 17 |
| compileSdk | 36 |
| targetSdk | 36 |
| minSdk | 26 |
| Android Gradle Plugin | Managed in `gradle/libs.versions.toml` |
| Kotlin | Managed in `gradle/libs.versions.toml` |
| Compose BOM | Managed in `gradle/libs.versions.toml` |

The JDK that runs Gradle is not the same as the bytecode target. Gradle must run on JDK 21 for local and CI builds, while Android Java/Kotlin bytecode remains targeted to 17 for conservative device/runtime compatibility.

Do not rely on a machine-default Java 8 or JDK 20 installation. Set `JAVA_HOME` to JDK 21 locally and configure CI to use JDK 21 before invoking Gradle.

## Verification

On Windows:

```powershell
java -version
javac -version
.\gradlew.bat --version
.\gradlew.bat clean build
.\gradlew.bat :sample-app:assembleDebug
.\gradlew.bat test
git diff --check
git status
```

On Linux/macOS:

```bash
java -version
javac -version
./gradlew --version
./gradlew appFactoryVerify
python3 -m unittest tools/app-generator/tests/test_generate_app.py
python3 -m unittest tools/security/tests/test_check_dependency_versions.py
python3 tools/security/check_dependency_versions.py
bash tools/security/check_no_secrets.sh
# optional when an emulator/device is running:
bash tools/smoke/run_template_ui_smoke.sh
git diff --check
git status
```

## Default App Model

Every generated app is free-to-install by default. Premium or Pro capabilities are unlocked inside the same app through future in-app purchases, subscriptions, or account-backed entitlements.

The platform does not create separate Free and Pro apps by default. For example, use one package ID:

```text
de.robertglas.apps.opinionator
```

Do not create a paired `.pro` package ID unless a future accepted ADR explicitly changes the platform decision.

## Key Documentation

- [Architecture](docs/architecture.md)
- [Foundation Kit](docs/FOUNDATION_KIT.md)
- [Design System](docs/DESIGN_SYSTEM.md)
- [Billing and Premium Entitlements](docs/billing-entitlements.md)
- [Product ID Conventions](docs/product-id-conventions.md)
- [Security Baseline](docs/security-baseline.md)
- [Quality Gates](docs/quality-gates.md)
- [Screenshot Baseline Policy](docs/screenshot-baselines.md)
- [Local Artifact Publishing](docs/artifact-publishing.md)
- [Platform Version Floor Policy](docs/platform-version-floor.properties)
- [CI/CD](docs/CI_CD.md)
- [Template-Incubator Interface Contract](docs/template-incubator-interface-contract.md)
- [Senior Architect Readiness Review](docs/architecture-readiness-review-2026-05-10.md)
- [Architecture Readiness Review Update](docs/architecture-readiness-review-2026-05-10-final-update.md)
- [AI Coder Guide](docs/AI_CODER_GUIDE.md)
- [Bootstrap Report](docs/BOOTSTRAP_REPORT.md)
- [Final Delivery Report](docs/FINAL_BOOTSTRAP_DELIVERY_REPORT.md)
- [Roadmap](docs/roadmap.md)
- [Bootstrap Gap Analysis](docs/bootstrap-gap-analysis.md)
- [ADR: Free-to-install apps with in-app Premium entitlements](docs/adr/ADR-001-free-app-with-premium-entitlements.md)

## Deferred Implementation

The real billing provider implementation is out of scope for the current milestone. Current platform billing work is limited to API and entitlement abstractions. Future milestones may add:

- `platform:paywall`
- `platform:billing-googleplay`
- optional RevenueCat or backend-backed entitlement validation

## Milestone Status

- Milestone 1.5: complete. The skeleton is standardized on Android API 36 and JDK 21.
- Milestone 2: complete. Generated apps can be built, emulator-smoked, published to GitHub, and registered in the fleet registry.
- Milestone 3: complete. Published app repos carry `.appfactory` metadata and managed-file manifests; template sync pushes managed-file branches and creates sync PRs.
- Milestone 4: complete. Fleet sync orchestration is running with resumable run tracking and verified live PR creation after service restart.
- Milestone 5: complete. Template app golden path now exists as modular `apps/template-app/**` modules with Home, Onboarding, Settings/Privacy, fake repository, use cases, app state holder, and tests.
- Milestone 6: complete (checkpoint). App generator now scaffolds real `apps/<slug>/**` module trees from `apps/template-app/**` with package rewrite and include-line output.
- Milestone 7: complete (checkpoint). Bootstrap delivery artifacts and missing architecture ADRs are now present.
- Milestone 8: complete (checkpoint). Added foundation `security-api`, `network-api`, and `common-model` modules with tests.
- Milestone 9: complete (checkpoint). Added template screenshot-test coverage and Gradle-enforced release/sync guardrail checks.
- Milestone 10: complete (checkpoint). Added `foundation:core-datastore` and `foundation:core-navigation` modules with tests.
- Milestone 11: complete (checkpoint). Added explicit version-floor policy with typed release/sync guardrail enforcement.
- Milestone 12: complete (checkpoint). Added machine-readable release/sync guardrail report output for CI/audit.
- Milestone 13: complete (checkpoint). Added generated-app fixture verification by executing the generator against a disposable workspace.
- Milestone 14: complete (checkpoint). Generator hardening now validates settings patch mode and appfactory seed metadata paths.
- Milestone 15: complete (checkpoint). Local platform artifact publishing path is reproducible via `build/local-maven-repo`.
- Milestone 16: complete (checkpoint). Premium entitlement domain proof includes locked/unlocked/pending/failed/restored tests.
- Milestone 18: complete (checkpoint). Added optional template UI smoke foundation and runner script.
- Milestone 19: complete (checkpoint). Screenshot baseline validation is enforced in verification.
- Milestone 20: complete (checkpoint). Release verification includes assembleRelease in the baseline gate.
- Milestone 21: complete (checkpoint). Static dependency baseline and secret baseline scans are integrated.
- Milestone 22: complete (checkpoint). Template-incubator operational contract and rollback semantics are consolidated.
- Milestone 23: complete (checkpoint). Cross-repo compatibility matrix now includes automated incubator sync dry-run contract coverage.
- Milestone 24: complete (checkpoint). Local Maven artifact promotion now emits provenance manifests with per-file SHA256 values.
- Milestone 25: complete (checkpoint). SBOM generation now emits a machine-readable security report and policy-backed dependency gate.
- Milestone 26: complete (checkpoint). Mandatory emulator gate now fails closed on infra-backed runner profiles.
- Senior Architect readiness review: complete (checkpoint). The repo is confirmed as a strong platform seed, not yet the full 100+ app operating architecture.
- Next milestone: automated rollback simulation.

## Local Platform Artifacts

Publish versioned local Maven artifacts for `foundation`, `design-system`, and `platform` modules:

```bash
./gradlew publishPlatformArtifactsToLocalMaven
```

See [Local Artifact Publishing](docs/artifact-publishing.md) for coordinates and consumer setup in generated app repositories.
