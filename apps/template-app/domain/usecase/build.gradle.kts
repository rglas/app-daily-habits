plugins {
    id("appfactory.android.library")
}

android {
    namespace = "de.robertglas.apps.template.domain.usecase"
}

dependencies {
    implementation(project(":apps:template-app:data:repository"))
    implementation(project(":apps:template-app:domain:model"))
    implementation(project(":platform:billing-api"))
    implementation(project(":platform:entitlement"))
    implementation(libs.kotlinx.coroutines.core)
    testImplementation(project(":apps:template-app:data:local"))
    testImplementation(project(":foundation:preferences-api"))
    testImplementation(libs.kotlinx.coroutines.test)
}
