# ADR-002: Repository Strategy

## Status

Accepted

## Context

The platform must support 25-100 apps with repeatable generation, updates, and operational governance.

## Decision

Use a hybrid model:

- platform template repository for shared foundation, design system, build logic, generator, and docs
- generated app repositories for app-specific product code
- fleet registry + orchestration for publish and sync lifecycle

## Consequences

- Shared evolution is centralized.
- App-specific autonomy is preserved in generated repos.
- Sync safety boundaries must remain explicit and manifest-driven.
