plugins {
    id("appfactory.android.library")
}

android {
    namespace = "de.robertglas.appfactory.foundation.security"
}

dependencies {
    testImplementation(libs.kotlinx.coroutines.test)
}
