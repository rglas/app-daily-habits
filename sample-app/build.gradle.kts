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
    implementation(project(":design-system:components"))
    implementation(project(":design-system:theme"))
    implementation(project(":foundation:config"))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
}

