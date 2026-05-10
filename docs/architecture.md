# Architecture

This platform uses a hybrid architecture for building and maintaining 25-100 Android apps from a shared foundation.

## Repository Strategy

The target operating model is:

```text
Platform repo + generated app repos + fleet registry
```

- The platform repository owns reusable foundation modules, design system modules, Gradle convention plugins, generators, reference apps, documentation, and ADRs.
- Generated app repositories own app-specific product code, branding, content, release configuration, and app-specific feature composition.
- Published app repositories carry `.appfactory/appfactory.json` plus a managed-file manifest so future sync jobs can update only platform-owned files.
- The fleet registry tracks each app repository, platform version, owner, signing mode, release channel, and important feature flags.

## Platform Artifact Distribution

Generated app repositories are expected to consume shared platform modules as versioned Maven artifacts instead of copying source.

- Local publish path for this repository: `build/local-maven-repo`
- Publish task: `./gradlew publishPlatformArtifactsToLocalMaven`
- Coordinate model:
  - `groupId = de.robertglas.appfactory.platform`
  - `artifactId = <module-path with ':' replaced by '-'>`
  - `version = appFactoryPlatformVersion` (default `0.1.0-local-SNAPSHOT`)

See [Local Artifact Publishing](artifact-publishing.md) for commands and consumer setup.

## Module Strategy

Use a hybrid modular architecture:

- Foundation modules for fleet-wide services such as logging, networking, security, analytics, consent, storage, navigation, configuration, and testing.
- Design system modules for tokens, themes, components, templates, previews, and screenshot tests.
- Feature packs for reusable product capabilities.
- App-specific modules for app-only behavior and screens.
- Reference template app modules under `apps/template-app/**` as the generated-app baseline shape.
- API/implementation splits only where provider replacement, security control, or test isolation is valuable.

Foundation modules must not depend on app-specific or feature-specific modules. Design system modules must not contain business, billing, or entitlement logic.

## Technology Direction

- Kotlin
- Jetpack Compose
- Material 3
- Gradle Kotlin DSL
- Version catalogs
- Convention plugins
- Hilt for Android dependency wiring
- Coroutines and Flow
- AndroidX libraries such as DataStore, Room, WorkManager, Navigation Compose, Baseline Profiles, and Macrobenchmark where appropriate

## Toolchain Baseline

Milestone 1.5 standardizes the skeleton on Android API 36 and JDK 21:

- Gradle runs on JDK 21 locally and in CI.
- Android `compileSdk` is 36.
- Android `targetSdk` is 36.
- Android `minSdk` is 26.
- Java source and target compatibility remain 17.
- Kotlin JVM target remains 17.

The Gradle runtime JDK controls the JVM used to execute Gradle, Android Gradle Plugin, Kotlin Gradle Plugin, and build logic. The Java/Kotlin bytecode target controls the classfile level produced for app and library code. Those values are intentionally different: JDK 21 runs the build, while bytecode remains at 17 until the platform intentionally raises it.

Toolchain versions are centralized in `gradle/libs.versions.toml` and build conventions are centralized in `build-logic`.

## Monetization Architecture

All apps are free-to-install by default. Premium/Pro access is unlocked inside the same package through future purchases, subscriptions, or account-backed entitlements.

```text
App UI
  ↓
Feature ViewModel / Presentation Logic
  ↓
Use Case / Domain Logic
  ↓
EntitlementManager
  ↓
BillingRepository
  ↓
Billing Provider Implementation
      - Google Play Billing, later
      - RevenueCat, optional later
      - Backend validation, optional later
```

- UI does not know purchase tokens.
- Domain logic does not know Google Play Billing APIs.
- Google Play Billing must be hidden behind a later `platform:billing-googleplay` implementation.
- `platform:billing-api` contains only abstractions and models.
- `platform:entitlement` owns access decisions.
- `platform:paywall` may provide shared paywall presentation helpers, but app-specific copy, pricing and feature messaging remain app-specific.

Premium checks must happen in two places:

1. UI layer, to show locked states and paywall entry points.
2. Domain/use-case layer, to prevent bypassing locked actions.

## Cross-Platform Posture

The platform is Android-first. Keep backend APIs clean and design tokens exportable so web or other clients can be added later. Kotlin Multiplatform can be introduced for selected pure Kotlin domain modules when there is proven product value, but it is not the default starting point.
