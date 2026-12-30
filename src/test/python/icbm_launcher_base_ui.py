#!/usr/bin/env python3
"""Exercise the launcher-base screen's fields, controls, tooltips, and inventory slots."""

import sys
import time

import icbm_ui_smoke


TEST_NAME = "icbm_launcher_base_ui"
VIDEO_NAME = TEST_NAME
LAUNCHER_POSITION = (0, 4, 0)
LAUNCHER_BLOCK_ID = "icbm:launcher_base"
LAUNCHER_SCREEN = "GuiLauncherBase"
PLAYER_VIEW_COMMAND = "/tp @s 0.5 4 3.5 180 20"
IN_WORLD_SCREEN = ""
RIGHT_MOUSE_BUTTON = 1
LEFT_MOUSE_BUTTON = 0
LEFT_SHIFT_KEY = 340
KEY_END = 269
KEY_BACKSPACE = 259
KEY_TAB = 258
SCREEN_OPEN_TIMEOUT = 15
SCREEN_CLOSE_TIMEOUT = 15
CLEANUP_VERIFY_TIMEOUT = 3
TOOLTIP_HOVER_SECONDS = 1.25
HOTBAR_FIRST_SLOT_CENTER = (16, 151)
MISSILE_SLOT_CENTER = (97, 56)
BATTERY_SLOT_CENTER = (150, 56)

FIELD_SPECS = (
	("lock_height", 3, 16),
	("group_id", -1, 7),
	("group_index", -1, 2),
	("firing_delay", 0, 10),
)
FIELD_SCORE_NAMES = {
	"lock_height": "#lock",
	"group_id": "#group",
	"group_index": "#index",
	"firing_delay": "#delay",
}

TOOLTIP_POSITIONS = (
	("lock_height", (11, 23)),
	("group_id", (75, 23)),
	("group_index", (120, 23)),
	("firing_delay", (11, 39)),
	("energy", (149, 67)),
	("rotation", (164, 10)),
)


def block_command(block_id):
	x, y, z = LAUNCHER_POSITION
	return "/setblock {} {} {} {} replace".format(x, y, z, block_id)


def block_data_command():
	x, y, z = LAUNCHER_POSITION
	return "/data get block {} {} {}".format(x, y, z)


def field_persistence_commands(objective):
	score_fields = [(FIELD_SCORE_NAMES[name], name, value) for name, _, value in FIELD_SPECS]
	commands = ["/scoreboard objectives add {} dummy".format(objective)]
	for score_name, field_name, _ in score_fields:
		commands.append("/execute store result score {} {} run {} {}".format(
			score_name, objective, block_data_command().lstrip("/"), field_name))
	for item_index in range(2):
		score_name = "#items{}".format(item_index)
		commands.append("/scoreboard players set {} {} 1".format(score_name, objective))
		commands.append("/execute unless data block {} {} {} inventory.Items[{}] run "
				"scoreboard players set {} {} 0".format(
					LAUNCHER_POSITION[0], LAUNCHER_POSITION[1], LAUNCHER_POSITION[2], item_index, score_name, objective))
	conditions = " ".join("if score {} {} matches {}".format(score_name, objective, value)
			for score_name, _, value in score_fields)
	conditions += " " + " ".join("if score #items{} {} matches 0".format(item_index, objective)
			for item_index in range(2))
	x, y, z = LAUNCHER_POSITION
	commands.append("/execute {} run setblock {} {} {} minecraft:air".format(conditions, x, y, z))
	return commands


def find_text_fields(screen):
	fields = [element for element in screen.elements
			if element.bounds is not None and ("TextInput" in element.className
					or element.className.endswith("TextFieldWidget"))]
	return sorted(fields, key=lambda element: (element.bounds.startY, element.bounds.startX))


def find_widget(screen, class_name):
	return [element for element in screen.elements
			if element.bounds is not None and class_name in element.className]


