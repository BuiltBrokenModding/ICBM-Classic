package icbm.classic.content.blocks;

import icbm.classic.content.blocks.launcher.screen.TileLauncherScreen;
import icbm.classic.content.blocks.launcher.screen.gui.ContainerLaunchScreen;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static icbm.classic.content.blocks.InventoryScreenTestHelper.assertPlayerInventory;
import static icbm.classic.content.blocks.InventoryScreenTestHelper.assertSlot;
import static icbm.classic.content.blocks.InventoryScreenTestHelper.getPlayer;
import static icbm.classic.content.blocks.InventoryScreenTestHelper.tileWithInventory;

class LauncherScreenSlotLayoutTest {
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
    void laysOutSlotsForLauncherScreen() throws Exception {
        final ContainerLaunchScreen launcherScreen = new ContainerLaunchScreen(4, getPlayer(),
            tileWithInventory(TileLauncherScreen.class, "inventory", 1));

        assertSlot(launcherScreen, 0, 141, 47);
        assertPlayerInventory(launcherScreen, 1, 7, 84);
    }
}