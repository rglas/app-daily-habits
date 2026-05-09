# ADR-005: Design System Strategy

## Status

Accepted

## Context

The platform needs consistent UI building blocks across many apps without embedding business logic in shared UI layers.

## Decision

- Keep shared tokens/theme/components in dedicated design-system modules.
- Keep billing/entitlement/product logic out of design-system code.
- Require template app screens to consume design-system primitives.

## Consequences

- Consistent baseline UI and easier cross-app updates.
- Additional token depth and screenshot testing can be staged without breaking architecture.
