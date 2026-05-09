plugins {
    id("appfactory.android.library")
    id("appfactory.android.compose")
}

android {
    namespace = "de.robertglas.apps.template.feature.onboarding"
}

dependencies {
    implementation(project(":design-system:components"))
}
