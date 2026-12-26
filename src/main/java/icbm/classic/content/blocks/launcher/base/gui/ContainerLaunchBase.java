package icbm.classic.content.blocks.launcher.base.gui;

import icbm.classic.content.blocks.launcher.base.TileLauncherBase;
import icbm.classic.content.reg.ContainerReg;
import icbm.classic.prefab.gui.ContainerBase;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.container.Slot;
import net.minecraft.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;

/**
 *
 * Created by Dark(DarkGuardsman, Robin) on 1/27/2018.
 */
public class ContainerLaunchBase extends ContainerBase<TileLauncherBase>
{
    private static final int MISSILE_SLOT_INDEX = 0;
    private static final int BATTERY_SLOT_INDEX = MISSILE_SLOT_INDEX + 1;
    private static final int PLAYER_INVENTORY_START_SLOT_INDEX = BATTERY_SLOT_INDEX + 1;
    private static final int PLAYER_INVENTORY_SLOT_COUNT = 36;
    private static final int PLAYER_INVENTORY_END_SLOT_INDEX_EXCLUSIVE = PLAYER_INVENTORY_START_SLOT_INDEX + PLAYER_INVENTORY_SLOT_COUNT;

    public ContainerLaunchBase(int id, PlayerEntity player, TileLauncherBase tileEntity)
    {
        super(ContainerReg.LAUNCHER_BASE.get(), id, player, tileEntity);

        // Missile Slot
        this.addSlot(new SlotItemHandler(tileEntity.inventory, MISSILE_SLOT_INDEX, 88, 47));
        // Battery Slot
        this.addSlot(new SlotItemHandler(tileEntity.inventory, BATTERY_SLOT_INDEX, 141, 47));

        addPlayerInventory(player, 7, 84);
    }

    @Override
    public ItemStack transferStackInSlot(PlayerEntity par1EntityPlayer, int slotIndex)
    {
        ItemStack targetItemStackCopy = null;
        Slot targetSlot = (Slot) this.inventorySlots.get(slotIndex);

        if (targetSlot != null && targetSlot.getHasStack())
        {
            ItemStack targetItemStack = targetSlot.getStack();
            targetItemStackCopy = targetItemStack.copy();

            if (slotIndex >= PLAYER_INVENTORY_START_SLOT_INDEX)
            {
                if (this.getSlot(MISSILE_SLOT_INDEX).isItemValid(targetItemStack))
                {
                    if (!this.mergeItemStack(targetItemStack, MISSILE_SLOT_INDEX, BATTERY_SLOT_INDEX, false))
                    {
                        return ItemStack.EMPTY;
                    }
                }
                else if (this.getSlot(BATTERY_SLOT_INDEX).isItemValid(targetItemStack))
                {
                    if (!this.mergeItemStack(targetItemStack, BATTERY_SLOT_INDEX, PLAYER_INVENTORY_START_SLOT_INDEX, false))
                    {
                        return ItemStack.EMPTY;
                    }
                }
            }
            else if (!this.mergeItemStack(targetItemStack, PLAYER_INVENTORY_START_SLOT_INDEX, PLAYER_INVENTORY_END_SLOT_INDEX_EXCLUSIVE, false))
            {
                return ItemStack.EMPTY;
            }

            if (targetItemStack.getCount() == 0)
            {
                targetSlot.putStack(ItemStack.EMPTY);
                return ItemStack.EMPTY;
            }
            else
            {
                targetSlot.onSlotChanged();
            }

            if (targetItemStack.getCount() == targetItemStackCopy.getCount())
            {
                return ItemStack.EMPTY;
            }

            targetSlot.onTake(par1EntityPlayer, targetItemStack);
        }

        if(targetItemStackCopy==null)
        {
            return ItemStack.EMPTY;
        }
        return targetItemStackCopy;
    }
}
