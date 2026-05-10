import java.util.Properties
import org.gradle.api.DefaultTask
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import org.gradle.api.tasks.testing.Test
import org.gradle.api.file.RegularFileProperty

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.compose) apply false
}

abstract class VerifyReleaseSyncGuardrailsTask : DefaultTask() {
    @get:InputFile
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val qualityGatesFile: RegularFileProperty

    @get:InputFile
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val ciCdFile: RegularFileProperty

    @get:InputFile
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val appGeneratorFile: RegularFileProperty

    @get:InputFile
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val libsVersionsFile: RegularFileProperty

    @get:InputFile
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val androidApplicationConventionFile: RegularFileProperty

    @get:InputFile
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val androidLibraryConventionFile: RegularFileProperty

    @get:InputFile
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val versionPolicyFile: RegularFileProperty

    @TaskAction
    fun verify() {
        val policy = Properties().apply {
            versionPolicyFile.asFile.get().inputStream().use(::load)
        }

        requireContains(
            qualityGatesFile.asFile.get(),
            "Template sync and generated-repo publishing changes must preserve app-specific code under `apps/<slug>/**`.",
        )
        requireContains(
            qualityGatesFile.asFile.get(),
            "Published app repos should carry `.appfactory/appfactory.json` and `.appfactory/managed-files.txt`",
        )
        requireContains(
            ciCdFile.asFile.get(),
            "Preserve app-specific code boundaries during sync (`apps/<slug>/**` excluded from managed updates).",
        )
        requireContains(
            appGeneratorFile.asFile.get(),
            "Verify managed-file manifest before publishing.",
        )
        requireContains(
            appGeneratorFile.asFile.get(),
            "validateDebugScreenshotTest",
        )

        val versionsToml = libsVersionsFile.asFile.get().readText()
        val agpVersion = extractRegex(versionsToml, Regex("""(?m)^agp = "([^"]+)""""))
        val kotlinVersion = extractRegex(versionsToml, Regex("""(?m)^kotlin = "([^"]+)""""))

        val minAgp = policy.getRequired("agp.min")
        val minKotlin = policy.getRequired("kotlin.min")
        check(atLeastVersion(agpVersion, minAgp)) {
            "Guardrail failed: AGP version $agpVersion is below required floor $minAgp."
        }
        check(atLeastVersion(kotlinVersion, minKotlin)) {
            "Guardrail failed: Kotlin version $kotlinVersion is below required floor $minKotlin."
        }

        val appConvention = androidApplicationConventionFile.asFile.get().readText()
        val libConvention = androidLibraryConventionFile.asFile.get().readText()

        val compileSdk = extractRegex(appConvention, Regex("""compileSdk = (\d+)""")).toInt()
        val targetSdk = extractRegex(appConvention, Regex("""targetSdk = (\d+)""")).toInt()
        val minSdkApp = extractRegex(appConvention, Regex("""minSdk = (\d+)""")).toInt()
        val minSdkLib = extractRegex(libConvention, Regex("""minSdk = (\d+)""")).toInt()

        val expectedCompileSdk = policy.getRequired("compileSdk.expected").toInt()
        val expectedTargetSdk = policy.getRequired("targetSdk.expected").toInt()
        val expectedMinSdk = policy.getRequired("minSdk.expected").toInt()

        check(compileSdk == expectedCompileSdk) {
            "Guardrail failed: compileSdk $compileSdk must equal $expectedCompileSdk."
        }
        check(targetSdk == expectedTargetSdk) {
            "Guardrail failed: targetSdk $targetSdk must equal $expectedTargetSdk."
        }
        check(minSdkApp == expectedMinSdk) {
            "Guardrail failed: app minSdk $minSdkApp must equal $expectedMinSdk."
        }
        check(minSdkLib == expectedMinSdk) {
            "Guardrail failed: library minSdk $minSdkLib must equal $expectedMinSdk."
        }
    }

    private fun requireContains(file: java.io.File, snippet: String) {
        val text = file.readText()
        check(text.contains(snippet)) {
            "Guardrail failed: expected `${file.path}` to contain `$snippet`."
        }
    }

    private fun extractRegex(text: String, regex: Regex): String {
        return regex.find(text)?.groupValues?.get(1)
            ?: throw IllegalStateException("Guardrail failed: missing pattern `${regex.pattern}`.")
    }

    private fun atLeastVersion(actual: String, minimum: String): Boolean {
        val actualParts = normalizeVersion(actual)
        val minParts = normalizeVersion(minimum)
        val max = maxOf(actualParts.size, minParts.size)
        for (i in 0 until max) {
            val left = actualParts.getOrElse(i) { 0 }
            val right = minParts.getOrElse(i) { 0 }
            if (left != right) {
                return left > right
            }
        }
        return true
    }

    private fun normalizeVersion(version: String): List<Int> {
        val core = version.substringBefore('-')
        return core
            .split('.')
            .map { token ->
                token.takeWhile(Char::isDigit).ifEmpty { "0" }.toInt()
            }
    }

    private fun Properties.getRequired(key: String): String {
        return getProperty(key) ?: throw IllegalStateException(
            "Guardrail failed: missing required version policy key `$key`.",
        )
    }
}

val verifyReleaseSyncGuardrails by tasks.registering(VerifyReleaseSyncGuardrailsTask::class) {
    group = "verification"
    description = "Validates release and template-sync guardrails."

    qualityGatesFile.set(layout.projectDirectory.file("docs/quality-gates.md"))
    ciCdFile.set(layout.projectDirectory.file("docs/CI_CD.md"))
    appGeneratorFile.set(layout.projectDirectory.file("tools/app-generator/generate-app.py"))
    libsVersionsFile.set(layout.projectDirectory.file("gradle/libs.versions.toml"))
    androidApplicationConventionFile.set(
        layout.projectDirectory.file("build-logic/src/main/kotlin/AndroidApplicationConventionPlugin.kt"),
    )
    androidLibraryConventionFile.set(
        layout.projectDirectory.file("build-logic/src/main/kotlin/AndroidLibraryConventionPlugin.kt"),
    )
    versionPolicyFile.set(layout.projectDirectory.file("docs/platform-version-floor.properties"))
}

subprojects {
    tasks.withType<Test>().configureEach {
        dependsOn(rootProject.tasks.named("verifyReleaseSyncGuardrails"))
    }
}
