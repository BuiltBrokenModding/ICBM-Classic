# Development Setup

Use this guide to prepare a new computer to build and run ICBM-Classic. If you already have Git and the required JDK installed for modding, skip the collapsed prerequisites below and start at [Clone the project](#1-clone-the-project).

<details>
<summary>Prerequisites: install Git and the required JDK</summary>

## Install Git

Install Git from the [official Git downloads page](https://git-scm.com/downloads).

## Install the required JDK

Check the `java.toolchain` block in [`build.gradle`](../build.gradle) for the required Java language version and vendor. Install a **JDK** from the vendor specified there; this project currently specifies Amazon as its toolchain vendor. Use Amazon Corretto's [official download page](https://aws.amazon.com/corretto/) and follow the official installation instructions for [Windows](https://docs.aws.amazon.com/corretto/latest/corretto-8-ug/windows-install.html), [macOS](https://docs.aws.amazon.com/corretto/latest/corretto-8-ug/macos-install.html), or [Linux](https://docs.aws.amazon.com/corretto/latest/corretto-8-ug/linux-install.html). Select the JDK release that matches `build.gradle`, not a JRE or an unrelated Java release.

After installation, open a new terminal and verify Java is available:

```text
java -version
```

If the command is not found or reports a different installation, configure `JAVA_HOME` to point to the installed JDK and add its `bin` directory to `PATH`. When multiple Java installations are present, make sure the terminal and IntelliJ IDEA are both configured to use the project's required JDK.

</details>

## 1. Clone the project

Clone the project from its [GitHub repository](https://github.com/BuiltBrokenModding/ICBM-Classic):

```text
git clone https://github.com/BuiltBrokenModding/ICBM-Classic.git
cd ICBM-Classic
```

For Git's official cloning instructions, see [Cloning a repository](https://docs.github.com/en/repositories/creating-and-managing-repositories/cloning-a-repository).

## 2. Build with the Gradle wrapper

You do not need to install Gradle separately. The repository includes the Gradle Wrapper, which uses the distribution configured in [`gradle/wrapper/gradle-wrapper.properties`](../gradle/wrapper/gradle-wrapper.properties). The wrapper is Gradle's [recommended way to run a build](https://docs.gradle.org/current/userguide/gradle_wrapper.html).

From the project root, run:

```powershell
.\gradlew.bat build
```

On macOS or Linux, run:

```text
./gradlew build
```

The first run downloads the configured Gradle distribution and project dependencies, including Forge dependencies, so it may take a while and needs internet access. Run the wrapper from the trusted project checkout; do not download wrapper files or dependency JARs from third-party sites. The `build` task also copies the repository's `scripts/commit-msg` hook into `.git/hooks` as configured in `build.gradle`.

When the build completes, Gradle reports `BUILD SUCCESSFUL`. The build runs tests; if any fail, review the report at `build/reports/tests/test/index.html` and the console output.

## Commit messages

The repository installs `scripts/commit-msg` to check commit message format. Follow Conventional Commit syntax, with one project-specific type: `migration`. Since commit history is used to prepare user-facing changelogs, use `feat` and `fix` for user-facing changes intended for those changelogs. Use `migration` for compatibility work specific to an unreleased game-version migration, rather than classifying it as a shipped feature or fix. For example: `migration(config): restore legacy resource matching`. Use `refactor` for internal restructuring that is not specifically migration work.

## Markdown linting

Markdown linting is included in Gradle's `check` task and runs as part of `build`. To run it on its own:

```powershell
.\gradlew.bat markdownlint
```

On macOS or Linux, run `./gradlew markdownlint`. Gradle uses Node.js 22 or newer and npm from `PATH` when both are available; otherwise, the Node Gradle plugin downloads its pinned Node.js version. The package files and lint dependencies are kept under `build/markdownlint`, so `node_modules` is not created in the repository root. See `build.gradle`, `config/markdownlint/package.json`, and `.markdownlint-cli2.jsonc` for the versions and rules.

The custom rule flags selected control, zero-width, and bidirectional characters, but it does not guarantee safety against every Markdown parser or renderer vulnerability.

## 3. Optional: use IntelliJ IDEA

Download IntelliJ IDEA only from [JetBrains](https://www.jetbrains.com/idea/download/). Open the cloned project by selecting its root folder or `build.gradle`, and let IntelliJ import and sync it as a Gradle project. Keep the Gradle setting on the project's wrapper rather than a separately installed Gradle distribution.

Configure the project SDK and Gradle JVM to use the JDK required by the `java.toolchain` block in `build.gradle`. JetBrains documents [opening Gradle projects](https://www.jetbrains.com/help/idea/gradle.html) and [selecting the Gradle JVM](https://www.jetbrains.com/help/idea/gradle-jvm-selection.html). A mismatch can prevent Gradle from starting or leave the build unable to find the required toolchain.

The project provides ForgeGradle run tasks. In IntelliJ's Gradle tool window, run `runClient` to launch a development client; alternatively, use `runServer` for a development server. Initial launch may download additional Minecraft and Forge files. For background on Forge's legacy development setup, see the [official Forge documentation for this Minecraft version](https://docs.minecraftforge.net/en/1.14.x/forgedev/).

## Troubleshooting

- **No matching Java toolchain:** Check the language version and vendor in `build.gradle`, and confirm that the matching JDK is installed. A JRE or another JDK vendor may not satisfy the configured toolchain.
- **Gradle starts with the wrong Java:** Check `java -version` in a new terminal and review `JAVA_HOME`/`PATH`. In IntelliJ, check the Gradle JVM setting as well as the project SDK.
- **Downloads fail:** The first build and Forge run need network access to the configured Gradle, Maven, and Minecraft/Forge services. Restore access and rerun the wrapper instead of downloading artifacts from unofficial mirrors.
- **Tests fail:** Review the Gradle console output and `build/reports/tests/test/index.html` to identify the failing test.
