# Container Menu and Inventory Practices

This guide is for everyone changing container menus, their backing inventories, or inventory-screen layouts in ICBM Classic, including human contributors and coding agents. It records conventions used by menus such as `ContainerLaunchBase`, `ContainerCruiseLauncher`, `ContainerEMPTower`, `ContainerRadarStation`, and `ContainerLaunchScreen`.

## Slot indexes and transfer ranges

- A menu slot index is its position in the menu's ordered slot list. A backing-inventory index is the index passed to the inventory or item handler. They may differ; use distinct, clearly named constants when they do.
- Give machine slots `private static final int` indexes named for their purpose, such as `MISSILE_SLOT_INDEX` or `BATTERY_SLOT_INDEX`. Use these names when adding or retrieving menu slots and when defining transfer ranges.
- Name the player-inventory start index, slot count, and end index. Derive related boundaries from the preceding slot or count rather than repeating numeric literals. For the standard player inventory, account for its 27 main-inventory slots and 9 hotbar slots.
- Keep `mergeItemStack` ranges end-exclusive: the start is included and the end is not. Use a clearly named exclusive end index so the intended range is easy to review.
- When changing slot order or inventory size, update slot construction, transfer logic, and the relevant tests together. Check both directions of shift-click transfer and the boundary between machine and player slots.

`ContainerLaunchBase` is the reference example. Its two machine slots and the player inventory range are named, and each boundary is derived from the previous one:

```java
private static final int MISSILE_SLOT_INDEX = 0;
private static final int BATTERY_SLOT_INDEX = MISSILE_SLOT_INDEX + 1;
private static final int PLAYER_INVENTORY_START_SLOT_INDEX = BATTERY_SLOT_INDEX + 1;
private static final int PLAYER_INVENTORY_SLOT_COUNT = 36;
private static final int PLAYER_INVENTORY_END_SLOT_INDEX_EXCLUSIVE = PLAYER_INVENTORY_START_SLOT_INDEX + PLAYER_INVENTORY_SLOT_COUNT;
```

The shared `ContainerBase` (in `icbm.classic.prefab.gui`) adds the player inventory with `addPlayerInventory(player, x, y)`; the default overload uses `8, 84`. Pass explicit offsets only when a screen's artwork needs them.

## Screen layout

- Keep screen pixel coordinates distinct from slot indexes; a coordinate must never reuse a slot-index constant.
- Use descriptive constants for non-default or derived player-inventory offsets passed to `addPlayerInventory`, and for machine-slot coordinates that are non-obvious or reused. Preserve the existing layout unless the UI change intentionally calls for different positions.
- When changing offsets or slot positions, update the corresponding screen-layout test so it verifies the visible menu arrangement.

## Focused tests

- Follow the general test-first, naming, and test-scope guidance in [Test Writing Practices](testing.md).
- Keep each menu's tests focused on that menu. Place them with the related tile or menu tests rather than combining unrelated screens in one broad test class. The current interaction and slot-layout tests (for example `LauncherBaseInteractionTest` and `LauncherBaseScreenSlotLayoutTest`) sit together in `src/test/java/icbm/classic/content/blocks`; new menu tests should go in the package of the menu or tile they cover, and the existing ones can move there when they are next changed.
- Put reusable setup and assertions in a shared test helper (`InventoryScreenTestHelper` and `GuiInteractionTestHelper` today); keep each screen's expected slots and behavior explicit in its own test.
- Cover the menu-specific slot layout and transfer behavior affected by a change. Follow the repository's test-first workflow in `AGENTS.md` for behavior changes.
