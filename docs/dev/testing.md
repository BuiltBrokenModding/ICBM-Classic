# Test Writing Practices

This guide is for human contributors and coding agents writing or changing tests in ICBM Classic. It complements the test-first workflow in `AGENTS.md` and draws on Martin Fowler's [The Practical Test Pyramid](https://martinfowler.com/articles/practical-test-pyramid.html).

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

- Name each test so a reader can identify both the method or behavior under test and the feature or outcome being checked. For example, `canSmelt_returnsExpectedResultForValidInput` makes the subject and behavior explicit.
- Put a class's tests in a test file matching its target class, in the corresponding package under `src/test/java`. For example, `EntityFurnace.java` should have `TestEntityFurnace.java`.
- Keep tests for different target classes in separate files. Put genuinely reusable setup or assertions in a shared helper, but leave each test's expected behavior visible in its focused test class.

## Group related tests with JUnit

Use JUnit's [`@Nested` tests](https://docs.junit.org/6.1.3/writing-tests/nested-tests.html) to group related cases by method, class behavior, or feature when that hierarchy makes the test class easier to navigate. Keep each nested group focused; do not add nesting that obscures the behavior or combines unrelated tests.

Use [`@DisplayName`](https://docs.junit.org/6.1.3/writing-tests/display-names.html) on nested groups and test methods to make reports readable. A group name should identify the method or feature, and a test name should describe the specific behavior or outcome. Keep Java test method names descriptive too; display names improve reports rather than replace clear code identifiers.

Use JUnit [`@Tag`](https://docs.junit.org/6.1.3/writing-tests/tagging-and-filtering.html) to classify test sets by level, using consistent labels such as `unit`, `integration`, and `e2e`. Apply a tag to a whole class when its tests share a level, or to individual methods when a class contains different levels. Classify tests by what they exercise: isolated behavior, integration across real boundaries, or an end-to-end user workflow. Tags can also be used by IDEs and configured JUnit/Gradle filters to select a test set; the current Gradle `test` task enables JUnit Platform but does not define separate tag-filtered tasks.

For example, a test class can use a nested group and display names while tagging the suite:

```java
@Tag("unit")
class TestContainerBase {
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

## Keep each test focused

- A test should establish one assertable fact or one closely related fact set about a single behavior. Avoid combining unrelated behaviors in one test; split them so a failure identifies the behavior that broke.
- When the same behavior needs checking with several inputs or boundary values, use a parameterized test instead of repeating nearly identical test methods. Give each case meaningful input and expected output so a failing case is easy to understand.
- Keep assertions tied to the behavior named by the test. Do not make a test pass merely by deriving its expected result from the same implementation or data being tested.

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