# Close the Development Client

> **Deprecated:** Do not use this playbook until a replacement game-control tool is identified and configured. Retained for reference only.

Close one identified development client used for UI testing without losing world progress. Use it either to remove a duplicate while keeping one intended client open, or to shut down after a standalone test or the final test in an intentional batch.

## Prerequisites

- Identify the client to close; do not close unrelated or unidentified Minecraft clients.
- For duplicate cleanup, confirm the selected client is an extra and the intended test client will remain open. For end-of-run shutdown, confirm the test is complete and no more tests are planned in this client session. If continuing an intentional batch, keep its intended client open.

## Steps

1. If a world is open, use **Save and Quit** and wait for the title screen. Preserve the dedicated test world; do not delete it.
2. From the title screen, choose **Quit Game** and wait for the client window and process to exit.
3. For duplicate cleanup, confirm only the intended test client remains open. If other identified duplicates remain, repeat this playbook for each one while leaving the intended client open. For end-of-run shutdown, confirm no client started by this test session remains open. Do not force-terminate processes.
4. For an MCP-controlled end-of-run shutdown, treat a disconnected or stale bridge as expected; do not send further input or launch another client unless a new test run is planned.

## Completion check and safe stop

The world was saved through the normal UI, and the requested client state is verified: one intended client remains after duplicate cleanup, or no test-session client remains after end-of-run shutdown. If a client cannot be identified or closed safely, stop and ask a human rather than terminating a process or risking unrelated work.