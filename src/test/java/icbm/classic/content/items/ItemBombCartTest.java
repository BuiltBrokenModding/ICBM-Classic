package icbm.classic.content.items;

import icbm.classic.content.entity.EntityBombCart;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.RailBlock;
import net.minecraft.entity.EntityType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUseContext;
import net.minecraft.state.properties.RailShape;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.Tag;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.registry.Bootstrap;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.world.World;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ItemBombCartTest {

    @BeforeAll
    static void initializeRegistries() {
        Bootstrap.register();
        final Map<ResourceLocation, Tag.Builder<Block>> tagBuilders = new HashMap<>();
        tagBuilders.put(BlockTags.RAILS.getId(), new Tag.Builder<Block>().add(Blocks.RAIL, Blocks.POWERED_RAIL,
            Blocks.DETECTOR_RAIL, Blocks.ACTIVATOR_RAIL));
        BlockTags.getCollection().registerAll(tagBuilders);
    }

    @Test
    void createsBombCartEntityUsingConfiguredType() {
        final World world = mock(World.class);
        final EntityType<EntityBombCart> entityType = mock(EntityType.class);
        final EntityBombCart cart = mock(EntityBombCart.class);
        final ItemBombCart item = new ItemBombCart(() -> entityType, new Item.Properties());
        when(entityType.create(world)).thenReturn(cart);

        assertSame(cart, item.createBombCartEntity(world));
        verify(entityType).create(world);
    }

    @Test
    void placesNamedCartOnFlatRailAndConsumesOneItem() {
        final World world = mock(World.class);
        final ItemUseContext context = mock(ItemUseContext.class);
        final EntityType<EntityBombCart> entityType = mock(EntityType.class);
        final EntityBombCart cart = mock(EntityBombCart.class);
        final BlockPos railPos = new BlockPos(4, 5, 6);
        final ItemBombCart item = new ItemBombCart(() -> entityType, new Item.Properties());
        final ItemStack stack = new ItemStack(item, 2);
        stack.setDisplayName(new StringTextComponent("named cart"));
        when(context.getWorld()).thenReturn(world);
        when(context.getPos()).thenReturn(railPos);
        when(context.getItem()).thenReturn(stack);
        when(world.getBlockState(railPos)).thenReturn(Blocks.RAIL.getDefaultState());
        when(entityType.create(world)).thenReturn(cart);

        final ActionResultType result = item.onItemUse(context);

        assertSame(ActionResultType.SUCCESS, result);
        assertEquals(1, stack.getCount());
        verify(cart).setPosition(4.5D, 5.0625D, 6.5D);
        verify(cart).setCustomName(new StringTextComponent("named cart"));
        verify(world).addEntity(cart);
    }

    @Test
    void raisesCartOnAscendingRailLikeVanillaMinecartPlacement() {
        final World world = mock(World.class);
        final ItemUseContext context = mock(ItemUseContext.class);
        final EntityType<EntityBombCart> entityType = mock(EntityType.class);
        final EntityBombCart cart = mock(EntityBombCart.class);
        final BlockPos railPos = new BlockPos(-2, 8, 3);
        final ItemBombCart item = new ItemBombCart(() -> entityType, new Item.Properties());
        final ItemStack stack = new ItemStack(item, 2);
        when(context.getWorld()).thenReturn(world);
        when(context.getPos()).thenReturn(railPos);
        when(context.getItem()).thenReturn(stack);
        when(world.getBlockState(railPos)).thenReturn(Blocks.RAIL.getDefaultState().with(RailBlock.SHAPE, RailShape.ASCENDING_EAST));
        when(entityType.create(world)).thenReturn(cart);

        final ActionResultType result = item.onItemUse(context);

        assertSame(ActionResultType.SUCCESS, result);
        verify(cart).setPosition(-1.5D, 8.5625D, 3.5D);
        verify(world).addEntity(cart);
        assertEquals(1, stack.getCount());
    }

    @Test
    void rejectsNonRailWithoutSpawningOrConsumingCart() {
        final World world = mock(World.class);
        final ItemUseContext context = mock(ItemUseContext.class);
        final EntityType<EntityBombCart> entityType = mock(EntityType.class);
        final BlockPos pos = new BlockPos(1, 2, 3);
        final ItemBombCart item = new ItemBombCart(() -> entityType, new Item.Properties());
        final ItemStack stack = new ItemStack(item, 2);
        when(context.getWorld()).thenReturn(world);
        when(context.getPos()).thenReturn(pos);
        when(context.getItem()).thenReturn(stack);
        when(world.getBlockState(pos)).thenReturn(Blocks.STONE.getDefaultState());

        final ActionResultType result = item.onItemUse(context);

        assertSame(ActionResultType.FAIL, result);
        assertEquals(2, stack.getCount());
        verify(entityType, never()).create(world);
        verify(world, never()).addEntity(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void consumesCartOnClientWithoutCreatingEntity() throws ReflectiveOperationException {
        final World world = mock(World.class);
        setWorldRemote(world, true);
        final ItemUseContext context = mock(ItemUseContext.class);
        final EntityType<EntityBombCart> entityType = mock(EntityType.class);
        final BlockPos railPos = new BlockPos(1, 2, 3);
        final ItemBombCart item = new ItemBombCart(() -> entityType, new Item.Properties());
        final ItemStack stack = new ItemStack(item, 2);
        when(context.getWorld()).thenReturn(world);
        when(context.getPos()).thenReturn(railPos);
        when(context.getItem()).thenReturn(stack);
        when(world.getBlockState(railPos)).thenReturn(Blocks.RAIL.getDefaultState());

        final ActionResultType result = item.onItemUse(context);

        assertSame(ActionResultType.SUCCESS, result);
        assertEquals(1, stack.getCount());
        verify(entityType, never()).create(world);
        verify(world, never()).addEntity(any());
    }

    @Test
    void placesUnnamedCartWithoutSettingCustomName() {
        final World world = mock(World.class);
        final ItemUseContext context = mock(ItemUseContext.class);
        final EntityType<EntityBombCart> entityType = mock(EntityType.class);
        final EntityBombCart cart = mock(EntityBombCart.class);
        final BlockPos railPos = new BlockPos(0, 0, 0);
        final ItemBombCart item = new ItemBombCart(() -> entityType, new Item.Properties());
        final ItemStack stack = new ItemStack(item);
        when(context.getWorld()).thenReturn(world);
        when(context.getPos()).thenReturn(railPos);
        when(context.getItem()).thenReturn(stack);
        when(world.getBlockState(railPos)).thenReturn(Blocks.DETECTOR_RAIL.getDefaultState());
        when(entityType.create(world)).thenReturn(cart);

        final ActionResultType result = item.onItemUse(context);

        assertSame(ActionResultType.SUCCESS, result);
        verify(cart, never()).setCustomName(any());
        verify(world).addEntity(cart);
        assertEquals(0, stack.getCount());
    }

    @Test
    void usesFlatPlacementOffsetForTaggedBlockThatIsNotARailBlock() {
        final World world = mock(World.class);
        final ItemUseContext context = mock(ItemUseContext.class);
        final EntityType<EntityBombCart> entityType = mock(EntityType.class);
        final EntityBombCart cart = mock(EntityBombCart.class);
        final BlockPos railPos = new BlockPos(7, 8, 9);
        final ItemBombCart item = new ItemBombCart(() -> entityType, new Item.Properties());
        final ItemStack stack = new ItemStack(item);
        final BlockState railState = mock(BlockState.class);
        when(context.getWorld()).thenReturn(world);
        when(context.getPos()).thenReturn(railPos);
        when(context.getItem()).thenReturn(stack);
        when(world.getBlockState(railPos)).thenReturn(railState);
        when(railState.isIn(BlockTags.RAILS)).thenReturn(true);
        when(railState.getBlock()).thenReturn(mock(Block.class));
        when(entityType.create(world)).thenReturn(cart);

        item.onItemUse(context);

        verify(cart).setPosition(7.5D, 8.0625D, 9.5D);
        verify(world).addEntity(cart);
    }

    private static void setWorldRemote(World world, boolean remote) throws ReflectiveOperationException {
        final Field remoteField = World.class.getDeclaredField("isRemote");
        remoteField.setAccessible(true);
        remoteField.setBoolean(world, remote);
    }

}