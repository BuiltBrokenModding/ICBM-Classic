# Test Writing Practices

This guide is for human contributors and coding agents writing or changing tests in ICBM Classic. It complements the test-first workflow in `AGENTS.md` and draws on Martin Fowler's [The Practical Test Pyramid](https://martinfowler.com/articles/practical-test-pyramid.html).

The conventions below apply to new and changed tests. Some older tests predate them (for example, many lack `@DisplayName` or `@Tag`). Match these conventions when you add or substantially change a test, but do not rename or rewrite existing tests only to make them uniform.

## Tools and helpers available

Versions are declared in `build.gradle`; read them there rather than from this guide.

- **JUnit Jupiter** (API, parameterized tests, and engine) runs the tests through Gradle's JUnit Platform. The documentation links in this guide point to the current JUnit user guide; the annotations used here (`@Nested`, `@DisplayName`, `@Tag`, `@ParameterizedTest`) are all available in the version the project uses.
- **Mockito** (core and inline). The inline mock maker is enabled in `src/test/resources/mockito-extensions`, which allows mocking final classes and methods. Prefer a real object or a small hand-written fixture when a mock would only repeat the implementation.
- **Lombok** is available to test code for boilerplate such as private constructors on utility classes.
- **testkit-forge (MinecraftJUnit)** provides a lightweight Minecraft environment: `TestManager` with a fake world and player, and helpers such as `CraftingHelper`, `FurnaceHelper`, and `RecipeLoadingHelper`. Use it for tests that need Minecraft registries, recipes, or menus instead of starting the game.
- **inject-resources** loads files from `src/test/resources` into test fields.

The Gradle `test` task uses `run/tests` as its working directory, gives each test class its own JVM, and does not stop at the first failure. This makes classes independent of each other, but also slow to start, so prefer fewer, focused classes over many tiny ones that all need the same heavy setup.

Existing shared helpers include `RecipeTestHelper` (recipe and crafting fixtures), `InventoryScreenTestHelper` and `GuiInteractionTestHelper` (menu and screen fixtures), `ReflectionHelpers`, and `TestUtils`. Look for an existing helper before writing a new one. `TestBase` only provides capability lookup helpers; its game-bootstrap code is commented out, so do not extend it to get a game environment.

## Choose the right level of test

Use the test pyramid as a guide to fast feedback and confidence, not as a strict rule about test labels:

- Prefer many fast, focused unit tests for individual classes and behaviors. Keep tests isolated from Minecraft or Forge services when those services are not part of the behavior being tested.
- Add integration tests where confidence depends on real boundaries working together, such as Minecraft/Forge registries, recipe loading, inventories, or world behavior. Keep the scope as small as practical while exercising the real integration.
- Use a smaller number of higher-level UI or end-to-end tests for important user workflows. They are valuable for coverage across layers, but tend to be slower and more costly to diagnose; do not use them in place of focused tests for individual rules.
- Choose the least costly test level that can prove the behavior in question. Some framework or game behavior specifically requires an integration test, even if a unit test would be faster.

## Write the test first

For behavior changes and bug fixes, use test-driven development:

1. Write a test that describes the expected behavior before changing production code.
2. Run it and confirm it fails for the intended reason; a test that fails because its setup is broken is not a useful reproduction.
3. Make the smallest production change that makes the test pass.
4. Run the test again, then refactor if needed while keeping it green.

This repository's full TDD workflow and exceptions are recorded in [AGENTS.md](../../AGENTS.md).

## Name and organize tests clearly

- Put tests under `src/test/java` in the same package as the production class they primarily test. This mirrors `src/main/java` and keeps tests easy to find and navigate in the IDE. For example, `src/main/java/icbm/classic/content/blocks/emptower/TileEMPTower.java` is tested by `src/test/java/icbm/classic/content/blocks/emptower/TileEMPTowerTest.java`.
- Name a test class after its target with the `Test` suffix: `EntityFurnace.java` should have `EntityFurnaceTest.java`. JUnit Jupiter does not require a particular test class name; this is the project convention and aligns with common build-tool discovery patterns. See JUnit's [build support documentation](https://docs.junit.org/5.12.0/user-guide/#running-tests-build-support).
- If a target needs multiple focused test classes, keep the target name and add a behavior or feature qualifier before the `Test` suffix, such as `EntityFurnaceFuelTest`.
- Keep each test class focused on one production class or one cohesive feature. Keep different targets in different files rather than collecting unrelated tests in a broad suite.
- Name Java test methods to show the behavior and relevant condition or outcome, for example `smeltsOreIntoExpectedIngot`. Always give every test class and test method a clear JUnit `@DisplayName`; also give nested test groups a `@DisplayName` that explains the behavior or context. Keep the Java identifiers descriptive too, so both source and test reports are easy to read.
- Keep test helpers and fixtures simple and focused on one setup or reusable test concern. Share them when multiple focused test classes genuinely need them, but keep expectations and behavior-specific assertions in the test class so the test remains understandable. See [general coding practices](coding.md) for the K.I.S.S. and single-responsibility guidance that also applies to test code.

