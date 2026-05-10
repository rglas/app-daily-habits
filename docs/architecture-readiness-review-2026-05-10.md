# Senior-Architect-Readiness-Review: App Factory Platform

Datum: 2026-05-10

Referenzdokumente:

- `android_app_platform_architecture_battle.md`
- `amend_billing_entitlements_prompt.md`

## Executive Verdict

Das Repository ist ein belastbarer Android-Platform-Seed, aber die Zielarchitektur fuer eine dauerhaft skalierbare 100+ App Factory ist noch nicht voll erreicht.

Die Architektur-Richtung stimmt: Kotlin, Jetpack Compose, Material 3, Gradle Kotlin DSL, Version Catalog, Convention Plugins, fokussierte Foundation-Module, modulare Template-App, Billing-/Entitlement-Abstraktionen, Managed-Sync-Grenzen, Guardrails und agentenfreundliche Dokumentation sind vorhanden.

Es fehlt noch ein versioniertes, reproduzierbares operatives Produktionssystem um das Template herum: versioniertes Artifact Publishing, Generated-App-CI, Fleet Registry als Source oder klar versioniertes Companion-System, Kompatibilitaetstests, Emulator-/UI-Smoke-Automation, Screenshot-Baseline-Validierung, Lint-/Static-Analysis-Gates, Release-Build-Gates, Performance-Gates, Dependency-/Security-Scans und Release-Automation-Evidenz.

## Findings

1. Versionierte Plattform-Artefakte sind dokumentiert, aber nicht implementiert.
- Ziel: generierte Apps konsumieren versionierte interne Maven-Artefakte und Convention Plugins.
- Stand: Module werden lokal per Gradle-Projektabhaengigkeit innerhalb dieses Repositories verwendet.
- Risiko: App-Repositories koennen Plattformcode weiterhin kopieren oder divergieren, solange Publishing und Update-Automation fehlen.

2. Fleet-Automation existiert runtime-seitig, ist aber noch nicht sauber versioniert.
- Ziel: Fleet Registry, automatisierte Update-PRs, Managed Sync, Reporting und Recovery Path.
- Stand: `../appfactory-setup` dokumentiert die NUC-/App-Incubator-Basis. Die Live-Runtime unter `/srv/appfactory/app-incubator` enthaelt zusaetzlich Publish-, Managed-Sync-, Fleet-Sync- und Emulator-Smoke-Code (`publish_repo.py`, `sync_repo.py`, `run_emulator_smoke.sh`, Fleet-Sync-Endpunkte). Dieser Runtime-Stand wurde anschliessend als initialer Source-Seed nach `git@github.com:rglas/appfactory.git` ueberfuehrt. Offen bleibt, diesen Repo-Seed als deploybare Single Source of Truth zu betreiben und Drift zu `/srv/appfactory/app-incubator` aktiv zu verhindern.
- Risiko: Bis Deploy-/Sync-Prozess und CI fuer `git@github.com:rglas/appfactory.git` konsequent genutzt werden, kann erneut Drift zwischen Runtime und Source entstehen. `../appfactory-setup` bleibt gegenueber `/srv/appfactory/app-incubator` sichtbar veraltet und sollte nur noch als historische Setup-Dokumentation gelten.

3. Test-Automation ist besser als im Seed, aber noch nicht production-grade fuer 100+ Apps.
- Vorhanden: Unit Tests in Foundation-/Template-Modulen, Python-Tests fuer den App Generator, Screenshot-Test-Source-Set, Gradle-Guardrail-Task, CI-Workflow. Setup-seitig wurde ein Headless-Emulator-Boot mit Screenshot verifiziert, und die Live-Runtime besitzt ein per Job aufrufbares Emulator-Smoke-Skript.
- Fehlend: Emulator-UI-Smoke-Tests, Default-Screenshot-Baseline-Validierung, Lint-/Static-Analysis-Enforcement, Generated-App-Fixture-Build, Release-Build-Test, Macrobenchmark-/Baseline-Profile-Pfad, Dependency-/Security-Scans.

