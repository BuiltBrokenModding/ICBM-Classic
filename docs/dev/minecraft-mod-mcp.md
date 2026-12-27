# Minecraft Mod MCP

The general rules for driving a development client through the bridge (safety, verifying each action, input checks, UI playbooks) are in the shared `minecraft/mcp-ui-testing.md` page of the [Minecraft-Modding-Guidance](https://github.com/DarkGuardsman/Minecraft-Modding-Guidance/tree/main/minecraft) repository. Read it first. This page records only what is specific to this project.

## Project facts

- Follow [AGENTS.md](../../AGENTS.md) for repository workflow, safety requirements, and work logging.
- The MCP server configuration lives in `.junie/mcp/mcp.json`. It is the source of truth for the configured server and version.
- Use the [client startup playbook](../tests/playbooks/start-development-client.md) to identify and reuse a single development client.
- The agent interaction checklist and the recorded world-name text-input attempt (including the exact tools and arguments sent) are in the [Minecraft Mod MCP skill](../../.junie/skills/minecraft-mod-mcp/SKILL.md). The skill describes the observed input result without treating it as guaranteed behavior of every MCP or client version.
- Playbooks and suites are described in [Test Playbooks](test-playbooks.md).
