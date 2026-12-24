package icbm.classic.content.items.behavior;

import icbm.classic.content.entity.EntityBombCart;
import icbm.classic.content.entity.EntityGrenade;
import icbm.classic.content.items.ItemBombCart;
import icbm.classic.content.items.ItemGrenade;
import net.minecraft.block.Blocks;
import net.minecraft.block.DispenserBlock;
import net.minecraft.block.RailBlock;
import net.minecraft.dispenser.IDispenseItemBehavior;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.registry.Bootstrap;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.world.World;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class DispenserBehaviorTest {

    @BeforeAll
    static void initializeRegistries() {
        Bootstrap.register();
    }

    @Test
    void dispensesGrenadeInFacingDirectionAndKeepsRemainingStack() {
        final World world = mock(World.class);
        final IBlockSource source = mock(IBlockSource.class);
        final ItemGrenade item = mock(ItemGrenade.class);
        final EntityGrenade grenade = mock(EntityGrenade.class);
        final ItemStack stack = mock(ItemStack.class);
        final ItemStack remainingStack = mock(ItemStack.class);
        when(source.getWorld()).thenReturn(world);
        when(source.getBlockState()).thenReturn(Blocks.DISPENSER.getDefaultState().with(DispenserBlock.FACING, Direction.EAST));
        when(source.getX()).thenReturn(1.5D);
        when(source.getY()).thenReturn(2.5D);
        when(source.getZ()).thenReturn(3.5D);
        when(item.createGrenadeEntity(world, stack)).thenReturn(grenade);
        when(stack.getCount()).thenReturn(4);
        when(stack.getItem()).thenReturn(item);
        when(stack.split(3)).thenReturn(remainingStack);

        final ItemStack result = new GrenadeDispenseBehavior().dispense(source, stack);

        assertSame(remainingStack, result);
        verify(grenade).setPosition(1.5D, 2.5D, 3.5D);
        verify(grenade).shoot(1.0D, 0.10000000149011612D, 0.0D, 0.5F, 1.0F);
        verify(world).addEntity(grenade);
        verify(item).createGrenadeEntity(world, stack);
        verify(stack).split(3);
    }

    @Test
    void emptyGrenadeStackDoesNotCreateAnEntity() {
        final IBlockSource source = mock(IBlockSource.class);
        final ItemStack stack = mock(ItemStack.class);
        when(stack.getCount()).thenReturn(0);

        final ItemStack result = new GrenadeDispenseBehavior().dispense(source, stack);

        assertSame(ItemStack.EMPTY, result);
        verifyNoInteractions(source);
    }

    @Test
    void dispensesBombCartOnRailAndPreservesCustomName() {
        final World world = mock(World.class);
        final IBlockSource source = mock(IBlockSource.class);
        final ItemBombCart item = mock(ItemBombCart.class);
        final EntityBombCart cart = mock(EntityBombCart.class);
        final ItemStack stack = mock(ItemStack.class);
        final BlockPos dispenserPos = new BlockPos(4, 5, 6);
        when(source.getWorld()).thenReturn(world);
        when(source.getBlockPos()).thenReturn(dispenserPos);
        when(source.getBlockState()).thenReturn(Blocks.DISPENSER.getDefaultState().with(DispenserBlock.FACING, Direction.EAST));
        when(source.getX()).thenReturn(4.5D);
        when(source.getY()).thenReturn(5.5D);
        when(source.getZ()).thenReturn(6.5D);
        when(world.getBlockState(dispenserPos.offset(Direction.EAST))).thenReturn(Blocks.RAIL.getDefaultState());
        when(item.createBombCartEntity(world)).thenReturn(cart);
        when(stack.getItem()).thenReturn(item);
        when(stack.hasDisplayName()).thenReturn(true);
        when(stack.getDisplayName()).thenReturn(new StringTextComponent("named cart"));

        final ItemStack result = new BombCartDispenseBehavior().dispenseStack(source, stack);

        assertSame(stack, result);
        verify(cart).setPosition(5.625D, 5.1D, 6.5D);
        verify(cart).setCustomName(new StringTextComponent("named cart"));
        verify(world).addEntity(cart);
        verify(stack).shrink(1);
    }

    @Test
    void dispensesBombCartAtLowerHeightWhenRailBelowIsAscending() {
        final World world = mock(World.class);
        final IBlockSource source = mock(IBlockSource.class);
        final ItemBombCart item = mock(ItemBombCart.class);
        final EntityBombCart cart = mock(EntityBombCart.class);
        final ItemStack stack = mock(ItemStack.class);
        final BlockPos dispenserPos = new BlockPos(4, 5, 6);
        final BlockPos railPos = dispenserPos.offset(Direction.EAST);
        when(source.getWorld()).thenReturn(world);
        when(source.getBlockPos()).thenReturn(dispenserPos);
        when(source.getBlockState()).thenReturn(Blocks.DISPENSER.getDefaultState().with(DispenserBlock.FACING, Direction.EAST));
        when(source.getX()).thenReturn(4.5D);
        when(source.getY()).thenReturn(5.5D);
        when(source.getZ()).thenReturn(6.5D);
        when(world.getBlockState(railPos)).thenReturn(Blocks.AIR.getDefaultState());
        when(world.getBlockState(railPos.down())).thenReturn(Blocks.RAIL.getDefaultState().with(RailBlock.SHAPE, net.minecraft.state.properties.RailShape.ASCENDING_EAST));
        when(item.createBombCartEntity(world)).thenReturn(cart);
        when(stack.getItem()).thenReturn(item);

        new BombCartDispenseBehavior().dispenseStack(source, stack);

        verify(cart).setPosition(5.625D, 4.6D, 6.5D);
        verify(world).addEntity(cart);
        verify(stack).shrink(1);
    }

    @Test
    void fallsBackToVanillaDispensingWhenNoRailIsAvailable() {
        final World world = mock(World.class);
        final IBlockSource source = mock(IBlockSource.class);
        final IDispenseItemBehavior fallback = mock(IDispenseItemBehavior.class);
        final ItemBombCart item = mock(ItemBombCart.class);
        final ItemStack stack = mock(ItemStack.class);
        final ItemStack resultStack = mock(ItemStack.class);
        final BlockPos dispenserPos = new BlockPos(4, 5, 6);
        when(source.getWorld()).thenReturn(world);
        when(source.getBlockPos()).thenReturn(dispenserPos);
        when(source.getBlockState()).thenReturn(Blocks.DISPENSER.getDefaultState().with(DispenserBlock.FACING, Direction.EAST));
        when(world.getBlockState(dispenserPos.offset(Direction.EAST))).thenReturn(Blocks.AIR.getDefaultState());
        when(world.getBlockState(dispenserPos.offset(Direction.EAST).down())).thenReturn(Blocks.STONE.getDefaultState());
        when(stack.getItem()).thenReturn(item);
        when(fallback.dispense(source, stack)).thenReturn(resultStack);

        final ItemStack result = new BombCartDispenseBehavior(fallback).dispenseStack(source, stack);

        assertSame(resultStack, result);
        verify(fallback).dispense(source, stack);
        verify(item, never()).createBombCartEntity(world);
    }
}