# Developer Guide

This index is for human contributors and coding agents working on ICBM Classic. It explains where things live, how to verify a change, and which guide to read for the kind of work being done. It does not repeat values that live elsewhere; follow the pointers instead so nothing goes stale.

## Read first

| Document                                                         | Read it when                                                          |
|------------------------------------------------------------------|-----------------------------------------------------------------------|
| [AGENTS.md](../../AGENTS.md)                                     | Always, for agents: workflow rules, TDD, and work logging             |
| [Development Setup](../development-setup.md)                     | Setting up a machine, building, or running the game                   |
| [General Coding Practices](coding.md)                            | Writing or changing any production or test code                       |
| [Test Writing Practices](testing.md)                             | Adding or changing tests                                              |
| [Container Menu and Inventory Practices](containers.md)          | Changing container menus, slots, or inventory screens                 |
| [Conventional Commits](conventional-commits.md)                  | Writing commit messages                                               |
| [Development Tools](tools.md)                                    | Running Markdown lint and other tooling                               |
| [Markdown Lint Configuration](markdown-lint.md)                  | Editing Markdown and needing the lint rules                           |
| [Test Playbooks](test-playbooks.md)                              | Creating or maintaining repeatable manual and UI test procedures      |
| [Policies](../policies/README.md)                                | Before contributing, especially AI usage, ports, and pull requests    |

For repeatable, non-destructive Minecraft client checks, see the [Minecraft UI Smoke Suite](../tests/minecraft-ui-smoke-suite.md) and its individual [UI test playbooks](../tests/playbooks/).

For configured game-control bridge use, see the [Minecraft Mod MCP guide](minecraft-mod-mcp.md).

AI-assisted contributions are limited by the [AI usage policy](../policies/ai-usage-policy.md). Read it before starting; a human must review everything an agent produces.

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

## Repository layout

| Path                                  | Contents                                                                                                       |
|---------------------------------------|----------------------------------------------------------------------------------------------------------------|
| `src/main/java/icbm/classic`          | Mod code. Main packages: `api`, `client`, `command`, `config`, `content`, `lib`, `mods`, `prefab`              |
| `src/main/java/icbm/datagen`          | Data generators for block states and models, item models, item tags, loot tables, and recipes                  |
| `src/api`                             | Public API sources and resources, compiled into the main source set                                            |
| `src/generated/resources`             | Generated data (models, block states, tags, loot tables, recipes). Regenerate it; do not hand-edit it          |
| `src/main/resources`                  | Assets, data, `META-INF/mods.toml`, and the access transformer `ICBMClassic_at.cfg`                            |
| `src/test/java`                       | Tests, in the same packages as the code they test                                                              |
| `src/test/resources`                  | Test fixtures, including saved NBT under `data/saves` and Mockito configuration                                |
| `run/`                                | Working directory for the game runs. Tests use `run/tests`. Not committed                                      |
| `docs/`                               | Documentation, including these guides and the policies                                                         |
| `scripts/`                            | Scripts such as the `commit-msg` hook                                                                          |
| `libs/`                               | Optional local libraries; currently empty. Prefer declaring dependencies in `build.gradle`                     |
| `.scratch/`                           | Local-only notes and the agent work log. Not committed                                                         |

Inside `icbm.classic.content`, registrations are kept in the `reg` package. Look there first to find how a block, item, entity, tile, or container is registered: `BlockReg`, `ItemReg`, `EntityReg`, `TileReg`, `ContainerReg`, and `RecipeReg`.

### Generated data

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
| Commit                              | Use a [Conventional Commit](conventional-commits.md) message                                   |

If a command cannot be run in your environment, say so explicitly instead of reporting the result as passing.

## Working conventions at a glance

- Follow the test-first workflow in [AGENTS.md](../../AGENTS.md) and the details in [Test Writing Practices](testing.md).
- Keep classes and methods focused and simple; see [General Coding Practices](coding.md).
- Match the surrounding code's style, including its brace and indentation style, which varies between older and newer files. Do not reformat code you are not changing.
- Make the smallest change that solves the task, and keep unrelated cleanups in separate changes.
- Do not commit `.scratch/`, `run/`, or build output. They are ignored by `.gitignore`.
