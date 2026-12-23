# Development Tools

## Markdown lint

Markdown files are linted with `markdownlint-cli2` through Gradle. Run `gradlew.bat markdownlint` on Windows or `./gradlew markdownlint` on other platforms; the task is also part of `check`.

Gradle uses Node.js 22+ already available on `PATH`, or provisions Node.js 22.24.0 otherwise. npm dependencies are kept under `build/markdownlint`, not the project root.

See [Markdown lint configuration](markdown-lint.md) for the checked rules and customizations.
