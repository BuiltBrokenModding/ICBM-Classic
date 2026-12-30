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
ICBM_TAB_INDEX = 12


def visible_item_positions(harness_steps, origin):
	return tuple(
		harness_steps.slot_center(origin[0], origin[1], harness_steps.FIRST_ITEM_SLOT, column, row)
		for row in range(GRID_ROWS)
		for column in range(GRID_COLUMNS)
	)


def scrollbar_checkpoints(origin, divisions=SCROLL_DIVISIONS):
	if type(divisions) is not int or divisions < 1:
		raise ValueError("Scrollbar divisions must be a positive integer")
	start = origin[1] + SCROLLBAR_TOP_OFFSET + SCROLLBAR_THUMB_HALF_HEIGHT
	end = origin[1] + SCROLLBAR_BOTTOM_OFFSET
	return tuple(round(start + (end - start) * step / divisions) for step in range(divisions + 1))


def drag_scrollbar(driver, origin, start_y, end_y, mouse_button_action, mouse_position):
	x = origin[0] + SCROLLBAR_X_OFFSET
	harness = driver.harness
	harness.setMousePosition(x, start_y)
	try:
		harness.sendMouseButtonEvent(0, mouse_button_action.PRESS, mouse_position(x=x, y=start_y))
		harness.setMousePosition(x, end_y)
	finally:
		harness.sendMouseButtonEvent(0, mouse_button_action.RELEASE, None)
	time.sleep(SCROLL_SETTLE_SECONDS)


def capture_hover_screenshots(driver, origin, positions, checkpoints, mouse_button_action, mouse_position):
	captures = []
	previous_scrollbar_y = None
	for checkpoint_index, scrollbar_y in enumerate(checkpoints):
		if previous_scrollbar_y is not None and scrollbar_y != previous_scrollbar_y:
			drag_scrollbar(driver, origin, previous_scrollbar_y, scrollbar_y, mouse_button_action, mouse_position)
		previous_scrollbar_y = scrollbar_y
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
				"screenshot": image_path.name,
			})
	return captures


def select_icbm_tab(steps, harness_steps, harness, driver, origin, report):
	vanilla_tabs_per_page = len(harness_steps.CREATIVE_TABS)
	tab_page, tab_slot = divmod(ICBM_TAB_INDEX, vanilla_tabs_per_page)
	screen = harness.getScreen()
	driver.dump_screen("creative_tab_controls")
	report.note("creativeTabControls", [
		{"class": element.className, "bounds": [element.bounds.startX, element.bounds.startY,
				element.bounds.endX, element.bounds.endY]}
		for element in screen.elements if element.bounds is not None and element.clickable
	])

	if tab_page:
		controls = [element for element in screen.elements if element.bounds is not None and element.clickable
				and "Page" in element.className]
		if not controls:
			controls = [element for element in screen.elements if element.bounds is not None and element.clickable
					and "Button" in element.className and "TabButton" not in element.className]
		if not controls:
			raise RuntimeError("The creative screen has no visible control for the ICBM tab page")
		driver.click_element(max(controls, key=lambda element: element.bounds.startX))

	steps.select_creative_tab(origin, tab_slot)
	report.check("the ICBM creative tab was opened", driver.screen_name() == harness_steps.CREATIVE_SCREEN,
			"tab page {}, slot {}".format(tab_page, tab_slot))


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
			select_icbm_tab(steps, harness_steps, harness, driver, origin, report)
			driver.screenshot("icbm_creative_tab_selected")

			positions = visible_item_positions(harness_steps, origin)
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
			report.note("creativeTabHoverScreenshots", captures)
			report.note("creativeTabSweep", {
				"tabPage": ICBM_TAB_INDEX // len(harness_steps.CREATIVE_TABS),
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