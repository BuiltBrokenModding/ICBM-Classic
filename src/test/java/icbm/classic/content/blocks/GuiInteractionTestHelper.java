package icbm.classic.content.blocks;

import icbm.classic.api.ICBMClassicAPI;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.inventory.container.INamedContainerProvider;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.Direction;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fml.network.NetworkHooks;
import org.mockito.MockedStatic;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

public final class GuiInteractionTestHelper {
    private static final BlockPos POS = new BlockPos(2, 3, 4);

    private GuiInteractionTestHelper() {
    }

    public static void assertOpensMenu(Block block, TileEntity tile) {
        final World world = mock(World.class);
        final ServerPlayerEntity player = mock(ServerPlayerEntity.class);
        final ItemStack heldStack = mock(ItemStack.class);
        when(world.getTileEntity(POS)).thenReturn(tile);
        when(player.getHeldItem(Hand.MAIN_HAND)).thenReturn(heldStack);
        when(heldStack.getCapability(ICBMClassicAPI.GPS_CAPABILITY)).thenReturn(LazyOptional.empty());
        when(tile.getPos()).thenReturn(POS);

        try (MockedStatic<NetworkHooks> networkHooks = mockStatic(NetworkHooks.class)) {
            final boolean handled = block.onBlockActivated(
                block.getDefaultState(), world, POS, player, Hand.MAIN_HAND,
                new BlockRayTraceResult(Vec3d.ZERO, Direction.UP, POS, false)
            );

            assertTrue(handled);
            networkHooks.verify(() -> NetworkHooks.openGui(player, (INamedContainerProvider) tile, POS));
        }
    }

    static Block.Properties properties() {
        return Block.Properties.create(Material.IRON);
    }
}
