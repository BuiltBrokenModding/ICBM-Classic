# Developer Guide

This index is for human contributors and coding agents working on ICBM Classic. It explains where things live, how to verify a change, and which guide to read for the kind of work being done. It does not repeat values that live elsewhere; follow the pointers instead so nothing goes stale.

## Read first

| Document                                                         | Read it when                                                          |
|------------------------------------------------------------------|-----------------------------------------------------------------------|
| [AGENTS.md](../../AGENTS.md)                                     | Always, for agents: which shared rules apply to which files, and logs |
| [Development Setup](../development-setup.md)                     | Setting up a machine, building, or running the game                   |
| [Project Layout](project-layout.md)                              | Finding where code, resources, registrations, and the API live        |
| [Test Writing Practices](testing.md)                             | Adding or changing tests                                              |
| [Config Files](config.md)                                        | Porting or adding settings                                            |
| [Container Menu and Inventory Practices](containers.md)          | Changing container menus, slots, or inventory screens                 |
| [Development Tools](tools.md)                                    | Running Markdown lint and other tooling                               |
| [Markdown Lint Configuration](markdown-lint.md)                  | Editing Markdown and needing this project's lint settings             |
| [Test Playbooks](test-playbooks.md)                              | Creating or maintaining repeatable manual and UI test procedures      |
| [Policies](../policies/README.md)                                | Before contributing, especially AI usage, ports, and pull requests    |

For repeatable, non-destructive Minecraft client checks, see the [Minecraft UI Smoke Suite](../tests/minecraft-ui-smoke-suite.md) and its individual [UI test playbooks](../tests/playbooks/).

For configured game-control bridge use, see the [Minecraft Mod MCP guide](minecraft-mod-mcp.md).

## Run the TestKit client in a container

The root `Dockerfile` and `compose.yaml` run the Forge client on a virtual display with the TestKit harness. Compose exposes the harness only on host loopback (`127.0.0.1:9090`) and mounts the host Maven repository read-only so the locally published TestKit snapshot resolves inside the container.

From the project root in PowerShell, create a fresh token and start the client:

```powershell
$bytes = New-Object byte[] 32
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
try {
    $rng.GetBytes($bytes)
    $env:TESTKIT_HARNESS_TOKEN = [Convert]::ToBase64String($bytes).TrimEnd('=').Replace('+', '-').Replace('/', '_')
} finally {
    $rng.Dispose()
    [Array]::Clear($bytes, 0, $bytes.Length)
}
$env:MAVEN_REPO_DIR = Join-Path $env:USERPROFILE '.m2\repository'
podman compose up --build
```

Use `docker compose` instead of `podman compose` when running Docker Compose. Keep the token out of command-line arguments and source files, do not print it, and generate a new token for each game process. Harness clients connect to `127.0.0.1:9090` with the same token; game data persists under `.tests/container/`. Set `TESTKIT_SCREEN_WIDTH`, `TESTKIT_SCREEN_HEIGHT`, `TESTKIT_WINDOW_WIDTH`, `TESTKIT_WINDOW_HEIGHT`, or `TESTKIT_BLOCK_OS_INPUT` in PowerShell to adjust the virtual display, game window, and input blocking.

AI-assisted contributions are limited by the [AI usage policy](../policies/ai-usage-policy.md). Read it before starting; a human must review everything an agent produces.

## Shared guidelines

