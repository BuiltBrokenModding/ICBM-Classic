# Find or Create a Test World

Load the dedicated world for the active suite or test. Before starting, take the exact world name from the current context: use the dedicated-world name in the suite overview when running a suite, or the test's documented world name when running a standalone test. Do not invent or infer a name. If neither context defines one, stop and ask its owner to specify it. For the [Minecraft UI Smoke Suite](../minecraft-ui-smoke-suite.md), use the name in its [world and safety rules](../minecraft-ui-smoke-suite.md#suite-world-and-safety-rules).

## Prerequisites

- Exactly one development client for this test session is open and at the title screen; establish or verify that state with [Start the development client](start-development-client.md). Reuse it rather than launching another client.
- Read and follow the active suite's or test's world and safety rules. For the Minecraft UI Smoke Suite, use its [world and safety rules](../minecraft-ui-smoke-suite.md#suite-world-and-safety-rules).

## Steps

1. Choose **Singleplayer** and inspect the saved-world list for the exact target world name identified from the active context.
2. If that world exists, select it and choose **Play Selected World**. Wait until the world finishes loading and continue to [Prepare and confirm the test world](prepare-and-confirm-suite-world.md).
3. If it does not exist, choose **Create New World** and enter the exact target world name from the active context.
4. Choose **More World Options**, set **World Type** to **Superflat/Flat**, and enable **Allow Cheats** for this dedicated test world.
5. Choose **Create New World** and wait until the player can move and the world finishes loading.
6. Continue to [Prepare and confirm the test world](prepare-and-confirm-suite-world.md).

## Completion check and safe stop

The loaded world has the exact name specified by the active suite or test, and the player can move in it. The preparation playbook verifies that it is superflat and establishes the remaining ready-state conditions.

If the target-name world is not superflat, stop without changing or deleting it. Ask a human to preserve or rename it before creating another test world; never overwrite or repurpose unrelated data.
