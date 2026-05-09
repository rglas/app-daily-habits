plugins {
    id("appfactory.android.application")
    id("appfactory.android.compose")
}

android {
    namespace = "de.robertglas.apps.template"

    defaultConfig {
        applicationId = "de.robertglas.apps.template"
    }
}

dependencies {
    implementation(project(":foundation:analytics-api"))
    implementation(project(":design-system:components"))
    implementation(project(":design-system:theme"))
    implementation(project(":foundation:config"))
    implementation(project(":foundation:preferences-api"))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.kotlinx.coroutines.core)
    testImplementation(libs.kotlinx.coroutines.test)
}
