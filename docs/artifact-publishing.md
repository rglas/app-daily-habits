# Local Artifact Publishing

This platform template can publish versioned foundation/design-system/platform artifacts into a local Maven repository.

## Scope

Published module families:

- `:foundation:*`
- `:design-system:*`
- `:platform:*`

Artifacts are published with coordinates:

```text
groupId    = de.robertglas.appfactory.platform
artifactId = <module-path-with-colons-replaced-by-dashes>
version    = appFactoryPlatformVersion (default: 0.1.0-local-SNAPSHOT)
```

Examples:

```text
de.robertglas.appfactory.platform:foundation-config:0.1.0-local-SNAPSHOT
de.robertglas.appfactory.platform:design-system-components:0.1.0-local-SNAPSHOT
de.robertglas.appfactory.platform:platform-entitlement:0.1.0-local-SNAPSHOT
```

## Publish Command

From repository root:

```bash
./gradlew publishPlatformArtifactsToLocalMaven
```

Output repository:

```text
build/local-maven-repo
```

Optional explicit version:

```bash
./gradlew publishPlatformArtifactsToLocalMaven -PappFactoryPlatformVersion=0.2.0-local.1
```

## Consuming in Generated App Repos

In the generated app `settings.gradle.kts`:

```kotlin
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven { url = uri("../android-appfactory-template/build/local-maven-repo") }
    }
}
```

In app/module `build.gradle.kts`:

```kotlin
dependencies {
    implementation("de.robertglas.appfactory.platform:foundation-config:0.1.0-local-SNAPSHOT")
}
```

## Notes

- This milestone intentionally does not require an external registry.
- Publish/consume version must match across all shared modules used by the generated app.
