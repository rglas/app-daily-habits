# Milestone 4 Fleet Sync Orchestration Plan

**Goal:** add resumable fleet update automation and PR orchestration for published apps.

**Architecture:** backend-managed fleet runs track per-app sync outcomes and reuse existing template sync execution for each app.

**Tech Stack:** FastAPI, SQLite, Python threading/subprocess, GitHub PAT-based PR orchestration.

---

### Task 1: Add fleet run persistence

**Files:**
- Modify: `/srv/appfactory/app-incubator/backend/app/models.py`
- Modify: `/srv/appfactory/app-incubator/backend/app/job_store.py`

- [x] Add `FleetSyncRun` and `FleetSyncRunItem` models.
- [x] Create `fleet_sync_runs` and `fleet_sync_run_items` tables.
- [x] Add store functions for create/get/list/update run and run-item records.
- [x] Add helper to select latest published job per app slug.
- [x] Add helper to reset failed run items for resume.
- [x] Add helper to reset incomplete run items after service restart.

### Task 2: Add orchestration endpoints

**Files:**
- Modify: `/srv/appfactory/app-incubator/backend/app/main.py`

- [x] Refactor single-job sync into a reusable helper.
- [x] Add `POST /api/fleet-sync-runs`.
- [x] Add `GET /api/fleet-sync-runs`.
- [x] Add `GET /api/fleet-sync-runs/{run_id}`.
- [x] Add `POST /api/fleet-sync-runs/{run_id}/resume`.
- [x] Persist per-app and aggregate run progress for resumability.
- [x] Recover stale `running` runs when no in-process orchestration thread exists.

### Task 3: Update operator docs

**Files:**
- Modify: `/srv/appfactory/app-incubator/README.md`
- Modify: `/srv/appfactory/app-incubator/backend/README.md`

- [x] Document fleet orchestration endpoints.
- [x] Document resumable retry behavior for failed app sync items.

### Task 4: Verification

- [x] Syntax check backend changes with `py_compile` (temp output path).
- [x] Validate new routes in isolated local server instance (non-production base dir):
  - `GET /api/fleet-sync-runs`
  - `POST /api/fleet-sync-runs` (no published jobs -> expected 409)
  - `POST /api/fleet-sync-runs/{run_id}/resume` invalid id -> expected 404
- [ ] Validate end-to-end against live app-incubator service after backend restart as `appfactory`:
  - create run on published fleet
  - verify per-app sync outcomes and PR metadata
  - verify resume retries failed items only

### Task 5: Critical review fixes

**Files:**
- Modify: `/srv/appfactory/app-incubator/runner/sync_repo.py`
- Modify: `/srv/appfactory/app-incubator/backend/app/main.py`
- Modify: `/srv/appfactory/app-incubator/backend/app/job_store.py`

- [x] Use deterministic sync branch names per app/template commit to avoid duplicate update PRs.
- [x] Reuse an existing sync branch and PR when a fleet run is repeated before merge.
- [x] Allow resume to recover a run left `running` by service restart.

### Rollout Note

The live app-incubator process on `127.0.0.1:8787` must be restarted by the service owner (`appfactory`) to load the new endpoints.
