# Bootstrap Prompt Gap Analysis

This document compares the current App Factory template repository with the original bootstrap target for a reusable Android app platform.

## Summary

The repository is a buildable Android platform seed, but it is not yet the full bootstrap target described in the prompt.

What is strong today:

- Gradle Kotlin DSL project with version catalog and convention build logic.
- Kotlin, Jetpack Compose, Material 3, Android API 36, and JDK 21 baseline.
- Focused foundation/design-system/platform modules instead of one giant core module.
- Minimal runnable Compose app shell.
- Billing and entitlement abstractions are started without coupling UI to Play Billing.
- Generated app publishing, `.appfactory` metadata, managed-file sync, sync PR creation, and fleet sync orchestration exist in the live app-incubator service.
- Architecture, quality, security, roadmap, and agent rules exist and are aligned with the hybrid platform model.

What is not yet true:

- Several foundation modules from the bootstrap prompt are still only planned, not implemented.
- The repository is not yet the full 100+ app operating architecture. Generated-app verification, artifact publishing, emulator/UI gates, performance gates, security/dependency scans, and reproducible fleet infrastructure remain open.
- The latest App Incubator runtime under `/srv/appfactory/app-incubator` is ahead of the sibling `../appfactory-setup` source snapshot and is not versioned in this repository.

## Acceptance Matrix

| Prompt requirement | Current status | Notes |
|---|---:|---|
| Buildable Gradle Android repository | Done | `./gradlew projects` and `./gradlew test` pass. |
| Gradle Kotlin DSL | Done | Root and module builds use Kotlin DSL. |
| Version catalog | Done | Versions are centralized in `gradle/libs.versions.toml`. |
| Build logic / convention plugins | Partial | Android application, library, and Compose conventions exist; test/Kotlin-only conventions are not complete. |
| Kotlin | Done | Kotlin is the default implementation language. |
| Jetpack Compose | Done | Used in `sample-app` and design-system modules. |
| Material 3 | Done | Design system wraps Material 3. |
| Shared foundation modules | Partial | `analytics-api`, `config`, `logging-api`, `preferences-api`, `result`, `testing`, `security-api`, `network-api`, `common-model`, `core-datastore`, and `core-navigation` exist. Remaining demand-driven modules (for example consent/storage specializations) are still deferred. |
| Shared design system | Partial | Tokens, theme, scaffold, button, card, state views, and settings row exist. Template screenshot baseline is now wired via Compose Preview screenshot tests; dark mode tokens and richer typography/spacing/shapes remain. |
| Template app | Done | Modular template app exists under `apps/template-app/**` with app/domain/data/feature/navigation/config modules. |
| Sample feature | Done | Onboarding, Home, and Settings/Privacy are extracted into feature modules under `apps/template-app/feature/**`. |
| Fake repository | Done | `InMemoryTemplateRepository` exists in the template app. |
| Settings/privacy screen | Done | Implemented in `apps/template-app/feature/settings`. |
| Onboarding flow | Done | Implemented in `apps/template-app/feature/onboarding`. |
| App-specific navigation module | Done | App-local `TemplateScreen` exists in `apps/template-app/navigation`. |
| Quality gates | Done | `docs/quality-gates.md` exists and commands are documented. |
| Unit tests | Done | Foundation/result and entitlement tests exist; template app config/repository/use-case/state-holder tests exist; template app screenshot tests now exist in `src/screenshotTest`. |
| Architecture docs | Done | Architecture, roadmap, security, quality, billing, and product-ID docs exist. |
| AI agent instructions | Done | `AGENTS.md` exists with platform rules. |
| App generator skeleton | Partial | `tools/app-generator/` now clones and rewrites template modules into `apps/<slug>/**`; `settings.gradle.kts` registration is still manual by design. |
| Bootstrap report | Done | `docs/BOOTSTRAP_REPORT.md` exists and captures environment, assumptions, risks, and verification commands. |
| Final delivery report | Done | `docs/FINAL_BOOTSTRAP_DELIVERY_REPORT.md` exists with build/run/generator status and deferred tasks. |
| ADR set from bootstrap prompt | Done | Repository/modularization/foundation/design-system/template-app/AI-workflow ADRs are documented (plus billing ADR). |
| No secrets in repo | Done | No generated secrets were found during this review. |

## Template App Quality Assessment

The modular template app now proves the intended generated-app shape: split modules, design-system-first UI, fake repository, onboarding, settings/privacy, use-case/state-holder flow, and both non-UI and screenshot test coverage.

Remaining golden-path gaps:

- Richer loading/error paths driven by repository failure modes.
- Dedicated ViewModel integration once lifecycle-viewmodel-compose is introduced in this template path.
- Version/build information surfaced from generated build config values.
- Optional follow-up: automatic or assisted `settings.gradle.kts` registration safeguards.
- Broader navigation/persistence foundations for future generated app scale.

## Recommended Next Milestones

Milestone 13 should focus on **Generated-App Fixture Verification**.

Remaining scope:

- Generate a disposable app from `tools/app-generator/` during CI or tests.
- Validate that the generated module structure, package rewrite, managed-file metadata expectations, and settings include guidance remain correct.
- Prefer an isolated fixture project or structural validation first, then graduate to a full generated-app Gradle build.

Milestone 14 should focus on **Artifact Publishing** so generated app repositories can consume versioned internal platform artifacts instead of local source modules.

Milestone 15 should focus on **Emulator/UI and Screenshot Baselines** so template app flows and visual regressions are checked by automation.

Parallel infrastructure hardening should consolidate the current `/srv/appfactory/app-incubator` runtime implementation into versioned source. `../appfactory-setup` documents the NUC setup and contains an older App Incubator snapshot, but it is not a Git repository and does not currently provide reproducible source for all live publish/sync/fleet/emulator-smoke behavior.

Do not start real billing, real auth, real analytics providers, or real network integrations in this milestone.
