#!/usr/bin/env python3
"""Enter the persistent smoke world and record a hover sweep of the ICBM creative tab."""

import sys
import time

import icbm_ui_smoke


TEST_NAME = "icbm_creative_tab"
VIDEO_NAME = TEST_NAME
GRID_COLUMNS = 9
GRID_ROWS = 5
SCROLLBAR_X_OFFSET = 180
SCROLLBAR_TOP_OFFSET = 18
SCROLLBAR_BOTTOM_OFFSET = 122
SCROLLBAR_THUMB_HALF_HEIGHT = 7
SCROLL_DIVISIONS = 10
SCROLL_SETTLE_SECONDS = 0.5
TOOLTIP_WAIT_SECONDS = 0.35
ICBM_TAB_ID = "itemGroup.icbm"
CREATIVE_SCREEN = "CreativeScreen"


def visible_item_positions(harness_steps, origin):
	return tuple(
		harness_steps.slot_center(origin[0], origin[1], harness_steps.FIRST_ITEM_SLOT, column, row)
		for row in range(GRID_ROWS)
		for column in range(GRID_COLUMNS)
	)


def creative_slot_contents(container_slots, positions):
	if container_slots.screen != CREATIVE_SCREEN:
		raise ValueError("Expected creative-screen slots, got {!r}".format(container_slots.screen))
	contents = []
	for position in positions:
		slot = icbm_ui_smoke.container_slot_at(container_slots, position)
		details = icbm_ui_smoke.container_slot_description(slot)
		contents.append({
			"position": list(position),
			"slotFound": slot is not None,
			"slotIndex": None if details is None else details["index"],
			"itemKey": None if details is None else details["item"],
			"itemCount": 0 if details is None else details["count"],
		})
	return tuple(contents)


def scrollbar_checkpoints(origin, divisions=SCROLL_DIVISIONS):
	if type(divisions) is not int or divisions < 1:
		raise ValueError("Scrollbar divisions must be a positive integer")
	start = origin[1] + SCROLLBAR_TOP_OFFSET + SCROLLBAR_THUMB_HALF_HEIGHT
	end = origin[1] + SCROLLBAR_BOTTOM_OFFSET
	return tuple(round(start + (end - start) * step / divisions) for step in range(divisions + 1))


def drag_scrollbar(driver, origin, start_y, end_y, mouse_button_action, mouse_position):
	x = origin[0] + SCROLLBAR_X_OFFSET
	harness = driver.harness
	icbm_ui_smoke.harness_action(harness.setMousePosition, "setMousePosition", x, start_y)
	try:
		icbm_ui_smoke.harness_action(harness.sendMouseButtonEvent, "sendMouseButtonEvent", 0,
				mouse_button_action.PRESS, mouse_position(x=x, y=start_y))
		icbm_ui_smoke.harness_action(harness.setMousePosition, "setMousePosition", x, end_y)
	finally:
		icbm_ui_smoke.harness_action(harness.sendMouseButtonEvent, "sendMouseButtonEvent", 0,
				mouse_button_action.RELEASE, None)
	time.sleep(SCROLL_SETTLE_SECONDS)


def capture_hover_screenshots(driver, origin, positions, checkpoints, mouse_button_action, mouse_position):
	captures = []
	previous_scrollbar_y = None
	for checkpoint_index, scrollbar_y in enumerate(checkpoints):
		if previous_scrollbar_y is not None and scrollbar_y != previous_scrollbar_y:
			drag_scrollbar(driver, origin, previous_scrollbar_y, scrollbar_y, mouse_button_action, mouse_position)
		previous_scrollbar_y = scrollbar_y
		slot_contents = creative_slot_contents(driver.harness.getContainerSlots(), positions)
		for position_index, (x, y) in enumerate(positions):
			row, column = divmod(position_index, GRID_COLUMNS)
			driver.move_to(x, y)
			time.sleep(TOOLTIP_WAIT_SECONDS)
			image_name = "icbm_creative_tab_scroll_{:02d}_row_{:02d}_column_{:02d}".format(
				checkpoint_index, row, column)
			image_path, _ = driver.screenshot(image_name)
			captures.append({
				"scrollCheckpoint": checkpoint_index,
				"scrollbarY": scrollbar_y,
				"gridRow": row,
				"gridColumn": column,
				"position": [x, y],
				"slotFound": slot_contents[position_index]["slotFound"],
				"slotIndex": slot_contents[position_index]["slotIndex"],
				"itemKey": slot_contents[position_index]["itemKey"],
				"itemCount": slot_contents[position_index]["itemCount"],
				"screenshot": image_path.name,
			})
	return captures


def foreign_item_keys(entries):
	return sorted({entry["itemKey"] for entry in entries
			if entry["itemKey"] is not None and not entry["itemKey"].startswith("icbm:")})