## Group related tests with JUnit

Use JUnit's [`@Nested` tests](https://docs.junit.org/6.1.3/writing-tests/nested-tests.html) to group related cases by method, class behavior, or feature when that hierarchy makes the test class easier to navigate. Keep each nested group focused; do not add nesting that obscures the behavior or combines unrelated tests.

Use [`@DisplayName`](https://docs.junit.org/6.1.3/writing-tests/display-names.html) on every test class, test method, and nested test group. The name should communicate the target or group context and the specific behavior or outcome; this applies to tests whether or not they use `@Nested`.

Use JUnit [`@Tag`](https://docs.junit.org/6.1.3/writing-tests/tagging-and-filtering.html) to classify test sets by level, using consistent labels such as `unit`, `integration`, and `e2e`. Apply a tag to a whole class when its tests share a level, or to individual methods when a class contains different levels. Classify tests by what they exercise: isolated behavior, integration across real boundaries, or an end-to-end user workflow. Tags can also be used by IDEs and configured JUnit/Gradle filters to select a test set; the current Gradle `test` task enables JUnit Platform but does not define separate tag-filtered tasks.

For example, a test class can use a nested group and display names while tagging the suite:

```java
@Tag("unit")
@DisplayName("ContainerBase player inventory")
class ContainerBaseTest {
    @Nested
    @DisplayName("when adding player inventory")
    class AddPlayerInventory {
        @Test
        @DisplayName("adds player slots after machine slots")
        void addsPlayerSlotsAfterMachineSlots() {
            // Arrange - set up the container
            // Act - add the player inventory
            // Assert - player slots follow the machine slots
        }
    }
}
```

## Fixtures and test data

- Keep fixtures small and built for the test. Prefer constructing the object under test with the values it needs over sharing a large, mutable fixture between tests.
- Do not use reflection to replace static fields such as the registry objects in `ItemReg` or `BlockReg`; this creates order-dependent tests. Prefer a package-private constructor or other small seam that accepts the dependency, as the recipe classes do with item suppliers, and keep the normal constructor for production use.
- Keep representative serialized data (for example saved NBT) under `src/test/resources`. The files in `src/test/resources/data/saves` are minimally edited saves collected in game and are for validating data fixers and save/load logic. Record the source, version, and purpose of any fixture you add, and do not modify a fixture file from inside a test.
- Compare results with an independently prepared expectation. When some fields must be ignored in a comparison, exclude only those fields and say why.

## Keep each test focused

- A test should establish one assertable fact or one closely related fact set about a single behavior. Avoid combining unrelated behaviors in one test; split them so a failure identifies the behavior that broke.
- When the same behavior needs checking with several inputs or boundary values, use a parameterized test instead of repeating nearly identical test methods. Give each case meaningful input and expected output so a failing case is easy to understand.
- Keep assertions tied to the behavior named by the test. Do not make a test pass merely by deriving its expected result from the same implementation or data being tested.
- Keep test classes and test methods focused: each class should have one core testing objective, and each method should verify one behavior or closely related fact set. Avoid turning a helper or fixture into a broad test framework; keep each class and method responsible for a clear, limited purpose.

## Structure tests with Arrange-Act-Assert

Organize each test into three clearly identifiable parts:

- **Arrange**: create the fixtures and state needed for the behavior.
- **Act**: perform the one operation being tested.
- **Assert**: verify the expected outcome.

Use short comments to mark the sections when they make the test easier to scan. Name the specific purpose of each section rather than using labels alone; for example:

```java
// Arrange - set up the world and block
...

// Act - right-click the block
...

// Assert - the UI should open
...
```

Keep setup in Arrange, the behavior under test in Act, and outcome checks in Assert. A test may have several related assertions in its Assert section when they establish the same behavior.

