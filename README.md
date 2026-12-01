# BALANC

A simple Android personal-finance app written in **Java** and **XML**. It tracks transactions, budgets, categories and monthly reports. This repository also demonstrates a complete **GitHub Actions** CI pipeline.

## CI Pipeline

Workflow file: [`.github/workflows/test.yml`](.github/workflows/test.yml)

**Triggers:** `push` and `pull_request` on `master` and `dev`, plus manual runs (`workflow_dispatch`).

**Jobs** (run in order using `needs`):

1. **lint** – Code style check with Android Lint (`./gradlew lintDebug`).
2. **test** (needs `lint`) – Runs JUnit unit tests and JaCoCo (`./gradlew testDebugUnitTest jacocoTestReport jacocoCoverageVerification`). The job fails if line coverage drops below **70%**.
3. **build** (needs `test`) – Builds the debug APK (`./gradlew assembleDebug`) and uploads it.

**Caching:** Gradle dependencies are cached by `gradle/actions/setup-gradle`.

**Coverage:** The business logic lives in `com.example.balanc.logic` and is covered by 47 JUnit tests. Activities, Fragments, Adapters and generated classes are excluded from the coverage measurement. Lint, test and coverage reports are uploaded as build artifacts.

## Secrets

This pipeline does **not** use any repository secrets, so nothing needs to be configured.

## Screenshots

![Successful pipeline run](docs/pipeline-run.png)
![Pull request checks](docs/pr-checks.png)

## Run locally

```bash
./gradlew lintDebug
./gradlew testDebugUnitTest jacocoTestReport jacocoCoverageVerification
./gradlew assembleDebug
```
