# Food Recommendation Assistant

Native Android app (Kotlin, Jetpack Compose, Room, DataStore) in a single `:app` module.

## Requirements

- JDK 17+ to run Gradle (Android Studio's bundled JDK works)
- Android SDK Platform 37.1 (compileSdk), app targets SDK 36, min SDK 26

## Build and check

```sh
./gradlew assembleDebug lint testDebugUnitTest jacocoTestReport
./gradlew jacocoLayerCoverageVerification   # per-layer coverage gate
```

Reports: `app/build/reports/` (lint, tests, `jacoco/jacocoTestReport/`).

## Coverage gate

Minimum line coverage per layer: domain 95%, data 85%, ViewModels 80%.
A layer is enforced once it is listed in `coverage.enforcedLayers` in `gradle.properties`
(e.g. `coverage.enforcedLayers=domain,data`). Turn each on in the task that adds its code.

## SonarQube

CI runs `./gradlew sonar` when the `SONAR_TOKEN` secret is set.
Optional: `SONAR_HOST_URL` secret (defaults to SonarQube Cloud), `SONAR_ORGANIZATION` repo variable,
`SONAR_PROJECT_KEY` env (defaults to `food-recommendation-assistant`).
