import java.util.Properties
import org.gradle.api.DefaultTask
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import org.gradle.api.tasks.testing.Test
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.publish.PublishingExtension
import org.gradle.api.publish.maven.MavenPublication

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.compose) apply false
}

val appFactoryPlatformVersion = providers
    .gradleProperty("appFactoryPlatformVersion")
    .orElse("0.1.0-local-SNAPSHOT")
val appFactoryPlatformGroup = "de.robertglas.appfactory.platform"

fun isPublishablePlatformModule(path: String): Boolean {
    return path.startsWith(":foundation:") || path.startsWith(":design-system:") || path.startsWith(":platform:")
}

fun artifactIdForPath(path: String): String = path.removePrefix(":").replace(":", "-")

subprojects {
    if (!isPublishablePlatformModule(path)) return@subprojects

    plugins.withId("com.android.library") {
        pluginManager.apply("maven-publish")

        extensions.configure<PublishingExtension> {
            repositories {
                maven {
                    name = "appFactoryLocal"
                    url = uri(rootProject.layout.buildDirectory.dir("local-maven-repo"))
                }
            }
        }

        afterEvaluate {
            extensions.configure<PublishingExtension> {
                publications {
                    register("release", MavenPublication::class.java) {
                        groupId = appFactoryPlatformGroup
                        artifactId = artifactIdForPath(path)
                        version = appFactoryPlatformVersion.get()
                        from(components["release"])
                    }
                }
            }
        }
    }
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
    abstract val artifactPublishingFile: RegularFileProperty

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

    @get:OutputFile
    abstract val reportFile: RegularFileProperty

    @TaskAction
    fun verify() {
        val passedChecks = mutableListOf<String>()

        val policy = Properties().apply {
            versionPolicyFile.asFile.get().inputStream().use(::load)
        }

        requireContains(
            qualityGatesFile.asFile.get(),
            "Template sync and generated-repo publishing changes must preserve app-specific code under `apps/<slug>/**`.",
            passedChecks,
            "sync_boundary_quality_gate",
        )
        requireContains(
            qualityGatesFile.asFile.get(),
            "Published app repos should carry `.appfactory/appfactory.json` and `.appfactory/managed-files.txt`",
            passedChecks,
            "managed_manifest_quality_gate",
        )
        requireContains(
            qualityGatesFile.asFile.get(),
            "Debug-only build success is insufficient for release readiness.",
            passedChecks,
            "release_readiness_quality_gate",
        )
        requireContains(
            ciCdFile.asFile.get(),
            "Preserve app-specific code boundaries during sync (`apps/<slug>/**` excluded from managed updates).",
            passedChecks,
            "sync_boundary_ci_cd",
        )
        requireContains(
            artifactPublishingFile.asFile.get(),
            "promotion-provenance.json",
            passedChecks,
            "artifact_promotion_provenance_doc",
        )
        requireContains(
            artifactPublishingFile.asFile.get(),
            "tools/artifacts/promote_local_maven.py",
            passedChecks,
            "artifact_promotion_script_doc",
        )
        requireContains(
            appGeneratorFile.asFile.get(),
            "Verify managed-file manifest before publishing.",
            passedChecks,
            "managed_manifest_generator_todo",
        )
        requireContains(
            appGeneratorFile.asFile.get(),
            "validateDebugScreenshotTest",
            passedChecks,
            "screenshot_validation_generator_todo",
        )

        val versionsToml = libsVersionsFile.asFile.get().readText()
        val agpVersion = extractRegex(versionsToml, Regex("""(?m)^agp = "([^"]+)""""))
        val kotlinVersion = extractRegex(versionsToml, Regex("""(?m)^kotlin = "([^"]+)""""))

        val minAgp = policy.getRequired("agp.min")
        val minKotlin = policy.getRequired("kotlin.min")
        requireCondition(
            atLeastVersion(agpVersion, minAgp),
            "Guardrail failed: AGP version $agpVersion is below required floor $minAgp.",
            passedChecks,
            "agp_min_floor",
        )
        requireCondition(
            atLeastVersion(kotlinVersion, minKotlin),
            "Guardrail failed: Kotlin version $kotlinVersion is below required floor $minKotlin.",
            passedChecks,
            "kotlin_min_floor",
        )

        val appConvention = androidApplicationConventionFile.asFile.get().readText()
        val libConvention = androidLibraryConventionFile.asFile.get().readText()

        val compileSdk = extractRegex(appConvention, Regex("""compileSdk = (\d+)""")).toInt()
        val targetSdk = extractRegex(appConvention, Regex("""targetSdk = (\d+)""")).toInt()
        val minSdkApp = extractRegex(appConvention, Regex("""minSdk = (\d+)""")).toInt()
        val minSdkLib = extractRegex(libConvention, Regex("""minSdk = (\d+)""")).toInt()

        val expectedCompileSdk = policy.getRequired("compileSdk.expected").toInt()
        val expectedTargetSdk = policy.getRequired("targetSdk.expected").toInt()
        val expectedMinSdk = policy.getRequired("minSdk.expected").toInt()

        requireCondition(
            compileSdk == expectedCompileSdk,
            "Guardrail failed: compileSdk $compileSdk must equal $expectedCompileSdk.",
            passedChecks,
            "compile_sdk_expected",
        )
        requireCondition(
            targetSdk == expectedTargetSdk,
            "Guardrail failed: targetSdk $targetSdk must equal $expectedTargetSdk.",
            passedChecks,
            "target_sdk_expected",
        )
        requireCondition(
            minSdkApp == expectedMinSdk,
            "Guardrail failed: app minSdk $minSdkApp must equal $expectedMinSdk.",
            passedChecks,
            "app_min_sdk_expected",
        )
        requireCondition(
            minSdkLib == expectedMinSdk,
            "Guardrail failed: library minSdk $minSdkLib must equal $expectedMinSdk.",
            passedChecks,
            "library_min_sdk_expected",
        )

        writeReport(
            passedChecks = passedChecks,
            versions = mapOf(
                "agp" to agpVersion,
                "kotlin" to kotlinVersion,
                "compileSdk" to compileSdk.toString(),
                "targetSdk" to targetSdk.toString(),
                "minSdkApp" to minSdkApp.toString(),
                "minSdkLib" to minSdkLib.toString(),
            ),
            versionFloors = mapOf(
                "agp.min" to minAgp,
                "kotlin.min" to minKotlin,
                "compileSdk.expected" to expectedCompileSdk.toString(),
                "targetSdk.expected" to expectedTargetSdk.toString(),
                "minSdk.expected" to expectedMinSdk.toString(),
            ),
        )
    }

    private fun requireContains(
        file: java.io.File,
        snippet: String,
        passedChecks: MutableList<String>,
        checkId: String,
    ) {
        val text = file.readText()
        check(text.contains(snippet)) {
            "Guardrail failed: expected `${file.path}` to contain `$snippet`."
        }
        passedChecks += checkId
    }

    private fun requireCondition(
        condition: Boolean,
        failureMessage: String,
        passedChecks: MutableList<String>,
        checkId: String,
    ) {
        check(condition) { failureMessage }
        passedChecks += checkId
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

    private fun writeReport(
        passedChecks: List<String>,
        versions: Map<String, String>,
        versionFloors: Map<String, String>,
    ) {
        val output = reportFile.asFile.get()
        output.parentFile.mkdirs()

        val checksJson = passedChecks.joinToString(",\n    ") { "\"${escapeJson(it)}\"" }
        val versionsJson = versions.entries.joinToString(",\n    ") { entry ->
            "\"${escapeJson(entry.key)}\": \"${escapeJson(entry.value)}\""
        }
        val floorsJson = versionFloors.entries.joinToString(",\n    ") { entry ->
            "\"${escapeJson(entry.key)}\": \"${escapeJson(entry.value)}\""
        }

        output.writeText(
            """
            {
              "status": "passed",
              "check_count": ${passedChecks.size},
              "checks": [
                $checksJson
              ],
              "versions": {
                $versionsJson
              },
              "policy": {
                $floorsJson
              }
            }
            """.trimIndent() + "\n",
        )

        logger.lifecycle("Release/sync guardrail report written to ${output.path}")
    }

    private fun escapeJson(value: String): String {
        return value
            .replace("\\", "\\\\")
            .replace("\"", "\\\"")
    }
}

val verifyReleaseSyncGuardrails by tasks.registering(VerifyReleaseSyncGuardrailsTask::class) {
    group = "verification"
    description = "Validates release and template-sync guardrails."

    qualityGatesFile.set(layout.projectDirectory.file("docs/quality-gates.md"))
    ciCdFile.set(layout.projectDirectory.file("docs/CI_CD.md"))
    artifactPublishingFile.set(layout.projectDirectory.file("docs/artifact-publishing.md"))
    appGeneratorFile.set(layout.projectDirectory.file("tools/app-generator/generate-app.py"))
    libsVersionsFile.set(layout.projectDirectory.file("gradle/libs.versions.toml"))
    androidApplicationConventionFile.set(
        layout.projectDirectory.file("build-logic/src/main/kotlin/AndroidApplicationConventionPlugin.kt"),
    )
    androidLibraryConventionFile.set(
        layout.projectDirectory.file("build-logic/src/main/kotlin/AndroidLibraryConventionPlugin.kt"),
    )
    versionPolicyFile.set(layout.projectDirectory.file("docs/platform-version-floor.properties"))
    reportFile.set(layout.buildDirectory.file("reports/guardrails/release-sync-guardrails.json"))
}

tasks.register("appFactoryVerify") {
    group = "verification"
    description = "Runs the baseline App Factory verification suite for local and CI checks."
    dependsOn(
        "projects",
        ":apps:template-app:app:assembleDebug",
        ":apps:template-app:app:assembleRelease",
        ":apps:template-app:app:validateDebugScreenshotTest",
        "verifyReleaseSyncGuardrails",
    )
}

tasks.register("publishPlatformArtifactsToLocalMaven") {
    group = "publishing"
    description = "Publishes foundation/design-system/platform release artifacts into build/local-maven-repo."
    subprojects
        .filter { isPublishablePlatformModule(it.path) }
        .forEach { module ->
            dependsOn("${module.path}:publishReleasePublicationToAppFactoryLocalRepository")
        }
}

subprojects {
    tasks.withType<Test>().configureEach {
        dependsOn(rootProject.tasks.named("verifyReleaseSyncGuardrails"))
    }
    rootProject.tasks.named("appFactoryVerify") {
        dependsOn(tasks.matching { it.name == "test" })
    }
}
