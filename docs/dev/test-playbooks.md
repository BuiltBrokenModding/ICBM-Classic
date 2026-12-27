# Test Playbooks

The rules for writing playbooks (scope, contents, repeatability and safety, adding or updating one) are in the shared [Test playbooks](https://github.com/DarkGuardsman/Minecraft-Modding-Guidance/blob/main/development/testing/playbooks.md) page (`development/testing/playbooks.md` in the guidance repository). For in-game UI work through the bridge, also read the shared `minecraft/mcp-ui-testing.md` page. This page records only what is specific to this project.

## Where things live

- Playbooks are in [`docs/tests/playbooks/`](../tests/playbooks/), one focused procedure per file.
- The suite overview is the [Minecraft UI Smoke Suite](../tests/minecraft-ui-smoke-suite.md). It holds the canonical suite names, shared world rules, and test cases. Refer to it instead of copying suite-wide constraints.
- The full start-client, connect, create-world, and enter-world sequence is one playbook, [Enter the test world](../tests/playbooks/enter-test-world.md). World-dependent playbooks link to it. Text-entry steps are in its [click and text entry notes](../tests/playbooks/enter-test-world.md#click-and-text-entry-notes).
- Client startup, world discovery or creation, world preparation, and creative-tab inspection each have their own playbook in that folder.

## Project exceptions

Playbooks and the [Minecraft Mod MCP skill](../../.junie/skills/minecraft-mod-mcp/SKILL.md) both name the exception to ignoring a false MCP `processAlive` status. Keep the two in step and link them to each other when either changes.

After changing a playbook, run `gradlew markdownlint`; see [Markdown Lint Configuration](markdown-lint.md).
