package icbm.classic.prefab.gui;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.IInventory;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collection;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.withSettings;
import static org.mockito.Mockito.when;

class ContainerBaseTest {

    @Test
    void addsThreeRowsAndHotbarAtRequestedPosition() throws ReflectiveOperationException {
        final PlayerEntity player = playerWithInventory();
        final ContainerBase<Object> container = new ContainerBase<>(null, 1, mock(IInventory.class));

        container.addPlayerInventory(player, 7, 84);

        assertEquals(36, container.inventorySlots.size());
        assertEquals(7, container.getSlot(0).xPos);
        assertEquals(84, container.getSlot(0).yPos);
        assertEquals(151, container.getSlot(26).xPos);
        assertEquals(120, container.getSlot(26).yPos);
        assertEquals(7, container.getSlot(27).xPos);
        assertEquals(142, container.getSlot(27).yPos);
        assertEquals(151, container.getSlot(35).xPos);
    }

    @Test
    void registersPlayerUsingInventoryWhenAddingPlayerSlots() throws ReflectiveOperationException {
        final PlayerEntity player = playerWithInventory();
        final Collection<PlayerEntity> players = new ArrayList<>();
        final IInventory inventory = mock(IInventory.class, withSettings().extraInterfaces(IPlayerUsing.class));
        when(((IPlayerUsing) inventory).getPlayersUsing()).thenReturn(players);
        final ContainerBase<Object> container = new ContainerBase<>(null, 1, inventory);

        container.addPlayerInventory(player, 8, 84);

        assertTrue(players.contains(player));
    }

    @Test
    void delegatesInteractionChecksToInventory() {
        final PlayerEntity player = mock(PlayerEntity.class);
        final IInventory inventory = mock(IInventory.class);
        final ContainerBase<Object> container = new ContainerBase<>(null, 1, inventory);
        when(inventory.isUsableByPlayer(player)).thenReturn(true, false);

        assertTrue(container.canInteractWith(player));
        assertFalse(container.canInteractWith(player));
    }

    @Test
    void restrictsTileInteractionToFourBlocksFromBlockCenter() {
        final PlayerEntity player = mock(PlayerEntity.class);
        final TileEntity tile = mock(TileEntity.class);
        when(tile.getPos()).thenReturn(new BlockPos(10, 20, 30));
        when(player.getDistanceSq(10.5, 20.5, 30.5)).thenReturn(16.0, 16.01);
        final ContainerBase<TileEntity> container = new ContainerBase<>(null, 1, player, tile);

        assertTrue(container.canInteractWith(player));
        assertFalse(container.canInteractWith(player));
    }

    @Test
    void registersPlayerAsUsingHost() {
        final PlayerEntity player = mock(PlayerEntity.class);
        final TrackingHost host = new TrackingHost();
        final ContainerBase<TrackingHost> container = new ContainerBase<>(null, 1, player, host);

        assertSame(host, container.getHost());
        assertTrue(host.players.contains(player));
    }

    @Test
    void allowsInteractionWhenThereIsNoInventoryOrTileHost() {
        final ContainerBase<Object> container = new ContainerBase<>(null, 1, mock(PlayerEntity.class), new Object());

        assertTrue(container.canInteractWith(mock(PlayerEntity.class)));
    }

    private static PlayerEntity playerWithInventory() throws ReflectiveOperationException {
        final PlayerEntity player = mock(PlayerEntity.class);
        final Field inventoryField = PlayerEntity.class.getDeclaredField("inventory");
        inventoryField.setAccessible(true);
        inventoryField.set(player, mock(PlayerInventory.class));
        return player;
    }

    private static final class TrackingHost implements IPlayerUsing {
        private final Collection<PlayerEntity> players = new ArrayList<>();

        @Override
        public Collection<PlayerEntity> getPlayersUsing() {
            return players;
        }
    }
}