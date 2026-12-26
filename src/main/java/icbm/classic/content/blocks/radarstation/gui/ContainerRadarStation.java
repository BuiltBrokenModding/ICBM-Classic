package icbm.classic.content.blocks.radarstation.gui;

import icbm.classic.content.blocks.radarstation.TileRadarStation;
import icbm.classic.content.reg.ContainerReg;
import icbm.classic.prefab.gui.ContainerBase;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.container.Slot;
import net.minecraft.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;

/**
 *
 * Created by Dark(DarkGuardsman, Robin) on 1/26/2018.
 */
public class ContainerRadarStation extends ContainerBase<TileRadarStation>
{
    private static final int BATTERY_SLOT_INDEX = 0;
    private static final int PLAYER_INVENTORY_START_SLOT_INDEX = BATTERY_SLOT_INDEX + 1;
    private static final int PLAYER_INVENTORY_SLOT_COUNT = 36;
    private static final int PLAYER_INVENTORY_END_SLOT_INDEX_EXCLUSIVE = PLAYER_INVENTORY_START_SLOT_INDEX + PLAYER_INVENTORY_SLOT_COUNT;

    public ContainerRadarStation(int id, PlayerEntity player, TileRadarStation node)
    {
        super(ContainerReg.RADAR_STATION.get(), id, player, node);

        // Battery Slot
        this.addSlot(new SlotItemHandler(node.getInventory(), BATTERY_SLOT_INDEX, 141, 47));

        addPlayerInventory(player, 7, 102);
    }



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
