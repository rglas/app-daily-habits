# Android App Factory Agent Guide

This repository is the seed for an Android app platform intended to support 25-100 production apps. Agents working here should preserve the platform architecture: Kotlin, Jetpack Compose, Material 3, Gradle Kotlin DSL, version catalogs, convention plugins, modular foundation modules, and AI-agent-friendly documentation.

## Architecture Rules

- Treat this repository as the baseline for generated app repositories, not as one copied code dump per app.
- Shared foundation behavior belongs in versioned platform modules or documented future modules.
- App-specific behavior belongs in generated app repositories or app-specific feature modules.
- Follow the hybrid platform model documented in [docs/architecture.md](docs/architecture.md).
- Published app repos must carry template metadata and a managed-file manifest under `.appfactory/`.
- Template sync work must only update managed files and must never overwrite `apps/<slug>/**`.
- Do not introduce a giant shared `core` module.
- Do not couple app screens directly to provider SDKs for networking, analytics, logging, billing, auth, crash reporting, or sensitive storage.
- Add or update an ADR for platform decisions that affect many generated apps.
- Keep documentation, quality gates, and security rules updated with architecture changes.

## Toolchain Rules

- Standard Gradle runtime JDK: JDK 21.
- Standard Android SDK: `compileSdk = 36`, `targetSdk = 36`, `minSdk = 26`.
- Java source/target compatibility and Kotlin JVM target stay at 17 until an ADR or documented toolchain milestone raises the bytecode target.
- Keep Gradle, Android Gradle Plugin, Kotlin, Compose, AndroidX, and coroutines versions in `gradle/libs.versions.toml`.
- Do not silently change compileSdk, targetSdk, minSdk, AGP, Gradle, Kotlin, Compose, or JDK versions.
- Any toolchain version change must update `README.md`, `docs/architecture.md`, and `docs/quality-gates.md` when those files mention the affected versions.
- Any template sync or repo publishing change must document the managed-file boundary and the repo recovery path.
- Before reporting completion after toolchain work, run the documented verification commands or report the exact missing SDK/JDK/package that prevents them.

## Premium / Billing / Entitlement Rules

- Every app is free-to-install by default.
- Do not create separate Free and Pro app package IDs unless a future ADR explicitly changes this.
- Do not create `.pro` package IDs by default.
- Do not create separate `app-free` and `app-pro` modules by default.
- Do not call Google Play Billing directly from Compose screens, ViewModels, feature modules, or app-specific UI code.
- Billing provider APIs must be hidden behind platform billing interfaces.
- Premium access must be checked through a shared entitlement abstraction.
- Premium-only actions must be guarded in domain/use-case logic, not only hidden in UI.
- UI may show locked states or paywall entry points, but it must not be the only enforcement layer.
- Product IDs must be declared in app configuration, not hardcoded throughout the codebase.
- Billing implementation must be replaceable.
- Do not log purchase tokens, order IDs, account identifiers, email addresses, or payment-related data.
- Do not store purchase tokens in plain text.
- Restore purchases must be supported in every monetized app.
- Tests must cover premium locked, unlocked, pending, failed, and restored states.
- Paywall copy is app-specific and must not be hardcoded inside platform modules.
- The design system may provide visual components for premium badges or locked states, but it must not contain billing logic.
