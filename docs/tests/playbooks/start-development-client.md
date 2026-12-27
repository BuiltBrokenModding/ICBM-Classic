# Start the Development Client

> **Deprecated:** Do not use this playbook until a replacement game-control tool is identified and configured. Retained for reference only.

Start or reuse the only Minecraft client open for the [Minecraft UI Smoke Suite](../minecraft-ui-smoke-suite.md). Keep it open only while running an intentional batch of tests; close it after a standalone test or the final test in a batch.

## Prerequisites

- Run the command from the repository root.
- Use the Java toolchain configured in [`build.gradle`](../../../build.gradle); setup details are in [Development Setup](../../development-setup.md).
- For an MCP-controlled run, configure the game-control bridge before starting.
- Identify all already-running Minecraft clients before starting another. Do not close a client unless it is clearly part of this test session.
- Running this playbook (or any playbook that depends on it) is permission to launch the client. Do not ask first, and do not treat "no client is running" as a reason to stop; launching it is step 3.
- Follow the autonomy rules in [Enter the test world](enter-test-world.md#autonomy-rules-read-first); in particular, `processAlive=false` from MCP status is not a failure.

## Steps

1. Check running Minecraft/Java processes and identify whether the intended project client is already running. Do not rely on an MCP ping alone to determine whether a client exists or which client it controls.
2. If the intended development client is already running, reuse it; do not launch another Gradle client. A process whose window title starts with `Minecraft` is the client to reuse. If multiple clients from this test session are running, keep the intended one and close the extras normally using [Close the development client](close-development-client.md). Do not force-terminate processes. Ask a human only if several Minecraft windows exist and none can be identified as this project's client.
3. If no Minecraft client is running, start the development client once:

   ```powershell
   .\gradlew.bat runClient
   ```

   On macOS or Linux, use `./gradlew runClient`.

   The command blocks while the game runs. Start it as a background process (do not wait for it to exit).
4. Wait until the Minecraft title screen appears: poll with a screenshot or `get_screen_buttons` every 10-15 seconds, for up to about 5 minutes. When reusing a client that is in a world, use **Save and Quit** first and wait for the title screen.
5. Connect the MCP bridge to this client: use `ping` (expect `pong`), enter control mode, and inspect the screen with a screenshot and `get_screen_buttons`. If a call fails, retry once after a short wait; if the bridge still reports disconnected, reload/reconnect the MCP host, then repeat. Do not launch another client as a workaround.
6. Confirm exactly one Minecraft client process is open and that the screenshot and screen state show its title screen. Treat the screenshot and screen state as the evidence of a live client. If MCP status says `processAlive=false` but the screenshot and screen state respond, continue; that field is unreliable for clients not launched by the bridge. Stop only if the screenshot and screen-state calls themselves fail after a retry.

## Completion check and safe stop

Exactly one Minecraft client is open, the title screen is visible and accepts input, and an MCP run has a responsive bridge connected to that client. If the client fails to reach the title screen within the wait window or the process count is uncertain, record the failure and stop. Do not repair, delete, or overwrite existing saves as part of this procedure.

When a world is needed, continue with [Find or create a test world](find-or-create-suite-world.md), and ensure the MCP client is live before input. Reuse this same client throughout an intentional batch; when not batching, follow [Close the development client](close-development-client.md) as soon as the test is complete.
