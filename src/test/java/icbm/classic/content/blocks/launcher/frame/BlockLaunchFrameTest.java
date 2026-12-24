package icbm.classic.content.blocks.launcher.frame;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.util.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.registry.Bootstrap;
import net.minecraft.world.IBlockReader;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class BlockLaunchFrameTest {

    @BeforeAll
    public static void initializeRegistries() {
        Bootstrap.register();
    }

    @Test
    public void selectsSectionFromVerticalFrameNeighbors() {
        Assertions.assertTrue(stateForNeighbors(false, false).contains("section=base"));
        Assertions.assertTrue(stateForNeighbors(true, false).contains("section=base"));
        Assertions.assertTrue(stateForNeighbors(true, true).contains("section=middle"));
        Assertions.assertTrue(stateForNeighbors(false, true).contains("section=top"));
    }

    @Test
    public void frameSectionIsAvailableAsTopLevelEnum() {
        Assertions.assertEquals("middle", FrameSection.MIDDLE.getName());
        Assertions.assertEquals("launcher_frame", FrameSection.MIDDLE.getModelName());
    }

    private String stateForNeighbors(boolean frameAbove, boolean frameBelow) {
        BlockLaunchFrame frame = new BlockLaunchFrame(Block.Properties.create(Material.IRON));
        BlockPos pos = new BlockPos(0, 0, 0);
        IBlockReader world = mock(IBlockReader.class);
        BlockState frameState = frame.getDefaultState();
        BlockState airState = Blocks.AIR.getDefaultState();
        when(world.getBlockState(pos.offset(Direction.UP))).thenReturn(frameAbove ? frameState : airState);
        when(world.getBlockState(pos.offset(Direction.DOWN))).thenReturn(frameBelow ? frameState : airState);

        return frame.getExtendedState(frameState, world, pos).toString();
    }
}