plugins {
    id("appfactory.android.library")
}

android {
    namespace = "de.robertglas.appfactory.platform.entitlement"
}

dependencies {
    implementation(libs.kotlinx.coroutines.core)
    testImplementation(libs.kotlinx.coroutines.test)
}

