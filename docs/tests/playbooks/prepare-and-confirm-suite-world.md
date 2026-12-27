# Prepare and Confirm the Test World

> **Deprecated:** Do not use this playbook until a replacement game-control tool is identified and configured. Retained for reference only.

Prepare the dedicated world for the active suite or test and confirm it is ready for the planned checks. Use the exact world name specified by that context; do not assume a shared default name.

## Prerequisites

- Identify the exact target world name from the active suite overview or test case, then load it using [Find or create a test world](find-or-create-suite-world.md). If you are not yet in that world, run [Enter the test world](enter-test-world.md) rather than stopping.
- Keep using the one development client established by [Start the development client](start-development-client.md); do not launch a second client during this test session.
- Follow the active suite's or test's world and safety rules. For the Minecraft UI Smoke Suite, use its [world and safety rules](../minecraft-ui-smoke-suite.md#suite-world-and-safety-rules). Run commands only in the dedicated test world.

## Steps

1. Open chat and run:

   ```text
   /gamemode creative
   /difficulty peaceful
   /gamerule doDaylightCycle false
   /time set 1000
   /weather clear
   /gamerule doWeatherCycle false
   ```

2. Query `/gamerule doDaylightCycle` and `/gamerule doWeatherCycle` in chat, and confirm both report `false`.
3. Confirm the world name exactly matches the target name specified by the active suite or test, and that it has superflat terrain.
4. Confirm the player is in creative mode, the difficulty is peaceful, and weather is clear.
5. Check the reported world time, wait briefly, and confirm it remains unchanged.
6. Confirm the player is alive in the Overworld and the game UI accepts input.

## Completion check and safe stop

The world satisfies every check above and is ready for the active test. If a setup setting is wrong, rerun only its relevant command in the dedicated test world and repeat the checks. If the terrain is not superflat, stop; do not flatten or otherwise modify it.

After the world is ready, continue to [Inspect the ICBM creative tab](inspect-creative-tab.md) or the required test case in the active suite or test documentation. Keep all setup changes confined to the dedicated test world.
