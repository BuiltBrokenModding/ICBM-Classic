package icbm.classic.content.items.behavior;

import icbm.classic.content.entity.EntityGrenade;
import icbm.classic.content.items.ItemGrenade;
import net.minecraft.block.DispenserBlock;
import net.minecraft.dispenser.IDispenseItemBehavior;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Direction;
import net.minecraft.world.World;

public class GrenadeDispenseBehavior implements IDispenseItemBehavior {

    @Override
    public ItemStack dispense(IBlockSource source, ItemStack stack) {
        if (stack.getCount() > 0) {
            final World world = source.getWorld();
            if (!world.isRemote) {
                world.addEntity(create(world, source, stack));
            }
            return stack.split(stack.getCount() - 1);
        }
        return ItemStack.EMPTY;
    }

    private EntityGrenade create(World world, IBlockSource source, ItemStack stack) {
        final Direction facing = source.getBlockState().get(DispenserBlock.FACING);
        final EntityGrenade grenade = ((ItemGrenade) stack.getItem()).createGrenadeEntity(world, stack);
        grenade.setPosition(source.getX(), source.getY(), source.getZ());
        grenade.shoot(facing.getXOffset(), 0.10000000149011612D, facing.getZOffset(), 0.5F, 1.0F);
        return grenade;
    }
}