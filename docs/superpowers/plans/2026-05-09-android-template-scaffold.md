# Android Template Scaffold Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build the first runnable Android app template scaffold for generated apps.

**Architecture:** Add a Gradle Kotlin DSL Android project with included build-logic convention plugins, focused foundation modules, design-system modules, billing/entitlement placeholders, and a Compose sample app. The scaffold is intentionally small but establishes module boundaries future generated apps can reuse.

**Tech Stack:** Kotlin, Android Gradle Plugin, Gradle wrapper, Jetpack Compose, Material 3, Kotlin coroutines, JUnit.

---

### Task 1: Build Scaffold

**Files:**
- Create: `settings.gradle.kts`
- Create: `build.gradle.kts`
- Create: `gradle/libs.versions.toml`
- Create: `gradle/wrapper/gradle-wrapper.properties`
- Create: `gradlew`
- Create: `build-logic/settings.gradle.kts`
- Create: `build-logic/build.gradle.kts`
- Create: `build-logic/src/main/kotlin/AndroidApplicationConventionPlugin.kt`
- Create: `build-logic/src/main/kotlin/AndroidLibraryConventionPlugin.kt`
- Create: `build-logic/src/main/kotlin/AndroidComposeConventionPlugin.kt`

- [x] **Step 1: Add root project and wrapper files**

Create a Gradle Kotlin DSL project that includes `sample-app`, foundation modules, design-system modules, and platform billing modules.

- [x] **Step 2: Add convention plugins**

Create app, library, and Compose convention plugins that centralize namespace, SDK, Kotlin JVM target, unit test, and Compose settings.

### Task 2: Foundation and Entitlement Modules

**Files:**
- Create: `foundation/result/src/main/kotlin/de/robertglas/appfactory/foundation/result/AppResult.kt`
- Create: `foundation/result/src/test/kotlin/de/robertglas/appfactory/foundation/result/AppResultTest.kt`
- Create: `foundation/config/src/main/kotlin/de/robertglas/appfactory/foundation/config/AppConfig.kt`
- Create: `foundation/logging-api/src/main/kotlin/de/robertglas/appfactory/foundation/logging/AppLogger.kt`
- Create: `foundation/testing/src/main/kotlin/de/robertglas/appfactory/foundation/testing/TestClock.kt`
- Create: `platform/billing-api/src/main/kotlin/de/robertglas/appfactory/platform/billing/BillingModels.kt`
- Create: `platform/entitlement/src/main/kotlin/de/robertglas/appfactory/platform/entitlement/EntitlementModels.kt`
- Create: `platform/entitlement/src/test/kotlin/de/robertglas/appfactory/platform/entitlement/FakeEntitlementManagerTest.kt`

- [x] **Step 1: Write behavior tests**

Add tests for `AppResult` mapping and fake entitlement locked/unlocked behavior.

- [x] **Step 2: Add minimal implementation**

Add only the interfaces and fake/no-op models needed to pass the tests.

### Task 3: Design System and Sample App

**Files:**
- Create: `design-system/tokens/src/main/kotlin/de/robertglas/appfactory/designsystem/tokens/AppColorTokens.kt`
- Create: `design-system/theme/src/main/kotlin/de/robertglas/appfactory/designsystem/theme/AppFactoryTheme.kt`
- Create: `design-system/components/src/main/kotlin/de/robertglas/appfactory/designsystem/components/AppScaffold.kt`
- Create: `sample-app/src/main/AndroidManifest.xml`
- Create: `sample-app/src/main/kotlin/de/robertglas/apps/template/MainActivity.kt`
- Create: `sample-app/src/main/kotlin/de/robertglas/apps/template/TemplateApp.kt`
- Create: `sample-app/src/main/res/values/strings.xml`
- Create: `sample-app/src/test/kotlin/de/robertglas/apps/template/TemplateAppConfigTest.kt`

- [x] **Step 1: Add minimal design system**

Provide tokens, theme, and a reusable scaffold component without billing logic.

- [x] **Step 2: Add sample app**

Create a simple Compose app that uses the design system and app configuration.

### Task 4: Verification

- [x] **Step 1: Run focused tests**

Run `./gradlew :foundation:result:testDebugUnitTest :platform:entitlement:testDebugUnitTest :sample-app:testDebugUnitTest`.

- [x] **Step 2: Run full build**

Run `./gradlew build`.

