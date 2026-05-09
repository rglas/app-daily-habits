# Milestone 4 Fleet Sync Orchestration Design

**Goal:** automate template sync PR orchestration across published apps while preserving the managed-file sync boundary and restartability.

## Context

Milestone 3 established single-app template sync with branch push and optional PR creation. Milestone 4 adds fleet orchestration so operators can trigger sync across all published apps without manually calling each job.

## Decision

Introduce a **fleet sync run** model in the app-incubator backend:

- A fleet run captures one orchestration attempt across the latest published job per app slug.
- Each app sync in the run is tracked as a run item with independent status and PR metadata.
- The run is restartable by retrying failed items in-place.
- Per-app sync execution reuses the existing `runner/sync_repo.py` path to keep behavior consistent with single-job sync.

## Data Model

Add persistence tables:

- `fleet_sync_runs`: run lifecycle and aggregate counters.
- `fleet_sync_run_items`: per-app status and sync/PR output fields.

Run item statuses:

- `queued`
- `running`
- `synced`
- `noop`
- `failed`

Run statuses:

- `queued`
- `running`
- `completed`
- `completed_with_errors`
- `failed`

## API Surface

- `POST /api/fleet-sync-runs`
  - Creates a run across latest published jobs and starts background orchestration.
- `GET /api/fleet-sync-runs`
  - Lists recent runs.
- `GET /api/fleet-sync-runs/{run_id}`
  - Returns run summary and per-app items.
- `POST /api/fleet-sync-runs/{run_id}/resume`
  - Resets failed items to queued and restarts orchestration.

## Operational Behavior

- Fleet orchestration is sequential per run to keep the first implementation simple and predictable.
- Each app item updates persisted state as it progresses.
- Single-job sync fields (`sync_status`, `sync_pr_url`, `sync_pr_number`, etc.) continue to be updated on the underlying job record.
- Resume operations retry failed items, preserving completed/noop history.
- If the service restarts while a fleet run is marked `running`, resume treats queued/running/failed items as incomplete and restarts only those items.
- Sync branches are deterministic per app and template commit (`appfactory/template-sync/<slug>/<template-commit>`) so repeated orchestration calls do not create duplicate PRs for the same template update.

## Guardrails

- No sync operation may modify `apps/<slug>/**`; sync remains manifest-bound through Milestone 3 behavior.
- PR orchestration continues to require PAT permission `Pull requests: Read and write`.
- Fleet runs operate only on published jobs with non-empty `published_repo_url`.

## Out Of Scope

- Parallel fan-out workers
- Scheduler/cron triggers
- Fleet dashboard UI
- Cross-repo merge automation
- Dependency-update bot logic

## Success Criteria

1. Operator can trigger one API call to orchestrate sync for all published apps.
2. Run progress and per-app outcomes are queryable via API.
3. Failed app syncs can be resumed without rerunning successful apps.
4. PR URL/number fields are captured per app when PR creation succeeds.
