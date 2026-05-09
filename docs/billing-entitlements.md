# Billing and Premium Entitlements

## Default Monetization Model

Every app generated from this platform is free-to-install by default. Premium or Pro functionality is unlocked inside the same app through future one-time in-app purchases, subscriptions, or account-backed entitlements.

The current milestone prepares the architecture and documentation only. It does not add Google Play Billing, RevenueCat, backend validation, real purchase flows, subscription plans, or Play Console product setup.

## Why Not Separate Free and Pro Apps?

Separate Free and Pro apps do not scale to a fleet of 25-100 apps. They double package IDs, Play Store listings, release tracks, test matrices, screenshots, reviews, crash monitoring, analytics dashboards, support load, and CI/CD work.

Use one package ID per app by default:

```text
de.robertglas.apps.opinionator
```

Do not create default paired package IDs such as:

```text
de.robertglas.apps.opinionator
de.robertglas.apps.opinionator.pro
```

## Architecture Overview

Billing providers are hidden behind platform abstractions. App screens and feature code consume entitlement state and request paywall entry points; they do not call provider SDKs directly.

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

## Module Responsibilities

Future modules should follow these responsibilities:

- `platform:billing-api`: provider-neutral billing abstractions, product models, purchase state models, and repository contracts.
- `platform:entitlement`: entitlement decisions, premium feature access checks, entitlement state observation, and fail-closed behavior.
- `platform:paywall`: shared paywall presentation models and reusable UI helpers without app-specific copy or pricing.
- `platform:billing-googleplay`: Google Play Billing implementation added in a later milestone.
- App configuration: app-specific product IDs, enabled billing products, premium feature mapping, and paywall copy references.

No Compose screen, ViewModel, app-specific feature module, or design system module may call Google Play Billing directly.

## Entitlement Flow

1. The app loads product and premium feature configuration from app configuration.
2. The billing implementation reports purchase and subscription state to the billing repository.
3. The entitlement layer converts purchase state into app access decisions.
4. UI observes entitlement state to show locked, unlocked, pending, failed, restored, or revoked states.
5. Domain/use-case logic asks the entitlement layer before executing premium-only behavior.

Billing state stored locally is a cache. When backend validation exists, server-validated entitlement state becomes the source of truth.

## Premium Feature Checks

Premium checks must happen in two places:

1. UI layer, to show locked states and paywall entry points.
2. Domain/use-case layer, to prevent bypassing locked actions.

The shared abstraction should look like this:

```kotlin
import kotlinx.coroutines.flow.Flow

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

Use cases must enforce access:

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

This UI-only pattern is not sufficient:

```kotlin
if (isPremium) {
    ShowExportButton()
}
```

Hiding a button improves presentation, but it does not protect the business action. The premium operation itself must be guarded in domain/use-case logic.

## Product ID Configuration

Product IDs must be declared centrally per app. They must not be scattered across UI code, ViewModels, use cases, or platform modules.

Use app configuration to map stable product IDs to premium features. See [Product ID Conventions](product-id-conventions.md).

## Purchase State Model

The entitlement layer must model at least these states before real billing ships:

- Locked: no known active premium access.
- Unlocked: premium access is active.
- Pending: purchase is pending and should not unlock premium until confirmed.
- Failed: purchase attempt failed or could not be completed.
- Restored: previously purchased entitlement was restored.
- Revoked: access was refunded, expired, cancelled, or otherwise removed.
- Unknown: entitlement cannot currently be confirmed.

When state is unknown and no reliable cached entitlement exists, premium access must fail closed.

## Restore Purchases

Every monetized app must support restore purchases. Restore must update entitlement state and cover reinstall, device change, and account change scenarios supported by the billing provider.

Restore behavior must be tested before release for every app that enables billing.

## Security and Privacy Rules

- Do not log purchase tokens.
- Do not log order IDs, account identifiers, email addresses, or payment-related data.
- Do not store purchase tokens in plain text.
- Do not expose purchase tokens to UI state.
- Debug billing tools must not ship in release builds.
- Treat local billing state as cache when backend validation exists.
- Handle pending purchases, refunds, revocations, expired subscriptions, and failed purchases in the entitlement layer.

## Testing Requirements

Tests must cover:

- Premium locked state.
- Premium unlocked state.
- Premium pending state.
- Failed purchase state.
- Restored purchase state.
- Revoked or refunded state when supported.
- Domain/use-case enforcement for premium-only actions.
- Product IDs loaded from app configuration.
- Absence of direct billing provider calls from UI layers.

## Future Backend Validation

Backend validation is deferred. It becomes important when apps need stronger fraud resistance, cross-app premium, web access, subscription reliability, refund/revocation handling, or account-based entitlements.

When backend validation exists, the app should send provider purchase evidence to the backend through a secure flow and receive normalized entitlement state back. The app must not treat unvalidated local purchase cache as absolute proof of ownership.

## Future Cross-App Premium

Cross-app premium requires:

- User accounts.
- Backend entitlement service.
- Server-side purchase validation.
- App-to-backend entitlement synchronization.
- Clear product and support policy across apps.

Cross-app premium is optional and not part of the current milestone.

## Out of Scope for Current Milestone

- Google Play Billing dependency.
- RevenueCat dependency.
- Backend validation.
- Play Console product setup.
- Real purchase screens.
- Subscription plans.
- Cross-app account login.
- Server-side entitlement sync.
- Production billing tests.

