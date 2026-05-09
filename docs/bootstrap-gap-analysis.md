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

- The template app is not yet split into the full `apps/template-app/**` module tree.
- There is no `apps/template-app/**` module tree in this repository.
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
| Template app | Partial | `sample-app` now demonstrates Home, Onboarding, Settings/Privacy, fake repository, use cases, and analytics/preferences abstractions. It is not yet split into `apps/template-app/**`. |
| Sample feature | Partial | Implemented inside `sample-app`; not extracted into feature modules. |
| Fake repository | Done | `InMemoryTemplateRepository` exists in the template app. |
| Settings/privacy screen | Done | Implemented in `sample-app`. |
| Onboarding flow | Done | Implemented in `sample-app`. |
| App-specific navigation module | Partial | App-local `TemplateScreen` routes exist, but not as a separate navigation module. |
| Quality gates | Done | `docs/quality-gates.md` exists and commands are documented. |
| Unit tests | Partial | Foundation/result, entitlement, and sample app config tests exist; template repository/use-case tests are missing because those layers do not exist yet. |
| Architecture docs | Done | Architecture, roadmap, security, quality, billing, and product-ID docs exist. |
| AI agent instructions | Done | `AGENTS.md` exists with platform rules. |
| App generator skeleton | Partial | `tools/app-generator/` exists and creates placeholder app folders; it does not yet copy/rename template modules. |
| Bootstrap report | Missing | `docs/BOOTSTRAP_REPORT.md` is not present. |
| Final delivery report | Missing | `docs/FINAL_BOOTSTRAP_DELIVERY_REPORT.md` is not present. |
| ADR set from bootstrap prompt | Partial | Billing ADR exists; repository/modularization/design-system/template-app/AI workflow ADRs are missing. |
| No secrets in repo | Done | No generated secrets were found during this review. |

## Template App Quality Assessment

The current `sample-app` now proves the build, Compose setup, Material 3 theme, design-system dependency path, fake repository, onboarding, settings/privacy, and simple use-case flow. It still needs modular extraction before it fully represents the target generated app shape.

Remaining golden-path gaps:

- Separate app modules under `apps/template-app/**`.
- Feature module boundaries for onboarding, home, and settings.
- Rich loading/error states driven by repository failures.
- Dedicated ViewModel once lifecycle-viewmodel-compose is added.
- Version/build information from generated build config.
- More complete app-generator copy/rename behavior.
- UI tests or screenshot tests for the template screens.

## Recommended Next Milestone

Milestone 5 should be **Template App Golden Path**.

Remaining scope:

- Add `apps/template-app/**` or intentionally rename/migrate `sample-app` into that structure.
- Extract app domain, data, feature, navigation, and config modules.
- Add missing foundation abstractions only when required by the modular template app (`security`, `network`, `navigation`, and `common/model` first).
- Expand `tools/app-generator/` so it can copy/rename template modules safely.
- Add bootstrap and final delivery reports after the implementation is verified.

Do not start real billing, real auth, real analytics providers, or real network integrations in this milestone.
