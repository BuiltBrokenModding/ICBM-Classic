# Start the Development Client

Start the development client for the [Minecraft UI Smoke Suite](../minecraft-ui-smoke-suite.md).

## Prerequisites

- Run the command from the repository root.
- Use the Java toolchain configured in [`build.gradle`](../../../build.gradle); setup details are in [Development Setup](../../development-setup.md).
- For an MCP-controlled run, configure the game-control bridge before starting.

## Steps

1. Start the development client:

   ```powershell
   .\gradlew.bat runClient -PmcpRemoteControl=true
   ```

   On macOS or Linux, use `./gradlew runClient -PmcpRemoteControl=true`.
2. Wait until the Minecraft title screen appears.
3. For an MCP-controlled run, confirm the bridge responds to `ping` and reports a live client before sending input. If it is disconnected or reports a stale client, stop and configure or reload the MCP host.

## Completion check and safe stop

The title screen is visible and accepts input; an MCP run also has a responsive bridge connected to the live client. If the client fails to reach the title screen, record the failure and stop. Do not repair, delete, or overwrite existing saves as part of this procedure.

When a world is needed, continue with [Find or create a test world](find-or-create-suite-world.md), and ensure the MCP client is live before input.
