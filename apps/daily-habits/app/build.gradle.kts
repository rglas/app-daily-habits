plugins {
    id("appfactory.android.application")
    id("appfactory.android.compose")
    alias(libs.plugins.android.compose.screenshot)
    alias(libs.plugins.hilt.android)
    alias(libs.plugins.ksp)
}

android {
    namespace = "de.robertglas.apps.dailyhabits.app"
    experimentalProperties["android.experimental.enableScreenshotTest"] = true

    defaultConfig {
        applicationId = "de.robertglas.apps.dailyhabits"
    }
}

dependencies {
    implementation(project(":apps:daily-habits:data:local"))
    implementation(project(":apps:daily-habits:data:repository"))
    implementation(project(":apps:daily-habits:domain:model"))
    implementation(project(":apps:daily-habits:domain:usecase"))
    implementation(project(":apps:daily-habits:feature:home"))
    implementation(project(":apps:daily-habits:feature:onboarding"))
    implementation(project(":apps:daily-habits:feature:settings"))
    implementation(project(":apps:daily-habits:navigation"))
    implementation(project(":design-system:theme"))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.hilt.android)
    ksp(libs.hilt.android.compiler)
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.espresso.core)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    screenshotTestImplementation(libs.screenshot.validation.api)
    screenshotTestImplementation(libs.androidx.compose.ui.tooling)
    testImplementation(libs.kotlinx.coroutines.test)
}
