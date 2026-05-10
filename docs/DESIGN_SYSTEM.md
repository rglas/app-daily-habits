# Design System

## Scope

Current modules:

- `design-system:tokens`
- `design-system:theme`
- `design-system:components`

## Tokens

- Base color and style tokens are provided through `tokens` + `theme` modules.
- Full typography/spacing/shape token matrix is partially implemented and will be expanded.

## Components

Current reusable components include shared scaffold/button/card/state patterns used by template app screens.

## Theme

- Shared app theme wrapper is active in template app.
- Dark mode support exists at baseline level and can be expanded with richer token sets.

## Accessibility

- Compose defaults and Material accessibility semantics are leveraged.
- Dedicated accessibility test matrix is pending.

## Previews and Screenshot Tests

- Local previews are possible in Compose modules.
- Automated screenshot validation is active for the template app through `validateDebugScreenshotTest`.
- Baseline management policy is documented in [Screenshot Baseline Policy](screenshot-baselines.md).

## Multi-Branding Preparation

- Template app branding is configurable through app config defaults.
- Generator rewrites app package and display name to support per-app customization.
