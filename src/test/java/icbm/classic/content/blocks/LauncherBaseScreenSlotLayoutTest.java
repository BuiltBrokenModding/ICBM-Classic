package icbm.classic.content.blocks;

import icbm.classic.content.blocks.launcher.base.TileLauncherBase;
import icbm.classic.content.blocks.launcher.base.gui.ContainerLaunchBase;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static icbm.classic.content.blocks.InventoryScreenTestHelper.assertPlayerInventory;
import static icbm.classic.content.blocks.InventoryScreenTestHelper.assertSlot;
import static icbm.classic.content.blocks.InventoryScreenTestHelper.getPlayer;
import static icbm.classic.content.blocks.InventoryScreenTestHelper.tileWithInventory;

class LauncherBaseScreenSlotLayoutTest {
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
    void laysOutSlotsForLauncherBaseScreen() throws Exception {
        final ContainerLaunchBase launcherBase = new ContainerLaunchBase(3, getPlayer(),
            tileWithInventory(TileLauncherBase.class, "inventory", 2));

        assertSlot(launcherBase, 0, 88, 47);
        assertSlot(launcherBase, 1, 141, 47);
        assertPlayerInventory(launcherBase, 2, 7, 84);
    }
}