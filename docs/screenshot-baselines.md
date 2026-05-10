# Screenshot Baseline Policy

## Scope

Template screenshot baselines live under:

- `apps/template-app/app/src/screenshotTestDebug/reference/**`

They are validated by:

- `./gradlew :apps:template-app:app:validateDebugScreenshotTest`
- `./gradlew appFactoryVerify` (includes screenshot validation)

## When Baselines May Be Updated

Baseline updates are allowed only when at least one of these conditions is true:

1. Intentional UI change to template app screens/components.
2. Intentional design-system token/theme/component change affecting rendered UI.
3. Intentional platform Compose rendering change after dependency/toolchain upgrade, documented in a milestone or ADR.

Do not update baselines to hide unknown regressions.

## Required Update Workflow

1. Run `./gradlew :apps:template-app:app:updateDebugScreenshotTest`.
2. Review the generated diffs/images.
3. Run `./gradlew :apps:template-app:app:validateDebugScreenshotTest`.
4. Run full verification (`./gradlew appFactoryVerify` and generator tests).
5. Document the reason for baseline change in the milestone/review note for that commit.
