# General Coding Practices

This guide is for human contributors and coding agents working on ICBM Classic. Follow the K.I.S.S. principle: prefer the simplest design that clearly meets the requirement, and avoid unnecessary abstraction, indirection, or general-purpose frameworks.

## Focus classes and methods

- Give each class one clear core responsibility. Keep its fields and behavior cohesive around that objective rather than combining unrelated concerns in one class.
- Keep each method focused on one operation or decision. Split a method when it has distinct responsibilities or becomes difficult to understand; do not split it mechanically when that only adds indirection.
- Keep objects and helpers small in purpose as well as implementation. Create a reusable abstraction when it clarifies a real shared responsibility, not merely because code could be generalized.
- When a class or method changes, preserve these boundaries: avoid adding unrelated behavior to an existing class just because it is nearby, and prefer a clear collaborator when the responsibility belongs elsewhere.

These practices apply to production and test code. For test-specific guidance on focused test classes, methods, helpers, and fixtures, see [Test Writing Practices](testing.md).

## Project conventions

- **Language level.** The Java language version is set in `build.gradle`. Use only language features and library APIs available at that level, and do not hardcode the version anywhere else.
- **Minecraft and Forge APIs.** The project targets the Minecraft and Forge versions named in `gradle.properties` and `build.gradle`, using the official-snapshot mappings configured there. Method and class names from other Minecraft versions (including the 1.12 branch) often differ, so confirm a name exists in this version's sources before using it.
- **Registration.** Blocks, items, entities, tile entities, containers, and recipes are registered through the classes in `icbm.classic.content.reg` (`BlockReg`, `ItemReg`, `EntityReg`, `TileReg`, `ContainerReg`, `RecipeReg`). Add new content there rather than registering it from unrelated classes. Resolve registry objects lazily (for example with a `Supplier` or `RegistryObject.get()` at use time), not in static initializers.
- **Dependencies you can substitute.** When a class needs something from a registry or from Minecraft's global state, prefer taking it through a constructor parameter or supplier, with a production constructor that supplies the default. This keeps the class easy to test.
- **Named constants.** Replace magic numbers that describe positions, sizes, or indexes with `private static final` constants that state their purpose, as in `ContainerLaunchBase`. See [Container Menu and Inventory Practices](containers.md).
- **Lombok.** Lombok is available through the build; use it where the surrounding code already does and for simple boilerplate, such as private constructors on utility classes, rather than hand-writing it.
- **Style.** Match the surrounding file's formatting and naming. Older files use a different brace style than newer ones, and the repository does not enforce one project-wide. Do not reformat lines you are not changing, because that obscures the real change in review.
- **Comments.** Add a comment when the reason for code is not obvious, such as a Minecraft quirk or a compatibility workaround. Do not restate what the code already says.
- **Public API.** Code under `icbm.classic.api` (compiled from `src/main/java` and `src/api/java`) is consumed by other mods. Avoid changing its signatures or behavior unless the task requires it, and call out any change that could break dependents.
- **Configuration and persisted data.** Changing config keys, saved NBT layout, or registry names affects existing worlds and users. Keep such changes deliberate, and add or update tests, including data-fixer fixtures where relevant (see [Test Writing Practices](testing.md)).

