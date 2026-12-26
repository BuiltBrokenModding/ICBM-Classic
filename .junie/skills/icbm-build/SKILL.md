---
name: icbm-build
description: Build the ICBM-Classic mod (compile, run checks, produce the jar) with the Gradle wrapper under the correct Java version. Use when asked to build, compile, package, or verify that the project builds, or when Gradle fails to start because of the wrong Java.
---

# Build ICBM-Classic

## Java version (read this first)

- The project compiles for **Java 8**: `build.gradle` -> `java.toolchain.languageVersion`. A **JDK** 8 (not a JRE) must be installed. Re-read that value if it may have changed; do not trust this document over `build.gradle`.
- The Gradle wrapper is **7.3.3** (`gradle/wrapper/gradle-wrapper.properties`). It cannot start on a new default JDK (for example Java 27 fails with an unsupported class-file major version error).
- Therefore run every Gradle command with `JAVA_HOME` set to the **JDK 8** for the current terminal process only. Java 8 runs the wrapper and satisfies the toolchain in one go. JDK 17 can start the wrapper, but Gradle then also needs a discoverable JDK 8 for the toolchain.
- Never change the system or user `JAVA_HOME` permanently; set it per command or per terminal session.

## Set up Java 8 for the session (PowerShell)

Find a JDK 8 (common locations: `C:\Program Files\Eclipse Adoptium`, `C:\Program Files\Java`, `~\.jdks`):

```powershell
Get-ChildItem 'C:\Program Files\Eclipse Adoptium','C:\Program Files\Java',"$env:USERPROFILE\.jdks" -ErrorAction SilentlyContinue | Where-Object Name -match '8\.|1\.8|jdk8' | Select-Object FullName
```

Then, in the same terminal that runs Gradle, using the path found (replace the example):

```powershell
$env:JAVA_HOME = 'C:\Program Files\Eclipse Adoptium\jdk-8.0.514.1-hotspot'
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
java -version   # must report 1.8.x
```

On macOS or Linux use `export JAVA_HOME=<jdk8 path>` and `./gradlew`. Match the shell actually in use.

If no JDK 8 exists, stop and tell the user; installing one is described in `docs/development-setup.md`.

## Commands

Run from the repository root, after setting Java as above.

| Goal | Command |
|------|---------|
| Full build (compile, tests, markdown lint, jar) | `.\gradlew.bat build` |
| Compile only (fast check) | `.\gradlew.bat compileJava compileTestJava` |
| Build without running tests (only when the user asks; say so in the report) | `.\gradlew.bat build -x test` |
| Regenerate data (blockstates, models, tags, loot, recipes) into `src/generated/resources` | `.\gradlew.bat runData` |

Notes:

- The first run downloads Gradle, Forge, and dependencies; it needs network access and can take many minutes. Use a long command timeout (30+ minutes for a first run, 10+ minutes otherwise).
- `build` runs the tests and `markdownlint`, and installs `scripts/commit-msg` into `.git/hooks`.
- The `testkit-forge` test dependency resolves from `mavenLocal()` as well as remote repositories; see Troubleshooting in `docs/development-setup.md` if it cannot be resolved.
- Do not pass `-DskipTests` or similar to hide failures.

## Verify and report

- Success ends with `BUILD SUCCESSFUL`. The jar is written to `build/libs/`.
- On failure, read the first error in the console. Test failures: `build/reports/tests/test/index.html`.
- Report the exact command, the Java version used, and the result. If a command could not be run, say so instead of reporting it as passing.

## Common failures

| Symptom | Fix |
|---------|-----|
| Unsupported class-file major version / Gradle will not start | Gradle ran on a too-new JDK; set `JAVA_HOME` to JDK 8 and retry |
| No matching toolchain for Java 8 | JDK 8 is not installed or discoverable; point `JAVA_HOME` at it |
| Dependency download errors | Check network access; do not use unofficial mirrors |
