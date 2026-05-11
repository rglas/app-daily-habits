plugins {
    id("appfactory.android.library")
}

android {
    namespace = "de.robertglas.apps.dailyhabits.data.repository"
}

dependencies {
    implementation(project(":apps:daily-habits:domain:model"))
    implementation(libs.kotlinx.coroutines.core)
}
