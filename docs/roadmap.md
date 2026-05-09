# Roadmap

This roadmap reflects the target Android app platform direction and the staged billing work needed for future monetized apps.

## Platform Roadmap

### Phase 1: Seed Documentation

- Capture architecture decisions.
- Establish AI-agent rules.
- Document quality gates, security baseline, and platform roadmap.
- Keep implementation scope small until the Android build scaffold exists.

### Phase 2: Android Template Scaffold

- Add Gradle Kotlin DSL project structure.
- Add version catalog and convention plugin skeleton.
- Add sample app module using Kotlin, Compose, and Material 3.
- Add baseline CI workflow.

### Phase 3: Foundation Kit

- Add focused foundation modules for config, logging, networking, security, analytics, consent, storage, navigation, and testing.
- Keep provider implementations behind platform APIs.
- Publish foundation artifacts with SemVer.

### Phase 4: Design System and Generator

- Add design tokens, theme, components, templates, previews, and screenshot testing.
- Add app generator for app skeletons, brand packs, initial navigation, documentation, and CI.

### Phase 5: Fleet Operations

- Add fleet registry.
- Add automated dependency update PRs.
- Add migration guides, compatibility tests, and security hotfix process.

## Billing / Premium Roadmap

### Phase 1: Documentation and Architecture Placeholder

- Document Free + Premium model.
- Add AGENTS.md rules.
- Add ADR.
- Optionally add tiny billing/entitlement API placeholders.

### Phase 2: Entitlement Abstraction

- Add `platform:billing-api`.
- Add `platform:entitlement`.
- Add fake entitlement implementation for sample app and tests.
- Add locked/unlocked sample flows.

### Phase 3: Paywall Foundation

- Add shared paywall presentation models.
- Add reusable paywall UI building blocks.
- Keep pricing/copy app-specific.

### Phase 4: Google Play Billing Implementation

- Add `platform:billing-googleplay`.
- Implement purchase, restore, pending purchase and acknowledgement flows.
- Add fake billing tests.

### Phase 5: Backend or RevenueCat Decision

- Decide whether direct Google Play Billing is sufficient.
- Use backend validation or RevenueCat if cross-app premium, web access, subscription reliability, refunds/revocations or multi-platform entitlements become important.

### Phase 6: Cross-App Premium, Optional

- Requires user account.
- Requires backend entitlement service.
- Requires server-side purchase validation.

