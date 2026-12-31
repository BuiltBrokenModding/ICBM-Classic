package icbm.classic.content.blocks;

import icbm.classic.content.blocks.launcher.base.BlockLauncherBase;
import icbm.classic.content.blocks.launcher.base.TileLauncherBase;
import icbm.classic.content.blocks.launcher.base.gui.ContainerLaunchBase;
import icbm.classic.prefab.inventory.InventoryWithSlots;
import net.minecraft.entity.player.PlayerEntity;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static icbm.classic.content.blocks.GuiInteractionTestHelper.assertOpensMenu;
import static icbm.classic.content.blocks.GuiInteractionTestHelper.properties;
import static icbm.classic.content.blocks.InventoryScreenTestHelper.assertShiftClickRoundTrip;
import static icbm.classic.content.blocks.InventoryScreenTestHelper.getPlayer;
import static icbm.classic.content.blocks.InventoryScreenTestHelper.inventoryAcceptingDiamondAtSlot;
import static icbm.classic.content.blocks.InventoryScreenTestHelper.tileWithInventory;
import static org.mockito.Mockito.mock;

class LauncherBaseInteractionTest {
    @BeforeAll
    static void setUp() throws Exception {
        InventoryScreenTestHelper.setUp("LAUNCHER_BASE");
    }

    @AfterEach
    void cleanUp() {
        InventoryScreenTestHelper.cleanUp();
    }

    @AfterAll
    static void tearDown() {
        InventoryScreenTestHelper.tearDown();
    }

    @Test
    void rightClickOpensItsGui() {
        assertOpensMenu(new BlockLauncherBase(properties()), mock(TileLauncherBase.class));
    }

    @Test
    void shiftClickMovesValidItemsToAndFromMachineInventory() throws Exception {
        final InventoryWithSlots inventory = inventoryAcceptingDiamondAtSlot(2, 1);
        final PlayerEntity player = getPlayer();
        final ContainerLaunchBase container = new ContainerLaunchBase(3, player,
            tileWithInventory(TileLauncherBase.class, "inventory", inventory));

        assertShiftClickRoundTrip(container, inventory, player, 2, 1);
    }

    @Test
    void shiftClickMovesValidItemsToAndFromMissileSlot() throws Exception {
        final InventoryWithSlots inventory = inventoryAcceptingDiamondAtSlot(2, 0);
        final PlayerEntity player = getPlayer();
        final ContainerLaunchBase container = new ContainerLaunchBase(3, player,
            tileWithInventory(TileLauncherBase.class, "inventory", inventory));

        assertShiftClickRoundTrip(container, inventory, player, 2, 0);
    }
}