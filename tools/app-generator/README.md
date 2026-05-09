# App Generator Skeleton

This is the repository-local skeleton for creating future generated app folders.

Current scope:

- validate app slugs
- create `apps/<slug>/`
- write a starter `README.md`
- write a `TODO.md` with manual follow-up work

It does not yet copy or rename the template app modules. That belongs in the next generator milestone after the template app module layout is finalized.
It does not yet copy or rename the template app modules. The module layout is now finalized, so this is the next generator milestone.

Usage:

```bash
./tools/app-generator/generate-app.sh my-new-app com.roxxor.apps.mynewapp
```
