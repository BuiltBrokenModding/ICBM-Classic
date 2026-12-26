package icbm.classic.content.blocks;

import icbm.classic.content.blocks.launcher.screen.BlockLaunchScreen;
import icbm.classic.content.blocks.launcher.screen.TileLauncherScreen;
import icbm.classic.content.blocks.launcher.screen.gui.ContainerLaunchScreen;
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

class LauncherScreenInteractionTest {
    @BeforeAll
    static void setUp() throws Exception {
        InventoryScreenTestHelper.setUp("LAUNCHER_SCREEN");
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
        assertOpensMenu(new BlockLaunchScreen(properties()), mock(TileLauncherScreen.class));
    }

    @Test
    void shiftClickMovesValidItemsToAndFromMachineInventory() throws Exception {
        final InventoryWithSlots inventory = inventoryAcceptingDiamondAtSlot(1, 0);
        final PlayerEntity player = getPlayer();
        final ContainerLaunchScreen container = new ContainerLaunchScreen(4, player,
            tileWithInventory(TileLauncherScreen.class, "inventory", inventory));

        assertShiftClickRoundTrip(container, inventory, player, 1, 0);
    }
}