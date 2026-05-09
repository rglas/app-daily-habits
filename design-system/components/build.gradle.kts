plugins {
    id("appfactory.android.library")
    id("appfactory.android.compose")
}

android {
    namespace = "de.robertglas.appfactory.designsystem.components"
}

dependencies {
    implementation(project(":design-system:theme"))
}

