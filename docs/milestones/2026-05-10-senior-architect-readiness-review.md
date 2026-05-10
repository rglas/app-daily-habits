# Milestone 13 Checkpoint: Senior Architect Readiness Review

Date: 2026-05-10

## Scope

Review the current App Factory template against the initial target architecture in:

- `android_app_platform_architecture_battle.md`
- `amend_billing_entitlements_prompt.md`

Then close immediate quality-hardening gaps that are safe to address inside this repository without introducing real provider integrations.

The review also includes the sibling setup/runtime context:

- `../appfactory-setup`
- `/srv/appfactory/app-incubator`

## Findings First

The target architecture is not fully reached. The repository is a credible Android platform seed. The NUC setup/runtime adds real App Incubator, runner, publishing, managed-sync, fleet-sync, and emulator-smoke infrastructure. The latest runtime state has now been bootstrapped into the companion repository `git@github.com:rglas/appfactory.git`, but deploy/drift automation still needs to make it the operational source of truth.

For the 100+ app operating model, the remaining risk is reproducibility: generated-app verification, artifact publishing, fleet sync, emulator/UI gates, screenshot baselines, release checks, performance automation, and security/dependency scans must be source-controlled, testable, and deployable from a known revision.

Billing and entitlement direction is correct. The remaining gap is proof through domain-level premium enforcement examples and tests, not direct Play Billing integration.

## Changes

- Added root `appFactoryVerify` Gradle task as the baseline local and CI verification entrypoint.
- Added `.github/workflows/ci.yml` to run Gradle verification and app-generator unit tests on push and pull request.
- Uploaded the release/sync guardrail JSON report as a CI artifact.
- Updated README, CI/CD, and quality-gate documentation to use the unified verification path.
- Added `docs/architecture-readiness-review-2026-05-10.md` as the detailed Senior Architect assessment.
- Reviewed `../appfactory-setup` and `/srv/appfactory/app-incubator`; documented the mismatch between setup source snapshot and live runtime implementation. Seeded the current Incubator source into `git@github.com:rglas/appfactory.git` in commit `a01b309`.

## Verification

Required verification for this checkpoint:

```bash
./gradlew appFactoryVerify
python3 -m unittest tools/app-generator/tests/test_generate_app.py
git diff --check
```

## Next Recommended Slice

Milestone 13 implementation should continue with generated-app fixture verification: generate an app in an isolated test workspace and prove that the generated app shape can be built or structurally validated without mutating the checked-in `settings.gradle.kts`.

The infrastructure follow-up should add deploy and drift checks around `git@github.com:rglas/appfactory.git`, because `../appfactory-setup` is not a Git repository and no longer contains all runtime files.
