---
name: icbm-run-tests
description: Run the ICBM-Classic JUnit 5 test suite, a single test class, or a single test method with the Gradle wrapper under the correct Java version, and report results. Use when asked to run tests, confirm a test fails or passes, or verify a code change (including TDD red/green runs).
---

# Run ICBM-Classic tests

## Java version (read this first)

- The project compiles and tests on **Java 8**: `build.gradle` -> `java.toolchain.languageVersion`. A **JDK** 8 must be installed.
- The Gradle wrapper is **7.3.3** and cannot start on a new default JDK (Java 27 fails). Run every Gradle command with `JAVA_HOME` pointing at JDK 8, set for the current terminal process only. Do not change the permanent `JAVA_HOME`.

Find and select JDK 8 (PowerShell; replace the example path with the one found):

```powershell
Get-ChildItem 'C:\Program Files\Eclipse Adoptium','C:\Program Files\Java',"$env:USERPROFILE\.jdks" -ErrorAction SilentlyContinue | Where-Object Name -match '8\.|1\.8|jdk8' | Select-Object FullName
$env:JAVA_HOME = 'C:\Program Files\Eclipse Adoptium\jdk-8.0.514.1-hotspot'
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
java -version   # must report 1.8.x
```

On macOS or Linux use `export JAVA_HOME=<jdk8 path>` and `./gradlew`.

## Commands

Run from the repository root, after setting Java as above. Always single-quote the arguments you pass to Gradle in PowerShell.

| Goal | Command |
|------|---------|
| All tests | `.\gradlew.bat test` |
| One test class | `.\gradlew.bat test --tests 'icbm.classic.content.blocks.RadarStationInteractionTest'` |
| One test method | `.\gradlew.bat test --tests 'icbm.classic.SomeTest.someMethod'` |
| A package or pattern | `.\gradlew.bat test --tests 'icbm.classic.content.recipes.*'` |
| Re-run even if up to date | add `--rerun-tasks` for a clean result, or `cleanTest` before `test` |
| Show test output | add `-i` |

Facts about the test setup (from the `test` block in `build.gradle`):

- JUnit 5 (Jupiter) with Mockito; the working directory is `run/tests` (created automatically).
- `forkEvery = 1`: each test class runs in its own JVM, so a full run is slow. Start with the narrowest filter that covers the change, then run the full suite before finishing a code change.
- After changing a data generator or generated data, run `.\gradlew.bat runData` first, then the tests in `src/test/java/icbm/datagen` and `src/test/java/icbm/classic/content/recipes`.
- Use a long command timeout: 30+ minutes for a first run (dependency downloads), 10+ minutes for the full suite, a few minutes for one class.

## TDD usage

1. Write or update the failing test, run it with the single-class command, and confirm it fails for the expected reason (not a compile or setup error).
2. Implement the minimal change, rerun the same command, and confirm it passes.
3. Run the full `.\gradlew.bat test` before finishing.

See `docs/dev/testing.md` for how tests are written.

## Verify and report

- Success ends with `BUILD SUCCESSFUL`. Failures list the test names; details are in `build/reports/tests/test/index.html` and `build/test-results/test/`.
- Assume failures are caused by your change; do not weaken, delete, ignore, or skip tests (no `-x test`, no `@Disabled`).
- Report the exact command, the Java version, and the pass/fail counts. If tests could not be run, say so.

## Common failures

| Symptom | Fix |
|---------|-----|
| Unsupported class-file major version / Gradle will not start | Gradle ran on a too-new JDK; set `JAVA_HOME` to JDK 8 |
| No tests found for the filter | Check the fully qualified class name and quoting |
| Cannot resolve `testkit-forge` | It resolves from `mavenLocal()` too; see `docs/development-setup.md` troubleshooting |
