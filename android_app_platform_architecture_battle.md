# Architecture Battle for a Scalable Android App Platform

**Target:** 25–100 production Android apps built from a common foundation.  
**Preferred stack:** Kotlin, Jetpack Compose, modern Android architecture.  
**Output:** Production-oriented architecture specification for human engineers and AI coding agents.  
**Date:** 2026-05-08.

---

## Source Baseline

This document uses the following current public platform guidance as baseline assumptions:

- Android Architecture Guide and Recommendations: robust, testable, maintainable architecture, repository-based data layer, optional domain layer, observable UI state.
- Jetpack Compose and Material 3 as the recommended modern UI path for new Android apps.
- Android DataStore, Room, WorkManager, Baseline Profiles, Macrobenchmark, Play Integrity, Android Keystore, and Network Security Configuration as relevant Android platform building blocks.
- Kotlin Multiplatform as production-ready and officially supported for sharing business logic, but not automatically the right default for every Android-first app family.

Reference links are listed at the end.

---

# 1. Executive Summary

## Recommended overall strategy

Use a **hybrid platform architecture**:

1. A central **Android App Platform repository** containing:
   - Foundation Kit modules.
   - Design System modules.
   - Gradle convention plugins.
   - App template.
   - Sample/reference apps.
   - Feature-pack examples.
   - Generators for apps, modules, screens, tests, and brand packs.
   - Architecture rules, ADRs, and AI-agent instructions.

2. Each production app lives in its own **app repository**, generated from the platform template and consuming the Foundation Kit as **versioned internal Maven artifacts and Gradle convention plugins**.

3. A small **fleet registry** tracks which app uses which platform version, dependency set, signing setup, release channel, and critical feature flags.

4. Foundation changes are distributed by:
   - SemVer releases of foundation artifacts.
   - Automated update PRs into app repos.
   - Compatibility tests.
   - Migration guides.
   - Security hotfix trains.

## Why this wins

This strategy beats pure copy-paste templates because it prevents silent divergence. It beats a giant monorepo of 100 apps because release ownership, CI cost, app privacy, app-specific experiments, and AI-agent context remain manageable. It beats premature Kotlin Multiplatform because Android velocity remains high while the architecture keeps cross-platform seams open.

## Core trade-offs

| Trade-off | Decision |
|---|---|
| Maximum consistency vs. app autonomy | Versioned platform repo + app repos. |
| Fast first app vs. scalable fleet | Slightly more setup now to avoid 100-app chaos later. |
| Full offline-first everywhere vs. simpler apps | Offline-capable data architecture, offline-first only where product value exists. |
| One design system vs. app individuality | Shared token/component system with per-app brand packs. |
| Android-only speed vs. future web | Android-first, API-first, design-token export; KMP only for selected pure business logic. |
| Heavy abstraction vs. direct Jetpack usage | Interfaces around critical fleet-level services; direct Jetpack usage where low risk. |

## What is intentionally not done

- No copy-paste core code per app.
- No one giant `core` God module.
- No mandatory KMP for all modules on day one.
- No Compose Multiplatform as default web strategy.
- No certificate pinning by default for every app.
- No analytics before consent where consent is legally required.
- No dynamic feature modules unless APK size or install-time delivery truly requires them.
- No AI-generated code accepted without architecture checks, tests, and lint gates.

---

# 2. Final Architecture Decision

## Repository strategy

**Final decision:**

```text
Platform repo + generated app repos + fleet registry
```

- `android-app-platform`: shared foundation, design system, build logic, generators, sample apps, docs.
- `app-<name>` repositories: production apps generated from template.
- `app-fleet-registry`: machine-readable inventory of app repos, platform versions, release channels, owner, signing mode, feature flags, and update status.

## Module strategy

Use a **hybrid modular architecture**:

- Foundation modules for cross-cutting platform services.
- Design-system modules for tokens, themes, components, templates, previews, screenshot tests.
- Feature modules for reusable feature packs.
- App-specific features inside app repos.
- API/implementation separation only where replacement or test isolation is useful.

## Shared core strategy

The shared foundation is published as internal artifacts:

```text
com.yourorg.platform:foundation-network-api:1.4.0
com.yourorg.platform:foundation-network-okhttp:1.4.0
com.yourorg.platform:foundation-security:1.4.0
com.yourorg.platform:design-system:1.4.0
com.yourorg.platform:android-application-conventions:1.4.0
```

The app never copies foundation implementation code. It consumes published, versioned dependencies.

## App template strategy

The app template is a generator, not a static zip:

```bash
./tools/platform-cli create-app \
  --id quote-daily \
  --package com.yourorg.quotedaily \
  --brand quote_daily \
  --features onboarding,settings,content-list \
  --auth none \
  --analytics privacy-safe
```

The generator creates:

- App repository skeleton.
- `AGENTS.md`, `README.md`, `ARCHITECTURE.md`.
- App config module.
- Brand tokens.
- Initial navigation shell.
- CI workflow.
- Sample unit/UI tests.
- Privacy checklist.
- Release checklist.

## Versioning strategy

- Foundation Kit uses SemVer.
- Breaking changes require migration notes and compatibility tests.
- Security fixes produce patch releases and automated fleet PRs.
- Deprecations require at least one minor release grace period unless security-critical.

## Update and merge strategy

Apps update foundation via dependency version bumps, not manual merges. Template changes are distributed through a template-sync mechanism only for files explicitly marked as generated/managed. App-specific files are never overwritten.

## Design-system strategy

- Material 3-based Compose design system.
- Custom token layer above Material 3.
- Per-app brand packs.
- Dynamic color allowed only when brand permits it.
- Preview catalog and screenshot tests mandatory.
- Token export path to web using Style Dictionary or an equivalent token pipeline.

## Security strategy

- Security defaults live in foundation.
- Sensitive behavior is opt-in but standardized.
- Token storage, logging, analytics, backup, network security, dependency scanning, and release hardening are centrally controlled.
- Apps may not bypass security wrappers for auth, token storage, analytics, or networking.

## Testing strategy

- Every foundation module has unit tests and contract tests.
- Every app has unit tests, lint/static analysis, smoke UI tests, release smoke tests, and crash monitoring.
- Baseline Profiles and Macrobenchmark are required for apps with serious growth potential or heavy UI.
- Screenshot tests required for design-system components and core screen templates.

## CI/CD strategy

- PR checks are fast and affected-module aware.
- Nightly checks are deeper and include emulator/UI/performance/security scans.
- Release pipelines are reproducible, signed, gated, and staged.
- Play Store deployments are automated but require human approval for production rollout.

## Web/cross-platform strategy

- Android-first today.
- API-first backend boundary.
- Design tokens exportable to web.
- KMP-ready pure Kotlin domain modules, but do not force KMP everywhere.
- Use React/Next.js for web if web becomes important, consuming the same backend APIs and design tokens.

---

# Battle Scoring Method

Each option is scored 1–10. For **Risk**, 10 means lowest operational risk; 1 means highest risk.

---

# Battle 1: Fundamental Architecture Model

## Options

1. Each app as its own repository with copied starter template.
2. Each app as its own repository plus shared versioned core libraries.
3. Monorepo with all apps and shared modules.
4. Hybrid: central core/platform repo plus app repos plus template generator.
5. Kotlin Multiplatform as shared core for Android and later web/backend options.
6. Native Android-only with a deliberate later web boundary.

## Expert debate

**Lead Architect:** Copying a starter template is fast for app 1 and app 2, but by app 20 every bug fix becomes a forensic exercise. It is not an architecture; it is delayed technical debt.

**Security Expert:** Copy-paste is unacceptable for token handling, logging, analytics, and network security. A security patch must land everywhere through dependency updates, not manual edits.

**Performance Specialist:** A monorepo can optimize shared builds, but 100 apps in one Gradle graph can become slow unless the build is aggressively isolated and affected-task aware. It is powerful but operationally heavy.

**Design Critic:** A pure library approach without template and design rules will still diverge visually. The generator and design-system contracts are as important as the core modules.

## Pros and cons

| Option | Strongest arguments for | Strongest arguments against |
|---|---|---|
| Copied starter template | Very fast initial setup; no artifact publishing needed. | Divergence, manual security fixes, inconsistent releases, high long-term maintenance. |
| App repos + versioned core libraries | Strong update path; independent app releases; good fleet scaling. | Needs artifact publishing, compatibility discipline, migration docs. |
| Full monorepo | Atomic changes across all apps; easy refactoring; strong consistency. | Huge CI/build scope; app-specific release complexity; AI-agent context can become too large. |
| Hybrid platform repo + app repos + generator | Best balance of consistency, autonomy, updateability, AI friendliness. | Requires upfront platform engineering discipline. |
| KMP shared core | Future iOS/web/server sharing; pure Kotlin reuse. | Adds constraints and complexity before cross-platform demand is proven. |
| Native Android-only with web boundary | Fastest Android velocity; clean platform focus. | Later web may duplicate business rules unless API/domain boundaries are designed now. |

## Critical questions

- How does a security fix propagate to 80 apps within 24 hours?
- Who owns breaking changes and migration guides?
- Can an AI agent understand where to put new code without reading 100 apps?
- Can one successful app diverge without harming the platform?
- Are future web needs real enough to justify KMP constraints today?

## Risks and countermeasures

| Risk | Countermeasure |
|---|---|
| Apps remain on old foundation versions | Fleet registry, Renovate-style PRs, dashboard, release policy. |
| Breaking changes block many apps | SemVer, deprecation windows, compatibility tests, migration scripts. |
| Template drift | Generated-file markers, template-sync tool, app skeleton tests. |
| Platform repo becomes bottleneck | Clear module ownership, ADRs, release cadence. |
| KMP complexity slows Android | Keep KMP optional and limited to pure business logic later. |

## Score matrix

