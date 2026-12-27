# Project Layout

This guide is for human contributors and coding agents working on ICBM Classic. It records where things live in this repository. For general setup rules that apply to any mod, see the shared [Minecraft-Modding-Guidance](README.md#shared-guidelines) repository.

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

## Registration

Content is registered through the classes in `icbm.classic.content.reg`: `BlockReg`, `ItemReg`, `EntityReg`, `TileReg`, `ContainerReg`, and `RecipeReg`. Look there first to find how a block, item, entity, tile, or container is registered.

## Version files

The Java version is set in `build.gradle`. The Minecraft and Forge versions are in `gradle.properties` and `build.gradle`, with the official-snapshot mappings configured there. The 1.12 branch uses different names, so confirm a name exists in this version's sources before using it.

## Persisted data

Config keys, saved NBT layout, and registry names affect existing worlds. Saved-data fixtures live in `src/test/resources/data/saves`; see [Test Writing Practices](testing.md).

## API location

The API is the `icbm.classic.api` package, compiled from `src/main/java` and `src/api/java`.
