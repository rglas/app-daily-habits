plugins {
    id("appfactory.android.library")
    id("appfactory.android.compose")
    alias(libs.plugins.hilt.android)
    alias(libs.plugins.ksp)
}

android {
    namespace = "de.robertglas.apps.dailyhabits.navigation"
}

dependencies {
    implementation(project(":apps:daily-habits:feature:home"))
    implementation(project(":apps:daily-habits:feature:onboarding"))
    implementation(project(":apps:daily-habits:feature:settings"))
    implementation(libs.hilt.android)
    ksp(libs.hilt.android.compiler)
    implementation(libs.hilt.navigation.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.kotlinx.coroutines.core)
}
