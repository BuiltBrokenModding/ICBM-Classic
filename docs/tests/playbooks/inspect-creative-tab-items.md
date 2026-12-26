# Inspect Creative Tab Item Appearance and Tooltips

Check every item in the ICBM creative tab for the expected title, information, and rendered appearance without changing the player's inventory.

## Prerequisites

- Use a world that passed [Prepare and confirm the test world](prepare-and-confirm-suite-world.md). If no ready world exists, first follow [Find or create a test world](find-or-create-suite-world.md).
- Continue in the single development client used to prepare the world; do not launch another client during this test session.
- Follow the [suite safety rules](../minecraft-ui-smoke-suite.md#suite-world-and-safety-rules).
- Follow [Inspect the ICBM creative tab](inspect-creative-tab.md) to identify the complete expected item sequence.
- Use the English (US) client language for comparison with the expected strings in `en_us.json`; do not change a shared language preference just for this test.

## Steps

1. Open the creative inventory and select the ICBM tab. Traverse every page or scroll position, checking each item in the expected sequence; do not click or move any item.
2. Hover over each item and confirm its displayed title and any information/description lines match the intended English text in [`en_us.json`](../../../src/main/resources/assets/icbm/lang/en_us.json). Account for values that are intentionally filled in dynamically. Record the item's `icbm:` registry identifier and any unexpected, missing, blank, or malformed text.
3. Inspect each icon both with the cursor away and while hovered. Check for missing or incorrect textures, blank or malformed models, rendering artifacts, and tooltip text that is clipped, obscured, or laid out incorrectly. Record the registry identifier and the observed issue; do not try to repair or conceal it during the test.
4. **For automated testing by an agent only**, capture one unhovered and one hovered screenshot for every item. Save them under `.test/<test-name>-<YYYY-MM-DD>/` relative to the repository root, using the active test's name and run date. Trim each capture to show the item slot/icon; the hovered capture must also show the complete tooltip. Use matching names such as `icbm-missile-cluster-unhovered.png` and `icbm-missile-cluster-hovered.png`, and retain the images there for human confirmation. Screenshots are not required for human-operated/manual testing unless specifically requested.
5. Close the creative inventory with `Esc` or `E`. Do not click, drag, pick up, or save an item selection into the player inventory.

## Completion check and safe stop

Every item in the expected tab sequence has been inspected, its title and any applicable information match the localized text, and no render or tooltip display issue was observed. For an agent-automated run, the dated `.test` folder contains a matching unhovered/hovered image pair for every item so a human can review them. The creative inventory closes normally and the player's inventory remains unchanged.

If text or rendering differs from expectation, record it as a failure with the item identifier and preserve the relevant agent screenshots for review. Do not select or move items to investigate further; stop if continuing would risk changing the world or inventory. For instructions on preparing and maintaining procedures like this one, see [Test Playbooks](../../dev/test-playbooks.md).