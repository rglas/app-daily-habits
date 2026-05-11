plugins {
    id("appfactory.android.library")
}

android {
    namespace = "de.robertglas.apps.dailyhabits.domain.usecase"
}

dependencies {
    implementation(project(":apps:daily-habits:data:repository"))
    implementation(project(":apps:daily-habits:domain:model"))
    implementation(libs.javax.inject)
    implementation(libs.kotlinx.coroutines.core)
    testImplementation(libs.kotlinx.coroutines.test)
}
