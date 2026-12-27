# Enter the Test World

> **Deprecated:** Do not use this playbook until a replacement game-control tool is identified and configured. Retained for reference only.

Get from any starting state to "player standing in the ready test world" without human help. Every world-dependent playbook starts here. Use this playbook as an ordered script: run each step, check its result, and go on. This playbook is written so smaller agent models can follow it literally.

The target world name comes from the active suite or test (for the [Minecraft UI Smoke Suite](../minecraft-ui-smoke-suite.md) it is `ICBM UI Smoke Tests`).

## Autonomy rules (read first)

- **Do the work; do not stop to confirm.** Being asked to run a UI playbook is permission to start the client, press buttons, create the dedicated test world, and enter it. Do not stop to ask whether to launch the client, create the world, or continue. A world or client that is absent is a normal starting state, not a failure.
- **Stop only on a real failure.** A real failure is an action that was tried, retried once, and still did not produce the expected screen, or a safety rule in the suite (for example, an existing same-name world that is not superflat). "I am being careful" or "a status field looks odd" is not a reason to stop.
- **Judge readiness by what you can observe**, in this priority: screenshot, screen/widget state (`get_screen_buttons`, `enumerate_widgets`, `get_player_info`, `get_world_info`), then `ping`. If a screenshot and screen state show the live Minecraft screen and respond to input, the client is usable.
- **Ignore `processAlive=false`.** The MCP status field `processAlive` is known to report `false` for a live, responding client, including one the bridge did not start. It is not a failure and not a status/screen "disagreement". Do not stop for it and do not launch another client because of it. This is the one status exception to the [MCP skill's](../../../.junie/skills/minecraft-mod-mcp/SKILL.md#before-sending-input) rule about status and screen results disagreeing; every other disagreement (for example a screenshot that does not match the screen state) still makes the target uncertain.
- **Verify every action** with a screenshot or screen state afterwards; a tool's success reply does not prove Minecraft accepted the input.

## Steps

1. **Check for a running client.** Run `Get-Process java | Select-Object Id, MainWindowTitle` (PowerShell). A process whose window title starts with `Minecraft` is the development client.
2. **Start it if absent.** If no such process exists, follow [Start the development client](start-development-client.md) to launch one and wait for the title screen. If one exists, reuse it; never launch a second client.
3. **Connect MCP.** Call `ping` (expect `pong`), then `enter_control_mode`, then `screenshot` and `get_screen_buttons`. If `ping` or the screenshot fails, call `get_minecraft_status` once, retry once, and only then report a failure.
4. **Get to the title screen.** The screenshot or screen state tells you where you are:
   - Title screen (`MainMenuScreen`): continue.
   - A world is loaded: press `Esc`, choose **Save and Quit to Title**, and wait for the title screen.
   - Another menu: use **Back**, **Cancel**, or `Esc` until you reach the title screen. Do not accept or save anything.
5. **Open the world list.** Click **Singleplayer** (use `click_button_index` from `get_screen_buttons`; see [click coordinates](#click-and-text-entry-notes)). The screen becomes `WorldSelectionScreen`.
6. **Run [Find or create a test world](find-or-create-suite-world.md).** It loads the target world, or creates it when it is not in the list. Missing world means create it, not stop.
7. **Run [Prepare and confirm the test world](prepare-and-confirm-suite-world.md).** It leaves the player in creative, peaceful, with frozen time and weather.
8. **Confirm ready.** `get_player_info` returns a player name and `get_world_info` returns the target world name, no screen is open, and a screenshot shows the in-world view. Then return to the playbook that called this one.

## Click and text-entry notes

- Widget and button bounds from the screen tools are in GUI-scaled units. MCP clicks use framebuffer pixels: multiply GUI coordinates by the GUI scale (2 in the default 854×480 window). Prefer `click_button_index` / `click_button_id` for buttons.
- Text entry is a short, fixed procedure. Follow it in order and do not improvise:
  1. **Focus the field.** Get the field's bounds from `enumerate_widgets` (GUI units), click its center in framebuffer pixels (GUI center × scale), and take a screenshot. See [Confirming focus](#confirming-focus).
  2. **Method A, `type_text`.** Send `type_text` with the exact text and `press_enter=false`, then take a screenshot and compare the field to the intended text.
  3. **Method B, `paste_text`.** If the field does not show the exact text, click the field again, send `paste_text` with the exact text and `press_enter=false`, then screenshot and compare.
  4. **Method C, one key at a time.** If the field still does not show the text, click the field again and send the characters individually, as described in [Key-by-key entry](#key-by-key-entry). Check after the first key; stop at once if it did not land.
  5. **Stop and report.** If none of the methods put the exact text in the field, record a failure that names the field, the methods tried, and the screenshots saved (see the [completion check](#completion-check-and-safe-stop)). Do not fall back to a different world name, the default `New World`, or an existing world.
- The default text is replaced by the exact text; it must not be appended to. If a method leaves the field empty or still showing the default, treat the method as failed. Only use select-all (`Ctrl+A`) and `Backspace` to clear a field that holds unwanted text, and verify with a screenshot that it worked before typing; if it did not clear, go to the next method rather than repeating it.

### Confirming focus

A click response such as `mouseClicked: true` or a `TextFieldWidget` target only shows that the click reached the widget; it does not prove the field has keyboard focus. Check focus visually:

- Take a screenshot right after the click, then a second one about half a second later. A focused text field has a white (not gray) outline, and its caret `_` blinks, so the caret should appear in at least one of the two screenshots.
- If neither screenshot shows a white outline or a caret, click the field once more at its center and repeat the check once. If focus still cannot be seen, continue with the typing methods anyway, but treat the first method's screenshot as the real test, and do not report the field as focused.
- Never use "the click returned true" as the reason a field is focused. The screenshot after typing is the only proof that text entry worked.

### Key-by-key entry

Use this method only after `type_text` and `paste_text` failed. Tool key names use the `key.keyboard.<name>` form (for example `key.keyboard.i`); the lower-case names below are the ones to use:

- Letters: `key.keyboard.a` to `key.keyboard.z`, which enter lower-case letters.
- Upper-case letters: use `hotkey` with `key.keyboard.left shift,key.keyboard.<letter>` (for example `key.keyboard.left shift,key.keyboard.i` for `I`).
- Space: `key.keyboard.space`. Digits: `key.keyboard.0` to `key.keyboard.9`.
- Send one character, take a screenshot, and confirm that the field now shows exactly that character (plus anything already entered). If the first character did not appear, stop the key-by-key method: the later characters will not appear either. Do not send the rest of the text.
- If the first character did appear, send the rest in order, with a screenshot after about every five characters and again at the end. Do not use `hold_seconds`; holding a key repeats characters.

## Completion check and safe stop

The target world is loaded, the player is in it, and the prepare-and-confirm checks passed. If a step truly fails (see the autonomy rules), save screenshots of the failing screen, record the step number and what was observed, close any dialog with **Cancel** or `Esc`, and report. Never delete, rename, overwrite, or reuse an unrelated world, and never leave a half-created world form open.

When the world-name field does not accept text, the report must say so explicitly. Include:

- The failing step (usually [Find or create](find-or-create-suite-world.md) step 3) and the field's bounds.
- Each method tried (`type_text`, `paste_text`, key by key), its exact arguments, and the screenshot taken after it.
- Whether a focus indicator was seen (white outline or caret), in screenshots.
- That the form was canceled and no world was created.

Then stop. Do not keep trying more variations of text input. A human can pre-create the suite world to continue; once the world exists, the playbook loads it and never needs text entry.
