# Markdown Lint Configuration

The general Markdown writing and lint rules are in the shared [Markdown guidance](https://github.com/DarkGuardsman/Minecraft-Modding-Guidance/tree/main/development/markdown) (`development/markdown` in the guidance repository). This page records only what is specific to this project.

## Configuration

- `markdownlint-cli2` applies its standard rules with project settings in `.markdownlint-cli2.jsonc`. Line length, inline HTML, bare URLs, trailing spaces, repeated blank lines, and the first-line heading rule are not enforced. List indentation uses four spaces.
- Inline lint suppressions are disabled, so a `<!-- markdownlint-disable -->` comment has no effect.
- Run `gradlew markdownlint` after editing; the task definitions are in `gradle/markdownlint.gradle`. See [Development Tools](tools.md#markdown-lint).

## Custom rule

`config/markdownlint/rules/suspicious-unicode.js` flags non-tab control characters and selected invisible or directional Unicode characters, and reports the line and code point. Its tests live in `config/markdownlint/test` and run with the `markdownlintRuleTest` task, which is part of `check`.

## Exceptions

The `overrides` list in `.markdownlint-cli2.jsonc` holds a few file-specific exceptions for existing changelog and credits formatting. Add a new one only as the shared guidance describes.

The lint run ignores `.scratch`, build outputs, runtime and IDE folders, and other non-source paths. The `ignores` list in `.markdownlint-cli2.jsonc` has the complete set.