def gui_origin(fields):
	if not fields:
		raise ValueError("The launcher screen has no text fields from which to locate its GUI")
	first = fields[0].bounds
	return int(round(first.startX - 17)), int(round(first.startY - 17))


def offset_position(origin, offset):
	return origin[0] + offset[0], origin[1] + offset[1]


def edit_integer_field(driver, field, default_value, new_value):
	bounds = field.bounds
	driver.click_at(bounds.endX - 2, (bounds.startY + bounds.endY) / 2.0)
	driver.press(KEY_END)
	for _ in range(len(str(default_value))):
		driver.press(KEY_BACKSPACE)
	driver.type_text(str(new_value))


def drag_item(harness, source, destination, mouse_actions, mouse_position):
	harness.setMousePosition(*source)
	try:
		harness.sendMouseButtonEvent(LEFT_MOUSE_BUTTON, mouse_actions.PRESS,
				mouse_position(x=source[0], y=source[1]))
		harness.setMousePosition(*destination)
	finally:
		harness.sendMouseButtonEvent(LEFT_MOUSE_BUTTON, mouse_actions.RELEASE, None)


def shift_click(harness, position, key_actions, mouse_position):
	harness.setMousePosition(*position)
	harness.sendKeyEvent(LEFT_SHIFT_KEY, key_actions.PRESS, 0)
	try:
		harness.clickMouseButton(LEFT_MOUSE_BUTTON, mouse_position(x=position[0], y=position[1]))
	finally:
		harness.sendKeyEvent(LEFT_SHIFT_KEY, key_actions.RELEASE, 0)


def screenshot_is_saved(path):
	return path.is_file() and path.stat().st_size > 0


def right_click_target(driver):
	return driver.harness.clickMouseButton(RIGHT_MOUSE_BUTTON, None)


def target_matches_launcher(click_result, block_target_type):
	target = click_result.target
	return (target is not None and target.type == block_target_type and target.identifier == LAUNCHER_BLOCK_ID
			and (target.blockX, target.blockY, target.blockZ) == LAUNCHER_POSITION)


def capture_hover(driver, name, position):
	driver.move_to(*position)
	time.sleep(TOOLTIP_HOVER_SECONDS)
	return driver.screenshot("launcher_{}_tooltip".format(name))[0]


def exercise_fields_and_controls(driver, report, mouse_target_type):
	screen = driver.harness.getScreen()
	fields = find_text_fields(screen)
	field_count_ok = len(fields) == len(FIELD_SPECS)
	report.check("the launcher GUI exposes four editable integer fields", field_count_ok,
		"found {} of {} fields".format(len(fields), len(FIELD_SPECS)))
	if not field_count_ok:
		raise RuntimeError("Expected four launcher text fields, found {}".format(len(fields)))

	origin = gui_origin(fields)
	rotation_buttons = find_widget(screen, "FaceRotationButton")
	energy_bars = find_widget(screen, "SlotEnergyBar")
	tooltip_widgets = find_widget(screen, "TooltipTranslations")
	report.check("the launcher rotation control is present", bool(rotation_buttons), rotation_buttons)
	report.check("the launcher energy bar is present", bool(energy_bars), energy_bars)
	report.check("all four launcher help controls are present", len(tooltip_widgets) == 4,
		"found {} of 4 tooltip controls".format(len(tooltip_widgets)))
	if not rotation_buttons or not energy_bars or len(tooltip_widgets) != 4:
		raise RuntimeError("The launcher GUI is missing a rotation, energy, or tooltip widget")

	driver.dump_screen("launcher_base_controls")
	for (name, default_value, new_value), field in zip(FIELD_SPECS, fields):
		edit_integer_field(driver, field, default_value, new_value)
		typed_path, _ = driver.screenshot("launcher_{}_typed".format(name))
		report.check("the {} typed value screenshot was saved".format(name), screenshot_is_saved(typed_path),
			str(typed_path))
		driver.press(KEY_TAB)
		blurred_path, _ = driver.screenshot("launcher_{}_after_blur".format(name))
		report.check("the {} post-blur screenshot was saved".format(name), screenshot_is_saved(blurred_path),
			str(blurred_path))

	rotation = rotation_buttons[0]
	rotation_result = driver.click_element(rotation)
	rotation_clicked = rotation_result.target is not None and rotation_result.target.type == mouse_target_type
	report.check("the launcher rotation button received a click", rotation_clicked, str(rotation_result.target))
	rotated_path, _ = driver.screenshot("launcher_fields_and_rotation_updated")
	report.check("the updated field and rotation screen was saved", screenshot_is_saved(rotated_path),
		str(rotated_path))
	report.note("launcherFieldEdits", {
		"expectedValues": {name: value for name, _, value in FIELD_SPECS},
		"typedScreenshots": ["launcher_{}_typed.png".format(name) for name, _, _ in FIELD_SPECS],
		"postBlurScreenshots": ["launcher_{}_after_blur.png".format(name) for name, _, _ in FIELD_SPECS],
		"serverStateAssertion": "The cleanup check compares all four server-side NBT values and requires an empty machine inventory.",
	})

	for name, offset in TOOLTIP_POSITIONS:
		image = capture_hover(driver, name, offset_position(origin, offset))
		report.check("the launcher {} tooltip hover was captured".format(name), screenshot_is_saved(image), str(image))

	return origin


