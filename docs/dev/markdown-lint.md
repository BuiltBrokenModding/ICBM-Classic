# Markdown Lint Configuration

`markdownlint-cli2` applies its standard rules with project settings in `.markdownlint-cli2.jsonc`. Line length, inline HTML, bare URLs, trailing spaces, repeated blank lines, and the first-line heading rule are not enforced; list indentation uses four spaces. Inline lint suppressions are disabled, so a `<!-- markdownlint-disable -->` comment has no effect.

Because the other standard rules stay on, new Markdown should, for example, use a single top-level heading per file, blank lines around headings, lists, and fenced code blocks, a language or `text` on fenced code blocks, a trailing newline, and consistently formatted tables. Run `gradlew markdownlint` after editing to confirm.

A custom rule, `config/markdownlint/rules/suspicious-unicode.js`, flags non-tab control characters and selected invisible or directional Unicode characters, reporting the line and code point. It is a focused character check, not a guarantee against every Markdown renderer issue. Paste text from other tools carefully; if the rule flags a file, remove the character rather than adding an exception. The rule's tests live in `config/markdownlint/test` and run with the `markdownlintRuleTest` task, which is part of `check`.

## Exceptions

The configuration includes a few file-specific exceptions for existing changelog and credits formatting. Add a new exception only for a file whose existing format cannot reasonably change, and add it as a narrowly filtered entry in the `overrides` list of `.markdownlint-cli2.jsonc` rather than disabling a rule globally.

The lint run ignores `.scratch`, build outputs, runtime and IDE folders, and other non-source paths; see the `ignores` list in `.markdownlint-cli2.jsonc` for the complete set. Notes you keep in `.scratch/` are therefore not linted.
