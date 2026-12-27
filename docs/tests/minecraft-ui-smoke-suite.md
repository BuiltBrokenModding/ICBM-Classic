# Minecraft UI Smoke Suite

> **Deprecated:** Do not use this suite or its playbooks until a replacement game-control tool is identified and configured. Retained for reference only.

This document defines repeatable, non-destructive end-to-end checks for the development client. The reusable procedures are in separate [UI test playbooks](playbooks/). These checks use the Minecraft game-control MCP bridge or a human operator; Gradle's `test` task does not launch or control the client. Keep these UI checks complementary to the focused automated tests described in [Test Writing Practices](../dev/testing.md).

## Suite world and safety rules

The suite name is `ICBM UI Smoke Tests`; use that exact name for this suite's dedicated single-player world. It is the canonical world name this suite supplies to the reusable world playbooks. Preserve existing worlds: never delete, overwrite, or repurpose a world with unrelated data. If a world with the suite name exists but is not superflat, stop and ask a human to preserve or rename it before creating another suite world.

Tests in this suite must not place or break blocks, pick up or move items, activate machines, or alter existing builds. World creation and the listed gamerule setup are permitted only for this dedicated test world. Close screens normally and use **Save and Quit**; do not delete the test world during cleanup.

Keep exactly one Minecraft client open while running this suite. Reuse it across test cases only when intentionally batching them; do not start a second client for another case. If a case is run standalone, close the client when it finishes. At the end of a batch, close it using [Close the development client](playbooks/close-development-client.md). A Minecraft client that is already running is the client to reuse; if none is running, start one. Ask a human only when several Minecraft windows exist and none can be identified as this project's client.

### Autonomous execution

Any agent, including smaller models, running a case in this suite is expected to carry out client startup, MCP connection, navigation to Singleplayer, world creation when the suite world is absent, and entering the world without asking for confirmation. An absent client, an absent world, and a title-screen start are normal starting states, not failures. Stop only when an action was tried, retried once, and still failed, or when a safety rule above applies. Do not stop because MCP status reports `processAlive=false`; rely on screenshots and screen state. The ordered script is [Enter the test world](playbooks/enter-test-world.md).

## Reusable playbooks

Follow the playbooks in order as needed. [Enter the test world](playbooks/enter-test-world.md) runs items 1-3 as one script and is the starting point for any in-world case:

1. [Start or reuse exactly one development client](playbooks/start-development-client.md).
2. [Find or create a test world](playbooks/find-or-create-suite-world.md).
3. [Prepare and confirm the test world](playbooks/prepare-and-confirm-suite-world.md).
4. [Inspect the ICBM creative tab](playbooks/inspect-creative-tab.md).
5. [Inspect creative-tab item appearance and tooltips](playbooks/inspect-creative-tab-items.md).

## Non-destructive test cases

### UI-BOOT-01: Client reaches a responsive title screen

**Setup:** [Start the development client](playbooks/start-development-client.md).

**Steps:** Wait for the title screen; with MCP, check that the bridge responds and that a screenshot and screen state show the title screen.

**Pass:** The title screen is visible and accepts input; MCP responds to ping, screenshot, and screen-state requests. MCP's `processAlive` flag is not a pass/fail signal.

### UI-WORLD-01: Suite world is ready

**Setup:** [Find or create a test world](playbooks/find-or-create-suite-world.md), then [prepare and confirm it](playbooks/prepare-and-confirm-suite-world.md).

**Steps:** Check the world name, superflat terrain, game mode, difficulty, weather, gamerules, and stable time.

**Pass:** Every condition in the prepare-and-confirm playbook is met. Do not change any other world to make this case pass.

### UI-CREATIVE-01: The ICBM creative tab matches its expected contents and order

**Setup:** [Inspect the ICBM creative tab](playbooks/inspect-creative-tab.md). If `ICBM UI Smoke Tests` is not already loaded and ready, run [Find or create a test world](playbooks/find-or-create-suite-world.md) to load it or create it if absent, then run [Prepare and confirm the test world](playbooks/prepare-and-confirm-suite-world.md). Do not skip setup or use a different world.

**Steps:** Inspect every page of the ICBM tab without selecting items. Record visible `icbm:` identifiers in order and compare them with the expected creative-tab sequence in [`ItemRegCreativeTabTest`](../../src/test/java/icbm/classic/content/reg/ItemRegCreativeTabTest.java). Confirm `launcher_frame_base` and `launcher_frame_top` are absent.

**Pass:** The observed identifiers match the expected tab sequence, with no missing, extra, duplicate, or reordered items, and the two excluded frame pieces are absent. Close the inventory with the player inventory unchanged. Record any mismatch; do not compensate by giving items or changing the world.

### UI-CREATIVE-02: Creative inventory can be opened and closed safely

**Setup:** A world that passed UI-WORLD-01; use [Inspect the ICBM creative tab](playbooks/inspect-creative-tab.md). If `ICBM UI Smoke Tests` is not loaded or is missing from the Singleplayer saved-world list, run [Find or create a test world](playbooks/find-or-create-suite-world.md), then [Prepare and confirm the test world](playbooks/prepare-and-confirm-suite-world.md) before opening the inventory.

**Steps:** Open the creative inventory, view the ICBM tab, then close the screen without clicking or dragging an item.

**Pass:** The screen opens and closes normally, and the player's inventory is unchanged.

### UI-CREATIVE-03: Creative-tab item appearance and tooltips are correct

**Setup:** [Inspect creative-tab item appearance and tooltips](playbooks/inspect-creative-tab-items.md), after confirming the item sequence with UI-CREATIVE-01. If `ICBM UI Smoke Tests` is not loaded or is missing from the Singleplayer saved-world list, run [Find or create a test world](playbooks/find-or-create-suite-world.md), then [Prepare and confirm the test world](playbooks/prepare-and-confirm-suite-world.md) before opening the inventory.

**Steps:** Hover over every item in the ICBM tab. Check the displayed title and any information against the English localization, and inspect its unhovered and hovered rendering. For automated agent testing, capture trimmed unhovered/hovered screenshots for each item in `.test/<test-name>-<YYYY-MM-DD>/` for human review; these screenshots are not required for manual testing.

**Pass:** Every item's title and applicable information match the expected text, no item or tooltip rendering issue is present, and the inventory is unchanged. For an automated agent run, a matching screenshot pair is available for each item.

## Run record and cleanup

For each run, record the date, client/build revision, pass/fail for each case, any item identifier mismatches, and links to screenshots if captured. Leave the dedicated test world intact. Use **Save and Quit** when finished; never remove a save as test cleanup. If the run is not an intentional batch, close the client after its standalone test; otherwise close it after the final case using the [client shutdown playbook](playbooks/close-development-client.md).

Keep the run record and any screenshots so failures can be reviewed. Preserve the dedicated test world for future runs.
