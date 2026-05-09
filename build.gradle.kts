import org.gradle.api.tasks.testing.Test

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.compose) apply false
}

val verifyReleaseSyncGuardrails by tasks.registering {
    group = "verification"
    description = "Validates release and template-sync guardrails."
    notCompatibleWithConfigurationCache("Reads repository files through script closures.")

    doLast {
        fun requireContains(path: String, snippet: String) {
            val text = rootDir.resolve(path).readText()
            check(text.contains(snippet)) {
                "Guardrail failed: expected `$path` to contain `$snippet`."
            }
        }

        requireContains(
            "docs/quality-gates.md",
            "Template sync and generated-repo publishing changes must preserve app-specific code under `apps/<slug>/**`.",
        )
        requireContains(
            "docs/quality-gates.md",
            "Published app repos should carry `.appfactory/appfactory.json` and `.appfactory/managed-files.txt`",
        )
        requireContains(
            "docs/CI_CD.md",
            "Preserve app-specific code boundaries during sync (`apps/<slug>/**` excluded from managed updates).",
        )
        requireContains(
            "tools/app-generator/generate-app.py",
            "Verify managed-file manifest before publishing.",
        )
        requireContains(
            "tools/app-generator/generate-app.py",
            "validateDebugScreenshotTest",
        )
        requireContains(
            "build-logic/src/main/kotlin/AndroidApplicationConventionPlugin.kt",
            "compileSdk = 36",
        )
        requireContains(
            "build-logic/src/main/kotlin/AndroidApplicationConventionPlugin.kt",
            "targetSdk = 36",
        )
        requireContains(
            "build-logic/src/main/kotlin/AndroidApplicationConventionPlugin.kt",
            "minSdk = 26",
        )
        requireContains(
            "build-logic/src/main/kotlin/AndroidLibraryConventionPlugin.kt",
            "compileSdk = 36",
        )
        requireContains(
            "build-logic/src/main/kotlin/AndroidLibraryConventionPlugin.kt",
            "minSdk = 26",
        )
    }
}

subprojects {
    tasks.withType<Test>().configureEach {
        dependsOn(rootProject.tasks.named("verifyReleaseSyncGuardrails"))
    }
}
