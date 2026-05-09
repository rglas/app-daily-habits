# Milestone 3 Template Sync Design

**Goal:** safely update already-generated app repos when the platform template changes, without overwriting app-specific code or losing repo history.

**Context:** Milestone 2 now publishes generated apps into their own GitHub repos and records fleet metadata. Milestone 3 adds the missing update path so those repos can absorb template/platform changes in a controlled way.

---

## Problem

Generated apps currently start from the platform template and then diverge. Once a repo exists in GitHub, there is no supported way to bring forward template changes without manually editing files or re-running generation from scratch.

That creates two risks:

1. Security or platform fixes can stall in already-published apps.
2. A naive re-generation could overwrite app-specific code under `apps/<slug>`.

## Decision

Use a **managed-file template sync** model:

- Each published app repo stores template metadata in `.appfactory/appfactory.json`.
- The publisher also records a managed-file manifest that lists files safe to update from the template.
- Sync jobs clone the published app repo, copy only managed files from the current template source, commit the changes on a branch, and push the branch back to GitHub.
- App-specific code under `apps/<slug>` is excluded from sync and never overwritten by the sync engine.

## Sync Boundary

The sync engine may update:

- root Gradle files
- `build-logic`
- shared foundation modules
- shared design-system modules
- platform API modules
- template docs and generator docs
- root CI and verification files

The sync engine must not update:

- `apps/<slug>/**`
- `.appfactory/**` except the sync manifest and metadata files that the platform owns
- generated build outputs
- Git history outside the sync branch

## Data Flow

```text
Current template repo
  ↓
Sync manifest + template metadata
  ↓
Sync worker clones published app repo
  ↓
Copies only managed files from template
  ↓
Creates sync branch and commit
  ↓
Pushes branch to GitHub
  ↓
Fleet registry records latest sync state
```

## Recovery Model

The process must be restartable if a run stops halfway:

- The repo metadata records the last known template commit and app repo commit.
- The sync branch keeps the partial work visible in Git.
- Re-running the sync job should be able to inspect the repo state and resume from the published repo, not from ephemeral workspace memory.

## Out Of Scope

For this milestone, do not add:

- automatic PR creation
- dependency publishing to Maven
- binary compatibility checks
- conflict resolution UI
- multi-repo fleet dashboards
- update bots for dozens of apps

Those belong to later iterations after the basic sync path is proven.

## Success Criteria

Milestone 3 is complete when:

1. A published app repo can be synced from the current template source.
2. The sync touches only managed files.
3. The sync creates a branch and pushable commit.
4. The published app repo keeps its app-specific code intact.
5. The fleet registry or repo metadata records the sync result.

