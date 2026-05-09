# Prompt: Amend Android App Platform Docs for Billing / Premium Entitlements

You are working inside an Android app platform seed repository intended to support 25–100 Android apps.

The platform uses Kotlin, Jetpack Compose, Material 3, Gradle Kotlin DSL, Version Catalogs, Convention Plugins, modular architecture, and AI-agent-friendly documentation.

Your task is to amend the existing repository documentation and, only if safe, add minimal placeholder modules for a future Free + Premium/Pro monetization model.

Do **not** implement real Google Play Billing yet.
Do **not** add RevenueCat yet.
Do **not** add backend validation yet.
Do **not** create real purchase flows yet.

This is a documentation and architecture-preparation task only.

---

## Context

All apps in this platform should be free to install by default.

Each app may later unlock Premium/Pro functionality inside the same app through:

- one-time in-app purchase,
- subscription,
- or later, account-based cross-app entitlements via backend.

The architecture must avoid creating separate Free and Pro Play Store apps.

For example, this is desired:

```text
de.robertglas.apps.opinionator
```

This is **not** desired:

```text
de.robertglas.apps.opinionator
de.robertglas.apps.opinionator.pro
```

The platform must support 25–100 apps, so doubling every app into Free and Pro variants is not acceptable by default.

---

## Goal of this amendment

Amend the platform documentation so future AI-coding agents clearly understand:

1. Premium/Pro is implemented inside the same app.
2. There are no separate Free/Pro package IDs by default.
3. Billing must be abstracted behind platform interfaces.
4. App screens must not call Google Play Billing directly.
5. Premium access must be enforced in domain/use-case logic, not only hidden in UI.
6. Product IDs must be configured centrally per app.
7. Purchase tokens and sensitive billing data must never be logged or stored insecurely.
8. The real billing implementation will be added in a later milestone.

---

## Required files to create or update

Create or update the following files:

```text
AGENTS.md
README.md
docs/architecture.md
docs/billing-entitlements.md
docs/product-id-conventions.md
docs/security-baseline.md
docs/quality-gates.md
docs/roadmap.md
docs/adr/ADR-00X-free-app-with-premium-entitlements.md
```

If some files do not exist yet, create them.
If the repository already has a different ADR numbering scheme, use the next available ADR number instead of `ADR-00X`.

---

## Required decision to document

Document this as an accepted architecture decision:

```text
All apps are free-to-install by default.
Premium/Pro functionality is unlocked inside the same app through future in-app purchases or subscriptions.
Separate Free and Pro apps are not created by default.
```

---

## Required content for AGENTS.md

Add a section named:

```md
## Premium / Billing / Entitlement Rules
```

Include these rules:

```md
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
```

---

## Required content for docs/billing-entitlements.md

Create a detailed document with at least these sections:

```md
# Billing and Premium Entitlements

## Default Monetization Model
## Why Not Separate Free and Pro Apps?
## Architecture Overview
## Module Responsibilities
## Entitlement Flow
## Premium Feature Checks
## Product ID Configuration
## Purchase State Model
## Restore Purchases
## Security and Privacy Rules
## Testing Requirements
## Future Backend Validation
## Future Cross-App Premium
## Out of Scope for Current Milestone
```

The document must clearly explain this architecture:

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
Google Play Billing / RevenueCat / Backend, later
```

Also include this rule:

```text
Premium checks must happen in two places:
1. UI layer, to show locked states and paywall entry points.
2. Domain/use-case layer, to prevent bypassing locked actions.
```

Add a Kotlin example similar to this:

```kotlin
interface EntitlementManager {
    suspend fun hasAccess(feature: PremiumFeature): Boolean
    fun observeEntitlements(): Flow<EntitlementState>
}

