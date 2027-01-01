import unittest
from types import SimpleNamespace
from unittest.mock import patch

from icbm_creative_tab import (capture_hover_screenshots, creative_slot_contents, foreign_item_keys,
		scrollbar_checkpoints, select_icbm_tab, visible_item_positions)
from testkit_fakes import fake_harness_client


class CreativeTabLayoutTest(unittest.TestCase):
	def test_capture_hover_screenshots_records_each_position(self):
		class Harness:
			def __init__(self):
				self.actions = []
				self.slot_snapshots = 0

			def setMousePosition(self, x, y, wait_millis):
				self.actions.append(("move", x, y))

			def sendMouseButtonEvent(self, button, action, position, wait_millis):
				self.actions.append((action, button, position))

			def getContainerSlots(self):
				self.slot_snapshots += 1
				return SimpleNamespace(screen="CreativeScreen", slots=[
					SimpleNamespace(index=index, bounds=SimpleNamespace(startX=x - 8, startY=y - 8,
						endX=x + 8, endY=y + 8), stack=None)
					for index, (x, y) in enumerate(positions)
				])

		class Driver:
			def __init__(self):
				self.actions = []
				self.harness = Harness()

			def move_to(self, x, y):
				self.actions.append(("move", x, y))

			def screenshot(self, image_name):
				self.actions.append(("screenshot", image_name))
				return SimpleNamespace(name=image_name + ".png"), b"png"

		driver = Driver()
		positions = ((118, 77), (136, 77), (118, 95))
		checkpoints = (75, 172)
		mouse_button_action = SimpleNamespace(PRESS="press", RELEASE="release")
		mouse_position = lambda x, y: (x, y)
		with patch.dict("sys.modules", {"harness_client": fake_harness_client()}), \
				patch("icbm_creative_tab.time.sleep") as sleep:
			captures = capture_hover_screenshots(driver, (100, 50), positions, checkpoints,
					mouse_button_action, mouse_position)

		self.assertEqual(6, len(captures))
		self.assertEqual(2, driver.harness.slot_snapshots)
		self.assertEqual(7, sleep.call_count)
		self.assertEqual(
			[
				("move", 280, 75),
				("press", 0, (280, 75)),
				("move", 280, 172),
				("release", 0, None),
			],
			driver.harness.actions,
		)
		self.assertEqual(
			[
				"icbm_creative_tab_scroll_00_row_00_column_00.png",
				"icbm_creative_tab_scroll_00_row_00_column_01.png",
				"icbm_creative_tab_scroll_00_row_00_column_02.png",
				"icbm_creative_tab_scroll_01_row_00_column_00.png",
				"icbm_creative_tab_scroll_01_row_00_column_01.png",
				"icbm_creative_tab_scroll_01_row_00_column_02.png",
			],
			[capture["screenshot"] for capture in captures],
		)
		self.assertEqual([0, 0, 0, 1, 1, 1], [capture["scrollCheckpoint"] for capture in captures])
		self.assertEqual([0, 0, 0, 0, 0, 0], [capture["gridRow"] for capture in captures])
		self.assertEqual([0, 1, 2, 0, 1, 2], [capture["gridColumn"] for capture in captures])
		self.assertTrue(all(capture["slotFound"] for capture in captures))
		self.assertEqual([None] * 6, [capture["itemKey"] for capture in captures])

	def test_creative_slot_snapshot_reports_registry_item_ids_by_position(self):
		position = (118, 77)
		snapshot = SimpleNamespace(screen="CreativeScreen", slots=[SimpleNamespace(
			index=0,
			bounds=SimpleNamespace(startX=110, startY=69, endX=126, endY=85),
			stack=SimpleNamespace(item=SimpleNamespace(key="icbm:launcher_base"), count=1),
		)])

		self.assertEqual(
			({"position": [118, 77], "slotFound": True, "slotIndex": 0,
				"itemKey": "icbm:launcher_base", "itemCount": 1},),
			creative_slot_contents(snapshot, (position,)),
		)

	def test_select_icbm_tab_uses_the_tab_id_and_confirms_the_selection(self):
		tab = SimpleNamespace(id="itemGroup.icbm", name="ICBM", page=1)
		requested = []
		checks = []
		steps = SimpleNamespace(select_creative_tab=lambda name: requested.append(name) or tab)
		harness = SimpleNamespace(getCreativeTabs=lambda: SimpleNamespace(selectedTabId="itemGroup.icbm"))
		report = SimpleNamespace(check=lambda description, condition, detail="": checks.append(condition),
			note=lambda key, value: None)

		self.assertIs(tab, select_icbm_tab(steps, harness, report))
		self.assertEqual(["itemGroup.icbm"], requested)
		self.assertEqual([True], checks)

	def test_foreign_item_keys_ignores_empty_slots_and_icbm_items(self):
		entries = [{"itemKey": None}, {"itemKey": "icbm:battery"}, {"itemKey": "minecraft:stone"}]

		self.assertEqual(["minecraft:stone"], foreign_item_keys(entries))

	def test_visible_item_positions_cover_the_creative_grid(self):
		harness_steps = SimpleNamespace(
			FIRST_ITEM_SLOT=(9, 18),
			slot_center=lambda left, top, first, column, row: (
				left + first[0] + column * 18 + 9,
				top + first[1] + row * 18 + 9,
			),
		)

		positions = visible_item_positions(harness_steps, (100, 50))

		self.assertEqual(45, len(positions))
		self.assertEqual((118, 77), positions[0])
		self.assertEqual((262, 149), positions[-1])
		self.assertEqual(45, len(set(positions)))

	def test_scrollbar_checkpoints_cover_the_full_track(self):
		positions = scrollbar_checkpoints((100, 50))

		self.assertEqual(11, len(positions))
		self.assertEqual(75, positions[0])
		self.assertEqual(172, positions[-1])
		self.assertEqual(tuple(sorted(set(positions))), positions)


if __name__ == "__main__":
	unittest.main()