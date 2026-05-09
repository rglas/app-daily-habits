# Milestones 1-4 Architecture Review (2026-05-09)

## Verdict

Overall status: **on track**, with one operational blocker still open for Milestone 4 closure.

## Milestone-by-Milestone Assessment

1. Milestone 1.5 (toolchain baseline): **on track / complete**
- API 36 + JDK 21 baseline is documented and enforced in quality gates.

2. Milestone 2 (publish + fleet registry): **on track / complete**
- Architecture and status docs align with generated app publish + registry workflow.

3. Milestone 3 (template sync + PR creation): **on track / complete**
- `.appfactory` metadata and managed-file boundary approach are documented and reflected in status.

4. Milestone 4 (fleet sync orchestration): **on track but not fully closed**
- Design/plan and resumable orchestration work exist.
- Remaining closure item: live service restart + end-to-end run verification on published apps.

## Critical Review Comments Addressed During This Pass

1. Template app extraction status drift in docs.
- Fixed by completing modular extraction and updating roadmap/status docs.

2. New module compile/runtime breakages during extraction.
- Fixed manifest parsing, resource theme linkage, and explicit module dependency wiring.

3. Lifecycle quality issue (state-holder scope disposal).
- Fixed by adding explicit `close()` and Compose disposal wiring.

4. Generator maturity gap.
- Fixed by upgrading app-generator to clone/rewrite template modules with tests.

## Remaining Risks

- Milestone 4 production closure still depends on live backend restart and E2E fleet run verification.
- Bootstrap prompt delivery artifacts are still incomplete (bootstrap report, final delivery report, remaining ADR set).