def capture_server_field_values(steps, driver, report, block_target_type):
	steps.close_screen()
	driver.wait_for_screen(IN_WORLD_SCREEN, timeout=SCREEN_CLOSE_TIMEOUT)
	steps.run_chat_command(block_data_command())
	time.sleep(0.5)
	data_path, _ = driver.screenshot("launcher_field_values_server_data")
	report.check("the launcher field values were captured from server block data", screenshot_is_saved(data_path),
		str(data_path))
	report.note("launcherServerFieldData", {
		"command": block_data_command(),
		"expectedValues": {name: value for name, _, value in FIELD_SPECS},
		"screenshot": data_path.name,
	})

	steps.run_chat_command(PLAYER_VIEW_COMMAND)
	click_result = right_click_target(driver)
	opened = driver.wait_for_screen(LAUNCHER_SCREEN, timeout=SCREEN_OPEN_TIMEOUT)
	report.check("the launcher GUI reopened after the server-data check", opened.screen == LAUNCHER_SCREEN,
		"{}; click result {}".format(opened.screen, click_result))
	report.check("the launcher block was targeted again after the server-data check",
		target_matches_launcher(click_result, block_target_type), str(click_result.target))


def exercise_inventory_slots(origin, harness, driver, report, mouse_actions, key_actions, mouse_position):
	missile_source = offset_position(origin, (HOTBAR_FIRST_SLOT_CENTER[0] + 18, HOTBAR_FIRST_SLOT_CENTER[1]))
	missile_slot = offset_position(origin, MISSILE_SLOT_CENTER)
	battery_source = offset_position(origin, HOTBAR_FIRST_SLOT_CENTER)
	battery_slot = offset_position(origin, BATTERY_SLOT_CENTER)

	drag_item(harness, missile_source, missile_slot, mouse_actions, mouse_position)
	time.sleep(0.5)
	missile_placed, _ = driver.screenshot("launcher_missile_dragged_into_slot")
	report.check("drag-and-drop into the missile slot was captured",
		driver.screen_name() == LAUNCHER_SCREEN and screenshot_is_saved(missile_placed), str(missile_placed))

	shift_click(harness, missile_slot, key_actions, mouse_position)
	time.sleep(0.5)
	missile_removed, _ = driver.screenshot("launcher_missile_shift_clicked_out")
	report.check("shift-click from the missile slot was captured",
		driver.screen_name() == LAUNCHER_SCREEN and screenshot_is_saved(missile_removed), str(missile_removed))

	shift_click(harness, battery_source, key_actions, mouse_position)
	time.sleep(0.5)
	battery_placed, _ = driver.screenshot("launcher_battery_shift_clicked_into_slot")
	report.check("shift-click into the battery slot was captured",
		driver.screen_name() == LAUNCHER_SCREEN and screenshot_is_saved(battery_placed), str(battery_placed))

	shift_click(harness, battery_slot, key_actions, mouse_position)
	time.sleep(0.5)
	battery_removed, _ = driver.screenshot("launcher_battery_shift_clicked_out")
	report.check("shift-click from the battery slot was captured",
		driver.screen_name() == LAUNCHER_SCREEN and screenshot_is_saved(battery_removed), str(battery_removed))

	report.note("launcherSlotInteractions", {
		"missileItem": "icbm:missile_explosive_condensed",
		"batteryItem": "icbm:battery",
		"sequence": ["drag missile into slot", "shift-click missile out", "shift-click battery in",
			"shift-click battery out"],
		"screenshots": [missile_placed.name, missile_removed.name, battery_placed.name, battery_removed.name],
		"limitation": "TestKit sendKeyEvent does not keep Shift held across calls, so these shift-click attempts are not proof of successful transfers; inspect the screenshots and final NBT.",
	})


