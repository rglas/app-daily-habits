# Foundation Kit

This document maps the intended bootstrap modules to current implementation state.

| Modul | Zweck | Enthält | Enthält nicht | Abhängigkeiten | Teststrategie |
|---|---|---|---|---|---|
| `foundation:config` | App-Konfiguration | `AppConfig`, billing config model | Produktlogik | Kotlin stdlib | Unit tests for config defaults |
| `foundation:analytics-api` | Analytics abstraction | `AnalyticsTracker`, no-op impl | Provider SDK binding | Kotlin stdlib | Unit tests for no-op behavior |
| `foundation:logging-api` | Logging abstraction | Logger interface | Provider SDK binding, PII storage | Kotlin stdlib | Interface contract tests |
| `foundation:preferences-api` | Preferences abstraction | `PreferencesStore`, in-memory impl | Encrypted/production store | Coroutines/Flow | In-memory store tests |
| `foundation:result` | Error/result modeling | typed result/error wrappers | Transport/provider coupling | Kotlin stdlib | Result mapping tests |
| `foundation:testing` | Shared test utilities | test helpers/fakes | production runtime logic | JUnit/coroutines-test | Unit tests in consumers |
| `foundation:core-common` | Common primitives | planned | implemented code | n/a | n/a (planned) |
| `foundation:core-model` | Shared generic models | planned | implemented code | n/a | n/a (planned) |
| `foundation:core-security` | Security abstractions | planned | provider-specific auth | n/a | n/a (planned) |
| `foundation:core-network` | Network abstractions | planned | concrete networking clients | n/a | n/a (planned) |
| `foundation:core-datastore` | DataStore abstractions | planned | app business logic | n/a | n/a (planned) |
| `foundation:core-navigation` | App-agnostic nav primitives | planned | app-specific routes | n/a | n/a (planned) |
| `foundation:core-billing` | Billing abstractions | moved under `platform:*` | UI/provider coupling | n/a | covered in platform modules |

## Notes

- Billing/entitlement abstractions currently live in `platform:billing-api` and `platform:entitlement`.
- Remaining bootstrap modules are deferred and should be added only when demanded by generated app needs.