4. Billing-/Premium-Architektur ist korrekt ausgerichtet, aber noch zu flach bewiesen.
- Ziel: eine Free-to-install App, keine Free/Pro-Package-Splits, Provider-APIs hinter Interfaces, Domain-Level-Entitlement-Enforcement, Product IDs aus Konfiguration.
- Stand: Dokumentation, ADR, `platform:billing-api` und `platform:entitlement` existieren mit Fake-Entitlement-Manager.
- Risiko: Es gibt noch keinen exemplarischen premium-geschuetzten Domain-Use-Case, der Enforcement in generierten Apps beweist.

5. Der App Generator ist nuetzlich, aber noch keine vollstaendige Factory.
- Vorhanden: Kopiert modulare Template-App, schreibt Package Names um, verschiebt Kotlin-Pfade, erzeugt TODOs und Include-Zeilen.
- Fehlend: sicherer Settings-Registrierungsmodus, App-Repo-Skeleton mit `.appfactory`-Metadaten, CI-Workflow-Erzeugung, Brand-Pack-Erzeugung, Privacy-/Release-Checklisten, Generated-App-Fixture-Verifikation.

6. Das Design System ist fuer eine 100+ App-Flotte noch zu schmal.
- Vorhanden: Theme, Tokens, Scaffold, Buttons, Cards, State Views, Settings Row.
- Fehlend: breiteres Token-Modell, Typography-/Spacing-/Shape-Skalen, Dark-Mode-Absicherung, Preview-Katalog, Component-Screenshot-Baselines, Brand-Pack-Override-Strategie.

7. Einige Dokumente sind der ausfuehrbaren Infrastruktur voraus.
- Das ist in fruehen Milestones akzeptabel, muss aber explizit als Seed-/Partial-Production-Readiness gelabelt bleiben.
- Die bisherige Milestone-Kadenz hat Qualitaet aufgebaut, aber einige Plattformversprechen zuerst dokumentarisch geschlossen, bevor gleichwertige Automation existierte.

## Zielerreichung

| Ziel aus Initialdokumenten | Status | Evidenz |
|---|---:|---|
| Kotlin/Compose/Material-3-Baseline | Erreicht | Gradle-Module und Template-App bauen |
| Fokussierte Foundation-Module, kein Giant Core | Weitgehend erreicht | Foundation-Module sind nach Verantwortung getrennt |
| Modulares Generated-App-Template | Weitgehend erreicht | `apps/template-app/**` mit app/domain/data/feature/navigation/config |
| Billing-/Premium-Regeln | Weitgehend erreicht | ADR, Docs, Plattform-Abstraktionen |
| Versionierte interne Artefakte | Nicht erreicht | Kein Maven-Publishing-Pfad vorhanden |
| App Generator als skalierbare Factory | Teilweise | Generator existiert, Repo-/CI-/Brand-Erzeugung fehlt |
| Fleet Registry und Update-PR-Betrieb | Teilweise/versioniert | `/srv/appfactory/app-incubator` hat Publish/Sync/Fleet-Code; initialer Source-Seed liegt in `git@github.com:rglas/appfactory.git`, Deploy-/Drift-Gates fehlen noch |
| Managed-Sync-Grenze | Teilweise | Dokumentiert und guardrailed, Repo-lokale Manifest-Erzeugung fuer Published Repos fehlt |
| CI-Automation | Teilweise, verbessert | GitHub Actions Workflow existiert; Emulator/Lint/Perf/Security fehlen |
| Test-Automation | Teilweise | Unit Tests plus Screenshot-Source-Set; keine Default-Screenshot-/Emulator-Gates |
| Performance-Automation | Nicht erreicht | Keine Baseline-Profile-/Macrobenchmark-Module |
| Security-Automation | Teilweise | Regeln/Docs/Guardrails existieren; kein Dependency-/Security-Scan-Gate |

