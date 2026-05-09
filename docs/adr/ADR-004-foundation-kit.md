# ADR-004: Foundation Kit Strategy

## Status

Accepted

## Context

The bootstrap prompt defines a broad foundation kit, but building every module up front increases risk and maintenance cost.

## Decision

- Implement a minimal, buildable foundation set first.
- Add additional foundation modules incrementally when generated apps need them.
- Keep provider SDKs behind abstractions and enforce privacy-safe defaults.

## Consequences

- Faster delivery of working baseline.
- Some bootstrap matrix entries remain intentionally partial until follow-up milestones.
- Requires disciplined backlog tracking for missing foundation slices.
