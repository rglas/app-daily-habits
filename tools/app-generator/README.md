# App Generator Skeleton

This is the repository-local generator for creating future app folders from the modular template app.

Current scope:

- validate app slugs and package names
- copy `apps/template-app/**` into `apps/<slug>/**`
- rewrite package references and template app defaults
- relocate Kotlin package directories to the new package path
- write `README.md` and `TODO.md` in the generated app folder
- print required `settings.gradle.kts` include lines

It does not auto-edit `settings.gradle.kts`; include lines are produced for manual review.

Usage:

```bash
./tools/app-generator/generate-app.sh my-new-app com.roxxor.apps.mynewapp
```
