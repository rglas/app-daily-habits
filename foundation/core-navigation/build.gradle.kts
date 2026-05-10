plugins {
    id("appfactory.android.library")
}

android {
    namespace = "de.robertglas.appfactory.foundation.navigation"
}

dependencies {
    implementation(libs.kotlinx.coroutines.core)
}
