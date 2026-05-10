plugins {
    id("appfactory.android.library")
}

android {
    namespace = "de.robertglas.appfactory.foundation.datastore"
}

dependencies {
    implementation(libs.kotlinx.coroutines.core)
    testImplementation(libs.kotlinx.coroutines.test)
}
