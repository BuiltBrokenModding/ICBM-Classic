# Development Setup

Use this guide to prepare a new computer to build and run ICBM-Classic. If you already have Git and the required JDK installed for modding, skip the collapsed prerequisites below and start at [Clone the project](#1-clone-the-project).

Contributors and coding agents should also read the [developer guide index](dev/README.md) for the project layout, verification checklist, and coding and testing practices.

<details>
<summary>Prerequisites: install Git and the required JDK</summary>

## Install Git

Install Git from the [official Git downloads page](https://git-scm.com/downloads).

## Install the required JDK

Check the `java.toolchain` block in [`build.gradle`](../build.gradle) for the required Java language version. The build does not pin a JDK vendor, so any JDK distribution of that version works, such as [Amazon Corretto](https://aws.amazon.com/corretto/) or [Eclipse Temurin](https://adoptium.net/). Install a **JDK** (not a JRE) whose release matches `build.gradle`, following the distribution's official installation instructions. The GitHub Actions workflow in `.github/workflows/gradle.yml` builds with the same Java line.

After installation, open a new terminal and verify Java is available:

```text
java -version
```

If the command is not found or reports a different installation, configure `JAVA_HOME` to point to the installed JDK and add its `bin` directory to `PATH`. When multiple Java installations are present, make sure the terminal and IntelliJ IDEA are both configured to use the project's required JDK. The Gradle wrapper version used by this project is old, so a much newer default JDK on `PATH` can stop Gradle from starting; set `JAVA_HOME` for the terminal session to the required JDK in that case.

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

To run only the tests, use `.\gradlew.bat test` (or `./gradlew test` on macOS or Linux). Tests run with `run/tests` as their working directory, and each test class runs in its own JVM, so a full run is slower than a single class. To run one test class, pass a filter such as `.\gradlew.bat test --tests "icbm.classic.config.util.ItemStackConfigListTest"`. See [Test Writing Practices](dev/testing.md) for how tests are written.

## 3. Optional: use IntelliJ IDEA

Download IntelliJ IDEA only from [JetBrains](https://www.jetbrains.com/idea/download/). Open the cloned project by selecting its root folder or `build.gradle`, and let IntelliJ import and sync it as a Gradle project. Keep the Gradle setting on the project's wrapper rather than a separately installed Gradle distribution.

Configure the project SDK and Gradle JVM to use the JDK required by the `java.toolchain` block in `build.gradle`. JetBrains documents [opening Gradle projects](https://www.jetbrains.com/help/idea/gradle.html) and [selecting the Gradle JVM](https://www.jetbrains.com/help/idea/gradle-jvm-selection.html). A mismatch can prevent Gradle from starting or leave the build unable to find the required toolchain.

The project provides ForgeGradle run tasks. In IntelliJ's Gradle tool window, run `runClient` to launch a development client; alternatively, use `runServer` for a development server. Both use the `run/` folder as their working directory. The `runData` task runs the data generators and writes their output to `src/generated/resources`; see the [developer guide index](dev/README.md) for when to use it. Initial launch may download additional Minecraft and Forge files. For background on Forge's legacy development setup, see the [official Forge documentation for this Minecraft version](https://docs.minecraftforge.net/en/1.14.x/forgedev/).

## Commit messages

The `build` task installs `scripts/commit-msg` into `.git/hooks` to check commit message format. See the [project Conventional Commit guidance](dev/conventional-commits.md) for the standard syntax and project-specific type choices.

## Markdown linting

Markdown linting is included in Gradle's `check` task and runs as part of `build`. To run it on its own:

```powershell
.\gradlew.bat markdownlint
```

On macOS or Linux, run `./gradlew markdownlint`. Gradle uses Node.js 22 or newer and npm from `PATH` when both are available; otherwise, the Node Gradle plugin downloads its pinned Node.js version. The package files and lint dependencies are kept under `build/markdownlint`, so `node_modules` is not created in the repository root. See `gradle/markdownlint.gradle`, `config/markdownlint/package.json`, and `.markdownlint-cli2.jsonc` for the versions and rules, and [Development Tools](dev/tools.md) and [Markdown Lint Configuration](dev/markdown-lint.md) for more detail.

The custom rule flags selected control, zero-width, and bidirectional characters, but it does not guarantee safety against every Markdown parser or renderer vulnerability.

## Troubleshooting

- **No matching Java toolchain:** Check the language version in `build.gradle`, and confirm that a matching JDK (not a JRE) is installed and discoverable through `JAVA_HOME`, `PATH`, or your IDE.
- **Gradle starts with the wrong Java:** Check `java -version` in a new terminal and review `JAVA_HOME`/`PATH`. In IntelliJ, check the Gradle JVM setting as well as the project SDK.
- **Downloads fail:** The first build and Forge run need network access to the configured Gradle, Maven, and Minecraft/Forge services. Restore access and rerun the wrapper instead of downloading artifacts from unofficial mirrors.
- **Tests fail:** Review the Gradle console output and `build/reports/tests/test/index.html` to identify the failing test.
- **Testkit dependency cannot be resolved:** The tests depend on `com.builtbroken.modding.mc:testkit-forge`, which the build resolves from `mavenLocal()` in addition to remote repositories. If it is not available remotely, publish it from its own project to your local Maven repository first.
- **Markdown lint fails to start:** Confirm Node.js 22+ and npm are both on `PATH`, or allow Gradle to download its pinned Node.js version.
