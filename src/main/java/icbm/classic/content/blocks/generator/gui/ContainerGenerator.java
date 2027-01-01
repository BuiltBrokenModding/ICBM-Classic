package icbm.classic.content.blocks.generator.gui;

import icbm.classic.content.blocks.generator.TileGenerator;
import icbm.classic.content.reg.ContainerReg;
import icbm.classic.prefab.gui.ContainerBase;
import icbm.classic.prefab.inventory.InventoryWithSlots;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.container.ContainerType;
import net.minecraft.inventory.container.Slot;
import net.minecraft.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;

public class ContainerGenerator extends ContainerBase<TileGenerator> {
    private static final int FUEL_SLOT_INDEX = 0;
    private static final int PLAYER_INVENTORY_START_SLOT_INDEX = FUEL_SLOT_INDEX + 1;
    private static final int PLAYER_INVENTORY_SLOT_COUNT = 36;
    private static final int PLAYER_INVENTORY_END_SLOT_INDEX_EXCLUSIVE = PLAYER_INVENTORY_START_SLOT_INDEX + PLAYER_INVENTORY_SLOT_COUNT;
    private static final int FUEL_SLOT_X = 79;
    private static final int FUEL_SLOT_Y = 55;

    public ContainerGenerator(int id, PlayerEntity player, TileGenerator generator) {
        this(ContainerReg.GENERATOR.get(), id, player, generator, generator.inventory);
    }

    ContainerGenerator(ContainerType<?> type, int id, PlayerEntity player, TileGenerator generator, InventoryWithSlots inventory) {
        super(type, id, player, generator);

        addSlot(new SlotItemHandler(inventory, FUEL_SLOT_INDEX, FUEL_SLOT_X, FUEL_SLOT_Y));
        addPlayerInventory(player);
    }

    @Override
    public ItemStack transferStackInSlot(PlayerEntity player, int slotIndex) {
        if (slotIndex < 0 || slotIndex >= inventorySlots.size()) {
            return ItemStack.EMPTY;
        }

        final Slot targetSlot = inventorySlots.get(slotIndex);
        if (!targetSlot.getHasStack()) {
            return ItemStack.EMPTY;
        }

        final ItemStack targetStack = targetSlot.getStack();
        final ItemStack originalStack = targetStack.copy();
        if (slotIndex >= PLAYER_INVENTORY_START_SLOT_INDEX) {
            if (!getSlot(FUEL_SLOT_INDEX).isItemValid(targetStack)
                || !mergeItemStack(targetStack, FUEL_SLOT_INDEX, PLAYER_INVENTORY_START_SLOT_INDEX, false)) {
                return ItemStack.EMPTY;
            }
        } else if (!mergeItemStack(targetStack, PLAYER_INVENTORY_START_SLOT_INDEX, PLAYER_INVENTORY_END_SLOT_INDEX_EXCLUSIVE, false)) {
            return ItemStack.EMPTY;
        }

        if (targetStack.isEmpty()) {
            targetSlot.putStack(ItemStack.EMPTY);
        } else {
            targetSlot.onSlotChanged();
        }

        if (targetStack.getCount() == originalStack.getCount()) {
            return ItemStack.EMPTY;
        }

        targetSlot.onTake(player, targetStack);
        return originalStack;
    }
}
