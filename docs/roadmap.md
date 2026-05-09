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
- Publish generated app repos to GitHub.
- Record published app repo URLs, commit SHAs, and fleet metadata.
- Add automated dependency update PRs.
- Add migration guides, compatibility tests, and security hotfix process.

### Phase 6: Template Sync and App Update Automation

- Add a safe template-sync mechanism for generated app repos.
- Update only files explicitly marked as generated or managed.
- Record managed-file manifests in generated app repos so future sync runs have a stable boundary.
- Keep app-specific code and repo history intact.
- Open update PRs against existing app repos when the platform template changes.

### Phase 6.5: Template App Golden Path

- Promote the current sample app into a full template app under `apps/template-app/**` or document the intentional module naming decision.
- Add Home, Onboarding, and Settings/Privacy screens that use the design system and foundation abstractions.
- Add app domain, use-case, fake repository, local data, navigation, and config modules.
- Add the repo-local `tools/app-generator/` skeleton for creating new app folders.
- Add bootstrap delivery reports and missing ADRs for repository strategy, modularization, foundation kit, design system, template app, and AI-coder workflow.

### Phase 7: Platform Release Hardening

- Add stronger repo/publish guardrails.
- Add update verification for published app repos.
- Improve fleet reporting and release gate visibility.
- Track and enforce minimum supported platform versions.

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
