# Minecraft Mod MCP

Use the configured Minecraft Mod MCP for safe game UI interaction. Follow [AGENTS.md](../../AGENTS.md) for repository workflow, safety requirements, and work logging, and use the [client startup playbook](../tests/playbooks/start-development-client.md) to identify and reuse a single development client.

## Using the bridge

- The MCP server configuration lives in `.junie/mcp/mcp.json`; treat it as the source of truth for the configured server and version.
- Before sending input, confirm the bridge responds, enable control mode, and verify that the displayed screen belongs to the intended client. If the MCP status and visible UI disagree, stop and resolve which client is controlled before changing a world.
- After each action, inspect a screenshot or screen/widget state. A successful tool response or echoed argument does not prove Minecraft accepted the input.
- Keep tests non-destructive. Use a dedicated test world and stop rather than altering an existing save when the expected state is unavailable.

For the agent interaction checklist and the recorded world-name text-input attempt (including the exact tools and arguments sent), use the [Minecraft Mod MCP skill](../../.junie/skills/minecraft-mod-mcp/SKILL.md). The skill describes the observed input result without treating it as a guaranteed behavior of every MCP or client version.