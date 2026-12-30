import unittest
from types import SimpleNamespace

from icbm_machine_screens import MACHINE_POSITION, MACHINE_SCREENS, exercise_machine


class MachineScreenTest(unittest.TestCase):
	def test_machine_cases_match_registered_screen_blocks(self):
		self.assertEqual(
			[
				("icbm:emp_tower_base", "GuiEMPTower"),
				("icbm:radar_screen", "GuiRadarStation"),
				("icbm:launcher_base", "GuiLauncherBase"),
				("icbm:launcher_screen", "GuiLauncherScreen"),
				("icbm:launcher_cruise", "GuiCruiseLauncher"),
			],
			[(machine.block_id, machine.screen) for machine in MACHINE_SCREENS],
		)

	def test_machine_case_right_clicks_and_cleans_up(self):
		class Steps:
			def __init__(self):
				self.commands = []
				self.driver = None

			def run_chat_command(self, command):
				self.commands.append(command)

			def close_screen(self):
				self.driver.screen = ""

		class Driver:
			def __init__(self):
				self.screen = ""
				self.screenshots = []
				self.harness = SimpleNamespace(clickMouseButton=lambda button, expected_position: (
					self.clicks.append((button, expected_position)) or SimpleNamespace(target=SimpleNamespace(
						type="block", identifier="icbm:emp_tower_base", blockX=0, blockY=4, blockZ=0))))
				self.clicks = []

			def wait_for_screen(self, screen, timeout):
				self.screen = screen
				return SimpleNamespace(screen=screen)

			def screen_name(self):
				return self.screen

			def screenshot(self, name):
				self.screenshots.append(name)
				path = SimpleNamespace(name=name + ".png", is_file=lambda: True,
						stat=lambda: SimpleNamespace(st_size=1))
				return path, b"png"

			def dump_screen(self, name):
				return name + ".json"

		steps = Steps()
		driver = Driver()
		steps.driver = driver
		report = SimpleNamespace(check=lambda *args: True, note=lambda *args: None)

		exercise_machine(MACHINE_SCREENS[0], steps, driver, report, "block")

		self.assertEqual([(1, None), (1, None)], driver.clicks)
		self.assertEqual(
			"/setblock {} icbm:emp_tower_base replace".format(" ".join(map(str, MACHINE_POSITION))),
			steps.commands[0],
		)
		self.assertEqual(
			"/setblock {} minecraft:air replace".format(" ".join(map(str, MACHINE_POSITION))),
			steps.commands[-1],
		)
		self.assertIn("emp_tower_base_open", driver.screenshots)
		self.assertIn("emp_tower_base_removed", driver.screenshots)

	def test_machine_case_cleans_up_when_gui_does_not_open(self):
		class Steps:
			def __init__(self):
				self.commands = []

			def run_chat_command(self, command):
				self.commands.append(command)

			def close_screen(self):
				pass

		class Driver:
			def __init__(self):
				self.harness = SimpleNamespace(clickMouseButton=lambda button, expected_position: None)

			def wait_for_screen(self, screen, timeout):
				if screen == "":
					return SimpleNamespace(screen="")
				raise TimeoutError("GUI did not open")

			def screen_name(self):
				return ""

			def screenshot(self, name):
				return SimpleNamespace(name=name + ".png", is_file=lambda: True,
						stat=lambda: SimpleNamespace(st_size=1)), b"png"

			def dump_screen(self, name):
				return name + ".json"

		steps = Steps()
		report = SimpleNamespace(check=lambda *args: True, note=lambda *args: None)

		with self.assertRaises(TimeoutError):
			exercise_machine(MACHINE_SCREENS[0], steps, Driver(), report, "block")

		self.assertEqual(
			"/setblock {} minecraft:air replace".format(" ".join(map(str, MACHINE_POSITION))),
			steps.commands[-1],
		)


if __name__ == "__main__":
	unittest.main()