| Option | Maintainability | Scale 25–100 | Security | Performance | DX | AI-coder | Foundation updates | Testability | Build/CI simplicity | Future-proof | Risk | Total |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| Copied template | 3 | 2 | 2 | 6 | 7 | 5 | 1 | 4 | 8 | 3 | 2 | 43 |
| App repos + shared libs | 8 | 8 | 8 | 8 | 7 | 7 | 9 | 8 | 7 | 7 | 8 | 85 |
| Full monorepo | 8 | 7 | 9 | 7 | 6 | 6 | 10 | 9 | 4 | 8 | 6 | 80 |
| Hybrid platform + app repos + generator | 9 | 9 | 9 | 8 | 8 | 9 | 9 | 9 | 7 | 9 | 8 | 94 |
| KMP-first shared core | 7 | 7 | 7 | 7 | 5 | 6 | 8 | 7 | 5 | 9 | 5 | 73 |
| Android-only + later web boundary | 7 | 7 | 7 | 9 | 8 | 8 | 7 | 8 | 8 | 6 | 7 | 82 |

## Intermediate decision

**Winner:** Hybrid platform repo + app repos + generator.  
**Secondary decision:** Android-first with KMP-ready seams, not KMP-first.

---

# Battle 2: Modularization and Project Structure

## Options

1. Layer-based: `core`, `data`, `domain`, `ui`, `app`.
2. Feature-based: `feature-x-api`, `feature-x-impl`.
3. Hybrid: foundation + design + reusable feature packs + app-specific features.
4. App-family model with reusable feature packs.
5. Dynamic Feature Modules.
6. Very flat structure vs. highly structured modular setup.

## Expert debate

**Lead Architect:** A pure layer structure becomes vague across 100 apps. A pure feature structure can duplicate foundation concerns. Hybrid is the only model that maps to app families.

**Security Expert:** Security-sensitive APIs must not be scattered into feature modules. Networking, token storage, analytics, logging redaction, and backup policy need central ownership.

**Performance Specialist:** Too many tiny modules increase configuration and build overhead. Use modules where they enforce boundaries or improve reuse, not for architectural theater.

**Design Critic:** UI components must not live inside random feature modules if they are reusable. Shared components belong in design-system modules; app-specific layouts belong in app features.

## Pros and cons

| Strategy | Strongest arguments for | Strongest arguments against |
|---|---|---|
| Layer-based | Simple mental model; familiar Clean Architecture. | Can create horizontal God layers; weak feature ownership. |
| Feature-based | Clear ownership; scalable product development. | Cross-cutting concerns can duplicate; API/impl split can be overused. |
| Hybrid | Best separation of foundation, reusable features, and app-specific code. | Needs explicit dependency rules. |
| Feature packs | Speeds up app creation; common capabilities reusable. | Can become too generic or too product-specific. |
| Dynamic features | Useful for large apps and conditional delivery. | More release/testing complexity; not needed by default. |
| Flat structure | Fast initial work. | Fails when app count and feature count grow. |

## Dependency rules

1. App modules may depend on feature modules, foundation modules, and design system.
2. Feature modules may depend on foundation APIs and design system.
3. Feature implementation modules may depend on foundation implementations only through DI wiring if necessary.
4. Foundation modules must not depend on app-specific or feature-specific modules.
5. Design-system modules must not depend on feature modules.
6. Domain models must not depend on Android UI classes.
7. Data source models stay internal to data modules.
8. No cyclic dependencies.
9. No module may depend directly on Firebase/Sentry/analytics SDKs except implementation modules specifically designed for that provider.
10. Critical services must expose stable interfaces.

## Preventing God modules

- Split foundation by capability.
- Use `api` modules only for contracts.
- Keep implementation modules provider-specific.
- Enforce module size alerts.
- Run dependency graph checks in CI.
- Require ADR for adding new foundation capability.

## Modules from day one

- `build-logic`
- `foundation-common`
- `foundation-result`
- `foundation-config`
- `foundation-logging-api`
- `foundation-logging-impl`
- `foundation-network-api`
- `foundation-network-okhttp`
- `foundation-security`
- `foundation-storage-datastore`
- `foundation-database-room`
- `foundation-navigation`
- `foundation-analytics-api`
- `foundation-consent`
- `foundation-testing`
- `design-system-tokens`
- `design-system-theme`
- `design-system-components`
- `app-template`
- `sample-app`

## Modules to introduce later

- `foundation-auth-appauth`
- `foundation-billing`
- `foundation-notifications`
- `foundation-remote-config`
- `foundation-flags-remote`
- `foundation-observability-otel`
- Dynamic feature modules.
- KMP variants of selected modules.

## Score matrix

| Option | Maintainability | Scale | Security | Performance | DX | AI-coder | Updates | Testability | Build/CI simplicity | Future-proof | Risk | Total |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| Layer-based | 6 | 5 | 6 | 7 | 7 | 6 | 6 | 7 | 8 | 5 | 6 | 69 |
| Feature-based | 7 | 8 | 6 | 7 | 7 | 8 | 7 | 8 | 6 | 7 | 7 | 78 |
| Hybrid | 9 | 9 | 9 | 8 | 8 | 9 | 9 | 9 | 7 | 9 | 8 | 94 |
| Feature packs only | 7 | 8 | 6 | 7 | 8 | 8 | 7 | 7 | 7 | 7 | 6 | 78 |
| Dynamic features | 6 | 6 | 6 | 6 | 5 | 5 | 6 | 6 | 4 | 7 | 5 | 62 |
| Flat | 4 | 3 | 4 | 8 | 8 | 6 | 3 | 5 | 9 | 3 | 4 | 57 |

## Intermediate decision

Use a **hybrid modular architecture** with a lean starting module set. Add deeper API/impl splits only where the replacement value is real.

---

# Battle 3: Common Android Foundation Kit

## Principle

The Foundation Kit is not a dumping ground. It is a set of small, versioned, tested capabilities that solve repeated fleet-wide problems.

## Foundation capability decisions

| Area | Core or optional? | Shape | Default | Avoid |
|---|---|---|---|---|
| Security | Core | Interfaces + hardened defaults | Keystore-backed primitives, network security config, safe logging | Ad-hoc crypto, secrets in repo |
| Auth | Optional pack | API + provider impl | OIDC/AppAuth + PKCE when needed | Custom OAuth implementations |
| API layer | Core | API + OkHttp/Retrofit impl | Retrofit/OkHttp for Android REST | Raw HTTP calls in features |
| Networking | Core | Central client factory | TLS-only, interceptors, retry policy, request IDs | Per-feature OkHttp clients |
| Local Storage | Core | DataStore wrappers | Proto DataStore for typed config | SharedPreferences for new production settings |
| Database | Optional but ready | Room base + migration tooling | Room per app/data module | One huge shared DB for all app types |
| Caching | Core patterns | Policy classes | TTL/ETag/cache key standards | Hidden caching inside random repos |
| Navigation | Core shell | Adapter over Navigation Compose | Typed routes, feature destination contracts | Hard-coded string routes everywhere |
| Logging | Core | API + provider impl | Redaction-first logger | Logging PII/tokens |
| Crash Reporting | Optional provider | API + implementation | Sentry or Crashlytics implementation | Direct SDK usage in app code |
| Analytics | Core API, optional impl | Consent-aware event API | No-op until consent/legal basis | Event calls before consent |
| Consent | Core | Consent state service | Central consent gate | Per-screen consent logic |
| Feature Flags | Core API | Local + remote provider | Local default flags, remote optional | Flags without expiry/owner |
| Remote Config | Optional | Provider impl | Firebase/own backend as needed | Business-critical behavior only remote |
| Error Handling | Core | Result/Error taxonomy | `AppResult`, `AppError`, mapper | Throwing raw exceptions to UI |
| State Handling | Core | UI state helpers | Loading/Content/Empty/Error patterns | Screen-specific chaos |
| Background Work | Optional core | WorkManager helpers | Idempotent workers | Unbounded background work |
| Notifications | Optional pack | Permission-aware API | Android 13+ permission handling | Notification spam |
| In-App Updates | Optional pack | Play Core wrapper | Flexible/immediate by policy | Blocking update without reason |
| Billing-ready | Optional pack | Interface-first | Stub + Play Billing module later | Billing code in UI |
| App Configuration | Core | Typed config | Generated app config | BuildConfig chaos |
| Dependency Injection | Core convention | Hilt modules + interfaces | Hilt | Global service locators |
| Build Plugins | Core | Gradle convention plugins | Kotlin DSL + Version Catalog | Copying Gradle blocks per app |
| Testing Utilities | Core | Fakes, rules, fixtures | Contract tests + fake services | Test-only code in production modules |
| Debug Tools | Debug-only | Leak/inspection/log tools | Debug drawer optional | Shipping debug tools in release |
| Theming | Core design | Token-based Compose theme | Material 3 base | Hard-coded colors |
| i18n | Core rules | Resource conventions | App-specific strings, shared system strings | Text hardcoded in Composables |
| Accessibility | Core defaults | Component rules/tests | Semantics, contrast, font scaling | Custom components without semantics |

## Overengineering line

Do **not** abstract every Jetpack API. Abstract only fleet-critical seams:

- Auth/token storage.
- Networking creation and error mapping.
- Analytics/consent.
- Logging/crash reporting.
- Feature flags/remote config.
- Storage of sensitive data.
- Navigation destination contracts.

Use Jetpack directly where replacement cost is low:

- Compose primitives.
- ViewModel.
- Coroutines/Flow.
- Room DAOs inside data modules.
- WorkManager workers through foundation helper conventions.

## Intermediate decision

Build a **small but serious Foundation Kit** with provider abstraction at critical seams and direct Jetpack usage elsewhere.

---

# Battle 4: Tech Stack

## Recommendation table

