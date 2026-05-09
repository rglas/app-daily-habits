plugins {
    id("appfactory.android.library")
}

android {
    namespace = "de.robertglas.apps.template.data.local"
}

dependencies {
    implementation(project(":apps:template-app:data:repository"))
    implementation(project(":apps:template-app:domain:model"))
    implementation(project(":foundation:preferences-api"))
    implementation(libs.kotlinx.coroutines.core)
    testImplementation(libs.kotlinx.coroutines.test)
}
