plugins {
    id("appfactory.android.library")
}

android {
    namespace = "de.robertglas.appfactory.designsystem.tokens"
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
}
