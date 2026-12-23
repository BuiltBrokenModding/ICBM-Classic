# Markdown Lint Configuration

`markdownlint-cli2` applies its standard rules with project settings in `.markdownlint-cli2.jsonc`. Line length, inline HTML, bare URLs, trailing spaces, repeated blank lines, and the first-line heading rule are not enforced; list indentation uses four spaces. Inline lint suppressions are disabled.

A custom rule flags non-tab control characters and selected invisible or directional Unicode characters, reporting the line and code point. It is a focused character check, not a guarantee against every Markdown renderer issue.

The configuration also includes a few file-specific exceptions for existing changelog and credits formatting, and ignores `.scratch`, build outputs, runtime/IDE folders, and other non-source paths. The custom rule’s tests run with Gradle’s `check` task.
