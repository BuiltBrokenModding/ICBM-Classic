package icbm.classic.content.blocks;

import icbm.classic.content.blocks.generator.gui.ContainerGenerator;
import icbm.classic.content.reg.ContainerReg;
import icbm.classic.content.reg.TileReg;
import icbm.classic.lib.energy.storage.EnergyBuffer;
import icbm.classic.prefab.inventory.InventorySlot;
import icbm.classic.prefab.inventory.InventoryWithSlots;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.container.Container;
import net.minecraft.inventory.container.INamedContainerProvider;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.tileentity.FurnaceTileEntity;
import net.minecraft.tileentity.ITickableTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityType;
import net.minecraft.util.Direction;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.CapabilityEnergy;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.IItemHandler;

import javax.annotation.Nullable;

public class TileGenerator extends TileEntity implements ITickableTileEntity, INamedContainerProvider {

    private static final String NBT_INVENTORY = "inventory";
    private static final String NBT_BURN_TIME = "burnTime";
    private static final String NBT_ENERGY = "energy";

    private static final int ENERGY_PER_TICK = 50;
    private static final int COAL_BURN_TIME = 1600;
    private static final int ENERGY_CAPACITY = ENERGY_PER_TICK * COAL_BURN_TIME;

    private static final ITextComponent DISPLAY_NAME = new TranslationTextComponent("block.icbm.generator");

    private int burnTime;

    public final InventoryWithSlots inventory = new InventoryWithSlots(1)
        .withChangeCallback((slot, stack) -> markDirty())
        .withSlot(new InventorySlot(0, FurnaceTileEntity::isFuel));

    public final EnergyBuffer energyStorage = new EnergyBuffer(() -> ENERGY_CAPACITY)
        .withCanReceive(() -> false)
        .withCanExtract(() -> true)
        .withOnChange((previous, current, action) -> markDirty());

    private final LazyOptional<IItemHandler> lazyInventory = LazyOptional.of(() -> inventory);
    private final LazyOptional<IEnergyStorage> lazyEnergy = LazyOptional.of(() -> energyStorage);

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
        energyStorage.setEnergyStored(nbt.getInt(NBT_ENERGY));
    }

    @Override
    public CompoundNBT write(CompoundNBT nbt) {
        nbt.put(NBT_INVENTORY, inventory.serializeNBT());
        nbt.putInt(NBT_BURN_TIME, burnTime);
        nbt.putInt(NBT_ENERGY, energyStorage.getEnergyStored());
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
        if (energyStorage.getEnergyStored() >= energyStorage.getMaxEnergyStored()) {
            return;
        }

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

        if (burnTime > 0) {
            energyStorage.receiveEnergyInternal(ENERGY_PER_TICK, false);
        }
    }

    public int getBurnTime() {
        return burnTime;
    }

    @Override
    public ITextComponent getDisplayName() {
        return DISPLAY_NAME;
    }

    @Nullable
    @Override
    public Container createMenu(int windowId, PlayerInventory inventory, PlayerEntity player) {
        return new ContainerGenerator(windowId, player, this);
    }

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> capability, @Nullable Direction facing) {
        if (capability == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY) {
            return lazyInventory.cast();
        } else if (capability == CapabilityEnergy.ENERGY) {
            return lazyEnergy.cast();
        }
        return super.getCapability(capability, facing);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        lazyInventory.invalidate();
        lazyEnergy.invalidate();
    }
}