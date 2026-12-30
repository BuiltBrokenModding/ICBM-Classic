import unittest
from types import SimpleNamespace

from icbm_launcher_base_ui import (
	LAUNCHER_POSITION,
	block_command,
	block_data_command,
	drag_item,
	edit_integer_field,
	field_persistence_commands,
	find_text_fields,
	shift_click,
)


class LauncherBaseUiTest(unittest.TestCase):
	def test_text_fields_are_sorted_in_screen_order(self):
		fields = [
			SimpleNamespace(className="icbm.TextInput", bounds=SimpleNamespace(startX=127, startY=17)),
			SimpleNamespace(className="icbm.TextInput", bounds=SimpleNamespace(startX=17, startY=33)),
			SimpleNamespace(className="icbm.TextInput", bounds=SimpleNamespace(startX=17, startY=17)),
			SimpleNamespace(className="icbm.TextInput", bounds=SimpleNamespace(startX=82, startY=17)),
			SimpleNamespace(className="minecraft.Button", bounds=SimpleNamespace(startX=1, startY=1)),
		]

		self.assertEqual(
			[(17, 17), (82, 17), (127, 17), (17, 33)],
			[(field.bounds.startX, field.bounds.startY) for field in find_text_fields(
				SimpleNamespace(elements=fields))],
		)

	def test_integer_field_replaces_the_default_value(self):
		class Driver:
			def __init__(self):
				self.actions = []

			def click_at(self, x, y):
				self.actions.append(("click", x, y))

			def press(self, key):
				self.actions.append(("press", key))

			def type_text(self, text):
				self.actions.append(("type", text))

		field = SimpleNamespace(bounds=SimpleNamespace(startX=17, startY=17, endX=47, endY=29))
		driver = Driver()

		edit_integer_field(driver, field, default_value=-1, new_value=24)

		self.assertEqual(
			[("click", 45, 23), ("press", 269), ("press", 259), ("press", 259), ("type", "24")],
			driver.actions,
		)

	def test_drag_item_releases_mouse_after_moving_between_slots(self):
		class Harness:
			def __init__(self):
				self.actions = []

			def setMousePosition(self, x, y):
				self.actions.append(("move", x, y))

			def sendMouseButtonEvent(self, button, action, position):
				self.actions.append(("mouse", button, action, position))

		harness = Harness()
		actions = SimpleNamespace(PRESS=1, RELEASE=2)
		position = lambda x, y: (x, y)

		drag_item(harness, (20, 30), (40, 50), actions, position)

		self.assertEqual(
			[("move", 20, 30), ("mouse", 0, 1, (20, 30)), ("move", 40, 50), ("mouse", 0, 2, None)],
			harness.actions,
		)

	def test_shift_click_holds_and_releases_shift_around_mouse_click(self):
		class Harness:
			def __init__(self):
				self.actions = []

			def setMousePosition(self, x, y):
				self.actions.append(("move", x, y))

			def sendKeyEvent(self, key, action, modifiers):
				self.actions.append(("key", key, action, modifiers))

			def clickMouseButton(self, button, position):
				self.actions.append(("click", button, position))

		harness = Harness()
		key_actions = SimpleNamespace(PRESS=1, RELEASE=2)
		position = lambda x, y: (x, y)

		shift_click(harness, (70, 80), key_actions, position)

		self.assertEqual(
			[("move", 70, 80), ("key", 340, 1, 0), ("click", 0, (70, 80)), ("key", 340, 2, 0)],
			harness.actions,
		)

	def test_block_command_uses_the_single_launcher_position(self):
		self.assertEqual((0, 4, 0), LAUNCHER_POSITION)
		self.assertEqual("/setblock 0 4 0 icbm:launcher_base replace", block_command("icbm:launcher_base"))
		self.assertEqual("/setblock 0 4 0 minecraft:air replace", block_command("minecraft:air"))
		self.assertEqual("/data get block 0 4 0", block_data_command())

	def test_state_check_requires_expected_fields_and_empty_machine_slots(self):
		self.assertEqual(
			[
				"/scoreboard objectives add icbmUiTest dummy",
				"/execute store result score #lock icbmUiTest run data get block 0 4 0 lock_height",
				"/execute store result score #group icbmUiTest run data get block 0 4 0 group_id",
				"/execute store result score #index icbmUiTest run data get block 0 4 0 group_index",
				"/execute store result score #delay icbmUiTest run data get block 0 4 0 firing_delay",
				"/scoreboard players set #items0 icbmUiTest 1",
				"/execute unless data block 0 4 0 inventory.Items[0] run scoreboard players set #items0 icbmUiTest 0",
				"/scoreboard players set #items1 icbmUiTest 1",
				"/execute unless data block 0 4 0 inventory.Items[1] run scoreboard players set #items1 icbmUiTest 0",
				"/execute if score #lock icbmUiTest matches 16 if score #group icbmUiTest matches 7 "
				"if score #index icbmUiTest matches 2 if score #delay icbmUiTest matches 10 "
				"if score #items0 icbmUiTest matches 0 if score #items1 icbmUiTest matches 0 "
				"run setblock 0 4 0 minecraft:air",
			],
			field_persistence_commands("icbmUiTest"),
		)


if __name__ == "__main__":
	unittest.main()