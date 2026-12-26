package icbm.classic.content.blocks;

import icbm.classic.content.blocks.radarstation.BlockRadarStation;
import icbm.classic.content.blocks.radarstation.TileRadarStation;
import icbm.classic.content.blocks.radarstation.gui.ContainerRadarStation;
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
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class RadarStationInteractionTest {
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
    void blockAdvertisesItsTileEntity() {
        final BlockRadarStation block = new BlockRadarStation(properties());
        assertTrue(block.hasTileEntity(block.getDefaultState()));
    }

    @Test
    void rightClickOpensItsGui() {
        assertOpensMenu(new BlockRadarStation(properties()), mock(TileRadarStation.class));
    }

    @Test
    void shiftClickMovesValidItemsToAndFromMachineInventory() {
        final InventoryWithSlots inventory = inventoryAcceptingDiamondAtSlot(1, 0);
        final TileRadarStation tile = mock(TileRadarStation.class);
        when(tile.getInventory()).thenReturn(inventory);
        final PlayerEntity player = getPlayer();
        final ContainerRadarStation container = new ContainerRadarStation(2, player, tile);

        assertShiftClickRoundTrip(container, inventory, player, 1, 0);
    }
}