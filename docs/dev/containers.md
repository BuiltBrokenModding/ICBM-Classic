# Container Menu and Inventory Practices

This guide is for everyone changing container menus, their backing inventories, or inventory-screen layouts in ICBM Classic, including human contributors and coding agents. It covers the menus `ContainerLaunchBase`, `ContainerCruiseLauncher`, `ContainerEMPTower`, `ContainerRadarStation`, and `ContainerLaunchScreen`.

The container rules, including how to avoid magic numbers for slots, live in `minecraft/forge/1.14/containers.md` of the shared Minecraft-Modding-Guidance repository (see [Shared guidelines](README.md#shared-guidelines)). Read them first. This page only records what is specific to ICBM Classic. If the two ever disagree, this page wins for this project. Menu tests follow [Test Writing Practices](testing.md).

## Base class

The shared `ContainerBase` (in `icbm.classic.prefab.gui`) adds the player inventory with `addPlayerInventory(player, x, y)`; the default overload uses `8, 84`. Pass explicit offsets only when a screen's artwork needs them.

## Tests in this project

The current interaction and slot-layout tests (for example `LauncherBaseInteractionTest` and `LauncherBaseScreenSlotLayoutTest`) sit together in `src/test/java/icbm/classic/content/blocks`. New menu tests should go in the package of the menu or tile they cover, and the existing ones can move there when they are next changed.

Shared setup and assertions live in `InventoryScreenTestHelper` and `GuiInteractionTestHelper` today; keep each screen's expected slots and behavior explicit in its own test. Follow the repository's test-first workflow in `AGENTS.md` for behavior changes.
