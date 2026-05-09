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
- Bootstrap/final delivery reports and the ADR set requested by the prompt are incomplete.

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
| Shared foundation modules | Partial | `analytics-api`, `config`, `logging-api`, `preferences-api`, `result`, and `testing` exist. Security, datastore implementation, network, navigation, and common/model modules remain. |
| Shared design system | Partial | Tokens, theme, scaffold, button, card, state views, and settings row exist. Missing dark mode tokens, typography/spacing/shapes, preview and screenshot strategy. |
| Template app | Done | Modular template app exists under `apps/template-app/**` with app/domain/data/feature/navigation/config modules. |
| Sample feature | Done | Onboarding, Home, and Settings/Privacy are extracted into feature modules under `apps/template-app/feature/**`. |
| Fake repository | Done | `InMemoryTemplateRepository` exists in the template app. |
| Settings/privacy screen | Done | Implemented in `apps/template-app/feature/settings`. |
| Onboarding flow | Done | Implemented in `apps/template-app/feature/onboarding`. |
| App-specific navigation module | Done | App-local `TemplateScreen` exists in `apps/template-app/navigation`. |
| Quality gates | Done | `docs/quality-gates.md` exists and commands are documented. |
| Unit tests | Partial | Foundation/result and entitlement tests exist; template app config/repository/use-case/state-holder tests now exist. UI tests/screenshot tests are still missing. |
| Architecture docs | Done | Architecture, roadmap, security, quality, billing, and product-ID docs exist. |
| AI agent instructions | Done | `AGENTS.md` exists with platform rules. |
| App generator skeleton | Partial | `tools/app-generator/` exists and creates placeholder app folders; it does not yet copy/rename template modules. |
| Bootstrap report | Missing | `docs/BOOTSTRAP_REPORT.md` is not present. |
| Final delivery report | Missing | `docs/FINAL_BOOTSTRAP_DELIVERY_REPORT.md` is not present. |
| ADR set from bootstrap prompt | Partial | Billing ADR exists; repository/modularization/design-system/template-app/AI workflow ADRs are missing. |
| No secrets in repo | Done | No generated secrets were found during this review. |

## Template App Quality Assessment

The modular template app now proves the intended generated-app shape: split modules, design-system-first UI, fake repository, onboarding, settings/privacy, use-case/state-holder flow, and test coverage for core non-UI behavior.

Remaining golden-path gaps:

- Richer loading/error paths driven by repository failure modes.
- Dedicated ViewModel integration once lifecycle-viewmodel-compose is introduced in this template path.
- Version/build information surfaced from generated build config values.
- More complete app-generator copy/rename behavior for module scaffolding.
- UI tests or screenshot tests for template screens.

## Recommended Next Milestone

Milestone 6 should focus on **Generator Expansion and Delivery Artifacts**.

Remaining scope:

- Expand `tools/app-generator/` so it can safely clone/rename template app modules and package IDs.
- Add missing foundation abstractions only when required by generated apps (`security`, `network`, and `common/model` first).
- Add bootstrap and final delivery reports after implementation/verification checkpoints.
- Add the remaining ADR set requested by the bootstrap target.

Do not start real billing, real auth, real analytics providers, or real network integrations in this milestone.