| Area | Recommendation | Alternative | Reason | Risk |
|---|---|---|---|---|
| Language | Kotlin | Java only for legacy interop | Modern Android default, concise, coroutine support | Kotlin version upgrades must be managed centrally |
| UI | Jetpack Compose | XML Views only for special legacy/SDK cases | Modern UI, previews, design-system productivity | Compose performance requires discipline |
| Design base | Material 3 / Material You | Custom Compose system | Strong Android-native baseline | Too generic if brand layer is weak |
| Build scripts | Gradle Kotlin DSL | Groovy | Type-safe build logic | Kotlin DSL knowledge required |
| Dependencies | Version Catalog | Hardcoded versions | Scales across many modules | Catalog governance needed |
| Build reuse | Gradle convention plugins | Copied Gradle config | Consistent app setup | Plugin maintenance cost |
| DI | Hilt | Koin, manual DI | Compile-time graph, Android ecosystem fit | KMP support weaker than Koin; generated code complexity |
| Networking | Retrofit + OkHttp | Ktor | Mature Android REST stack | Retrofit less KMP-friendly |
| KMP networking | Ktor | Retrofit per platform | Better if sharing network/data later | Adds stack split if introduced late |
| Database | Room | SQLDelight | Strong Android integration, migrations, Flow | SQLDelight better for KMP/manual SQL cases |
| Settings | Proto DataStore | Preferences DataStore | Typed schemas | More ceremony than preferences |
| JSON | Kotlinx Serialization | Moshi | KMP-ready, Kotlin-first | Retrofit converter setup must be standardized |
| Async | Coroutines + Flow | RxJava | Modern Android architecture fit | Misuse can leak or block |
| Background | WorkManager | Custom services | Reliable deferrable background work | Wrong constraints can drain battery |
| Images | Coil | Glide | Compose-friendly image loading | Cache policy must be tuned |
| Navigation | Navigation Compose behind app navigation adapter | Pure custom nav | Supported, predictable | Very complex apps may need custom shell |
| Crash | Sentry API impl or Crashlytics API impl | Own backend only | Good crash/ANR visibility | Privacy and data processing agreements |
| Analytics | Own consent-aware API with provider impl | Direct Firebase/Matomo calls | Central privacy control | Event taxonomy governance required |
| Observability | Optional OpenTelemetry bridge | None | Useful for backend-connected apps | Too heavy for small apps |
| Integrity | Play Integrity for high-risk apps | None for simple content apps | Abuse protection for auth/payment/API | Server-side validation required |
| Auth | AppAuth/OIDC + PKCE | Custom login | Standardized auth flow | Token lifecycle complexity |
| KMP | Not default; prepare pure modules | KMP-first | Avoid premature complexity | Later extraction requires discipline now |
| Compose Multiplatform | Not default | For desktop/internal tools | Web/mobile product risk too high as default | UI ecosystem mismatch |
| Backend-for-Frontend | Use when app families need aggregation | Direct API calls | Better product-specific APIs | Extra backend ownership |

## Hilt vs. Koin vs. manual DI

| Option | Verdict |
|---|---|
| Hilt | Default for Android apps and foundation wiring. Best compile-time safety. |
| Koin | Acceptable for KMP-heavy modules or very small prototypes, not default for fleet. |
| Manual DI | Acceptable inside pure Kotlin modules and tests, not as whole-app pattern. |

## Retrofit vs. Ktor

- Android-first REST apps: Retrofit + OkHttp.
- Shared KMP data layer: Ktor.
- Final architecture allows both behind `NetworkClientFactory`, but each app should choose one primary stack.

## Firebase vs. Sentry vs. own logging

- Do not couple app code directly to any provider.
- Use `foundation-crash-api`, `foundation-analytics-api`, and provider modules.
- Sentry is strong for crash/performance and non-Firebase stacks.
- Firebase is convenient where Crashlytics, Remote Config, Analytics, and Play ecosystem integration are desired.
- Own logging backend only if privacy/compliance or cost requires it.

## Intermediate decision

Use a conservative modern Android stack: **Kotlin + Compose + Material 3 + Hilt + Retrofit/OkHttp + Room + Proto DataStore + Coroutines/Flow + WorkManager + version catalogs + convention plugins**.

---

# Battle 5: Design System and Multi-App Branding

## Design-system principles

1. App UIs use design-system components first.
2. Material 3 is the base, not the brand identity.
3. Brand identity is supplied through tokens and app brand packs.
4. Components must be previewable without real ViewModels, network, or DI.
5. Screens must support dark mode, font scaling, accessibility, and adaptive layouts.
6. Shared components live in the design system; app-specific components live in app features.

## Design-system module structure

```text
design-system/
  tokens/
    src/main/kotlin/.../tokens/
      AppColorTokens.kt
      AppTypographyTokens.kt
      AppSpacingTokens.kt
      AppShapeTokens.kt
      AppMotionTokens.kt
      AppElevationTokens.kt
  theme/
    src/main/kotlin/.../theme/
      AppTheme.kt
      BrandTheme.kt
      DynamicColorPolicy.kt
  components/
    src/main/kotlin/.../components/
      AppButton.kt
      AppCard.kt
      AppTopBar.kt
      AppTextField.kt
      AppDialog.kt
      AppBottomSheet.kt
      AppEmptyState.kt
      AppErrorState.kt
      AppLoadingState.kt
      AppListItem.kt
  templates/
    src/main/kotlin/.../templates/
      ListDetailScreenTemplate.kt
      FeedScreenTemplate.kt
      FormScreenTemplate.kt
      SettingsScreenTemplate.kt
      OnboardingScreenTemplate.kt
  icons/
  previews/
    src/main/kotlin/.../previews/
      PreviewTheme.kt
      MultiBrandPreviews.kt
      DevicePreviews.kt
      FontScalePreviews.kt
  screenshot-tests/
  token-export/
    tokens.json
    style-dictionary.config.json
```

## Example token conventions

```kotlin
@Immutable
data class AppSpacing(
    val xs: Dp = 4.dp,
    val sm: Dp = 8.dp,
    val md: Dp = 16.dp,
    val lg: Dp = 24.dp,
    val xl: Dp = 32.dp,
)

@Immutable
data class AppBrand(
    val id: String,
    val displayName: String,
    val colorScheme: ColorScheme,
    val typography: Typography,
    val shapes: Shapes,
    val spacing: AppSpacing,
    val dynamicColorPolicy: DynamicColorPolicy,
)

val LocalAppSpacing = staticCompositionLocalOf { AppSpacing() }

@Composable
fun PlatformTheme(
    brand: AppBrand,
    darkTheme: Boolean,
    content: @Composable () -> Unit,
) {
    val colorScheme = resolveColorScheme(brand, darkTheme)
    CompositionLocalProvider(
        LocalAppSpacing provides brand.spacing,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = brand.typography,
            shapes = brand.shapes,
            content = content,
        )
    }
}
```

## Component conventions

```kotlin
@Composable
fun AppPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
) {
    Button(
        onClick = onClick,
        modifier = modifier.heightIn(min = 48.dp),
        enabled = enabled && !loading,
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.dp,
            )
        } else {
            Text(text)
        }
    }
}
```

## Multi-branding

Each app has an `app-config` module:

```text
app-config/
  src/main/kotlin/.../AppBrandConfig.kt
  src/main/res/values/strings.xml
  src/main/res/mipmap-*/ic_launcher.png
```

For several brands of the same app, use brand packs:

```text
brand/
  brand-quote-daily/
  brand-fitness-lite/
  brand-finance-pro/
```

## Preview system

- Every shared component has light/dark preview.
- Every shared component has at least one large-font preview.
- Main templates have phone, foldable/tablet, and compact previews.
- Previews use fake state, not ViewModels.

## Screenshot testing

Required for:

- Design-system components.
- Shared screen templates.
- Top 3 critical screens per app.
- Dark mode and large-font variants for critical screens.

## Web compatibility

- Tokens are stored in Kotlin and exported to JSON, or maintained in canonical JSON and generated into Kotlin.
- Web uses the same color/spacing/typography names, not necessarily the same components.
- React/Next.js web should reuse tokens and content/API schemas, not Android Compose code.

## Intermediate decision

Use **Material 3 underneath a custom platform token layer**, with brand packs and mandatory previews/screenshot tests.

---

# Battle 6: Data, API, Offline, Caching

## Expert debate

**Performance Specialist:** Do not make every app fully offline-first. That adds sync complexity that simple content apps do not need. But every networked app should have a clear cache policy.

**Security Expert:** Cache policies must classify data sensitivity. Some data must not be cached. Some can be cached only encrypted. Some can be cached freely.

**Lead Architect:** The data layer needs standard shapes so AI agents do not invent new patterns per app.

## Data architecture decision

Use a **repository-based data layer** with three levels of sophistication:

| Level | Use case | Pattern |
|---|---|---|
| Level 1: Online-first | Simple apps, fresh content, low offline value | Network call + memory/disk cache where safe |
| Level 2: Cache-first reads | Content apps, repeated browsing, low conflict | Room/DataStore cache + TTL/ETag refresh |
| Level 3: Offline-first sync | User-generated data, productivity, serious use | Local source of truth + sync engine + conflict policy |

## Standard repository shape

```kotlin
interface ContentRepository {
    fun observeItems(query: ContentQuery): Flow<AppResult<List<ContentItem>>>
    suspend fun refresh(query: ContentQuery, policy: RefreshPolicy): AppResult<Unit>
}
```

## Result wrapper

```kotlin
sealed interface AppResult<out T> {
    data class Success<T>(val value: T) : AppResult<T>
    data class Failure(val error: AppError) : AppResult<Nothing>
}

sealed interface AppError {
    data object Offline : AppError
    data object Unauthorized : AppError
    data object Forbidden : AppError
    data object NotFound : AppError
    data object RateLimited : AppError
    data class Validation(val fieldErrors: Map<String, String>) : AppError
    data class Server(val statusCode: Int, val requestId: String?) : AppError
    data class Unexpected(val safeMessage: String? = null) : AppError
}
```

## Cache policy

```kotlin
data class CachePolicy(
    val ttl: Duration,
    val allowStaleOnError: Boolean,
    val requireUserConsent: Boolean = false,
    val sensitivity: DataSensitivity,
)

enum class DataSensitivity {
    PUBLIC,
    USER_PERSONAL,
    AUTH_SECRET,
    FINANCIAL,
    HEALTH_OR_SPECIAL_CATEGORY,
}
```

## ETags and TTL

- Use ETags/Last-Modified when API supports them.
- Use TTL for content freshness.
- Use stale-while-revalidate for public content apps.
- Do not cache auth secrets in normal caches.
- Sensitive caches require explicit app-level ADR.

## Paging

- Use Paging 3 for large lists.
- Use RemoteMediator only when local DB is source of truth.
- Define standard empty/error/loading states from design system.

## Sync engine

Only introduce a sync engine when writes must work offline. Required properties:

- Outbox table.
- Idempotency keys.
- Retry with exponential backoff.
- Conflict policy per entity.
- Sync state exposed to UI.
- Audit logging without sensitive payloads.

## Conflict resolution

| Data type | Conflict policy |
|---|---|
| User preferences | Last-write-wins is usually acceptable. |
| User documents | Version vector or server revision required. |
| Financial/critical data | Server-authoritative; no blind overwrite. |
| Public content cache | Server-authoritative. |

