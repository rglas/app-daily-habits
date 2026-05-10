# Template-Incubator Interface Contract

This document defines the operational contract between:

- Template repository: `android-appfactory-template`
- Incubator repository: `appfactory`

## Contract C1: Generated Repo Metadata Seed

Template generator must produce:

- `.appfactory/appfactory.json`
- `.appfactory/managed-files.txt`

Contract evidence:

- `tools/app-generator/tests/test_generate_app.py`

## Contract C2: Managed Sync Boundary

Managed sync may update only manifest-listed files and must never overwrite:

- `apps/<slug>/**`

Contract evidence:

- Template guardrails in `build.gradle.kts` (`verifyReleaseSyncGuardrails`)
- Incubator publish/sync contract tests in `app-incubator/backend/tests/test_template_sync_contracts.py`

## Contract C3: Fleet Registry Shape

Incubator must persist app registry entries with at least:

- repo URL/name
- package name
- template/platform commit
- generated commit
- owner/release channel/update status

Contract evidence:

- `app-incubator/runner/publish_repo.py` (`write_fleet_registry`)

## Contract C4: Sync PR Semantics

Sync branch naming is deterministic per app+template commit:

- `appfactory/template-sync/<slug>/<templateCommit12>`

Repeated sync for same template commit must reuse existing open PR when possible.

Contract evidence:

- `app-incubator/runner/sync_repo.py`
- `app-incubator/backend/tests/test_template_sync_contracts.py`

## Contract C5: Recovery/Resume Semantics

Failed or interrupted fleet sync runs must be resumable without re-running already synced apps.

Contract evidence:

- `POST /api/fleet-sync-runs/{run_id}/resume`
- `app-incubator/backend/app/job_store.py` reset helpers

## Contract C6: Rollback Path

Rollback is PR-first:

1. Do not merge a bad sync PR.
2. If merged, revert the sync commit(s) in app repo.
3. Trigger a new sync run against a known-good template commit.
4. Validate app build/tests before release promotion.

No destructive history rewrite is required.

## Contract C7: Cross-Repo Compatibility Matrix

Cross-repo compatibility must include an executable dry-run sync test over a disposable generated-app-shaped repository.

Contract evidence:

- `tools/app-generator/tests/test_generate_app.py` (`test_cross_repo_sync_dry_run_contract_matrix`)
- `app-incubator/backend/tests/test_cross_repo_matrix.py`

## Verification Entry Points

- Template:
  - `./gradlew appFactoryVerify`
  - `python3 -m unittest tools/app-generator/tests/test_generate_app.py`
- Incubator:
  - `python3 -m unittest discover -s app-incubator/backend/tests`
  - `bash app-incubator/runner/check_runtime_drift.sh`
  - `bash app-incubator/runner/check_repo_hygiene.sh`
