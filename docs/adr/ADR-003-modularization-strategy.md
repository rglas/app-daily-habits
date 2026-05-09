# ADR-003: Modularization Strategy

## Status

Accepted

## Context

The platform needs clear module boundaries to avoid a monolithic core and to keep generated apps maintainable.

## Decision

- Keep shared concerns in focused foundation/design-system/platform modules.
- Keep app features in app-scoped modules.
- Use `apps/template-app/**` as baseline modular shape for generated apps.

## Consequences

- Better ownership and testability.
- Lower risk of cross-app coupling drift.
- Requires explicit dependency wiring and periodic architecture review.