## Intermediate decision

Use **standard repository contracts with selectable online-first, cache-first, or offline-first implementations**. Do not force offline-first everywhere.

---

# Battle 7: Security and Privacy by Default

## Security expert vetoes

1. No secrets in app repos, ever.
2. No direct analytics SDK calls from feature code.
3. No token storage outside the approved token store.
4. No PII in logs, crash breadcrumbs, analytics parameters, or exception messages.
5. No debug logging in release builds.
6. No backup of sensitive local state.
7. No custom crypto unless reviewed.
8. No certificate pinning without rotation strategy.
9. No release without dependency and license scan.
10. No auth/payment app without Play Integrity threat model.

## Mandatory security defaults

| Area | Mandatory baseline |
|---|---|
| Secrets | No secrets in repo. CI secrets in vault. API keys treated as public unless server-gated. |
| Build config | Separate debug/staging/release config. Release minified and resource-shrunk. |
| Token storage | Keystore-backed encryption; refresh tokens never logged; short-lived access tokens. |
| OAuth/OIDC | Authorization Code + PKCE via AppAuth or equivalent. |
| HTTPS | HTTPS-only. Cleartext disabled except explicit debug config. |
| Network Security Config | Centralized config; debug trust anchors only in debug builds. |
| Certificate pinning | Not default. Only for high-risk APIs with backup pins and rotation playbook. |
| API keys | Restrict on backend, package/signature where applicable, rate-limit server side. |
| Integrity | Play Integrity for auth/payment/abuse-sensitive apps. Backend validates verdicts. |
| Root detection | Advisory signal only; do not rely on it as sole control. |
| Backup | Disable backup for sensitive stores; explicit backup rules per app. |
| Logging | Structured redaction; no PII/token/body logs. |
| Analytics | Consent-aware; event taxonomy reviewed; no personal data unless legally justified. |
| GDPR | Data inventory, privacy policy, deletion/export path where personal data exists. |
| Crash logs | Scrub extras, breadcrumbs, URLs, request bodies, user identifiers. |
| Debug builds | Separate app id, debug banner, debug endpoints, no production signing. |
| Dependency scanning | Automated dependency vulnerability scan and license check. |
| SBOM | Generate SBOM for releases. |
| Supply chain | Dependency locking/verification, trusted repositories only. |
| Play compliance | Permission review, data safety form, SDK index review. |

## What goes into Foundation Kit

| Foundation capability | Mandatory? | Notes |
|---|---|---|
| Secure logger | Yes | Redaction-first. |
| Token store interface | Yes | Implementation included but auth optional. |
| Network security defaults | Yes | Central convention. |
| Consent manager | Yes | Provider-neutral. |
| Analytics wrapper | Yes | No-op until consent/legal basis. |
| Crash wrapper | Yes | Provider implementation optional. |
| Backup rules template | Yes | App must choose policy. |
| Play Integrity wrapper | Optional | Mandatory only for high-risk apps. |
| Root detection | Optional | Advisory only. |
| Encrypted database | Optional | Use for sensitive offline data. |
| Certificate pinning | Optional | Requires ADR. |

## Intermediate decision

Security is enforced by **central wrappers, build conventions, release gates, and app-level threat classification**. High-risk apps opt into stronger controls; no app may weaken baseline controls.

---

# Battle 8: Testing, Quality, and Crash-Freeness

## Quality philosophy

Crash-free architecture is not one library. It is the combination of:

- Explicit state handling.
- Safe error mapping.
- Lifecycle-aware async work.
- Defensive navigation.
- Strict release gates.
- Observability.
- Staged rollout and kill switch.

## Test types

| Test type | Required? | Scope |
|---|---|---|
| Unit tests | Yes | Domain, repositories, mappers, ViewModels/state holders. |
| Integration tests | Yes | Network/data/storage boundaries. |
| UI tests | Yes | Critical flows only, not every screen. |
| Screenshot tests | Yes | Design system and critical templates. |
| Contract tests | Yes | API expectations and foundation provider implementations. |
| API mocking | Yes | MockWebServer or equivalent. |
| Fake repositories | Yes | UI tests and previews. |
| Compose previews | Yes | Components and screens with fake state. |
| Baseline Profiles | Yes for serious apps | Startup and critical journeys. |
| Macrobenchmark | Yes for serious apps | Startup, scroll, navigation. |
| Static analysis | Yes | Detekt, ktlint, Android Lint. |
| Dependency checks | Yes | Vulnerability and license. |
| Release smoke tests | Yes | Install, launch, critical path. |

## Crash prevention rules

- No raw exception surfaces to UI.
- No nullable navigation arguments without fallback.
- No unbounded coroutine launches in Composables.
- No database access on main thread.
- No blocking IO in UI layer.
- No `!!` in production code except rare justified interop with comment.
- No unchecked JSON parsing in UI layer.
- No WorkManager task without idempotency strategy.
- No feature flag without default and owner.

## Rollout safety

- Feature flags for risky features.
- Kill switches for remote-dependent features.
- Staged Play rollout.
- Crash-free threshold before increasing rollout.
- ANR threshold monitored.
- Rollback plan per release.

## Quality gates summary

| Stage | Gates |
|---|---|
| Commit | Format, unit tests for touched module, no secrets scan. |
| Merge | Full affected checks, lint, detekt, tests, dependency graph, architecture rules. |
| Nightly | Emulator tests, screenshot tests, macrobenchmark, dependency/security scan. |
| Release | Release build, minification, smoke test, baseline profile, signing, changelog, privacy check. |
| Post-release | Crash/ANR monitoring, staged rollout review, kill-switch readiness. |

## Intermediate decision

Quality gates are part of the architecture. A foundation update that cannot pass sample apps and compatibility tests cannot ship.

---

# Battle 9: Build, CI/CD, Releases, and Updates Across Many Apps

## Scaling rules by fleet size

| Fleet size | Required automation |
|---|---|
| App 1 | Platform repo, app template, version catalog, convention plugins, basic CI. |
| App 3 | Sample app compatibility tests, release checklist, crash reporting, dependency updates. |
| App 10 | Fleet registry, automated foundation update PRs, dependency dashboard, release lanes. |
| App 25 | Nightly matrix, security patch train, owner assignment, app health dashboard. |
| App 50 | Affected builds, build cache, distributed test strategy, rollout governance. |
| App 100 | Fleet SLOs, platform support policy, automatic compliance reporting, release orchestration. |

## Versioning shared libraries

- `foundation-*`: SemVer.
- `design-system-*`: SemVer, with visual change notes.
- `build-logic`: SemVer, stricter compatibility rules.
- `feature-packs`: SemVer, but app-specific adoption allowed.
- `app-template`: versioned generator, not runtime dependency.

## Preventing stale apps

- Fleet registry stores platform version per app.
- CI bot opens update PRs automatically.
- Dashboard marks apps behind latest patch/minor/major.
- Security fixes can be marked mandatory.
- Apps behind mandatory security version fail release gate.

## Signing

- Use Google Play App Signing for production.
- CI uses upload keys stored in a secret manager.
- Rotate upload keys through Play Console process if needed.
- Debug/staging signing keys are separate.
- No signing key in repository.

## Build-time minimization

- Gradle configuration cache.
- Remote/local build cache.
- Convention plugins instead of repeated build logic.
- Affected-module CI.
- Avoid too many micro-modules.
- Use precompiled convention plugins.
- Keep annotation processing controlled.
- Prefer KSP where mature.

## Intermediate decision

Use **centralized platform CI plus per-app CI**, connected by versioned releases and automated update PRs.

---

# Battle 10: Web Option and Cross-Platform Future

## Options

| Option | Verdict |
|---|---|
| Native Android-only, later separate web | Good short-term, risky if business rules spread into Android UI. |
| Shared backend/API layer | Mandatory. Keeps web option open. |
| KMP shared domain/data layer | Good later for stable business rules; not default everywhere now. |
| Compose Multiplatform | Not default for consumer web. Consider for internal tools or desktop. |
| React/Next.js web + shared design tokens | Best web path if SEO/web product matters. |
| Backend-for-Frontend | Good for product-specific aggregation and mobile optimization. |
| API-first | Mandatory. |
| Headless CMS/remote content | Useful for content-heavy app family. |
| Shared DTOs via OpenAPI | Strongly recommended for backend-backed apps. |

## Final cross-platform posture

- Android remains native and optimized.
- Business rules should avoid Android dependencies when practical.
- DTOs are generated from OpenAPI where backend exists.
- Design tokens are exportable.
- Web is likely React/Next.js, not Compose web.
- KMP is introduced when at least one of these is true:
  - iOS is committed.
  - Shared business rules are complex and stable.
  - Shared offline/data layer has high ROI.
  - A backend/server Kotlin target benefits from shared validation logic.

## Intermediate decision

Prepare for web through **API-first and token export**, not through premature UI sharing.

---

# Battle 11: AI-Coder Suitability

## AI-agent design goals

- Clear structure.
- Small, explicit modules.
- Golden paths.
- Generator commands.
- Architecture rules in machine-readable form.
- Examples and reference features.
- Tests generated with code.
- Forbidden patterns clearly documented.

## Required repository docs

```text
docs/
  ARCHITECTURE.md
  MODULE_RULES.md
  SECURITY_BASELINE.md
  DESIGN_SYSTEM.md
  DATA_LAYER.md
  TESTING_STRATEGY.md
  RELEASE_PROCESS.md
  AI_CODER_GUIDE.md
  ADR/
AGENTS.md
CLAUDE.md
README.md
```

## Generator commands

```bash
platform-cli create-app --id <id> --package <package> --brand <brand>
platform-cli create-feature --app <app> --name <feature> --type screen-flow
platform-cli create-screen --feature <feature> --name <screen> --state list-detail
platform-cli create-brand --id <brand> --from base-material3
platform-cli verify-architecture
platform-cli update-template --app <app> --to <template-version>
```

## AI rules