## Kritisches Review der bisherigen Projektschritte

Die bisherige Arbeit hat das Repository von einem Seed zu einem buildbaren Platform-Template entwickelt. Stark waren vor allem Architekturregeln, modulare Template-App, Foundation-Splitting, Generator-Ausbau, Quality-Gates und Release-/Sync-Guardrails.

Der zentrale Schwachpunkt ist nicht mehr, dass Fleet-/Sync-Infrastruktur gar nicht existiert. Sie existiert im NUC-Setup und in der Live-Runtime und wurde jetzt als initialer Source-Seed nach `git@github.com:rglas/appfactory.git` ueberfuehrt. Der verbleibende Schwachpunkt ist die operative Reproduzierbarkeit: Deploy-Prozess, Drift-Checks, CI-Gates und klare Ownership zwischen Template-Repo und Incubator-Repo muessen noch etabliert werden.

Der zweite Schwachpunkt ist die Testtiefe. Die vorhandenen Tests beweisen Kernlogik und Build-Gesundheit. Sie beweisen noch nicht, dass generierte App-Repositories selbststaendig bauen, dass UI-Flows im Emulator funktionieren, dass Screenshots stabil verglichen werden, dass Release-Varianten bauen oder dass Performance-Budgets eingehalten werden.

Der dritte Schwachpunkt ist die operative Skalierung. Ein Template fuer 100+ Apps braucht nicht nur gute Module, sondern wiederholbare Provisionierung, sichere Update-PRs, Flottenstatus, Recovery-Prozesse, Version-Kompatibilitaet und Abbruchkriterien fuer schlechte Platform-Releases.

## In diesem Review umgesetzt

- Root-Gradle-Task `appFactoryVerify` als einheitlicher lokaler und CI-Baseline-Check hinzugefuegt.
- GitHub Actions Workflow `.github/workflows/ci.yml` mit JDK 21, Android SDK 36, Gradle-Verifikation, App-Generator-Tests und Guardrail-Report-Artefakt hinzugefuegt.
- `docs/CI_CD.md`, `docs/quality-gates.md` und `README.md` auf den einheitlichen Verifikationspfad aktualisiert.
- Diese Senior-Architect-Readiness-Review als belastbares Referenzdokument hinzugefuegt.
- `../appfactory-setup` und `/srv/appfactory/app-incubator` in die Bewertung einbezogen. Ergebnis: operative Infrastruktur ist weiter als das Template-Repo allein zeigt. Der aktuelle Stand wurde als initialer Incubator-Source-Seed nach `git@github.com:rglas/appfactory.git` ueberfuehrt; Deploy-/Drift-Gates bleiben offen.

## Empfohlene naechste Milestones

1. Milestone 13: Generated-App-Fixture-Verifikation.
- Eine temporaere App im Test/CI generieren, isoliert registrieren und beweisen, dass sie baut.

2. Milestone 14: Artifact-Publishing-Pfad.
- Lokales Maven Publishing fuer Foundation-/Design-System-/Platform-Module und eine Beispiel-App, die publizierte Koordinaten konsumiert.

3. Milestone 15: Emulator-/UI- und Screenshot-Baselines.
- Compose UI Smoke Tests fuer Onboarding/Home/Settings, Screenshot-Baselines erfassen und Validierung in CI verdrahten.

4. Milestone 16: Release Hardening.
- Release-Build-Verifikation, Lint/Static Analysis, Dependency Scanning und Security-Scan-Reporting einfuehren.

5. Milestone 17: Fleet-System-Reproduzierbarkeit.
- `git@github.com:rglas/appfactory.git` als zwingendes Companion-Repo fuer App-Incubator-/Fleet-Registry-Source betreiben. Naechster Schritt: Deploy-Skripte, Drift-Checks, CI-Erweiterung und versionierte Interface Contracts zwischen Template-Repo und Incubator-Repo.