def capture_server_inventory_state(steps, driver, report):
	steps.close_screen()
	driver.wait_for_screen(IN_WORLD_SCREEN, timeout=SCREEN_CLOSE_TIMEOUT)
	steps.run_chat_command(block_data_command())
	time.sleep(0.5)
	data_path, _ = driver.screenshot("launcher_inventory_values_server_data")
	report.check("the final launcher inventory data screenshot was saved", screenshot_is_saved(data_path),
		str(data_path))
	report.note("launcherServerInventoryData", {
		"command": block_data_command(),
		"expectedMachineItemsAfterShiftClickOut": [],
		"screenshot": data_path.name,
	})


def remove_launcher(steps, driver, report, key_actions, mouse_position, block_target_type):
	try:
		if driver.screen_name() == LAUNCHER_SCREEN:
			screen = driver.harness.getScreen()
			fields = find_text_fields(screen)
			origin = gui_origin(fields)
			for slot_center in (MISSILE_SLOT_CENTER, BATTERY_SLOT_CENTER):
				shift_click(driver.harness, offset_position(origin, slot_center), key_actions, mouse_position)
			steps.close_screen()
			driver.wait_for_screen(IN_WORLD_SCREEN, timeout=SCREEN_CLOSE_TIMEOUT)
	finally:
		steps.run_chat_command("/clear @s")
		objective = "ui{}".format(int(time.time() * 1000) % 1000000000000)
		try:
			steps.run_chat_commands(field_persistence_commands(objective))
			click_result = right_click_target(driver)
			persisted = not target_matches_launcher(click_result, block_target_type)
			report.check("launcher field values persisted and item slots emptied after shift-click round-trip", persisted,
				str(click_result.target))
			result_path, _ = driver.screenshot("launcher_final_state_result")
			report.check("the server-side launcher state result was captured", screenshot_is_saved(result_path),
				str(result_path))
		finally:
			if driver.screen_name() != IN_WORLD_SCREEN:
				steps.close_screen()
				driver.wait_for_screen(IN_WORLD_SCREEN, timeout=SCREEN_CLOSE_TIMEOUT)
			steps.run_chat_command("/scoreboard objectives remove {}".format(objective))
			steps.run_chat_command(block_command("minecraft:air"))
		right_click_target(driver)
		still_in_world = driver.wait_for_screen(IN_WORLD_SCREEN, timeout=CLEANUP_VERIFY_TIMEOUT)
		removed_path, _ = driver.screenshot("launcher_base_removed")
		report.check("the launcher block was removed after its UI check",
			still_in_world.screen == IN_WORLD_SCREEN, str(removed_path))
		report.check("the launcher cleanup screenshot was saved", screenshot_is_saved(removed_path), str(removed_path))