- Read `AGENTS.md`, `ARCHITECTURE.md`, and module-specific README before editing.
- Never create a new foundation capability without ADR.
- Never add direct SDK dependencies to feature modules for analytics, crash, auth, storage, or networking.
- Always generate tests with feature code.
- Always use design-system components unless a design-system gap is documented.
- Never modify generated sections manually unless the generator supports it.
- Never add secrets, tokens, or production endpoint credentials.
- Always update navigation through typed destination contracts.
- Always add fake data for previews.
- Always run architecture verification before PR.

## Architecture tests

- Dependency graph rule tests.
- Forbidden import checks.
- Module naming checks.
- Public API checks for foundation modules.
- Binary compatibility checks for published artifacts.
- Generated file drift checks.

## Intermediate decision

AI-coder suitability is enforced through **templates, generators, docs, architecture tests, and forbidden-pattern linting**.

---

# Battle 12: Worst-Case Scenarios

| Scenario | What breaks in weak architecture | Protection in final architecture | Fatal decision |
|---|---|---|---|
| 80 apps need token security fix | Manual patching across repos; missed apps. | Foundation patch release + fleet PRs + mandatory release gate. | Copied token code per app. |
| Design system gets major update | Visual inconsistency; app-specific hacks. | Versioned design system, screenshot tests, migration guide. | Hard-coded colors/components. |
| Central library breaking change | Apps fail unpredictably. | SemVer, binary compatibility, migration scripts, sample app matrix. | Unversioned shared source. |
| One app needs different navigation | Core nav blocks product. | Navigation adapter/shell replaceable per app. | Hard-wired global nav assumptions. |
| One app needs offline-first | Entire platform gets sync complexity. | Three-level data strategy; offline-first optional. | Forcing all apps into same data model. |
| One app needs login | Auth pack added only to that app. | Optional auth foundation pack. | Auth built into app shell for all apps. |
| One app becomes very successful | Platform constraints slow scaling. | App can introduce specialized modules while keeping foundation. | No escape hatch. |
| App must be pulled from Play Store | Manual emergency process. | Release registry, owner, package ID, Play deployment docs. | No app inventory. |
| AI agent spreads bad code to 20 apps | Hidden pattern duplicated. | Architecture tests, forbidden imports, PR checks, generated patterns. | No guardrails for AI. |
| Core module becomes too large | Every change risky. | Capability modules + size/dependency checks + ADR. | Single God core module. |
| Build times explode | CI unusable. | Affected builds, cache, module discipline, performance budgets. | 100 apps in naive monorepo. |
| Analytics privacy issue | Legal/compliance incident. | Consent wrapper, event taxonomy, no direct SDK calls. | Feature-level direct analytics calls. |
| Web suddenly important | Business rules trapped in Android UI. | API-first, pure Kotlin business rules, token export. | UI-only business logic. |
| Multiple brands/flavors needed | Duplicated apps or tangled flavors. | Brand packs, app config module, token system. | Hardcoded brand values. |
| Modernization after two years | Stale dependencies everywhere. | Version catalogs, convention plugins, deprecation policy, fleet updates. | Per-app build config drift. |

## Intermediate decision

The final architecture survives worst cases because common risks are centralized, versioned, testable, and replaceable.

---

# 3. Recommended Repository Structure

## Platform repository

```text
android-app-platform/
  README.md
  AGENTS.md
  CLAUDE.md
  settings.gradle.kts
  build.gradle.kts
  gradle.properties
  gradle/
    libs.versions.toml
    verification-metadata.xml
  build-logic/
    settings.gradle.kts
    convention/
      src/main/kotlin/
        AndroidApplicationConventionPlugin.kt
        AndroidLibraryConventionPlugin.kt
        AndroidComposeConventionPlugin.kt
        AndroidHiltConventionPlugin.kt
        AndroidRoomConventionPlugin.kt
        AndroidTestingConventionPlugin.kt
        AndroidPublishingConventionPlugin.kt
        AndroidReleaseConventionPlugin.kt
  foundation/
    common/
    result/
    config/
    logging-api/
    logging-impl/
    crash-api/
    crash-sentry/
    crash-firebase/
    analytics-api/
    analytics-noop/
    analytics-firebase/
    consent/
    network-api/
    network-okhttp-retrofit/
    security/
    auth-api/
    auth-appauth/
    storage-datastore/
    database-room/
    cache/
    navigation/
    flags-api/
    flags-local/
    flags-remote-config/
    work/
    notifications/
    billing-api/
    billing-play/
    in-app-updates/
    debug-tools/
    testing/
  design-system/
    tokens/
    theme/
    components/
    templates/
    icons/
    previews/
    screenshot-tests/
    token-export/
  feature-packs/
    onboarding/
      api/
      impl/
    settings/
      api/
      impl/
    auth-ui/
      api/
      impl/
    content-list/
      api/
      impl/
    search/
      api/
      impl/
  app-template/
    template/
      app/
      app-config/
      feature/
      docs/
      ci/
    template.yml
  sample-apps/
    minimal-content-app/
    authenticated-api-app/
    offline-first-app/
  tools/
    platform-cli/
    architecture-checks/
    dependency-dashboard/
    fleet-update-bot/
    openapi-codegen/
    token-exporter/
  docs/
    ARCHITECTURE.md
    MODULE_RULES.md
    SECURITY_BASELINE.md
    DESIGN_SYSTEM.md
    DATA_LAYER.md
    TESTING_STRATEGY.md
    RELEASE_PROCESS.md
    AI_CODER_GUIDE.md
    ADR/
      ADR-001-hybrid-platform-repos.md
      ADR-002-compose-material3.md
      ADR-003-hilt.md
      ADR-004-networking.md
```

## Generated app repository

```text
app-quote-daily/
  README.md
  AGENTS.md
  ARCHITECTURE.md
  settings.gradle.kts
  build.gradle.kts
  gradle.properties
  gradle/
    libs.versions.toml
  app/
    build.gradle.kts
    src/main/
      AndroidManifest.xml
      kotlin/com/yourorg/quotedaily/MainActivity.kt
  app-config/
    build.gradle.kts
    src/main/kotlin/com/yourorg/quotedaily/config/AppConfig.kt
    src/main/kotlin/com/yourorg/quotedaily/config/BrandConfig.kt
    src/main/res/values/strings.xml
  feature/
    home/
      api/
      impl/
    quote-detail/
      api/
      impl/
    settings/
      impl/
  data/
    quotes/
      src/main/kotlin/.../QuotesRepository.kt
      src/main/kotlin/.../local/QuoteDao.kt
      src/main/kotlin/.../remote/QuoteApi.kt
  domain/
    quotes/
      src/main/kotlin/.../GetDailyQuoteUseCase.kt
  test-fixtures/
  baselineprofile/
  macrobenchmark/
  docs/
    PRIVACY.md
    RELEASE_CHECKLIST.md
    DATA_INVENTORY.md
  .github/workflows/ or .ci/
    pr.yml
    nightly.yml
    release.yml
```

## Fleet registry

```text
app-fleet-registry/
  apps.yml
  owners.yml
  platform-versions.yml
  release-channels.yml
  security-mandates.yml
  dashboards/
```

Example:

```yaml
apps:
  quote-daily:
    repo: git@example.com:apps/app-quote-daily.git
    packageName: com.yourorg.quotedaily
    platformVersion: 1.4.2
    designSystemVersion: 1.4.2
    auth: none
    analytics: matomo
    dataSensitivity: public
    owner: robert
    releaseChannel: standard
  finance-tracker:
    repo: git@example.com:apps/app-finance-tracker.git
    packageName: com.yourorg.financetracker
    platformVersion: 1.4.2
    auth: oidc
    playIntegrity: required
    dataSensitivity: financial
    owner: robert
    releaseChannel: guarded
```

---

# 4. Module Overview

| Module | Purpose | Must/Can | Dependencies | App-specific? | Test strategy |
|---|---|---|---|---|---|
| `build-logic:convention` | Shared Gradle conventions | Must | Gradle/AGP/Kotlin plugins | No | Plugin functional tests |
| `foundation:common` | Common utilities, dispatchers, time provider | Must | Kotlin stdlib/coroutines | No | Unit tests |
| `foundation:result` | `AppResult`, `AppError`, error mapping base | Must | Kotlin | No | Exhaustive unit tests |
| `foundation:config` | Typed app/environment config | Must | common | Partly | Unit tests + generated config tests |
| `foundation:logging-api` | Safe logging contract | Must | common | No | Contract tests |
| `foundation:logging-impl` | Default logger | Must | logging-api | No | Redaction tests |
| `foundation:crash-api` | Crash reporting abstraction | Must | logging-api | No | Contract tests |
| `foundation:crash-sentry` | Sentry provider | Can | crash-api, Sentry SDK | No | Provider tests + sample app smoke |
| `foundation:crash-firebase` | Crashlytics provider | Can | crash-api, Firebase | No | Provider tests + sample app smoke |
| `foundation:analytics-api` | Consent-aware analytics contract | Must | consent | No | Contract tests |
| `foundation:analytics-noop` | Default no-op analytics | Must | analytics-api | No | Unit tests |
| `foundation:consent` | Consent state and gating | Must | storage-datastore | No | Unit tests, legal checklist tests |
| `foundation:network-api` | Network contracts and error taxonomy | Must | result, logging-api | No | Contract tests |
| `foundation:network-okhttp-retrofit` | Android network implementation | Must | OkHttp, Retrofit, serialization | No | MockWebServer tests |
| `foundation:security` | Keystore, redaction, backup helpers | Must | AndroidX security where appropriate | No | Instrumented tests for keystore paths |
| `foundation:auth-api` | Auth session contracts | Can | security, result | No | Contract tests |
| `foundation:auth-appauth` | OIDC/AppAuth implementation | Can | auth-api, AppAuth | No | Integration tests with fake auth server |
| `foundation:storage-datastore` | Typed settings storage | Must | DataStore | No | Unit/instrumented tests |
| `foundation:database-room` | Room base, migrations, test helpers | Can/Must if DB app | Room | No | Migration tests |
| `foundation:cache` | TTL, ETag, cache policies | Must | result, common | No | Unit tests |
| `foundation:navigation` | Typed navigation contracts | Must | Navigation Compose | No | Unit tests + UI route tests |
| `foundation:flags-api` | Feature flag contract | Must | config | No | Contract tests |
| `foundation:flags-local` | Local/default flags | Must | flags-api | No | Unit tests |
| `foundation:flags-remote-config` | Remote config provider | Can | flags-api, provider SDK | No | Provider tests |
| `foundation:work` | WorkManager helpers | Can | WorkManager | No | Worker tests |
| `foundation:notifications` | Notification permission/channel helpers | Can | Android notification APIs | No | Robolectric/instrumented tests |
| `foundation:billing-api` | Billing contract | Can | result | No | Contract tests |
| `foundation:billing-play` | Play Billing implementation | Can | Play Billing | No | Fake billing tests |
| `foundation:debug-tools` | Debug drawer/tools | Can debug-only | logging/network | No | Debug build smoke tests |
| `foundation:testing` | Fakes, rules, fixtures | Must | test libs | No | Self-tests |
| `design-system:tokens` | Colors, typography, spacing, shapes | Must | Compose UI | Brand packs yes | Snapshot/token tests |
| `design-system:theme` | Material 3 theme adapter | Must | tokens, Material3 | Partly | Preview/screenshot tests |
| `design-system:components` | Shared UI components | Must | theme | No | Screenshot + semantics tests |
| `design-system:templates` | Screen templates | Must | components, navigation | No | Screenshot + UI tests |
| `feature-packs:onboarding` | Reusable onboarding | Can | design, navigation | No | Unit/UI/screenshot |
| `feature-packs:settings` | Reusable settings UI | Can | design, storage | No | Unit/UI |
| App `feature:*` | App-specific features | Must per app | foundation APIs, design | Yes | Unit/UI |
| App `data:*` | App-specific data implementations | Must per app | network, room/datastore | Yes | Repository tests |
| App `domain:*` | Business rules/use cases | Can/Must if complex | Kotlin only ideally | Yes | Unit tests |
| App `baselineprofile` | Startup/CUJ profile | Can/Must for serious apps | Macrobenchmark | Yes | Generated profile verification |
| App `macrobenchmark` | Performance measurement | Can/Must for serious apps | Macrobenchmark | Yes | CI/nightly benchmarks |

