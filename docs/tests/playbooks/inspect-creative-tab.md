# Inspect the ICBM Creative Tab

Check that the ICBM creative tab displays the expected registered items in order without changing the player's inventory.

## Prerequisites

- Use a world that passed [Prepare and confirm the test world](prepare-and-confirm-suite-world.md). If no ready world exists, first follow [Find or create a test world](find-or-create-suite-world.md).
- Continue in the single development client used to prepare the world; do not launch another client during this test session.
- Follow the [suite safety rules](../minecraft-ui-smoke-suite.md#suite-world-and-safety-rules).

## Steps

1. Press `E` to open the creative inventory and select the ICBM creative tab.
2. Navigate every page or scroll position. Hover over each visible item to read its tooltip; use `F3+H` to enable advanced tooltips if needed, and restore the prior setting afterward.
3. Record the visible `icbm:` registry identifiers in tab order. Compare them with the expected creative-tab sequence in [`ItemRegCreativeTabTest`](../../../src/test/java/icbm/classic/content/reg/ItemRegCreativeTabTest.java). Confirm `launcher_frame_base` and `launcher_frame_top` are absent.
4. Close the inventory with `Esc` or `E`. Do not click, drag, pick up, or save an item selection into the player inventory.

## Completion check and safe stop

The observed identifiers match the expected tab sequence, with no missing, extra, duplicate, or reordered entries, and the two excluded frame pieces are absent. The creative inventory closes normally and the player's inventory remains unchanged.

If an identifier or its order differs, record the mismatch as a test failure. Do not compensate by giving items or changing the world. See [UI-CREATIVE-01](../minecraft-ui-smoke-suite.md#ui-creative-01-the-icbm-creative-tab-matches-its-expected-contents-and-order) for the corresponding suite case.
