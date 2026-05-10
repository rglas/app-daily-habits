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
| `foundation:common-model` | Shared generic models | `AppId`, `UserId` | app-specific models | Kotlin stdlib | value-wrapper tests |
| `foundation:security-api` | Secure storage abstraction | `SecureValueStore`, in-memory impl | provider-specific auth | Kotlin stdlib | store contract tests |
| `foundation:network-api` | Connectivity abstraction | `NetworkMonitor`, mutable test impl | concrete networking clients | Coroutines/Flow | state-flow tests |
| `foundation:core-datastore` | DataStore abstractions | `KeyValueDataStore`, in-memory impl | app business logic | Coroutines/Flow | Unit tests for in-memory store behavior |
| `foundation:core-navigation` | App-agnostic nav primitives | `NavigationEntry`, `NavigationStack`, mutable impl | app-specific route enums/screens | Coroutines/StateFlow | Unit tests for stack transitions |
| `foundation:core-billing` | Billing abstractions | moved under `platform:*` | UI/provider coupling | n/a | covered in platform modules |

## Notes

- Billing/entitlement abstractions currently live in `platform:billing-api` and `platform:entitlement`.
- Remaining bootstrap modules are deferred and should be added only when demanded by generated app needs.