---

# 5. Tech Stack Table

| Area | Recommendation | Alternative | Reason | Risk |
|---|---|---|---|---|
| Language | Kotlin | Java interop only | Best fit for modern Android and Compose | Version governance |
| UI | Jetpack Compose | XML/View only when SDK requires | Faster UI iteration, previews, state-driven UI | Requires Compose performance discipline |
| UI architecture | State hoisting + ViewModel/state holder | MVI framework | Low dependency risk | Inconsistent implementations without templates |
| Design | Material 3 + custom token layer | Fully custom Compose design system | Native baseline plus brand control | Material sameness if tokens weak |
| DI | Hilt | Koin/manual | Compile-time safety and Android fit | Hilt module complexity |
| Networking | Retrofit + OkHttp | Ktor | Mature Android stack | KMP later may need Ktor adapters |
| JSON | Kotlinx Serialization | Moshi | Kotlin/KMP-friendly | Strict schema handling needed |
| Database | Room | SQLDelight | Strong Android integration | KMP shared DB harder |
| Settings | Proto DataStore | Preferences DataStore | Typed, safer evolution | More setup |
| Async | Coroutines + Flow | RxJava | Modern Jetpack integration | Coroutine misuse |
| Background | WorkManager | Foreground service where required | Reliable scheduled work | Bad constraints hurt battery |
| Images | Coil | Glide | Compose-friendly | Cache tuning |
| Navigation | Navigation Compose behind typed abstraction | Custom nav shell | Supported default with escape hatch | Complex graphs need discipline |
| Auth | AppAuth/OIDC + PKCE | Backend session wrappers | Standards-based | Token lifecycle and redirects |
| Security | Keystore + network security config | Custom crypto | Platform-backed | Instrumented test coverage needed |
| Integrity | Play Integrity for high-risk apps | None for low-risk apps | Abuse defense | Server validation required |
| Crash | Sentry or Crashlytics behind API | Own collector | Mature crash visibility | Privacy contracts |
| Analytics | Consent-aware provider API | Direct provider SDK | Compliance and provider swap | Event governance |
| Build | Gradle Kotlin DSL | Groovy | Type safety | Slight learning curve |
| Dependencies | Version Catalog | Hardcoded versions | Fleet management | Catalog ownership |
| Build rules | Convention plugins | Copy-paste Gradle | Consistency | Plugin maintenance |
| Static analysis | Detekt + ktlint + Android Lint | Lint only | Better consistency | False positives need tuning |
| UI screenshots | Paparazzi/Roborazzi or equivalent | Manual QA only | Regression protection | Tool maintenance |
| Performance | Baseline Profiles + Macrobenchmark | Manual profiling | Startup/CUJ measurement | Device farm/emulator time |
| KMP | Selective later | KMP-first | Avoid premature constraint | Later extraction work |
| Web | React/Next.js + shared tokens/API | Compose Multiplatform web | Strong SEO/web ecosystem | Separate UI implementation |

---

# 6. Update Strategy for 25–100 Apps

## How Foundation Kit changes are delivered

1. Developer changes platform module.
2. Platform PR runs:
   - Unit tests.
   - Static analysis.
   - API compatibility checks.
   - Sample app builds.
   - Compatibility tests.
   - Security scans.
3. Merge to main publishes snapshot artifacts.
4. Release workflow publishes SemVer artifacts.
5. Release notes and migration notes are generated.
6. Fleet update bot opens PRs in app repos.
7. App PRs run app-specific checks.
8. Security-mandated versions block releases until adopted.

## How apps adopt updates

App repos update only version references:

```toml
[versions]
platform = "1.4.2"
```

or use a platform BOM:

```kotlin
implementation(platform("com.yourorg.platform:platform-bom:1.4.2"))
```

## Breaking changes

Required for every breaking change:

- ADR or release decision.
- Migration guide.
- Deprecated API period where possible.
- Automated refactoring script if mechanical.
- Compatibility matrix against sample apps.
- Human review for high-risk apps.

## Migration shape

```text
Foundation 1.4 -> 1.5
  - Non-breaking: update version, run tests.

Foundation 1.x -> 2.0
  - Read migration guide.
  - Run platform-cli migrate --from 1.x --to 2.0.
  - Fix compile errors.
  - Run architecture verification.
  - Run smoke tests.
  - Release through staged rollout.
```

## Detecting stale apps

Fleet dashboard states:

- Current.
- Behind patch.
- Behind minor.
- Behind major.
- Security blocked.
- Unknown/unregistered.

## Fast security fixes

Security fix process:

1. Patch foundation.
2. Publish `x.y.z+security` or normal patch version.
3. Mark minimum allowed version in `security-mandates.yml`.
4. Bot opens urgent PRs in affected apps.
5. Release gate blocks older versions.
6. Apps roll out staged or immediate depending severity.

---

# 7. Design-System Plan

## Tokens

Token categories:

- Color.
- Typography.
- Spacing.
- Shapes.
- Elevation.
- Motion.
- Iconography.
- Touch target sizes.
- Content density.
- Adaptive breakpoints.

## Themes

Each app theme is built from:

```text
Base Material 3 scheme
+ platform defaults
+ brand pack
+ dark mode policy
+ dynamic color policy
+ accessibility adjustments
```

## Multi-branding

- Each app has one primary brand pack.
- Multi-brand apps use flavors only if release/package identity differs.
- If only colors/content differ, prefer runtime brand config over flavor explosion.
- Brand values must not be hardcoded in feature Composables.

## Components

Minimum shared component set:

- Buttons.
- Cards.
- Text fields.
- Search fields.
- Top app bars.
- Bottom bars/navigation rail adapters.
- Dialogs.
- Bottom sheets.
- Loading state.
- Empty state.
- Error state.
- List item.
- Form row.
- Preference row.
- Permission rationale.
- Update required screen.

## Screen templates

- Feed/list screen.
- List-detail screen.
- Detail screen.
- Form screen.
- Settings screen.
- Onboarding flow.
- Login flow.
- Error/retry screen.
- Offline screen.
- Paywall placeholder.

## Preview catalog

- Design-system preview app or module.
- Multi-preview annotations for light/dark, font scale, locale, phone/tablet.
- Fake state objects stored with component examples.

## Screenshot tests

- Component screenshot tests per theme mode.
- Template screenshot tests per device class.
- App critical screen screenshot tests.
- Tolerance thresholds documented.

## Web compatibility

- Source-of-truth tokens exported as JSON.
- Web uses token names directly.
- Do not attempt to share Android Composables with SEO-relevant web.

---

# 8. Security Baseline Checklist

## Repository and build

- [ ] No secrets, tokens, keystores, or production credentials in repository.
- [ ] Secret scanning enabled.
- [ ] Dependency verification/locking enabled where practical.
- [ ] Release builds use minification and resource shrinking.
- [ ] Debug and release application IDs differ.
- [ ] Debug endpoints cannot be selected in release.
- [ ] CI secrets stored in secret manager.
- [ ] Signing keys never committed.

## Network

- [ ] HTTPS-only by default.
- [ ] Cleartext disabled for release.
- [ ] Debug trust anchors are debug-only.
- [ ] API errors mapped to safe `AppError` types.
- [ ] No raw request/response body logging in release.
- [ ] Certificate pinning has ADR if used.

## Auth and tokens

- [ ] OIDC/OAuth uses Authorization Code + PKCE where applicable.
- [ ] Tokens stored only through `SecureTokenStore`.
- [ ] Refresh tokens encrypted and never logged.
- [ ] Logout clears tokens and sensitive cache.
- [ ] Expired token flow tested.

## Local data

- [ ] Data inventory completed.
- [ ] Sensitive data not backed up.
- [ ] Sensitive local DB has encryption decision documented.
- [ ] Room migrations tested.
- [ ] Cache policies specify sensitivity and TTL.

## Privacy and analytics

- [ ] Consent state gates analytics where required.
- [ ] No PII in analytics events unless explicitly approved.
- [ ] Event taxonomy reviewed.
- [ ] Crash breadcrumbs scrubbed.
- [ ] Privacy policy updated.
- [ ] Data deletion/export path exists if personal data is stored.

## App integrity and abuse

- [ ] Play Integrity threat model completed for auth/payment/API-abuse apps.
- [ ] Integrity verdict validated server-side if used.
- [ ] Root/tamper signals are advisory, not sole security controls.

## Supply chain

