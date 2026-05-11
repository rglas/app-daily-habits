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
include(":foundation:security-api")
include(":foundation:network-api")
include(":foundation:common-model")
include(":foundation:core-datastore")
include(":foundation:core-navigation")

include(":design-system:components")
include(":design-system:theme")
include(":design-system:tokens")

include(":platform:billing-api")
include(":platform:entitlement")

include(":apps:template-app:app")
include(":apps:template-app:feature:onboarding")
include(":apps:template-app:feature:home")
include(":apps:template-app:feature:settings")
include(":apps:template-app:domain:model")
include(":apps:template-app:domain:usecase")
include(":apps:template-app:data:repository")
include(":apps:template-app:data:local")
include(":apps:template-app:navigation")
include(":apps:template-app:config")

// app-generator includes start
include(":apps:daily-habits:app")
include(":apps:daily-habits:feature:onboarding")
include(":apps:daily-habits:feature:home")
include(":apps:daily-habits:feature:settings")
include(":apps:daily-habits:domain:model")
include(":apps:daily-habits:domain:usecase")
include(":apps:daily-habits:data:repository")
include(":apps:daily-habits:data:local")
include(":apps:daily-habits:navigation")
include(":apps:daily-habits:config")
// app-generator includes end
