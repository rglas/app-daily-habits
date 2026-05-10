plugins {
    id("appfactory.android.application")
    id("appfactory.android.compose")
    alias(libs.plugins.android.compose.screenshot)
}

android {
    namespace = "de.robertglas.apps.template.app"
    experimentalProperties["android.experimental.enableScreenshotTest"] = true

    defaultConfig {
        applicationId = "de.robertglas.apps.template"
    }
}

dependencies {
    implementation(project(":apps:template-app:config"))
    implementation(project(":apps:template-app:data:local"))
    implementation(project(":apps:template-app:data:repository"))
    implementation(project(":apps:template-app:domain:model"))
    implementation(project(":apps:template-app:domain:usecase"))
    implementation(project(":apps:template-app:feature:home"))
    implementation(project(":apps:template-app:feature:onboarding"))
    implementation(project(":apps:template-app:feature:settings"))
    implementation(project(":apps:template-app:navigation"))
    implementation(project(":foundation:analytics-api"))
    implementation(project(":foundation:config"))
    implementation(project(":foundation:preferences-api"))
    implementation(project(":design-system:components"))
    implementation(project(":design-system:theme"))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.kotlinx.coroutines.core)
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.espresso.core)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    screenshotTestImplementation(libs.screenshot.validation.api)
    screenshotTestImplementation(libs.androidx.compose.ui.tooling)
    testImplementation(libs.kotlinx.coroutines.test)
}
