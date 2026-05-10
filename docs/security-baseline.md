# Security Baseline

Security-sensitive platform behavior must be centralized and replaceable. App code should not bypass platform wrappers for logging, analytics, network security, auth, token storage, billing, or entitlement state.

## General Rules

- Do not commit secrets, signing keys, service account files, keystores, or production credentials.
- Do not log tokens, credentials, private user content, payment data, or account identifiers.
- Use platform logging APIs with redaction defaults.
- Use Android Keystore-backed storage for secrets where local storage is required.
- Use TLS-only network configuration unless a documented debug exception applies.
- Keep debug tools out of release builds.
- Treat analytics and crash reporting as consent-aware integrations where law or product policy requires it.

## Baseline Automation

- Secret baseline scan: `bash tools/security/check_no_secrets.sh`
- Dependency version baseline scan: `python3 tools/security/check_dependency_versions.py`
- SBOM generation and CVE policy gate: `python3 tools/security/generate_sbom.py`

The dependency policy file lives at `docs/security-dependency-policy.json`.
It is intentionally empty by default and can be tightened as blocked groups, modules, or versions are discovered.

## Billing Security Rules

- No purchase token may be logged.
- No purchase token may be stored in plain text.
- No order ID, email address, account ID or payment-related information may be logged.
- Billing state stored locally must be treated as cache, not as absolute proof of ownership when backend validation exists.
- Restore purchases must be supported.
- Refunds, revocations, pending purchases and expired subscriptions must be handled by the entitlement layer.
- Debug billing tools must not be enabled in release builds.
- Premium state must fail closed when purchase state is unknown and no reliable cached entitlement exists.