def select_icbm_tab(steps, harness, report):
	tab = steps.select_creative_tab(ICBM_TAB_ID)
	selected = harness.getCreativeTabs().selectedTabId
	report.check("the ICBM creative tab is selected by its ID", selected == ICBM_TAB_ID, selected)
	report.note("creativeTab", {"id": tab.id, "name": tab.name, "page": tab.page})
	return tab


def make_creative_tab_check(harness_steps, game_directory):
	"""Record a screenshot for every item-slot hover while scrolling the ICBM creative tab."""

	def check(container, harness, driver, report):
		steps = harness_steps.HarnessSteps(harness, driver, report, game_directory=game_directory, screenshots=True)
		recording_started = False
		inventory_open = False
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
			origin = steps.open_creative_inventory()
			inventory_open = True
			tab = select_icbm_tab(steps, harness, report)
			driver.screenshot("icbm_creative_tab_selected")

			positions = visible_item_positions(harness_steps, origin)
			selected_slots = creative_slot_contents(harness.getContainerSlots(), positions)
			icbm_item_keys = sorted({slot["itemKey"] for slot in selected_slots
					if slot["itemKey"] is not None and slot["itemKey"].startswith("icbm:")})
			report.check("the selected creative tab displays ICBM registry items", bool(icbm_item_keys), icbm_item_keys)
			report.check("the selected creative tab snapshot covers all visible item slots",
				all(slot["slotFound"] for slot in selected_slots),
				"{} of {} grid positions matched live slots".format(
					sum(1 for slot in selected_slots if slot["slotFound"]), len(selected_slots)))
			report.note("creativeTabSelectedSlotContents", list(selected_slots))
			checkpoints = scrollbar_checkpoints(origin)
			from testkit_harness.ttypes import MouseButtonAction, MousePosition
			captures = capture_hover_screenshots(driver, origin, positions, checkpoints,
					MouseButtonAction, MousePosition)
			hovered_slots = len(captures)
			saved_screenshots = sum(
				1 for capture in captures
				if (container.output_directory / capture["screenshot"]).is_file()
				and (container.output_directory / capture["screenshot"]).stat().st_size > 0
			)

			report.check("the creative item grid was hovered at every scroll checkpoint",
					hovered_slots == len(positions) * len(checkpoints), "{} cursor positions".format(hovered_slots))
			report.check("a screenshot was saved for every hovered creative-tab slot",
					saved_screenshots == hovered_slots,
					"{} of {} screenshots are non-empty".format(saved_screenshots, hovered_slots))
			report.check("every creative-tab hover was matched to a live container slot",
				all(capture["slotFound"] for capture in captures),
				"{} of {} positions matched".format(sum(1 for capture in captures if capture["slotFound"]),
					len(captures)))
			foreign = foreign_item_keys(captures)
			report.check("every item shown while scrolling the ICBM tab is an ICBM item", not foreign, foreign)
			report.note("creativeTabHoverScreenshots", captures)
			report.note("creativeTabSweep", {
				"tabPage": tab.page,
				"scrollCheckpoints": len(checkpoints),
				"visibleGridSlotsPerCheckpoint": len(positions),
				"cursorPositions": hovered_slots,
				"screenshots": len(captures),
			})
			steps.close_creative_inventory()
			inventory_open = False
			steps.save_and_quit()
			report.check("the smoke world was saved", steps.world_saved(icbm_ui_smoke.WORLD_NAME))
		finally:
			if inventory_open and driver.screen_name() == harness_steps.CREATIVE_SCREEN:
				try:
					steps.close_creative_inventory()
				except Exception as error:
					report.fail_with_exception("the creative inventory was closed", error)
			if recording_started:
				try:
					video = container.stop_video()
					composed = container.last_composed_video
					video_info = container.probe_video()
					report.check("the raw video was recorded", video.is_file() and video.stat().st_size > 0, str(video))
					report.check("the annotated video was rendered", composed is not None and composed.is_file()
							and composed.stat().st_size > 0, str(composed))
					report.check("the video contains frames", video_info["frames"] > 0, video_info)
					report.note("video", {"raw": str(video), "annotated": str(composed), "details": video_info})
				except Exception as error:
					report.fail_with_exception("the creative-tab video was finalized", error)
			icbm_ui_smoke.copy_game_log(game_directory, container.output_directory, report)

	return check


def main(argv=None):
	return icbm_ui_smoke.main(argv, check_factory=make_creative_tab_check, test_name=TEST_NAME)


if __name__ == "__main__":
	try:
		sys.exit(main())
	except (OSError, RuntimeError, icbm_ui_smoke.subprocess.SubprocessError) as error:
		print("ICBM creative tab test failed: {}".format(error), file=sys.stderr)
		sys.exit(1)