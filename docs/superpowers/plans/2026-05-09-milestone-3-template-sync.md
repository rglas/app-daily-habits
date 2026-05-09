# Milestone 3 Template Sync Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** add a safe update path for published app repos so template changes can be propagated without touching app-specific code.

**Architecture:** published repos carry template metadata and a managed-file manifest. A sync worker clones the published app repo, copies only managed files from the current template source, commits the delta on a sync branch, and pushes that branch to GitHub. The sync path is designed to be restartable and to leave app-specific code untouched.

**Tech Stack:** FastAPI, SQLite, Git, GitHub PAT/SSH auth where already configured, shell scripting, Python subprocess orchestration.

---

### Task 1: Publish managed-file metadata with generated repos

**Files:**
- Modify: `/srv/appfactory/app-incubator/runner/publish_repo.py`
- Modify: `/srv/appfactory/app-incubator/backend/app/models.py`
- Modify: `/srv/appfactory/app-incubator/backend/app/job_store.py` if the published metadata is stored in the job record

- [x] **Step 1: Define the manifest shape**

```python
managed_files = [
    "README.md",
    "settings.gradle.kts",
    "build.gradle.kts",
]
```

- [x] **Step 2: Compute the manifest from the published repo**

```python
def is_managed_path(rel_path: str, app_slug: str) -> bool:
    if rel_path.startswith(f"apps/{app_slug}/"):
        return False
    if rel_path.startswith(".appfactory/"):
        return True
    if rel_path.startswith("build/") or "/build/" in rel_path:
        return False
    return True
```

- [x] **Step 3: Write `.appfactory/appfactory.json` and `.appfactory/managed-files.txt`**

```python
metadata = {
    "job_id": job_id,
    "app_slug": app_slug,
    "template_repo": settings.DEFAULT_REPO_URL,
    "template_commit": template_commit,
    "generated_commit": commit_sha,
}
```

- [ ] **Step 4: Verify the publish output**

Run:

```bash
sudo -u appfactory -H env APPFACTORY_GITHUB_TOKEN_FILE=/srv/appfactory/config/github-token \
  python3 /srv/appfactory/app-incubator/runner/publish_repo.py \
  /srv/appfactory/workspaces/<job-id>/repo <job-id> <app-slug> <template-commit>
```

Expected:
- repo publishes successfully
- metadata files appear in the repo
- `git status` on the published repo is clean after commit

### Task 2: Add a sync worker and API entrypoint

**Files:**
- Create: `/srv/appfactory/app-incubator/runner/sync_repo.py`
- Modify: `/srv/appfactory/app-incubator/runner/run_job.py`
- Modify: `/srv/appfactory/app-incubator/backend/app/main.py`
- Modify: `/srv/appfactory/app-incubator/backend/app/models.py`
- Modify: `/srv/appfactory/app-incubator/backend/app/job_store.py`

- [ ] **Step 1: Add a sync status**

```python
STATUSES = {
    "queued",
    "preparing_workspace",
    "running_agent",
    "running_gradle",
    "running_emulator",
    "publishing_repo",
    "syncing_repo",
    "running_tests",
    "collecting_artifacts",
    "completed",
    "failed",
    "cancelled",
}
```

- [ ] **Step 2: Implement `sync_repo.py`**

```python
def main() -> int:
    # clone or open the published repo
    # read .appfactory/appfactory.json and managed-files.txt
    # copy only managed files from the current template
    # commit on a sync branch
    # push to origin
    return 0
```

- [ ] **Step 3: Wire an API trigger**

```python
@app.post("/api/jobs/{job_id}/sync")
def sync_job(job_id: str):
    ...
```

- [ ] **Step 4: Run the worker in a dry-run mode first**

Run:

```bash
python3 /srv/appfactory/app-incubator/runner/sync_repo.py --dry-run \
  --repo /srv/appfactory/workspaces/<job-id>/repo
```

Expected:
- outputs the files that would change
- does not modify app-specific files

- [ ] **Step 5: Verify a real sync on `premium-counter` or a similar published repo**

Run:

```bash
curl -X POST http://127.0.0.1:8787/api/jobs/<job-id>/sync
```

Expected:
- sync branch created
- managed files updated
- repo remains publishable
- sync PR creation succeeds when the GitHub fine-grained PAT includes `Pull requests: Read and write`

### Task 3: Document the update path and recovery rules

**Files:**
- Modify: `/home/roxx0r/android-appfactory-template/README.md`
- Modify: `/home/roxx0r/android-appfactory-template/docs/roadmap.md`
- Modify: `/home/roxx0r/android-appfactory-template/docs/architecture.md`
- Modify: `/srv/appfactory/app-incubator/README.md`
- Modify: `/srv/appfactory/app-incubator/backend/README.md`

- [ ] **Step 1: Document the sync boundary**

```text
Template sync may update managed files only. App-specific code under apps/<slug> is excluded.
```

- [ ] **Step 2: Document recovery behavior**

```text
Sync jobs are branch-based and restartable. If a run stops, rerun from the published repo state rather than from transient workspace state.
```

- [ ] **Step 3: Add the next milestone note**

```text
Milestone 4: fleet update automation and PR orchestration.
```

- [ ] **Step 4: Verify docs and repo cleanliness**

Run:

```bash
git diff --check
git status
```

Expected:
- no whitespace issues
- docs reflect the current workflow
