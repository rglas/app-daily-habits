# Milestone 5 Checkpoint: Template App Modularization

## Scope

- Extract the golden-path template app into `apps/template-app/**`.
- Keep `sample-app` intact for compatibility while the new module tree is validated.
- Preserve architecture boundaries (no provider SDK coupling, no generator architecture changes).

## Implemented

- Added `apps/template-app` modules:
  - `app`
  - `config`
  - `navigation`
  - `domain:model`
  - `domain:usecase`
  - `data:repository`
  - `data:local`
  - `feature:home`
  - `feature:onboarding`
  - `feature:settings`
- Wired modules in `settings.gradle.kts`.
- Added modular app flow:
  - Home, Onboarding, Settings/Privacy UI screens
  - In-memory repository + preferences-backed onboarding state
  - Use cases and app state holder
  - App shell using design-system components and foundation abstractions
- Added tests for config, repository, use cases, and app state holder.

## Review Findings (Critical and Fixed)

1. Android manifest parse failure in `apps/template-app/app`.
- Fix: add `xmlns:android` and remove deprecated `package` attribute.

2. Resource link failure from unsupported theme parent.
- Fix: align app theme parent with available baseline style.

3. Compile failures from missing explicit module dependencies.
- Fix: add direct dependencies where modules consume types not exposed transitively.

4. Lifecycle risk: app state holder scope not disposed from Compose.
- Fix: add `TemplateAppStateHolder.close()` and call it via `DisposableEffect` in `TemplateAppRoot`.

## Verification

Executed successfully:

```bash
./gradlew projects
./gradlew test
./gradlew :apps:template-app:app:assembleDebug
```

## Remaining Gaps After Milestone 5

- App generator does not yet clone/rename full template modules.
- UI/screenshot tests for template screens are not yet implemented.
- Bootstrap/final delivery reports and full ADR set from the original bootstrap target are still incomplete.

## Next Milestone

- Generator expansion + delivery artifact completion:
  - make generator scaffold module copies safely
  - add bootstrap/final delivery reports
  - add missing ADR set
