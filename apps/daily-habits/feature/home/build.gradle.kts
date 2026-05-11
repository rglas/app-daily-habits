plugins {
    id("appfactory.android.library")
    id("appfactory.android.compose")
    alias(libs.plugins.hilt.android)
    alias(libs.plugins.ksp)
}

android {
    namespace = "de.robertglas.apps.dailyhabits.feature.home"
}

dependencies {
    implementation(project(":apps:daily-habits:domain:model"))
    implementation(project(":apps:daily-habits:domain:usecase"))
    implementation(project(":design-system:components"))
    implementation(libs.hilt.android)
    ksp(libs.hilt.android.compiler)
    implementation(libs.hilt.navigation.compose)
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.androidx.compose.material.icons.core)
    implementation(libs.kotlinx.coroutines.core)
}
