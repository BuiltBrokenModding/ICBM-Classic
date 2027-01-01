#!/usr/bin/env python3
"""Place each GUI-bearing ICBM machine in the dedicated UI world and verify its screen opens."""

import sys
from dataclasses import dataclass

import icbm_ui_smoke


TEST_NAME = "icbm_machine_screens"
VIDEO_NAME = TEST_NAME
MACHINE_POSITION = (0, 4, 0)
PLAYER_VIEW_COMMAND = "/tp @s 0.5 4 3.5 180 20"
IN_WORLD_SCREEN = ""
RIGHT_MOUSE_BUTTON = 1
SCREEN_OPEN_TIMEOUT = 15
SCREEN_CLOSE_TIMEOUT = 15
CLEANUP_VERIFY_TIMEOUT = 3


@dataclass(frozen=True)
class MachineScreen:
	name: str
	block_id: str
	screen: str


MACHINE_SCREENS = (
	MachineScreen("emp_tower_base", "icbm:emp_tower_base", "GuiEMPTower"),
	MachineScreen("generator", "icbm:generator", "GuiGenerator"),
	MachineScreen("radar_screen", "icbm:radar_screen", "GuiRadarStation"),
	MachineScreen("launcher_base", "icbm:launcher_base", "GuiLauncherBase"),
	MachineScreen("launcher_screen", "icbm:launcher_screen", "GuiLauncherScreen"),
	MachineScreen("launcher_cruise", "icbm:launcher_cruise", "GuiCruiseLauncher"),
)


def block_command(block_id):
	x, y, z = MACHINE_POSITION
	return "/setblock {} {} {} {} replace".format(x, y, z, block_id)


def screenshot_is_saved(path):
	return path.is_file() and path.stat().st_size > 0


def right_click_target(driver):
	return icbm_ui_smoke.harness_action(driver.harness.clickMouseButton, "clickMouseButton",
			RIGHT_MOUSE_BUTTON, None).mouseButton


def target_matches_machine(click_result, machine, block_target_type):
	target = click_result.target
	return (target is not None and target.type == block_target_type and target.identifier == machine.block_id
			and (target.blockX, target.blockY, target.blockZ) == MACHINE_POSITION)


def exercise_machine(machine, steps, driver, report, block_target_type, block_query, describe_screen):
	try:
		steps.run_chat_command(block_command(machine.block_id))
		placed_block = icbm_ui_smoke.wait_for_block(driver.harness, block_query, machine.block_id)
		placed_path, _ = driver.screenshot("{}_placed".format(machine.name))
		report.check("{} was placed in the test world".format(machine.name),
				screenshot_is_saved(placed_path), str(placed_path))
		report.check("the {} block ID was confirmed at its test position".format(machine.name),
				icbm_ui_smoke.block_matches(placed_block, machine.block_id), str(placed_block))

		click_result = right_click_target(driver)
		opened = driver.wait_for_screen(machine.screen, timeout=SCREEN_OPEN_TIMEOUT)
		driver.dump_screen("{}_screen".format(machine.name))
		opened_path, _ = driver.screenshot("{}_open".format(machine.name))
		report.check("right-click targets the {} block".format(machine.name),
			target_matches_machine(click_result, machine, block_target_type), str(click_result.target))
		report.check("right-click opens the {} screen".format(machine.name), opened.screen == machine.screen,
				"{}; click result {}".format(opened.screen, click_result))
		report.check("the {} open-screen screenshot was saved".format(machine.name),
				screenshot_is_saved(opened_path), str(opened_path))
		report.note("{}_screen".format(machine.name), {
			"block": machine.block_id,
			"position": list(MACHINE_POSITION),
			"screen": opened.screen,
			"screenDetails": describe_screen(opened),
			"rightClickTarget": str(click_result.target),
			"screenshot": opened_path.name,
		})
	finally:
		try:
			if driver.screen_name() != IN_WORLD_SCREEN:
				steps.close_screen()
				driver.wait_for_screen(IN_WORLD_SCREEN, timeout=SCREEN_CLOSE_TIMEOUT)
		finally:
			steps.run_chat_command(block_command("minecraft:air"))
			still_in_world = driver.wait_for_screen(IN_WORLD_SCREEN, timeout=CLEANUP_VERIFY_TIMEOUT)
			removed_block = icbm_ui_smoke.wait_for_block(driver.harness, block_query, "minecraft:air")
			removed_path, _ = driver.screenshot("{}_removed".format(machine.name))
			report.check("the {} block was removed after its screen check".format(machine.name),
				icbm_ui_smoke.block_matches(removed_block, "minecraft:air"), str(removed_block))
			report.check("the world screen remained open after {} cleanup".format(machine.name),
				still_in_world.screen == IN_WORLD_SCREEN, still_in_world.screen)
			report.check("the {} cleanup screenshot was saved".format(machine.name),
				screenshot_is_saved(removed_path), str(removed_path))


def make_machine_screen_check(harness_steps, game_directory):
	from harness_driver import describe_screen
	from testkit_harness.ttypes import BlockPosition, BlockQuery, MouseTargetType

	block_query = BlockQuery(position=BlockPosition(*MACHINE_POSITION))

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
			steps.run_chat_command(icbm_ui_smoke.CLEAR_NEARBY_ENTITIES_COMMAND)
			driver.screenshot("machine_screen_test_view_calibration")
			report.note("machineTestPosition", {"block": list(MACHINE_POSITION), "viewCommand": PLAYER_VIEW_COMMAND})

			for machine in MACHINE_SCREENS:
				try:
					exercise_machine(machine, steps, driver, report, MouseTargetType.BLOCK, block_query,
							describe_screen)
				except Exception as error:
					report.fail_with_exception("the {} screen check completed".format(machine.name), error)
					if driver.screen_name() != IN_WORLD_SCREEN:
						raise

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
					report.fail_with_exception("the machine-screen video was finalized", error)
			icbm_ui_smoke.copy_game_log(game_directory, container.output_directory, report)

	return check


def main(argv=None):
	return icbm_ui_smoke.main(argv, check_factory=make_machine_screen_check, test_name=TEST_NAME)


if __name__ == "__main__":
	try:
		sys.exit(main())
	except (OSError, RuntimeError, icbm_ui_smoke.subprocess.SubprocessError) as error:
		print("ICBM machine-screen test failed: {}".format(error), file=sys.stderr)
		sys.exit(1)