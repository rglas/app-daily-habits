pluginManagement {
    includeBuild("build-logic")
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "android-appfactory-template"

include(":sample-app")

include(":foundation:config")
include(":foundation:analytics-api")
include(":foundation:logging-api")
include(":foundation:preferences-api")
include(":foundation:result")
include(":foundation:testing")

include(":design-system:components")
include(":design-system:theme")
include(":design-system:tokens")

include(":platform:billing-api")
include(":platform:entitlement")
