# ADR-001: Free-to-install apps with in-app Premium entitlements

## Status

Accepted

## Context

The platform is intended to support 25-100 Android apps. Most apps should have a free mode and an optional paid Premium/Pro mode.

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

Rejected because it doubles operational complexity and does not scale well to 25-100 apps.

### Paid-only apps

Rejected as default because it reduces install conversion and prevents a flexible freemium model.

### Free apps with in-app Premium unlock

Accepted as the default.

### Shared cross-app Premium from day one

Rejected for now because it requires account, backend validation and entitlement synchronization before the platform needs it.