sealed interface PremiumFeature {
    data object NoAds : PremiumFeature
    data object UnlimitedUsage : PremiumFeature
    data object Export : PremiumFeature
    data object AdvancedStats : PremiumFeature
}
```

Add a use-case enforcement example similar to this:

```kotlin
class ExportDataUseCase(
    private val entitlementManager: EntitlementManager,
    private val exportService: ExportService,
) {
    suspend operator fun invoke(): ExportResult {
        if (!entitlementManager.hasAccess(PremiumFeature.Export)) {
            return ExportResult.PremiumRequired
        }

        return exportService.export()
    }
}
```

Add a warning against this anti-pattern:

```kotlin
if (isPremium) {
    ShowExportButton()
}
```

Explain that hiding the button is not enough; the business action must also be protected.

---

## Required content for docs/product-id-conventions.md

Create a product ID convention document.

Use conventions like:

```text
pro_lifetime_v1
premium_monthly_v1
premium_yearly_v1
```

For app-specific product IDs, allow:

```text
<app_slug>_pro_lifetime_v1
<app_slug>_premium_monthly_v1
<app_slug>_premium_yearly_v1
```

Document these rules:

```md
- Product IDs must be lowercase.
- Product IDs must be stable once published.
- Product IDs must not contain spaces.
- Product IDs must include a version suffix when future replacement is plausible.
- Product IDs must be declared in app configuration.
- Product IDs must not be scattered across UI code.
- Deprecated product IDs must remain documented for migration and restore-purchase support.
```

Add an example app billing configuration:

```yaml
billing:
  enabled: true
  products:
    proLifetime: "pro_lifetime_v1"
    premiumMonthly: "premium_monthly_v1"
    premiumYearly: "premium_yearly_v1"
  premiumFeatures:
    - no_ads
    - unlimited_usage
    - export
    - advanced_stats
```

---

## Required content for ADR

Create an ADR with this structure:

```md
# ADR-00X: Free-to-install apps with in-app Premium entitlements

## Status
Accepted

## Context
The platform is intended to support 25–100 Android apps. Most apps should have a free mode and an optional paid Premium/Pro mode.

Creating separate Free and Pro apps would double Play Store listings, package IDs, releases, test matrices, screenshots, reviews, crash monitoring, analytics dashboards, support work and CI/CD complexity.

## Decision
Each app is published as one free-to-install Play Store app.

Premium/Pro access is implemented through in-app purchases or subscriptions inside the same app.

Separate Free and Pro app packages are not created by default.

Billing provider APIs must be hidden behind platform abstractions.

Premium access must be represented as entitlements and checked through a shared entitlement layer.

## Consequences
- One Play Store listing per app.
- One package ID per app.
- Ratings, reviews, vitals and releases stay consolidated.
- Billing and entitlement logic must be shared.
- Premium access must not be implemented by UI-only hiding.
- Product IDs need strict conventions.
- Future cross-app premium requires account/backend support.
- The billing implementation can later be direct Google Play Billing, RevenueCat, or a backend-backed approach.

## Alternatives Considered

### Separate Free and Pro apps
Rejected because it doubles operational complexity and does not scale well to 25–100 apps.

### Paid-only apps
Rejected as default because it reduces install conversion and prevents a flexible freemium model.

### Free apps with in-app Premium unlock
Accepted as the default.

### Shared cross-app Premium from day one
Rejected for now because it requires account, backend validation and entitlement synchronization before the platform needs it.
```

Use the actual next ADR number if the repository already has numbered ADRs.

---

## Required updates to docs/architecture.md

Add a section:

```md
## Monetization Architecture
```

Include this diagram:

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

Explain:

```md
- UI does not know purchase tokens.
- Domain logic does not know Google Play Billing APIs.
- Google Play Billing must be hidden behind a later `platform:billing-googleplay` implementation.
- `platform:billing-api` contains only abstractions and models.
- `platform:entitlement` owns access decisions.
- `platform:paywall` may provide shared paywall presentation helpers, but app-specific copy, pricing and feature messaging remain app-specific.
```

---

## Required updates to docs/security-baseline.md

Add billing-specific security rules:

```md
## Billing Security Rules

