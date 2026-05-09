# Assumptions

1. This repository is a platform template seed, not a single-product app repo.
2. `sample-app` remains for compatibility while `apps/template-app/**` is the modular baseline for future generated apps.
3. Existing lowercase docs remain canonical even when bootstrap prompt examples use uppercase filenames.
4. Live app-incubator deployment under `/srv/appfactory/app-incubator` is the source of truth for fleet orchestration behavior.
5. App generator should prefer safe, reviewable output over automatic edits to root project settings.
6. Missing foundation modules will be added incrementally based on generated app demand, not as speculative bulk scaffolding.
