package icbm.classic.content.blocks.generator;

import icbm.classic.content.blocks.GuiInteractionTestHelper;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.item.BlockItemUseContext;
import net.minecraft.state.properties.BlockStateProperties;
import net.minecraft.util.Direction;
import net.minecraft.util.registry.Bootstrap;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@Tag("unit")
@DisplayName("Generator block placement")
public class BlockGeneratorTest {

    @BeforeAll
    public static void initializeRegistries() {
        Bootstrap.register();
    }

    @Test
    @DisplayName("faces like a furnace when placed from each horizontal direction")
    public void facesWithPlacementDirection() {
        BlockGenerator generator = new BlockGenerator(Block.Properties.from(Blocks.FURNACE));
        for (Direction facing : new Direction[]{Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST}) {
            BlockItemUseContext context = mock(BlockItemUseContext.class);
            when(context.getPlacementHorizontalFacing()).thenReturn(facing);

            Assertions.assertEquals(facing,
                generator.getStateForPlacement(context).get(BlockStateProperties.HORIZONTAL_FACING), facing.toString());
        }
    }

    @Test
    @DisplayName("advertises a tile entity for its fuel inventory")
    public void hasTileEntity() {
        BlockGenerator generator = new BlockGenerator(Block.Properties.from(Blocks.FURNACE));

        Assertions.assertTrue(generator.hasTileEntity(generator.getDefaultState()));
    }

    @Test
    @DisplayName("opens the generator menu when activated")
    public void opensMenuWhenActivated() {
        BlockGenerator generator = new BlockGenerator(Block.Properties.from(Blocks.FURNACE));

        GuiInteractionTestHelper.assertOpensMenu(generator, mock(TileGenerator.class));
    }
}
