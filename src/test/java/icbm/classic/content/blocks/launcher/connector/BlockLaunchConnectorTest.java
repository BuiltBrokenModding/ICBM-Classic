package icbm.classic.content.blocks.launcher.connector;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.registry.Bootstrap;
import net.minecraft.world.IBlockReader;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class BlockLaunchConnectorTest {

    @BeforeAll
    public static void initializeRegistries() {
        Bootstrap.register();
    }

    @Test
    public void connectorRetainsDefaultLightOpacity() {
        BlockLaunchConnector connector = new BlockLaunchConnector(Block.Properties.create(Material.IRON));
        BlockState state = connector.getDefaultState();
        IBlockReader world = mock(IBlockReader.class);
        when(world.getMaxLightLevel()).thenReturn(15);

        Assertions.assertEquals(1, connector.getOpacity(state, world, new BlockPos(0, 0, 0)));
    }
}