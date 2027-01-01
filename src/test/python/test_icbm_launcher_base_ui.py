import unittest
from types import SimpleNamespace
from unittest.mock import patch

from testkit_fakes import fake_harness_client
from icbm_ui_smoke import container_slot_at, container_slot_description
from icbm_launcher_base_ui import (
	LAUNCHER_POSITION,
	STATE_OBJECTIVE,
	block_command,
	block_data_command,
	edit_integer_field,
	field_persistence_commands,
	field_texts,
	find_text_fields,
	item_in_launcher_slot,
	launcher_slot_contents,
	move_item,
	wait_for_field_texts,
	wait_for_item_move,
)


def text_screen(*texts):
	return SimpleNamespace(elements=[SimpleNamespace(className="icbm.TextInput",
		bounds=SimpleNamespace(startX=17 + index * 50, startY=17),
		content=None if text is None else SimpleNamespace(text=text)) for index, text in enumerate(texts)])


class LauncherBaseUiTest(unittest.TestCase):
	def setUp(self):
		modules = patch.dict("sys.modules", {"harness_client": fake_harness_client()})
		modules.start()
		self.addCleanup(modules.stop)

	def test_launcher_slot_snapshot_maps_machine_and_hotbar_positions(self):
		origin = (100, 50)
		positions = ((197, 106), (250, 106), (134, 201), (116, 201))
		item_keys = (None, None, "icbm:missile_explosive_condensed", "icbm:battery")
		slots = []
		for index, ((x, y), item_key) in enumerate(zip(positions, item_keys)):
			stack = None if item_key is None else SimpleNamespace(item=SimpleNamespace(key=item_key), count=1)
			slots.append(SimpleNamespace(index=index,
				bounds=SimpleNamespace(startX=x - 8, startY=y - 8, endX=x + 8, endY=y + 8), stack=stack))
		snapshot = SimpleNamespace(screen="GuiLauncherBase", slots=slots)

		contents = launcher_slot_contents(snapshot, origin)

		self.assertIsNone(item_in_launcher_slot(contents, "missile"))
		self.assertIsNone(item_in_launcher_slot(contents, "battery"))
		self.assertEqual("icbm:missile_explosive_condensed", item_in_launcher_slot(contents, "missileSource"))
		self.assertEqual("icbm:battery", item_in_launcher_slot(contents, "batterySource"))

	def test_container_slot_snapshot_matches_position_and_reports_stack(self):
		slot = SimpleNamespace(
			index=4,
			bounds=SimpleNamespace(startX=20, startY=30, endX=36, endY=46),
			stack=SimpleNamespace(item=SimpleNamespace(key="icbm:battery"), count=1),
		)
		snapshot = SimpleNamespace(screen="GuiLauncherBase", slots=[slot])

		self.assertIs(slot, container_slot_at(snapshot, (28, 38)))
		self.assertIsNone(container_slot_at(snapshot, (36, 38)))
		self.assertEqual({"index": 4, "item": "icbm:battery", "count": 1}, container_slot_description(slot))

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

	def test_field_texts_reports_each_field_and_missing_content(self):
		self.assertEqual(("16", "", None), field_texts(text_screen("16", "", None)))

	def test_wait_for_field_texts_polls_until_the_screen_shows_the_values(self):
		screens = [text_screen("3"), text_screen("16")]
		harness = SimpleNamespace(getScreen=lambda: screens.pop(0))

		with patch("icbm_launcher_base_ui.time.sleep"):
			texts = wait_for_field_texts(harness, ("16",))

		self.assertEqual(("16",), texts)

	def test_wait_for_field_texts_returns_the_last_values_when_they_never_match(self):
		harness = SimpleNamespace(getScreen=lambda: text_screen("3"))

		self.assertEqual(("3",), wait_for_field_texts(harness, ("16",), timeout=0))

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

	def test_move_item_clicks_the_source_and_then_the_destination(self):
		class Harness:
			def __init__(self):
				self.actions = []

			def setMousePosition(self, x, y, wait_millis):
				self.actions.append(("move", x, y))

			def clickMouseButton(self, button, position, wait_millis):
				self.actions.append(("click", button, position))

		harness = Harness()
		position = lambda x, y: (x, y)

		move_item(harness, (20, 30), (40, 50), position)

		self.assertEqual(
			[("move", 20, 30), ("click", 0, (20, 30)), ("move", 40, 50), ("click", 0, (40, 50))],
			harness.actions,
		)

	def test_wait_for_item_move_polls_until_the_item_reaches_the_destination(self):
		item = {"item": "icbm:battery"}
		empty = {"item": None}
		snapshots = [{"source": empty, "destination": empty}, {"source": empty, "destination": item}]
		harness = SimpleNamespace(getContainerSlots=lambda: None)

		with patch("icbm_launcher_base_ui.launcher_slot_contents", side_effect=snapshots), \
				patch("icbm_launcher_base_ui.time.sleep"):
			state = wait_for_item_move(harness, (0, 0), "source", "destination", "icbm:battery")

		self.assertEqual(item, state["destination"])

	def test_block_command_uses_the_single_launcher_position(self):
		self.assertEqual((0, 4, 0), LAUNCHER_POSITION)
		self.assertEqual("/setblock 0 4 0 icbm:launcher_base replace", block_command("icbm:launcher_base"))
		self.assertEqual("/setblock 0 4 0 minecraft:air replace", block_command("minecraft:air"))
		self.assertEqual("/data get block 0 4 0", block_data_command())

	def test_state_commands_fit_in_the_chat_box(self):
		for command in field_persistence_commands(STATE_OBJECTIVE):
			self.assertLessEqual(len(command), 256, command)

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