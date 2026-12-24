package icbm.classic.content.blocks.launcher.frame;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import icbm.classic.content.blocks.launcher.screen.BlockLaunchScreen;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.state.properties.BlockStateProperties;
import net.minecraft.util.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.registry.Bootstrap;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.World;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.InputStreamReader;
import java.net.URL;
import java.nio.charset.StandardCharsets;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class BlockLaunchFrameTest {

    @BeforeAll
    public static void initializeRegistries() {
        Bootstrap.register();
    }

    @Test
    public void selectsSectionFromVerticalFrameNeighbors() {
        Assertions.assertEquals(FrameSection.BASE, stateForNeighbors(false, false).get(BlockLaunchFrame.SECTION));
        Assertions.assertEquals(FrameSection.BASE, stateForNeighbors(true, false).get(BlockLaunchFrame.SECTION));
        Assertions.assertEquals(FrameSection.MIDDLE, stateForNeighbors(true, true).get(BlockLaunchFrame.SECTION));
        Assertions.assertEquals(FrameSection.TOP, stateForNeighbors(false, true).get(BlockLaunchFrame.SECTION));
    }

    @Test
    public void launcherScreenBelowFrameCountsTowardItsSection() {
        BlockLaunchFrame frame = new BlockLaunchFrame(Block.Properties.create(Material.IRON));
        BlockLaunchScreen screen = new BlockLaunchScreen(Block.Properties.create(Material.IRON));
        BlockPos pos = new BlockPos(0, 0, 0);
        BlockState frameState = frame.getDefaultState();
        BlockState screenState = screen.getDefaultState();

        IBlockReader worldWithFrameAbove = mock(IBlockReader.class);
        when(worldWithFrameAbove.getBlockState(pos.up())).thenReturn(frameState);
        when(worldWithFrameAbove.getBlockState(pos.down())).thenReturn(screenState);
        Assertions.assertEquals(FrameSection.MIDDLE, frame.getExtendedState(frameState, worldWithFrameAbove, pos).get(BlockLaunchFrame.SECTION));

        IBlockReader worldWithoutFrameAbove = mock(IBlockReader.class);
        when(worldWithoutFrameAbove.getBlockState(pos.up())).thenReturn(Blocks.AIR.getDefaultState());
        when(worldWithoutFrameAbove.getBlockState(pos.down())).thenReturn(screenState);
        Assertions.assertEquals(FrameSection.TOP, frame.getExtendedState(frameState, worldWithoutFrameAbove, pos).get(BlockLaunchFrame.SECTION));
    }

    @Test
    public void storesSectionWhenFrameIsAddedAboveAnotherFrame() {
        BlockLaunchFrame frame = new BlockLaunchFrame(Block.Properties.create(Material.IRON));
        BlockPos pos = new BlockPos(0, 0, 0);
        World world = mock(World.class);
        BlockState frameState = frame.getDefaultState();
        BlockState airState = Blocks.AIR.getDefaultState();
        when(world.getBlockState(pos.up())).thenReturn(airState);
        when(world.getBlockState(pos.down())).thenReturn(frameState);

        frame.onBlockAdded(frameState, world, pos, airState, false);

        verify(world).setBlockState(pos, frameState.with(BlockLaunchFrame.SECTION, FrameSection.TOP), 3);
    }

    @Test
    public void updatesStoredSectionWhenNeighborFrameIsRemoved() {
        BlockLaunchFrame frame = new BlockLaunchFrame(Block.Properties.create(Material.IRON));
        BlockPos pos = new BlockPos(0, 0, 0);
        World world = mock(World.class);
        BlockState middleState = frame.getDefaultState().with(BlockLaunchFrame.SECTION, FrameSection.MIDDLE);
        BlockState airState = Blocks.AIR.getDefaultState();
        when(world.getBlockState(pos.up())).thenReturn(airState);
        when(world.getBlockState(pos.down())).thenReturn(middleState);

        frame.neighborChanged(middleState, world, pos, Blocks.AIR, pos.up(), false);

        verify(world).setBlockState(pos, middleState.with(BlockLaunchFrame.SECTION, FrameSection.TOP), 3);
    }

    @Test
    public void selectedSectionUsesItsRenderedModelForEveryFacingAndFrameBlock() throws Exception {
        BlockLaunchFrame frame = new BlockLaunchFrame(Block.Properties.create(Material.IRON));
        BlockPos pos = new BlockPos(0, 0, 0);
        BlockState airState = Blocks.AIR.getDefaultState();
        Direction[] facings = {Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST};
        String[] frameBlocks = {"launcher_frame", "launcher_frame_base", "launcher_frame_top"};

        for (Direction facing : facings) {
            for (boolean frameAbove : new boolean[]{false, true}) {
                for (boolean frameBelow : new boolean[]{false, true}) {
                    IBlockReader world = mock(IBlockReader.class);
                    BlockState frameState = frame.getDefaultState().with(BlockStateProperties.HORIZONTAL_FACING, facing);
                    when(world.getBlockState(pos.up())).thenReturn(frameAbove ? frameState : airState);
                    when(world.getBlockState(pos.down())).thenReturn(frameBelow ? frameState : airState);

                    BlockState renderedState = frame.getExtendedState(frameState, world, pos);
                    String expectedModel = "icbm:block/" + renderedState.get(BlockLaunchFrame.SECTION).getModelName();
                    for (String frameBlock : frameBlocks) {
                        Assertions.assertEquals(expectedModel, modelForState(renderedState, frameBlock),
                            frameBlock + " with " + renderedState);
                    }
                }
            }
        }
    }

    @Test
    public void frameSectionIsAvailableAsTopLevelEnum() {
        Assertions.assertEquals("middle", FrameSection.MIDDLE.getName());
        Assertions.assertEquals("launcher_frame", FrameSection.MIDDLE.getModelName());
    }

    private BlockState stateForNeighbors(boolean frameAbove, boolean frameBelow) {
        BlockLaunchFrame frame = new BlockLaunchFrame(Block.Properties.create(Material.IRON));
        BlockPos pos = new BlockPos(0, 0, 0);
        IBlockReader world = mock(IBlockReader.class);
        BlockState frameState = frame.getDefaultState();
        BlockState airState = Blocks.AIR.getDefaultState();
        when(world.getBlockState(pos.offset(Direction.UP))).thenReturn(frameAbove ? frameState : airState);
        when(world.getBlockState(pos.offset(Direction.DOWN))).thenReturn(frameBelow ? frameState : airState);

        return frame.getExtendedState(frameState, world, pos);
    }

    private String modelForState(BlockState state, String block) throws Exception {
        final String resourcePath = "assets/icbm/blockstates/" + block + ".json";
        URL resource = getClass().getClassLoader().getResource(resourcePath);
        Assertions.assertNotNull(resource, "Missing resource: " + resourcePath);
        try (InputStreamReader reader = new InputStreamReader(resource.openStream(), StandardCharsets.UTF_8)) {
            JsonObject variants = new JsonParser().parse(reader).getAsJsonObject().getAsJsonObject("variants");
            String variant = "facing=" + state.get(BlockStateProperties.HORIZONTAL_FACING)
                + ",section=" + state.get(BlockLaunchFrame.SECTION).getName();
            return variants.getAsJsonObject(variant).get("model").getAsString();
        }
    }
}
