# ADR-006: Template App Golden Path

## Status

Accepted

## Context

Generated apps need a concrete, modular baseline that demonstrates architecture rules in runnable form.

## Decision

- Implement and maintain template app under `apps/template-app/**`.
- Include onboarding, home, settings/privacy, fake repository, use cases, and state holder flow.
- Keep `sample-app` as compatibility reference while migration/consumer tooling stabilizes.

## Consequences

- Generator can scaffold realistic app structures.
- Architecture guidance is executable rather than purely documentation.
