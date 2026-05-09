plugins {
    id("appfactory.android.library")
}

android {
    namespace = "de.robertglas.apps.template.data.repository"
}

dependencies {
    implementation(project(":apps:template-app:domain:model"))
    implementation(libs.kotlinx.coroutines.core)
}
