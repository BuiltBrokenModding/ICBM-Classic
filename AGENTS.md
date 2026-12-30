# AGENTS.md

This file provides guidance for AI coding agents (Codex, Claude, Qwen, Llama, etc.) working in this repository.

## Project Info

* **Project**: ICBM-Classic (MinecraftForge mod)
* **Mod id / group / version**: see `src/main/resources/META-INF/mods.toml` (`modId`) and `gradle.properties` (`group`, `version_major`, `version_minor`, `version_revise`)
* **Build tool**: Gradle (ForgeGradle / MinecraftForge), wrapper scripts `gradlew` / `gradlew.bat`
* **Minecraft version**: see `gradle.properties` -> `version_mc`
* **Forge/plugin version**: see `build.gradle` -> `net.minecraftforge.gradle` plugin version
* **Java version**: see `build.gradle` -> `java.toolchain.languageVersion` (do not hardcode the version anywhere else; always read it from `build.gradle`)

Do not copy/duplicate the above values into other docs. Always point readers (human or agent) back to these reference files so the values never go stale.

## Project Task Tracking

Codeck for project roadmap and task tracking: see `README.md` -> "Roadmap and task boards".

## AI Usage Policy

See `docs/policies/ai-usage-policy.md` for the AI usage policy, which points to `LICENSE.md` and `README.md` for the project's license terms and any AI usage guidelines. Always point readers (human or agent) back to that file instead of duplicating or paraphrasing its contents here, so the policy never goes stale.

## Common Commands

* Build: `./gradlew build` (Windows: `gradlew.bat build`)
* Run tests: `./gradlew test` (JUnit 5 + Mockito, working directory `./run/tests`)
* Run client/server for manual verification: see `run/` folder and Gradle run tasks (`./gradlew runClient`, `./gradlew runServer`)
* Live-client testing: use the Podman containers. Follow [Run the TestKit client
  in a container](docs/dev/README.md#run-the-testkit-client-in-a-container) for startup and usage instructions.

## Shared Guidance Rules

Project-independent rules live in the shared [Minecraft-Modding-Guidance](https://github.com/DarkGuardsman/Minecraft-Modding-Guidance) repository, expected at `../../Minecraft-Modding-Guidance` (see [the developer guide](docs/dev/README.md#shared-guidelines)). Clone it with `git clone https://github.com/DarkGuardsman/Minecraft-Modding-Guidance.git ../../Minecraft-Modding-Guidance`. Treat it as read-only.

**Before doing anything else, confirm the repository exists by opening `../../Minecraft-Modding-Guidance/development/agent-workflow/README.md`. If it is missing, stop.** Do not edit files, run builds or tests, or create commits, and do not guess the rules from memory. Tell the user the shared guidance repository was not found, give the path you checked and the clone command above, and wait for them to confirm it is cloned (or to give another location). Do not clone it unless the user asks. If you can only answer a read-only question, say that the shared rules were not checked.

The rules are not all loaded for every task. Read only the pages that match the files you will edit, using the [rules index](https://github.com/DarkGuardsman/Minecraft-Modding-Guidance/tree/main/development/agent-workflow#which-pages-apply) (`development/agent-workflow/README.md`). In this project:

* Production code in `src/main/java`, `src/api/java`, `src/main/resources`: read `development/java`, `minecraft/project-setup.md`, the matching `minecraft/forge` page, and the test-driven workflow in `development/testing`.
* Tests in `src/test/java`: read `development/testing`, `development/junit5`, and `minecraft/forge/1.14/testing.md`.
* `build.gradle` and `gradle.properties`: read `minecraft/forge/build-gradle.md`.
* Markdown only (`docs/`, `README.md`, `AGENTS.md`): no code rules and no test-driven workflow. Read `development/markdown`, which links the [writing guidance](https://github.com/DarkGuardsman/Minecraft-Modding-Guidance/blob/main/AGENTS.md#writing-style-facts-with-sources) (facts with sources, small focused files, reference documents). Follow the project docs and run `gradlew markdownlint`.
* Manual test playbooks or in-game UI testing (`docs/tests`): read `development/testing/playbooks.md` and `minecraft/mcp-ui-testing.md`.
* Git hook scripts in `scripts/`: read `development/git-hooks`.
* Creating a commit: read `development/conventional-commits`.

The test-driven workflow (write a failing test first, confirm it fails, then implement) is defined in `development/testing` and applies to every row that changes executable behavior.

## User-Specific / Local Instructions

Check `.scratch/USER_NOTES.md` (if present) at the start of a session for user-specific, local-only instructions that should not be committed. See `development/agent-workflow/work-log.md` in the guidance repo for how local notes are used.

## Coding Patterns

Shared contributor and coding-agent guidance for this project lives in `docs/dev/`; start at [the developer guide index](docs/dev/README.md) for the project layout, the shared coding guidance, and the verification checklist. Follow [the test-writing practices](docs/dev/testing.md) when adding tests, and [the container menu and inventory practices](docs/dev/containers.md) for container-specific guidance.

For agent-driven Minecraft UI interactions, follow the [Minecraft Mod MCP skill](.junie/skills/minecraft-mod-mcp/SKILL.md) and its [human-readable developer guide](docs/dev/minecraft-mod-mcp.md).

## Work Logging: `.scratch/ai-work-log`

`.scratch/` is a local-only working directory for the whole project, not an agent-only folder. It is **not** committed to the project history and is listed in `.gitignore`. Every discrete work task gets its own file in `.scratch/ai-work-log/`. The naming, append-only rule, and what to record are in `development/agent-workflow/work-log.md` of the guidance repo.
