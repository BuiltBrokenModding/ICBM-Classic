package icbm.classic.content.blocks;

import icbm.classic.content.blocks.launcher.cruise.TileCruiseLauncher;
import icbm.classic.content.blocks.launcher.cruise.gui.ContainerCruiseLauncher;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static icbm.classic.content.blocks.InventoryScreenTestHelper.assertPlayerInventory;
import static icbm.classic.content.blocks.InventoryScreenTestHelper.assertSlot;
import static icbm.classic.content.blocks.InventoryScreenTestHelper.getPlayer;
import static icbm.classic.content.blocks.InventoryScreenTestHelper.tileWithInventory;

class CruiseLauncherScreenSlotLayoutTest {
    @BeforeAll
    static void setUp() throws Exception {
        InventoryScreenTestHelper.setUp("LAUNCHER_CRUISE");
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
    void laysOutSlotsForCruiseLauncherScreen() throws Exception {
        final ContainerCruiseLauncher cruiseLauncher = new ContainerCruiseLauncher(5, getPlayer(),
            tileWithInventory(TileCruiseLauncher.class, "inventory", 2));

        assertSlot(cruiseLauncher, 0, 88, 47);
        assertSlot(cruiseLauncher, 1, 141, 47);
        assertPlayerInventory(cruiseLauncher, 2, 7, 84);
    }
}