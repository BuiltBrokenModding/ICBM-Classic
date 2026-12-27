# Test Writing Practices

This guide is for human contributors and coding agents writing or changing tests in ICBM Classic. It complements the test-driven workflow in the shared guidance repository.

The general, project-independent testing rules (test levels, the test-driven workflow, naming, `@Nested`/`@DisplayName`/`@Tag`, focus, Arrange-Act-Assert, fixtures) live in `development/testing`, `development/junit5` and `minecraft/forge/1.14/testing.md` of the shared Minecraft-Modding-Guidance repository (see [Shared guidelines](README.md#shared-guidelines)). Read them first. This page only records what is specific to ICBM Classic. If the two ever disagree, this page wins for this project. [AGENTS.md](../../AGENTS.md) lists which shared pages apply to which files.

The conventions apply to new and changed tests. Some older tests predate them (for example, many lack `@DisplayName` or `@Tag`). Match these conventions when you add or substantially change a test, but do not rename or rewrite existing tests only to make them uniform.

## Where tests go

Put a test in the same package as the class it covers. For example, `src/main/java/icbm/classic/content/blocks/emptower/TileEMPTower.java` is tested by `src/test/java/icbm/classic/content/blocks/emptower/TileEMPTowerTest.java`. If a target needs several focused classes, add a qualifier before the suffix, such as `EntityFurnaceFuelTest`.

Existing tests that sit in a shared package (for example the menu tests in `src/test/java/icbm/classic/content/blocks`) can move to the package of their target when they are next changed.

The current Gradle `test` task enables the JUnit Platform but does not define separate tag-filtered tasks, so tags are for IDE and ad hoc filtering for now.

## Tools and helpers available

Versions are declared in `build.gradle`; read them there rather than from this guide.

- **JUnit Jupiter** (API, parameterized tests, and engine) runs the tests through Gradle's JUnit Platform. The annotations used here (`@Nested`, `@DisplayName`, `@Tag`, `@ParameterizedTest`) are all available in the version the project uses.
- **Mockito** (core and inline). The inline mock maker is enabled in `src/test/resources/mockito-extensions`, which allows mocking final classes and methods. Prefer a real object or a small hand-written fixture when a mock would only repeat the implementation.
- **Lombok** is available to test code for boilerplate such as private constructors on utility classes.
- **testkit-forge (MinecraftJUnit)** provides a lightweight Minecraft environment: `TestManager` with a fake world and player, and helpers such as `CraftingHelper`, `FurnaceHelper`, and `RecipeLoadingHelper`. Use it for tests that need Minecraft registries, recipes, or menus instead of starting the game.
- **inject-resources** loads files from `src/test/resources` into test fields.

The Gradle `test` task uses `run/tests` as its working directory, gives each test class its own JVM, and does not stop at the first failure. This makes classes independent of each other, but also slow to start, so prefer fewer, focused classes over many tiny ones that all need the same heavy setup.

Existing shared helpers include `RecipeTestHelper` (recipe and crafting fixtures), `InventoryScreenTestHelper` and `GuiInteractionTestHelper` (menu and screen fixtures), `ReflectionHelpers`, and `TestUtils`. Look for an existing helper before writing a new one. `TestBase` only provides capability lookup helpers; its game-bootstrap code is commented out, so do not extend it to get a game environment.

## Fixtures and test data in this project

- Do not use reflection to replace static fields such as the registry objects in `ItemReg` or `BlockReg`. The cargo, cluster, and bomblet recipe classes show the preferred seam: a package-private constructor that accepts item suppliers, alongside the normal constructor that Forge uses. The shared guidance describes it in `development/java` and `minecraft/forge/recipes.md`.
- The files in `src/test/resources/data/saves` are minimally edited saves collected in game and are for validating data fixers and save/load logic. Record the source, version, and purpose of any fixture you add, and do not modify a fixture file from inside a test.