Project-independent guidance is kept in the shared [Minecraft-Modding-Guidance](https://github.com/DarkGuardsman/Minecraft-Modding-Guidance) repository so several mod projects can use the same rules. Clone it once per machine into the shared parent folder above the projects (for example `../../Minecraft-Modding-Guidance`).

The repository is required for this project. If it is not cloned, agents must stop and tell the user instead of guessing the rules; see [AGENTS.md](../../AGENTS.md#shared-guidance-rules) for the check and the clone command.

| Path in the guidance repository    | Covers                                                                      |
|------------------------------------|-----------------------------------------------------------------------------|
| `development/java`                 | K.I.S.S., focused classes, Lombok, one type per file, static analysis       |
| `development/testing`              | Test levels, test-first, focus, Arrange-Act-Assert, fixtures, playbooks     |
| `development/junit5`               | Test naming, organization, `@Nested`, `@DisplayName`, `@Tag`                |
| `development/conventional-commits` | Commit message format, types, scopes, and breaking-change markers           |
| `development/git-hooks`            | Storing and enabling Git hooks, and staged-only checks                      |
| `development/markdown`             | Writing rules (facts with sources, small files) and Markdown linting        |
| `development/agent-workflow`       | Which pages apply to which files, work logs, and local notes                |
| `minecraft/mcp-ui-testing.md`      | Driving a development client through Minecraft Mod MCP                      |
| `minecraft/forge`                  | Forge `build.gradle` setup and decoupled custom recipes                     |
| `minecraft/forge/1.14`             | Forge 1.14 containers, registries, testing, and Java 8 Gradle notes         |

Treat the guidance repository as read-only: propose changes to a human instead of editing it. Each project guide here ([testing](testing.md), [containers](containers.md)) only records what is specific to this project and relies on the shared rules for everything else, so read the shared page first. General coding rules, such as keeping classes focused and decoupling code from hard dependencies like registry entries, have no project page; read `development/java` and `minecraft/forge` in the shared repository. When this project's guide and the shared page disagree, the project guide wins.

## Project facts live in a few files

Versions and identifiers are intentionally not repeated in the docs. Read them from the source of truth:

| Fact                                         | Where                                                                  |
|----------------------------------------------|------------------------------------------------------------------------|
| Mod id and mod metadata                      | `src/main/resources/META-INF/mods.toml`                                |
| Mod version, group, Minecraft version        | `gradle.properties`                                                    |
| Java language version, Forge, dependencies   | `build.gradle`                                                         |
| Test, run, and data-generation configuration | `build.gradle` (`test` block and `minecraft.runs`)                     |
| Markdown lint tasks                          | `gradle/markdownlint.gradle`, `.markdownlint-cli2.jsonc`               |
| CI                                           | `.github/workflows/gradle.yml`                                         |

For the folder structure, registration classes, and API location, see the [Project Layout](project-layout.md).

## Generated data

Block states and models, item models, item tags, loot tables, and static recipes are produced by the generators in `icbm.datagen`. They are registered in `ICBMClassic.registerDatagen` and written to `src/generated/resources` by the `runData` Gradle task. The normal build and test tasks do not run the generators, so after changing a generator, or adding a block, item, or recipe that has generated data, run `runData` and include the regenerated output in the same change. Recipes that depend on runtime data, such as cargo, cluster, and bomblet recipes, are implemented in code under `icbm.classic.content` rather than generated.

The tests in `src/test/java/icbm/datagen` and `src/test/java/icbm/classic/content/recipes` check the generated recipes, so run them after regenerating.

## Platform notes

- Commands in these docs use Windows examples (`.\gradlew.bat`). On macOS and Linux use `./gradlew`. When writing commands for an agent shell, match the shell actually in use (PowerShell, bash, and so on).
- Gradle must run on a JDK compatible with the project's wrapper. If Gradle fails to start, set `JAVA_HOME` to the JDK required by `build.gradle`; see [Development Setup](../development-setup.md).
- The build needs network access on the first run and the `testkit-forge` test library, which is also resolved from the local Maven repository. See the troubleshooting list in the setup guide.

## Verify every change

Run the check that matches what you changed, and record what you ran in the work log described in [AGENTS.md](../../AGENTS.md).

| Change                              | Check                                                                                          |
|-------------------------------------|------------------------------------------------------------------------------------------------|
| Behavior or bug fix                 | Write a failing test first, then make it pass. See [Test Writing Practices](testing.md)        |
| Any Java change                     | Run `gradlew test`, or a single class with `gradlew test --tests "<fully.qualified.Class>"`    |
| Before finishing a code change      | Run the full `gradlew test`, then `gradlew build` when the change touches build or resources   |
| Markdown or documentation change    | Run `gradlew markdownlint`                                                                     |
| Generator or generated-data change  | Run `gradlew runData`, then the tests                                                          |
| Commit                              | Follow the shared [commit guide](#commit-messages)                                             |

If a command cannot be run in your environment, say so explicitly instead of reporting the result as passing.

## Commit messages

The guide for creating commits is the shared [Conventional Commits](https://github.com/DarkGuardsman/Minecraft-Modding-Guidance/tree/main/development/conventional-commits) page (`development/conventional-commits` in the guidance repository). It covers the format, types, scopes, and breaking-change markers. This project has no additions to it. The `scripts/commit-msg` hook enforces the format; see [Development Tools](tools.md#commit-message-hook).

## Working conventions at a glance

- When changing executable code, follow the test-driven workflow in `development/testing` of the shared guidance repo, and this project's [Test Writing Practices](testing.md). It does not apply to Markdown-only changes.
- Keep classes and methods focused and simple, and decouple code from hard dependencies such as registry entries; see `development/java` in the shared guidance repository.
- Match the surrounding code's style, including its brace and indentation style, which varies between older and newer files. Do not reformat code you are not changing.
- Make the smallest change that solves the task, and keep unrelated cleanups in separate changes.
- Do not commit `.scratch/`, `run/`, or build output. They are ignored by `.gitignore`.
