# App Generation TODO

1. Add these module includes to `settings.gradle.kts`:

```kotlin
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
```

2. Verify `applicationId`, display name, and app-specific copy.
3. Add privacy links, support links, and release config.
4. Validate `.appfactory/appfactory.json` and `.appfactory/managed-files.txt` seed files.
5. Run `./gradlew test`, `./gradlew :apps:daily-habits:app:assembleDebug`, and `./gradlew :apps:daily-habits:app:validateDebugScreenshotTest` after recording references with `./gradlew :apps:daily-habits:app:updateDebugScreenshotTest`.
6. Verify managed-file manifest before publishing.
