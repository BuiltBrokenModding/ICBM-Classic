package icbm.classic.content.blocks;

import icbm.classic.content.reg.TileReg;
import icbm.classic.prefab.inventory.InventorySlot;
import icbm.classic.prefab.inventory.InventoryWithSlots;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.tileentity.FurnaceTileEntity;
import net.minecraft.tileentity.ITickableTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityType;
import net.minecraft.util.Direction;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.IItemHandler;

import javax.annotation.Nullable;

public class TileGenerator extends TileEntity implements ITickableTileEntity {

    private static final String NBT_INVENTORY = "inventory";
    private static final String NBT_BURN_TIME = "burnTime";

    private int burnTime;

    public final InventoryWithSlots inventory = new InventoryWithSlots(1)
        .withChangeCallback((slot, stack) -> markDirty())
        .withSlot(new InventorySlot(0, FurnaceTileEntity::isFuel));

    private final LazyOptional<IItemHandler> lazyInventory = LazyOptional.of(() -> inventory);

    public TileGenerator() {
        this(TileReg.GENERATOR.get());
    }

    TileGenerator(TileEntityType<?> tileEntityType) {
        super(tileEntityType);
    }

    @Override
    public void read(CompoundNBT nbt) {
        super.read(nbt);
        inventory.deserializeNBT(nbt.getCompound(NBT_INVENTORY));
        burnTime = nbt.getInt(NBT_BURN_TIME);
    }

    @Override
    public CompoundNBT write(CompoundNBT nbt) {
        nbt.put(NBT_INVENTORY, inventory.serializeNBT());
        nbt.putInt(NBT_BURN_TIME, burnTime);
        return super.write(nbt);
    }

    @Override
    public void tick() {
        if (world == null || world.isRemote) {
            return;
        }

        updateBurnTime();
    }

    void updateBurnTime() {
        if (burnTime > 0) {
            burnTime--;
            markDirty();
        }

        if (burnTime == 0) {
            ItemStack fuel = inventory.getStackInSlot(0);
            int fuelBurnTime = fuel.getItem().getBurnTime(fuel);
            if (fuelBurnTime > 0) {
                inventory.extractItem(0, 1, false);
                burnTime = fuelBurnTime * 2;
                markDirty();
            }
        }
    }

    public int getBurnTime() {
        return burnTime;
    }

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> capability, @Nullable Direction facing) {
        if (capability == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY) {
            return lazyInventory.cast();
        }
        return super.getCapability(capability, facing);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        lazyInventory.invalidate();
    }
}