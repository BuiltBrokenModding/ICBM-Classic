package icbm.classic.content.items.behavior;

import icbm.classic.content.entity.EntityBombCart;
import icbm.classic.content.items.ItemBombCart;
import net.minecraft.block.AbstractRailBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.DispenserBlock;
import net.minecraft.block.material.Material;
import net.minecraft.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.dispenser.IDispenseItemBehavior;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.item.ItemStack;
import net.minecraft.state.properties.RailShape;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class BombCartDispenseBehavior extends DefaultDispenseItemBehavior {

    private final IDispenseItemBehavior defaultDispenseBehavior;

    public BombCartDispenseBehavior() {
        this(new DefaultDispenseItemBehavior());
    }

    BombCartDispenseBehavior(IDispenseItemBehavior defaultDispenseBehavior) {
        this.defaultDispenseBehavior = defaultDispenseBehavior;
    }

    @Override
    protected ItemStack dispenseStack(IBlockSource source, ItemStack stack) {
        final Direction facing = source.getBlockState().get(DispenserBlock.FACING);
        final World world = source.getWorld();
        final double x = source.getX() + (double) facing.getXOffset() * 1.125D;
        final double y = Math.floor(source.getY()) + (double) facing.getYOffset();
        final double z = source.getZ() + (double) facing.getZOffset() * 1.125D;
        final BlockPos railPos = source.getBlockPos().offset(facing);
        final BlockState railState = world.getBlockState(railPos);
        final double heightDelta;

        if (isRail(railState)) {
            heightDelta = getRailShape(world, railPos, railState).isAscending() ? 0.6D : 0.1D;
        } else {
            final BlockPos lowerRailPos = railPos.down();
            final BlockState lowerRailState = world.getBlockState(lowerRailPos);
            if (railState.getMaterial() != Material.AIR || !isRail(lowerRailState)) {
                return defaultDispenseBehavior.dispense(source, stack);
            }
            heightDelta = facing != Direction.DOWN && getRailShape(world, lowerRailPos, lowerRailState).isAscending() ? -0.4D : -0.9D;
        }

        final EntityBombCart cart = ((ItemBombCart) stack.getItem()).createBombCartEntity(world);
        cart.setPosition(x, y + heightDelta, z);
        if (stack.hasDisplayName()) {
            cart.setCustomName(stack.getDisplayName());
        }
        world.addEntity(cart);
        stack.shrink(1);
        return stack;
    }

    private static boolean isRail(BlockState state) {
        return state.isIn(BlockTags.RAILS) || state.getBlock() instanceof AbstractRailBlock;
    }

    private static RailShape getRailShape(World world, BlockPos pos, BlockState state) {
        if (state.getBlock() instanceof AbstractRailBlock) {
            return ((AbstractRailBlock) state.getBlock()).getRailDirection(state, world, pos, null);
        }
        return RailShape.NORTH_SOUTH;
    }
}