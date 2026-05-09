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

- The template app is not yet a feature-complete golden-path app.
- There is no `apps/template-app/**` module tree in this repository.
- There are no onboarding, settings/privacy, fake repository, app domain/use-case modules, or app-specific navigation modules in the template repo.
- Several foundation modules from the bootstrap prompt are still only planned, not implemented.
- The app generator skeleton lives operationally in the app-incubator workflow, not as `tools/app-generator/` in this repository.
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
| Shared foundation modules | Partial | `config`, `logging-api`, `result`, and `testing` exist. Analytics, security, datastore, network, navigation, and common/model modules remain. |
| Shared design system | Partial | Tokens, theme, and scaffold exist. Missing richer components, dark mode tokens, typography/spacing/shapes, preview and screenshot strategy. |
| Template app | Partial | `sample-app` is a minimal shell, not the requested `apps/template-app` golden path. |
| Sample feature | Missing | No separate feature modules yet. |
| Fake repository | Missing | No template app repository/use-case/data layer yet. |
| Settings/privacy screen | Missing | Not implemented in the template app. |
| Onboarding flow | Missing | Not implemented in the template app. |
| App-specific navigation module | Missing | Not implemented in the template app. |
| Quality gates | Done | `docs/quality-gates.md` exists and commands are documented. |
| Unit tests | Partial | Foundation/result, entitlement, and sample app config tests exist; template repository/use-case tests are missing because those layers do not exist yet. |
| Architecture docs | Done | Architecture, roadmap, security, quality, billing, and product-ID docs exist. |
| AI agent instructions | Done | `AGENTS.md` exists with platform rules. |
| App generator skeleton | Partial | Publishing/generation exists in app-incubator, but this repo does not yet contain `tools/app-generator/`. |
| Bootstrap report | Missing | `docs/BOOTSTRAP_REPORT.md` is not present. |
| Final delivery report | Missing | `docs/FINAL_BOOTSTRAP_DELIVERY_REPORT.md` is not present. |
| ADR set from bootstrap prompt | Partial | Billing ADR exists; repository/modularization/design-system/template-app/AI workflow ADRs are missing. |
| No secrets in repo | Done | No generated secrets were found during this review. |

## Template App Quality Assessment

The current `sample-app` proves the build, Compose setup, Material 3 theme, and design-system dependency path. It does not yet prove the app architecture expected for generated production apps.

Missing golden-path qualities:

- Presentation state model for loading/error/empty/content.
- ViewModel or state holder boundary.
- Domain model and use cases.
- Data repository abstraction with fake/local implementation.
- Onboarding state persistence.
- Settings/privacy screen with version/build information and reset action.
- App-local navigation routes outside foundation modules.
- Analytics abstraction usage from feature/presentation code.
- Tests around repository and use-case behavior.

## Recommended Next Milestone

Milestone 5 should be **Template App Golden Path**.

Scope:

- Add `apps/template-app/**` or intentionally rename/migrate `sample-app` into that structure.
- Implement Home, Onboarding, and Settings/Privacy.
- Add app domain, data, fake repository, and navigation modules.
- Expand design-system components needed by those screens.
- Add missing foundation abstractions only when required by the template app (`analytics`, `datastore/preferences`, `navigation`, and `common/model` first).
- Add `tools/app-generator/` skeleton that can create a new app folder and document manual follow-up steps.
- Add bootstrap and final delivery reports after the implementation is verified.

Do not start real billing, real auth, real analytics providers, or real network integrations in this milestone.
