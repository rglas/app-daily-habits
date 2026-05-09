plugins {
    id("appfactory.android.library")
    id("appfactory.android.compose")
}

android {
    namespace = "de.robertglas.apps.template.feature.home"
}

dependencies {
    implementation(project(":apps:template-app:domain:model"))
    implementation(project(":design-system:components"))
}
