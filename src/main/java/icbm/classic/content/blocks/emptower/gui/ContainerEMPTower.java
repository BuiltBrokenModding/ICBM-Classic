package icbm.classic.content.blocks.emptower.gui;

import icbm.classic.content.blocks.emptower.TileEMPTower;
import icbm.classic.content.reg.ContainerReg;
import icbm.classic.prefab.gui.ContainerBase;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.container.ContainerType;
import net.minecraft.inventory.container.Slot;
import net.minecraft.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;

import javax.annotation.Nullable;

/**
 *
 * Created by Dark(DarkGuardsman, Robin) on 1/25/2018.
 */
public class ContainerEMPTower extends ContainerBase<TileEMPTower>
{
    private static final int BATTERY_SLOT_INDEX = 0;
    private static final int PLAYER_INVENTORY_START_SLOT_INDEX = BATTERY_SLOT_INDEX + 1;
    private static final int PLAYER_INVENTORY_SLOT_COUNT = 36;
    private static final int PLAYER_INVENTORY_END_SLOT_INDEX_EXCLUSIVE = PLAYER_INVENTORY_START_SLOT_INDEX + PLAYER_INVENTORY_SLOT_COUNT;

    public ContainerEMPTower(int id, PlayerEntity player, TileEMPTower tileEMPTower)
    {
        super(ContainerReg.EMP_TOWER_BASE.get(), id, player, tileEMPTower);
        // Battery Slot
        this.addSlot(new SlotItemHandler(tileEMPTower.inventory, BATTERY_SLOT_INDEX, 141, 47));
        addPlayerInventory(player, 7, 84);
    }

    /** Called to transfer a stack from one inventory to the other eg. when shift clicking. */
    @Override
    public ItemStack transferStackInSlot(PlayerEntity par1EntityPlayer, int slotIndex)
    {
        ItemStack targetItemStackCopy = null;
        Slot targetSlot = (net.minecraft.inventory.container.Slot) this.inventorySlots.get(slotIndex);

        if (targetSlot != null && targetSlot.getHasStack())
        {
            ItemStack targetItemStack = targetSlot.getStack();
            targetItemStackCopy = targetItemStack.copy();

            if (slotIndex >= PLAYER_INVENTORY_START_SLOT_INDEX)
            {
                if (this.getSlot(BATTERY_SLOT_INDEX).isItemValid(targetItemStack))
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
