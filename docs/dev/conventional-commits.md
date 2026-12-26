# Conventional Commits

Use Conventional Commit messages so the intent of each change is clear and the commit history can support user-facing changelogs. The repository installs `scripts/commit-msg` to check the message format.

For the official standard and its guidance, see the [Conventional Commits 1.0.0 specification](https://www.conventionalcommits.org/en/v1.0.0/), including its [summary](https://www.conventionalcommits.org/en/v1.0.0/#summary), [specification](https://www.conventionalcommits.org/en/v1.0.0/#specification), and [examples](https://www.conventionalcommits.org/en/v1.0.0/#examples).

## Format

Use a type, an optional lowercase scope, a colon and space, and a short description:

```text
<type>(<scope>): <description>
```

The scope is optional, and `!` may be placed before the colon to mark a breaking change. Add an optional body or footer after a blank line when more context or breaking-change details are needed. For example:

```text
feat(missiles): add health to missiles
```

The commit hook permits these types: `build`, `chore`, `ci`, `docs`, `feat`, `fix`, `migration`, `perf`, `refactor`, `revert`, `style`, and `test`. Scopes should use lowercase letters, spaces, or hyphens, as required by the hook.

## Project-specific type guidance

Use `feat` for user-facing changes intended for release, and `fix` for defects affecting users in a released version. Choose the type based on the change’s impact and release status:

- `feat`: a new user-facing feature intended for release. Use another applicable type for general cleanup or internal rework.
- `fix`: a defect affecting users in a released version. For an unreleased issue, use `refactor` or `chore` as appropriate instead.
- `migration`: refactor-style work associated with migrating or updating dependencies such as Minecraft or Forge. This project-specific type keeps migration work distinct from a released feature or fix.
- `refactor`: internal restructuring or rework that is not specifically migration work.
- `chore`: maintenance or general cleanup that does not change user-facing behavior.

Examples:

```text
migration(forge): update to the next Forge version
feat(missiles): add health to missiles
fix(config): preserve released configuration behavior
refactor(registry): simplify internal registration flow
chore: clean up development-only files
```

