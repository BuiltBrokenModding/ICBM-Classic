# Start the Development Client

Start or reuse the only Minecraft client open for the [Minecraft UI Smoke Suite](../minecraft-ui-smoke-suite.md). Keep it open only while running an intentional batch of tests; close it after a standalone test or the final test in a batch.

## Prerequisites

- Run the command from the repository root.
- Use the Java toolchain configured in [`build.gradle`](../../../build.gradle); setup details are in [Development Setup](../../development-setup.md).
- For an MCP-controlled run, configure the game-control bridge before starting.
- Identify all already-running Minecraft clients before starting another. Do not close a client unless it is clearly part of this test session; if another or unidentified client remains, stop and ask a human before launching this client.

## Steps

1. Inspect running Minecraft clients and identify which, if any, belongs to this project and test session. Do not rely on an MCP ping alone to determine how many clients are open.
2. If the intended development client is already running, reuse it; do not launch another Gradle client. If multiple clients from this test session are running, keep the intended one and close the extras normally using [Close the development client](close-development-client.md). Do not force-terminate processes. If any other client remains or a client cannot be identified safely, stop and ask a human before launching or closing anything.
3. Only when no Minecraft client is running, start the development client once:

   ```powershell
   .\gradlew.bat runClient -PmcpRemoteControl=true
   ```

   On macOS or Linux, use `./gradlew runClient -PmcpRemoteControl=true`.
4. Wait until the Minecraft title screen appears. When reusing a client that is in a world, use **Save and Quit** first and wait for the title screen.
5. Confirm this is the only Minecraft client open. For an MCP-controlled run, confirm the bridge responds to `ping` and reports the intended live client before sending input. If it is disconnected or reports a stale client, stop and configure or reload the MCP host; do not launch another client as a workaround.

## Completion check and safe stop

Exactly one Minecraft client is open, the title screen is visible and accepts input, and an MCP run has a responsive bridge connected to that client. If the client fails to reach the title screen or the process count is uncertain, record the failure and stop. Do not repair, delete, or overwrite existing saves as part of this procedure.

When a world is needed, continue with [Find or create a test world](find-or-create-suite-world.md), and ensure the MCP client is live before input. Reuse this same client throughout an intentional batch; when not batching, follow [Close the development client](close-development-client.md) as soon as the test is complete.
