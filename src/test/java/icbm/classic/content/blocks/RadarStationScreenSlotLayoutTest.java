package icbm.classic.content.blocks;

import icbm.classic.content.blocks.radarstation.TileRadarStation;
import icbm.classic.content.blocks.radarstation.gui.ContainerRadarStation;
import icbm.classic.prefab.inventory.InventoryWithSlots;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static icbm.classic.content.blocks.InventoryScreenTestHelper.assertPlayerInventory;
import static icbm.classic.content.blocks.InventoryScreenTestHelper.assertSlot;
import static icbm.classic.content.blocks.InventoryScreenTestHelper.getPlayer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class RadarStationScreenSlotLayoutTest {
    @BeforeAll
    static void setUp() throws Exception {
        InventoryScreenTestHelper.setUp("RADAR_STATION");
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
    void laysOutSlotsForRadarStationScreen() {
        final TileRadarStation radarTile = mock(TileRadarStation.class);
        when(radarTile.getInventory()).thenReturn(new InventoryWithSlots(1));
        final ContainerRadarStation radarStation = new ContainerRadarStation(2, getPlayer(), radarTile);

        assertSlot(radarStation, 0, 141, 47);
        assertPlayerInventory(radarStation, 1, 7, 102);
    }
}