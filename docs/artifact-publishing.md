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

## Promotion and Provenance

After publishing to the local Maven repository, generate a provenance manifest that records:

- `templateCommit`
- `platformVersion`
- `sourceRepo`
- `publishedAt`
- SHA256 for every published file
- Maven module coordinates

The JSON manifest uses camelCase field names to match the platform contract.

Run from repository root:

```bash
python3 tools/artifacts/promote_local_maven.py \
  --repo-root . \
  --template-commit <template-commit> \
  --source-repo https://github.com/rglas/android-appfactory-template
```

Default output:

```text
build/reports/artifacts/promotion-provenance.json
```

The manifest is intended to travel with promoted artifacts so downstream repos can verify what was published and from which template revision.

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
- Provenance generation is local and file-based for now; signed external promotion is a later milestone.