- [ ] Vulnerability scan passes or exceptions approved.
- [ ] License scan passes.
- [ ] SBOM generated for release.
- [ ] Third-party SDKs reviewed for privacy and Play compliance.

---

# 9. Quality Gates

## Before every commit

- Format code.
- Run touched module unit tests.
- Run static import/architecture check if available.
- No secrets in diff.
- No generated-file manual edits unless allowed.

## Before every merge

- Affected module compile.
- Unit tests.
- Detekt.
- ktlint.
- Android Lint.
- Architecture dependency checks.
- Public API compatibility for foundation modules.
- Screenshot tests for touched design-system components.
- Migration tests for touched Room DB.
- Security scan for dependency changes.

## Before every release

- Clean release build.
- R8/minification enabled.
- Release smoke test install and launch.
- Critical flow UI test.
- Baseline Profile generated/verified where required.
- Privacy/data safety checklist reviewed.
- Signing from CI only.
- Changelog generated.
- Crash/ANR monitoring configured.
- Rollback/kill-switch plan confirmed.

## After every release

- Monitor crash-free users/sessions.
- Monitor ANR rate.
- Monitor startup regression if available.
- Monitor key conversion/engagement metrics.
- Increase staged rollout only after thresholds pass.
- Create incident if thresholds fail.

---

# 10. CI/CD Blueprint

## Platform repo PR checks

```text
on pull_request:
  - validate Gradle wrapper
  - dependency verification
  - compile affected modules
  - unit tests affected modules
  - detekt/ktlint/lint
  - architecture dependency rules
  - binary compatibility validator
  - sample minimal app build
  - sample authenticated app build
  - sample offline-first app build
  - provider contract tests
```

## Platform main branch

```text
on main:
  - full platform build
  - publish snapshot artifacts
  - update generated docs
  - run sample smoke tests
```

## Platform release

```text
manual release:
  - choose SemVer version
  - generate changelog
  - run full compatibility matrix
  - publish Maven artifacts
  - tag release
  - update platform BOM
  - trigger fleet update bot
```

## App repo PR checks

```text
on pull_request:
  - compile app debug
  - unit tests
  - detekt/ktlint/lint
  - architecture checks
  - screenshot tests for changed UI
  - no secrets scan
```

## App nightly checks

```text
nightly:
  - full debug and release compile
  - emulator smoke tests
  - critical flow UI tests
  - screenshot tests
  - dependency/security/license scan
  - macrobenchmark where enabled
```

## App release build

```text
manual release:
  - verify app is not security-blocked
  - clean release build
  - run release smoke test
  - generate/update baseline profile if enabled
  - sign with CI upload key
  - upload to internal testing
  - promote to closed/open/production track by approval
  - staged rollout
```

## Secrets handling

- CI secret manager only.
- Separate secrets per environment.
- Least privilege service accounts.
- No secrets available to untrusted PRs.
- Play deployment service account scoped minimally.

## Dependency updates

- Renovate/Dependabot-style updates.
- Group safe patch updates.
- Separate major updates.
- Foundation updates tested through sample apps first.
- Dependency dashboard for fleet.

## Security scanning

- Dependency vulnerability scan.
- License scan.
- Secrets scan.
- SBOM generation.
- Play SDK Index review where applicable.
- Static checks for forbidden APIs/imports.

---

# 11. AI-Coder Handbook

## Mandatory reading before any change

1. `AGENTS.md`
2. `docs/ARCHITECTURE.md`
3. `docs/MODULE_RULES.md`
4. `docs/SECURITY_BASELINE.md`
5. Module-level `README.md`
6. Relevant ADRs

## Creating a new app

Use generator only:

```bash
platform-cli create-app \
  --id <app-id> \
  --package <package> \
  --brand <brand-id> \
  --template-version <version>
```

Then:

- Fill app config.
- Add privacy/data inventory.
- Select feature packs.
- Run generated tests.
- Register app in fleet registry.

## Creating a new feature

Use:

```bash
platform-cli create-feature --name <feature-name> --type <type>
```

Generated feature must include:

- API module if reusable or cross-module.
- Implementation module.
- State holder/ViewModel.
- UI state model.
- Fake repository/data.
- Unit tests.
- Preview.
- Navigation destination contract.

## Where code may live

| Code type | Location |
|---|---|
| Cross-app service contract | `foundation:<capability>-api` |
| Cross-app service implementation | `foundation:<capability>-<provider>` |
| Reusable UI component | `design-system:components` |
| Reusable screen layout | `design-system:templates` |
| App-specific screen | `app/feature/<name>/impl` |
| App-specific business logic | `domain/<area>` or feature domain package |
| App-specific repository | `data/<area>` |
| Test fakes | `test-fixtures` or `foundation:testing` |
| Build convention | `build-logic:convention` |

## Where code must not live

- No business logic in Composables.
- No network calls in Composables.
- No direct SDK analytics calls in features.
- No token handling in feature modules.
- No direct `OkHttpClient.Builder()` in app features.
- No hardcoded colors, spacing, typography, or brand values.
- No global mutable singleton service locators.
- No generated code edits outside allowed sections.

## Allowed patterns

- Repository pattern.
- State holder/ViewModel per screen or flow.
- Immutable UI state.
- One-shot effects for navigation/toasts/snackbars.
- Typed navigation routes.
- Dependency injection through Hilt.
- Fake repositories for tests/previews.
- `AppResult` and `AppError` for recoverable errors.
- Use cases when logic is reusable or non-trivial.

## Forbidden patterns

- `!!` without explicit justification.
- Catching `Exception` and ignoring it.
- Throwing raw exceptions to UI.
- Hardcoded route strings outside navigation contract.
- Hardcoded dimensions/colors in feature UI.
- Direct provider SDK usage for analytics/crash/auth/storage/network.
- Blocking calls on main thread.
- New thread creation instead of coroutines/WorkManager.
- Secrets in source files.
- PII in logs.

## Test rules

Every new feature must include:

- Unit test for state holder.
- Unit test for mapper/use case if present.
- Fake repository.
- Preview state.
- UI smoke test for critical interaction if user-facing.
- Screenshot test if shared component/template changed.

## Review prompt for AI-generated PRs

```text
Review this change against the Android App Platform rules.
Check module boundaries, forbidden imports, security baseline, logging/PII risk,
state handling, navigation contracts, design-system usage, test coverage,
preview support, and migration impact.
List blockers first, then improvements.
```

---

# 12. Roadmap

## Phase 0: Architecture decision

| Item | Detail |
|---|---|
| Goal | Freeze initial architecture choices. |
| Deliverables | This spec, initial ADRs, module map, risk register. |
| Risks | Overdesign, unresolved product assumptions. |
| Done criteria | Final decision accepted; app 1 scope selected; platform repo created. |

## Phase 1: Foundation Kit

| Item | Detail |
|---|---|
| Goal | Build minimum serious foundation. |
| Deliverables | Result/error, config, logging, network, storage, security, consent, analytics API, testing utilities. |
| Risks | God module, too many abstractions. |
| Done criteria | Published internal artifacts; sample app consumes them; unit/contract tests pass. |

## Phase 2: App Template

| Item | Detail |
|---|---|
| Goal | Generate new apps consistently. |
| Deliverables | Template, generator, AGENTS.md, CI files, app config, sample feature. |
| Risks | Template drift, generator too rigid. |
| Done criteria | New app created from CLI in under one command; builds and tests pass. |

## Phase 3: Design System

| Item | Detail |
|---|---|
| Goal | Create reusable brandable UI foundation. |
| Deliverables | Tokens, theme, components, templates, previews, screenshot tests. |
| Risks | Generic Material look, design debt. |
| Done criteria | Minimal app uses only design-system primitives for common UI. |

## Phase 4: Sample App

| Item | Detail |
|---|---|
| Goal | Prove architecture end to end. |
| Deliverables | Minimal content app, authenticated sample, offline-first sample. |
| Risks | Samples too artificial. |
| Done criteria | Each sample covers one real app class and runs in CI. |

## Phase 5: CI/CD

| Item | Detail |
|---|---|
| Goal | Make quality and releases repeatable. |
| Deliverables | Platform PR/main/release workflows, app workflows, signing docs, dependency updates. |
| Risks | Slow CI, fragile emulator tests. |
| Done criteria | Platform artifact release and app internal release work from CI. |

## Phase 6: First 3 pilot apps

| Item | Detail |
|---|---|
| Goal | Validate architecture with real variety. |
| Deliverables | 3 generated apps using different feature/data/security profiles. |
| Risks | Template gaps, excessive app-specific hacks. |
| Done criteria | All 3 apps released internally; platform update PR works in all 3. |

## Phase 7: Scale to 25 apps

| Item | Detail |
|---|---|
| Goal | Operationalize fleet management. |
| Deliverables | Fleet registry, update bot, dashboards, security mandate process. |
| Risks | App version drift, platform bottleneck. |
| Done criteria | 25 apps tracked; patch update rolls out through automated PRs. |

## Phase 8: Scale to 100 apps

| Item | Detail |
|---|---|
| Goal | Mature app-family operating model. |
| Deliverables | Affected CI, compliance reports, release orchestration, app health dashboard, support policy. |
| Risks | Build cost, maintenance load, inconsistent product quality. |
| Done criteria | 100 apps can be inventoried, updated, tested, and security-patched predictably. |

---

# 13. Decision Records / ADRs

## ADR-001: Use hybrid platform repository plus app repositories

### Status
Accepted

### Context
The app family must scale to 25–100 apps while allowing shared foundation updates and independent app releases.

### Decision
Use a central platform repo for shared modules, templates, generators, and sample apps. Production apps live in separate repos and consume versioned platform artifacts.

### Consequences
Strong updateability and app autonomy. Requires artifact publishing and fleet tracking.

---

## ADR-002: Avoid copied core code in app repos

### Status
Accepted

### Context
Copying foundation code causes divergence and makes security patches unreliable.

### Decision
App repos consume platform artifacts. Generated app code may be copied only for app shell and app-specific implementation.

### Consequences
Security fixes can ship as dependency updates. Template evolution requires generator/sync tooling.

---

## ADR-003: Use Kotlin and Jetpack Compose as default

### Status
Accepted

### Context
New Android apps should maximize productivity, previewability, and design-system reuse.

