# ADR-007: AI Coder Workflow

## Status

Accepted

## Context

Agent-driven development must remain deterministic, resumable, and architecture-safe across many milestones.

## Decision

- Require findings-first self-review for milestone checkpoints.
- Require verification commands before completion claims.
- Require milestone checkpoint docs with residual risks.
- Require small resumable commits instead of large uncheckpointed changes.

## Consequences

- Better traceability and lower recovery cost.
- Slightly more process overhead per milestone.
- Higher confidence for autonomous multi-milestone execution.
