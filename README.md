# Lab Equipment Booking Tool

Use this Kotlin command-line application to register lab equipment, list available equipment records, create and review bookings, and cancel reservations. The application stores its data in a local JSON file.

## Build and run

The project uses JDK 17, Kotlin 2.0.21 and the Gradle 8.10.2 Wrapper. From the project directory, build the application and list the registered equipment. In PowerShell, use `.\gradlew.bat` in place of `./gradlew`.

```bash
./gradlew build
./gradlew run --args='--command equipment-list'
```

Register a microscope in room A101.

```bash
./gradlew run --args='--command equipment-add --name Microscope --category Optics --location A101'
```

Replace `<equipment-id>` with the ID printed when you registered the microscope. Enter local start and end times in the form `yyyy-MM-ddTHH:mm`.

```bash
./gradlew run --args='--command booking-add --equipment <equipment-id> --requester Alex --start 2026-12-08T09:00 --end 2026-12-08T10:00 --purpose Microscopy'
```

The default data file is `data/equipment.json`. Use `--file` to select another path.

## Architecture

`Main.kt` parses command-line arguments. `BookingService` uses an equipment ID map for lookup and an ordered booking list for conflict checks and status updates. `JsonFileRepository` writes the records to a temporary file and then replaces the JSON data file.

## Development workflow

The project follows GitHub Flow. Start each feature on a `feature/<topic>` branch, make focused commits, and open a pull request for review. Merge reviewed changes into `main` with a merge commit and keep `main` buildable. Use `git log --graph --oneline --all` to inspect the local branch and merge history.

The Gradle Wrapper pins the Gradle version, and the build specifies dependency versions. The `build` task runs the unit tests and Detekt static analysis. The test task generates a JaCoCo HTML coverage report.

## Tests and static analysis

```bash
./gradlew test
./gradlew jacocoTestReport
./gradlew detekt
```

Six tests passed, covering reservation conflicts, cancellation, persistence, invalid date-time input, and command-line parsing. JaCoCo recorded 80 of 117 lines covered (68.4%) and 23 of 52 branches covered (44.2%). The HTML report is at `build/reports/jacoco/test/html/index.html`. Detekt passed with no unresolved findings. `LongMethod` and `TooManyFunctions` allow related booking rules to stay together. Disabling `MagicNumber` permits literal exit codes and argument offsets used by the CLI. Disabling `ReturnCount` allows an early return when the data file is absent.

## CI, containers and publishing

`.github/workflows/ci.yml` defines the build, test, coverage and static analysis steps. The `Dockerfile` defines a multi-stage build, and `docker-compose.yml` provides a local container configuration. Build locally with `docker compose build` and run the CLI with `docker compose run --rm equipment-booking`. Separate runs share the named data volume. See [Publishing a container image](docs/artifact-registry.md) for instructions on tagging, pushing and pulling a versioned image.

## Reflection

The Gradle Wrapper, automated tests and CI make it easier to reproduce a local build. Feature branches and pull requests provide a record of individual changes and their reviews. Static analysis flags issues before merging, and versioned container images identify what was deployed. I used AI assistance to extend the course material with atomic JSON writes, coverage reporting and container health checks.
