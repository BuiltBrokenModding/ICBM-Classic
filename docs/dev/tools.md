# Development Tools

## Gradle wrapper

Always use the project's Gradle wrapper (`gradlew.bat` on Windows, `./gradlew` elsewhere) rather than a separately installed Gradle. See [Development Setup](../development-setup.md) for the JDK and first-run requirements, and the [developer guide index](README.md) for which task to run after a given kind of change.

Commonly used tasks:

| Task                         | Purpose                                                                                           |
|------------------------------|---------------------------------------------------------------------------------------------------|
| `build`                      | Compile, run tests and checks, build the jar, and install the commit-message hook                 |
| `test`                       | Run the JUnit tests only                                                                          |
| `check`                      | Run tests, Markdown lint, and the Markdown lint rule tests                                        |
| `markdownlint`               | Lint every Markdown file in the repository                                                        |
| `markdownlintRuleTest`       | Run the tests for the custom Markdown lint rule                                                   |
| `runClient`, `runServer`     | Launch a development client or server, using `run/` as the working directory                      |
| `runData`                    | Run the data generators and write their output to `src/generated/resources`                       |
| `installLocalGitHook`        | Copy `scripts/commit-msg` into `.git/hooks`; `build` runs it                                      |

## Markdown lint

Markdown files are linted with `markdownlint-cli2` through Gradle. Run `gradlew.bat markdownlint` on Windows or `./gradlew markdownlint` on other platforms; the task is also part of `check`. Run it after changing any `.md` file, including documentation, `README.md`, and `AGENTS.md`.

Gradle uses Node.js 22+ already available on `PATH` (with npm), or downloads its pinned Node.js version otherwise. npm dependencies are kept under `build/markdownlint`, not the project root. The task definitions are in `gradle/markdownlint.gradle`, which `build.gradle` applies.

See [Markdown lint configuration](markdown-lint.md) for this project's lint settings. The general writing and lint rules, including the [writing guidance](https://github.com/DarkGuardsman/Minecraft-Modding-Guidance/blob/main/AGENTS.md#writing-style-facts-with-sources) (facts with sources, small files, reference documents), are in the shared [Markdown guidance](https://github.com/DarkGuardsman/Minecraft-Modding-Guidance/tree/main/development/markdown).

## Commit message hook

`scripts/commit-msg` is copied into `.git/hooks` when the `build` task runs. It rejects messages that are not [Conventional Commits](https://github.com/DarkGuardsman/Minecraft-Modding-Guidance/tree/main/development/conventional-commits). If the hook is not installed in a fresh clone, run `gradlew installLocalGitHook` or any full build once. For how Git finds and runs hooks, see the shared [Git hooks](https://github.com/DarkGuardsman/Minecraft-Modding-Guidance/tree/main/development/git-hooks) guidance.
