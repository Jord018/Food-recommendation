# CLAUDE.md

Food Recommendation Assistant: Android native, Kotlin, Compose, Room 2.x, DataStore, single `:app` module.
Package `com.foodrec.assistant`. No Hilt: dependencies are wired by hand in `app/AppContainer`.

## Architecture rules

- `domain/` is pure Kotlin: no `android.*`, `androidx.*` (Room, Compose, DataStore) imports.
  Enforced by `ArchitectureRulesTest`.
- `core/` (dispatchers, shared types) has no Android imports either.
- `data/` implements `domain/repository` interfaces; entities never leak past mappers.
- `feature/<name>/` holds Screen + ViewModel + UiState. ViewModels expose explicit UI states.
- `platform/` wraps clipboard and share intents.
- All versions live in `gradle/libs.versions.toml`.

## Scope

One reviewed change per roadmap task, in plan order. Do not add schema, business rules or
features ahead of their task. Settle the plan's open conflicts (C1–C4) and ambiguities (A1–A6)
before the task that needs them.

## Quality

- Run `./gradlew assembleDebug lint testDebugUnitTest jacocoTestReport jacocoLayerCoverageVerification` before calling work done.
- Room/DataStore integration tests run on the JVM with Robolectric so they count toward coverage.
- When a layer's code lands, add it to `coverage.enforcedLayers` in `gradle.properties`.
