package icbm.classic.content.blocks;

import icbm.classic.content.blocks.emptower.TileEMPTower;
import icbm.classic.content.blocks.emptower.gui.ContainerEMPTower;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static icbm.classic.content.blocks.InventoryScreenTestHelper.assertPlayerInventory;
import static icbm.classic.content.blocks.InventoryScreenTestHelper.assertSlot;
import static icbm.classic.content.blocks.InventoryScreenTestHelper.getPlayer;
import static icbm.classic.content.blocks.InventoryScreenTestHelper.tileWithInventory;

class InventoryScreenSlotLayoutTest {
    @BeforeAll
    static void setUp() throws Exception {
        InventoryScreenTestHelper.setUp("EMP_TOWER_BASE");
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
    void laysOutSlotsForEMPTowerScreen() throws Exception {
        final ContainerEMPTower empTower = new ContainerEMPTower(1, getPlayer(),
            tileWithInventory(TileEMPTower.class, "inventory", 1));

        assertSlot(empTower, 0, 141, 47);
        assertPlayerInventory(empTower, 1, 7, 84);
    }
}