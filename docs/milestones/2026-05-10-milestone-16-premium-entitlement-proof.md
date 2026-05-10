# Milestone 16 Checkpoint: Premium Entitlement Proof

## Scope

- Add an example premium-protected domain use case in the template.
- Cover locked/unlocked/pending/failed/restored states with fake abstractions only.
- Keep billing provider calls outside UI and outside template app feature modules.

## Implemented

- Added platform abstraction dependencies to `apps/template-app/domain/usecase`:
  - `:platform:billing-api`
  - `:platform:entitlement`
- Added `ExportTemplateDataUseCase` in:
  - `apps/template-app/domain/usecase/src/main/kotlin/de/robertglas/apps/template/domain/usecase/PremiumExportUseCase.kt`
- Use case behavior:
  - grants execution only when entitlement for `PremiumFeature.Export` is active,
  - maps purchase state outcomes to domain results:
    - `PremiumLocked`
    - `PurchasePending`
    - `PurchaseFailed(reason)`
    - `PurchaseRestored`
    - `Success`
- Added domain-level tests in `TemplateUseCasesTest` for:
  - locked
  - unlocked
  - pending
  - failed
  - restored

## Review Findings (Ordered by Severity)

1. Prior template use-case layer had no concrete premium-guarded domain action.
- Impact: premium policy existed in docs/abstractions but lacked executable enforcement evidence in generated-app baseline.
- Fix: add `ExportTemplateDataUseCase` with entitlement-first gate and purchase-state fallback handling.

2. No explicit domain test matrix for pending/failed/restored states existed.
- Impact: regressions in premium lifecycle handling could pass unnoticed.
- Fix: add targeted state tests using `FakeEntitlementManager` and fake `BillingRepository`.

## Verification

Executed successfully:

```bash
./gradlew projects
./gradlew test
./gradlew :apps:template-app:app:assembleDebug
./gradlew appFactoryVerify
python3 -m unittest tools/app-generator/tests/test_generate_app.py
git diff --check
```

## Remaining Gaps

- Template app UI currently does not surface full paywall/pending/restore UX flows; this milestone proves domain enforcement and state modeling only.
- No real Google Play Billing integration was introduced (intentionally out of scope).
