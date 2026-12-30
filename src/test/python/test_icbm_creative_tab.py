import unittest
from types import SimpleNamespace

from icbm_creative_tab import scrollbar_checkpoints, visible_item_positions


class CreativeTabLayoutTest(unittest.TestCase):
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
		self.assertEqual(69, positions[0])
		self.assertEqual(157, positions[-1])
		self.assertEqual(tuple(sorted(set(positions))), positions)


if __name__ == "__main__":
	unittest.main()