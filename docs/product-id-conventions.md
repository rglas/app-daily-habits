# Product ID Conventions

Product IDs identify Play Console in-app products and subscriptions. They must be stable, centrally configured, and treated as production API once published.

## Standard Product IDs

Use these defaults when product IDs do not need app-specific prefixes:

```text
pro_lifetime_v1
premium_monthly_v1
premium_yearly_v1
```

## App-Specific Product IDs

Use app-specific prefixes when products need stronger fleet-level separation:

```text
<app_slug>_pro_lifetime_v1
<app_slug>_premium_monthly_v1
<app_slug>_premium_yearly_v1
```

Example:

```text
opinionator_pro_lifetime_v1
opinionator_premium_monthly_v1
opinionator_premium_yearly_v1
```

## Rules

- Product IDs must be lowercase.
- Product IDs must be stable once published.
- Product IDs must not contain spaces.
- Product IDs must include a version suffix when future replacement is plausible.
- Product IDs must be declared in app configuration.
- Product IDs must not be scattered across UI code.
- Deprecated product IDs must remain documented for migration and restore-purchase support.

## Example App Billing Configuration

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

## Deprecation

Do not delete published product IDs from documentation when replacing them. Mark old IDs as deprecated and keep them available to restore existing purchases for users who bought them.

