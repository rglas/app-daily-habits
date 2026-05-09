# AI Coder Guide

## Read Order

1. `AGENTS.md`
2. `docs/architecture.md`
3. `docs/quality-gates.md`
4. `docs/security-baseline.md`
5. Current milestone checkpoint documents in `docs/milestones/`

## Module Boundaries

- Shared platform logic belongs in `foundation/`, `design-system/`, or `platform/`.
- Generated-app baseline lives in `apps/template-app/**`.
- Do not place app-specific business logic in shared modules.

## Forbidden Patterns

- Direct billing/provider SDK calls from Compose screens.
- Premium gating only in UI without domain enforcement.
- Copy-paste platform code into app modules.
- Silent toolchain drift without documentation updates.

## Change Workflow

1. Implement smallest complete slice.
2. Run verification commands.
3. Perform findings-first self-review.
4. Document milestone checkpoint and residual risks.
5. Commit in resumable increments.

## Sync and Fleet Rules

- Managed-file sync must not overwrite `apps/<slug>/**` in published app repos.
- Use PR-based sync and capture `sync_pr_url`/`sync_pr_number` metadata.
- For orchestration changes, verify resume semantics and stale-run recovery.