- No purchase token may be logged.
- No purchase token may be stored in plain text.
- No order ID, email address, account ID or payment-related information may be logged.
- Billing state stored locally must be treated as cache, not as absolute proof of ownership when backend validation exists.
- Restore purchases must be supported.
- Refunds, revocations, pending purchases and expired subscriptions must be handled by the entitlement layer.
- Debug billing tools must not be enabled in release builds.
- Premium state must fail closed when purchase state is unknown and no reliable cached entitlement exists.
```

---

## Required updates to docs/quality-gates.md

Add billing quality gates:

```md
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
```

---

## Required updates to docs/roadmap.md

Add billing to the roadmap like this:

```md
## Billing / Premium Roadmap

### Phase 1: Documentation and Architecture Placeholder
- Document Free + Premium model.
- Add AGENTS.md rules.
- Add ADR.
- Optionally add tiny billing/entitlement API placeholders.

### Phase 2: Entitlement Abstraction
- Add `platform:billing-api`.
- Add `platform:entitlement`.
- Add fake entitlement implementation for sample app and tests.
- Add locked/unlocked sample flows.

### Phase 3: Paywall Foundation
- Add shared paywall presentation models.
- Add reusable paywall UI building blocks.
- Keep pricing/copy app-specific.

### Phase 4: Google Play Billing Implementation
- Add `platform:billing-googleplay`.
- Implement purchase, restore, pending purchase and acknowledgement flows.
- Add fake billing tests.

### Phase 5: Backend or RevenueCat Decision
- Decide whether direct Google Play Billing is sufficient.
- Use backend validation or RevenueCat if cross-app premium, web access, subscription reliability, refunds/revocations or multi-platform entitlements become important.

### Phase 6: Cross-App Premium, Optional
- Requires user account.
- Requires backend entitlement service.
- Requires server-side purchase validation.
```

---

## Optional lightweight modules

Only if this does not destabilize the current seed repository, add minimal placeholder modules:

```text
platform:billing-api
platform:entitlement
```

These modules should contain only small interfaces/models and fake/no-op implementations.

Do not add external billing dependencies yet.

Suggested minimal types:

```kotlin
sealed interface PremiumFeature

data class EntitlementState(
    val isPremium: Boolean,
    val activeFeatures: Set<PremiumFeature>,
    val source: EntitlementSource,
)

enum class EntitlementSource {
    None,
    LocalDebugOverride,
    GooglePlay,
    Backend,
    RevenueCat,
}

interface EntitlementManager {
    suspend fun hasAccess(feature: PremiumFeature): Boolean
    fun observeEntitlements(): Flow<EntitlementState>
}
```

Add tests only if the project already has test setup ready.
Do not break the build just to add these placeholders.

---

## Out of scope

Do not do any of the following in this task:

```text
- Add Google Play Billing dependency
- Add RevenueCat dependency
- Add backend validation
- Add Play Console product setup
- Add real purchase screens
- Add subscription plans
- Add cross-app account login
- Add server-side entitlement sync
- Add production billing tests
```

---

## Acceptance criteria

The task is complete when:

```text
- AGENTS.md contains strict Premium/Billing/Entitlement rules.
- docs/billing-entitlements.md exists and explains the architecture.
- docs/product-id-conventions.md exists and defines product ID rules.
- An ADR documents the Free + Premium decision.
- docs/architecture.md contains the monetization architecture section.
- docs/security-baseline.md contains billing security rules.
- docs/quality-gates.md contains billing-related gates.
- docs/roadmap.md contains the staged billing roadmap.
- No real Google Play Billing implementation was added.
- No RevenueCat dependency was added.
- No separate Free/Pro app variants were created.
- The project still builds after the documentation changes.
```

Run the relevant build/check command before finishing, for example:

```bash
./gradlew build
```

If the full build is not yet available because the seed repository is still being created, document that clearly in the final summary.

---

## Final response format

After completing the task, report:

```md
## Summary
- Files created
- Files updated
- Optional modules created, if any

## Build / Verification
- Commands run
- Result

## Important Decisions Added
- Free-to-install apps
- In-app Premium/Pro unlock
- No separate Pro package IDs
- Entitlement abstraction required

## Deferred Work
- Real Google Play Billing implementation
- RevenueCat decision
- Backend validation
- Cross-app Premium
```
