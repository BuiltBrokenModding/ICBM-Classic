---
name: minecraft-mod-mcp
description: Use the configured Minecraft Mod MCP for safe in-game UI interactions, screenshots, and control-input troubleshooting. Use when an agent needs to inspect or interact with the development client through MCP.
---

# Use the Minecraft Mod MCP

Follow [AGENTS.md](../../../AGENTS.md) for repository workflow, user safety, and work logging. For launching or identifying the single development client, follow the [client startup skill](../icbm-run-client/SKILL.md) and [startup playbook](../../../docs/tests/playbooks/start-development-client.md).

## Before sending input

- The configured server is recorded in `.junie/mcp/mcp.json`; use that file as the source of truth for its command and version.
- Confirm the bridge responds, enter control mode, and verify the visible screen belongs to the intended client. Do not rely on `ping` alone to identify the controlled client.
- If MCP status and screenshot or screen-state results disagree, treat the target as uncertain and stop before changing a world. One exception: `get_minecraft_status` reporting `processAlive=false` is a known false negative, so it does not count as a disagreement when ping, screen state, and screenshot respond and show the intended client. When running the [UI playbooks](../../../docs/tests/playbooks/enter-test-world.md), ignore `processAlive=false` and continue; do not launch a second client because of it.
- Use only a dedicated test world for state-changing checks. Do not overwrite or delete saves as cleanup.

## Interaction and verification

- Record the current screen, MCP tool/action, exact arguments, and intended result before interacting. After each action, verify the result through a screenshot or screen/widget state.
- A successful tool response, callback, or echoed argument acknowledges the request; it does not establish that Minecraft accepted it. This is particularly important for text fields and keyboard input.
- A click callback such as `mouseClicked: true` shows that the click reached a widget, not that a text field has keyboard focus. Confirm focus from screenshots (white outline, blinking `_` caret) and confirm entry from a screenshot after typing.
- For text entry, follow the ordered `type_text`, `paste_text`, key-by-key procedure in [Click and text-entry notes](../../../docs/tests/playbooks/enter-test-world.md#click-and-text-entry-notes). It has the key names to use for upper-case letters and spaces, and it requires stopping after the first key if it does not appear. If no method works, cancel the form, report the failure with screenshots, and stop instead of trying more variations.
- Prefer indexed or otherwise identified controls when available. For coordinate input, record the coordinate space and screen scale, then visually confirm the intended target.
- For a right-click intended to open a GUI, verify the resulting GUI screen rather than relying on the click response alone.

## Recorded world-name input attempt

This is the interaction note from the 2026-12-26 Create New World check, not a claim that text entry is currently fixed:

1. Entered MCP control mode.
2. Left-clicked the world-name field at framebuffer position `(426, 140)`, approximately `(213, 70)` in the `427×240` scaled game view. The click callback returned `mouseClicked: true`.
3. Sent `type_text("ICBM UI Smoke Tests", press_enter=false)`; no Enter key was requested.
4. Checked the screen afterward. The default field text had been cleared, but the field remained empty despite the tool echoing the requested text.
5. In separate focused retries, tried `paste_text` and a direct `I` keypress; neither populated the field.
6. Canceled the unsaved form and confirmed return to the world-selection screen. No world was created and no existing save was changed.

A prior radar GUI check reported a successful right-click through `screen_mouseHandler`; verify the resulting GUI in the live screen as well. In a separate MCP session, the status tool reported `processAlive=false` while ping and some UI interactions responded, so resolve any status/UI mismatch before sending state-changing input.