### Decision
Use Kotlin and Compose by default. Java/XML only for legacy interop or SDK constraints.

### Consequences
Requires Compose performance and state-management discipline.

---

## ADR-004: Use Material 3 with a custom token layer

### Status
Accepted

### Context
Apps need a shared design system but also app-specific branding.

### Decision
Use Material 3 components and theming underneath platform tokens and brand packs.

### Consequences
Strong Android-native baseline with brand flexibility. Avoids building every primitive from scratch.

---

## ADR-005: Use Hilt as default DI

### Status
Accepted

### Context
Fleet apps need predictable dependency wiring and compile-time safety.

### Decision
Use Hilt for Android app and provider wiring. Manual DI may be used in pure Kotlin modules and tests.

### Consequences
Good Android integration. KMP-heavy modules may need alternative wiring later.

---

## ADR-006: Use Retrofit/OkHttp for Android REST networking

### Status
Accepted

### Context
Most early apps are Android-first and likely REST/API backed.

### Decision
Use Retrofit + OkHttp behind foundation networking APIs. Ktor may be introduced for KMP shared data later.

### Consequences
Mature Android networking. Future KMP extraction needs adapters or separate implementation.

---

## ADR-007: Use Room and Proto DataStore for local persistence

### Status
Accepted

### Context
Apps need structured persistence, migrations, and typed settings.

### Decision
Use Room for structured relational local data. Use Proto DataStore for typed preferences/config.

### Consequences
Strong Android integration and migration support. SQLDelight remains option for KMP-heavy modules.

---

## ADR-008: Make offline-first optional, not universal

### Status
Accepted

### Context
Some apps need robust offline behavior; many simple apps do not.

### Decision
Use a three-level data strategy: online-first, cache-first, offline-first sync.

### Consequences
Avoids unnecessary sync complexity while preserving a standard path for complex apps.

---

## ADR-009: Centralize analytics and consent

### Status
Accepted

### Context
Analytics can create legal and privacy risk across many apps.

### Decision
All analytics events go through `foundation:analytics-api` and consent manager. Direct SDK calls in features are forbidden.

### Consequences
Better compliance and provider flexibility. Requires event taxonomy governance.

---

## ADR-010: Certificate pinning is not default

### Status
Accepted

### Context
Pinning can improve security in targeted cases but can also brick network access if rotation fails.

### Decision
Use HTTPS and Network Security Configuration by default. Pinning requires ADR, backup pins, and rotation playbook.

### Consequences
Lower operational risk. High-risk APIs can still pin deliberately.

---

## ADR-011: KMP is prepared but not mandatory

### Status
Accepted

### Context
Future web/iOS/backend sharing is possible but not certain.

### Decision
Keep domain logic pure where practical, use API-first contracts, and introduce KMP selectively when ROI is proven.

### Consequences
Android velocity remains high. Some later extraction work may be needed.

---

## ADR-012: Use generators and architecture tests for AI-coder compatibility

### Status
Accepted

### Context
AI coding agents need strict structure and guardrails.

### Decision
Provide generators, AGENTS.md, module rules, forbidden import checks, generated tests, and architecture verification.

### Consequences
AI output becomes more predictable. Requires maintaining tooling and docs.

---

## ADR-013: Use staged rollout and kill switches for risky changes

### Status
Accepted

### Context
A crash or bad backend dependency can affect many users quickly.

### Decision
Risky features must be flaggable. Releases use staged rollout and monitoring thresholds.

### Consequences
Better operational safety. Requires feature flag ownership and cleanup.

---

## ADR-014: Use version catalogs and convention plugins

### Status
Accepted

### Context
Build configuration must scale across many modules and apps.

### Decision
Use Gradle Version Catalogs and convention plugins for dependency/build consistency.

### Consequences
Less Gradle duplication. Requires platform build-logic ownership.

---

# 14. Anti-Patterns to Avoid

- Copy-paste core code per app.
- Uncontrolled app-specific deviations.
- One giant `core` module.
- Direct library/provider usage for critical services without abstraction.
- Unstructured navigation with hardcoded routes everywhere.
- Business logic inside Composables.
- Network calls from UI components.
- Missing Room migrations.
- Missing cache policy and TTL.
- Secrets in repository.
- Analytics without consent/legal basis.
- PII in logs or crash reports.
- UI components outside design system when reusable.
- Hardcoded colors, spacing, typography, or brand values.
- App-specific Gradle copy-paste.
- Foundation updates without sample app compatibility tests.
- Feature flags without owner/expiry/default.
- AI-generated code without architecture verification.
- Debug tools in release builds.
- Certificate pinning without rotation strategy.
- Root detection treated as real security boundary.
- Dynamic Feature Modules introduced before a real need.
- KMP introduced everywhere before cross-platform ROI exists.
- A shared database schema for unrelated apps.
- Direct `OkHttpClient` creation in feature modules.
- Unbounded WorkManager retries.
- Blocking IO on main thread.
- Raw exceptions displayed to users.

---

# 15. Final Architecture Diagram

```text
┌──────────────────────────────────────────────────────────────────────┐
│                            App Layer                                  │
│  MainActivity | App Shell | AppConfig | BrandConfig | DI Wiring        │
│  Owns package id, release config, permissions, app-specific setup      │
└───────────────────────────────▲──────────────────────────────────────┘
                                │
┌───────────────────────────────┴──────────────────────────────────────┐
│                          Feature Layer                                │
│  feature/home | feature/detail | feature/settings | feature/auth-ui    │
│  ViewModels/StateHolders | UI State | Typed Destinations | Screens     │
└───────────────▲───────────────────────────────▲──────────────────────┘
                │                               │
┌───────────────┴──────────────┐    ┌───────────┴──────────────────────┐
│          Domain Layer         │    │          Design System            │
│  Use Cases | Business Rules   │    │ Tokens | Theme | Components       │
│  Pure Kotlin where possible   │    │ Templates | Previews | Screenshots│
└───────────────▲──────────────┘    └──────────────────────────────────┘
                │
┌───────────────┴──────────────────────────────────────────────────────┐
│                            Data Layer                                 │
│  Repositories | Local Data Sources | Remote Data Sources | Mappers      │
│  Online-first | Cache-first | Offline-first sync when required         │
└───────────────▲──────────────────────────────────────────────────────┘
                │
┌───────────────┴──────────────────────────────────────────────────────┐
│                         Foundation Layer                              │
│  Result/Error | Config | Logging | Crash | Analytics | Consent         │
│  Network | Security | Storage | DB | Cache | Navigation | Flags        │
│  Work | Notifications | Billing | Testing | Debug Tools                │
└───────────────▲──────────────────────────────────────────────────────┘
                │
┌───────────────┴──────────────────────────────────────────────────────┐
│                         Platform Services                             │
│  Android Keystore | Room/SQLite | DataStore | WorkManager              │
│  Navigation Compose | Play Integrity | Play Billing | Notifications    │
└───────────────▲──────────────────────────────────────────────────────┘
                │
┌───────────────┴──────────────────────────────────────────────────────┐
│                         External Services                             │
│  Backend APIs | Auth Provider | Crash Provider | Analytics Provider    │
│  Remote Config | Play Store | CDN | CMS | BFF                          │
└──────────────────────────────────────────────────────────────────────┘
```

Dependency direction is downward. UI does not know storage/network provider details. Provider SDKs are hidden behind foundation implementation modules.

---

# 16. Critical Open Questions Before Implementation

A clear recommendation is already possible, but these questions should be answered before coding the first production app:

1. Are the 25–100 apps mostly separate products, or mostly branded/content variants of the same few product engines?
2. Will there be user accounts in most apps, a few apps, or almost none?
3. What data sensitivity classes will the first 10 apps have: public content, personal data, financial, health, children, or location?
4. Which analytics provider is preferred, and what consent/legal model applies per target region?
5. Is there already a backend/API platform, or must the mobile platform define backend contracts too?
6. Do apps need offline writes, or is cached reading sufficient for most?
7. Which Git hosting and CI system will be used: GitHub, GitLab, Codeberg, self-hosted, or other?
8. Will apps be published under one Play Console account and organization?
9. Is web/SEO a real near-term product requirement, or only a possibility?
10. How much visual individuality should each app have: same family look, separate brands, or white-label variants?

---

# Implementation Kick-Off Recommendation

Start with one platform repository and three reference apps:

1. **Minimal public content app**: no auth, cache-first, analytics gated by consent.
2. **Authenticated API app**: OIDC/AppAuth, secure token store, Play Integrity optional.
3. **Offline-first app**: Room source of truth, sync outbox, WorkManager.

Do not build 25 apps until these three prove:

- Foundation update works.
- Design-system update works.
- App generation works.
- Release pipeline works.
- Security baseline works.
- AI-agent workflow works.

---

# References

- Android app architecture: https://developer.android.com/topic/architecture
- Android architecture recommendations: https://developer.android.com/topic/architecture/recommendations
- Android data layer: https://developer.android.com/topic/architecture/data-layer
- Android offline-first guidance: https://developer.android.com/topic/architecture/data-layer/offline-first
- Android UI layer/state guidance: https://developer.android.com/topic/architecture/ui-layer
- Domain layer guidance: https://developer.android.com/topic/architecture/domain-layer
- Compose design systems: https://developer.android.com/develop/ui/compose/designsystems
- Material 3 in Compose: https://developer.android.com/develop/ui/compose/designsystems/material3
- Compose custom design systems: https://developer.android.com/develop/ui/compose/designsystems/custom
- Compose adaptive layouts: https://developer.android.com/develop/ui/compose/layouts/adaptive
- Compose previews: https://developer.android.com/develop/ui/compose/tooling/previews
- Gradle version catalogs for Android: https://developer.android.com/build/migrate-to-catalogs
- Baseline Profiles: https://developer.android.com/topic/performance/baselineprofiles/overview
- App startup optimization: https://developer.android.com/topic/performance/appstartup/analysis-optimization
- Android security tips: https://developer.android.com/privacy-and-security/security-tips
- Network Security Configuration: https://developer.android.com/privacy-and-security/security-config
- Android Keystore: https://developer.android.com/privacy-and-security/keystore
- Kotlin Multiplatform on Android: https://developer.android.com/kotlin/multiplatform
- Kotlin Multiplatform official site: https://kotlinlang.org/multiplatform/
