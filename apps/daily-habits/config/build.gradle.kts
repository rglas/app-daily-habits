plugins {
    id("appfactory.android.library")
}

android {
    namespace = "de.robertglas.apps.dailyhabits.config"
}

dependencies {
    implementation(project(":foundation:config"))
    testImplementation(project(":foundation:config"))
}