def make_launcher_base_ui_check(harness_steps, game_directory):
	from testkit_harness.ttypes import KeyAction, MouseButtonAction, MousePosition, MouseTargetType

	def check(container, harness, driver, report):
		steps = harness_steps.HarnessSteps(harness, driver, report, game_directory=game_directory, screenshots=True)
		recording_started = False
		try:
			container.start_video(VIDEO_NAME, frame_rate=15)
			recording_started = True

			steps.wait_for_main_menu()
			outcome = steps.enter_world(
				harness_steps.WorldSettings(icbm_ui_smoke.WORLD_NAME, game_mode="creative", world_type="superflat"),
				create_if_missing=True,
			)
			report.note("world", {"name": icbm_ui_smoke.WORLD_NAME, "outcome": outcome})
			steps.run_chat_commands(harness_steps.PEACEFUL_DAY_COMMANDS)
			steps.run_chat_command(PLAYER_VIEW_COMMAND)
			steps.run_chat_command("/clear @s")
			steps.run_chat_command("/replaceitem entity @s hotbar.0 icbm:battery 1")
			steps.run_chat_command("/replaceitem entity @s hotbar.1 icbm:missile_explosive_condensed 1")
			steps.run_chat_command(block_command(LAUNCHER_BLOCK_ID))
			try:
				placed_path, _ = driver.screenshot("launcher_base_placed")
				report.check("the launcher base was placed at the test pad", screenshot_is_saved(placed_path),
					str(placed_path))
				click_result = right_click_target(driver)
				opened = driver.wait_for_screen(LAUNCHER_SCREEN, timeout=SCREEN_OPEN_TIMEOUT)
				driver.dump_screen("launcher_base_open")
				opened_path, _ = driver.screenshot("launcher_base_open")
				report.check("right-click targets the single launcher block",
					target_matches_launcher(click_result, MouseTargetType.BLOCK), str(click_result.target))
				report.check("right-click opens the launcher-base GUI", opened.screen == LAUNCHER_SCREEN,
					"{}; click result {}".format(opened.screen, click_result))
				report.check("the launcher-base open-screen screenshot was saved", screenshot_is_saved(opened_path),
					str(opened_path))

				origin = exercise_fields_and_controls(driver, report, MouseTargetType.SCREEN_ELEMENT)
				capture_server_field_values(steps, driver, report, MouseTargetType.BLOCK)
				origin = gui_origin(find_text_fields(driver.harness.getScreen()))
				exercise_inventory_slots(origin, harness, driver, report, MouseButtonAction, KeyAction, MousePosition)
				capture_server_inventory_state(steps, driver, report)
			finally:
				remove_launcher(steps, driver, report, KeyAction, MousePosition,
					MouseTargetType.BLOCK)

			steps.save_and_quit()
			report.check("the smoke world was saved", steps.world_saved(icbm_ui_smoke.WORLD_NAME))
		finally:
			if recording_started:
				try:
					video = container.stop_video()
					composed = container.last_composed_video
					video_info = container.probe_video()
					report.check("the raw video was recorded", video.is_file() and video.stat().st_size > 0,
						str(video))
					report.check("the annotated video was rendered", composed is not None and composed.is_file()
							and composed.stat().st_size > 0, str(composed))
					report.check("the video contains frames", video_info["frames"] > 0, video_info)
					report.note("video", {"raw": str(video), "annotated": str(composed), "details": video_info})
				except Exception as error:
					report.fail_with_exception("the launcher-base video was finalized", error)
			icbm_ui_smoke.copy_game_log(game_directory, container.output_directory, report)

	return check


def main(argv=None):
	return icbm_ui_smoke.main(argv, check_factory=make_launcher_base_ui_check, test_name=TEST_NAME)


if __name__ == "__main__":
	try:
		sys.exit(main())
	except (OSError, RuntimeError, icbm_ui_smoke.subprocess.SubprocessError) as error:
		print("ICBM launcher-base UI test failed: {}".format(error), file=sys.stderr)
		sys.exit(1)