package icbm.classic.content.blocks.generator;

import net.minecraft.inventory.container.INamedContainerProvider;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.tileentity.TileEntityType;
import net.minecraft.util.registry.Bootstrap;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.items.CapabilityItemHandler;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

@Tag("unit")
@DisplayName("Generator fuel and energy")
public class TileGeneratorTest {

    @BeforeAll
    public static void initializeRegistries() {
        Bootstrap.register();
    }

    @Test
    @DisplayName("has one slot that accepts furnace fuel")
    public void acceptsFuel() {
        TileGenerator generator = new TileGenerator(mock(TileEntityType.class));
        Item fuelItem = new Item(new Item.Properties()) {
            @Override
            public int getBurnTime(ItemStack itemStack) {
                return 1600;
            }
        };
        ItemStack fuel = new ItemStack(fuelItem);

        assertEquals(1, generator.inventory.getSlots());
        assertTrue(generator.inventory.insertItem(0, fuel, false).isEmpty());
    }

    @Test
    @DisplayName("rejects items that are not furnace fuel")
    public void rejectsNonFuel() {
        TileGenerator generator = new TileGenerator(mock(TileEntityType.class));
        ItemStack stone = new ItemStack(Items.STONE);

        assertSame(stone, generator.inventory.insertItem(0, stone, false));
        assertTrue(generator.inventory.getStackInSlot(0).isEmpty());
    }

    @Test
    @DisplayName("exposes its inventory through the item handler capability")
    public void exposesInventoryCapability() {
        TileGenerator generator = new TileGenerator(mock(TileEntityType.class));

        assertTrue(generator.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null).isPresent());
    }

    @Test
    @DisplayName("provides a named container for its menu")
    public void providesNamedContainer() {
        TileGenerator generator = new TileGenerator(mock(TileEntityType.class));

        assertTrue(generator instanceof INamedContainerProvider);
    }

    @Test
    @DisplayName("has an output-only energy buffer sized for coal")
    public void exposesEnergyBuffer() {
        TileGenerator generator = new TileGenerator(mock(TileEntityType.class));
        IEnergyStorage energy = generator.energyStorage;

        assertNotNull(energy);
        assertEquals(80_000, energy.getMaxEnergyStored());
        assertFalse(energy.canReceive());
        assertTrue(energy.canExtract());
    }

    @Test
    @DisplayName("persists its inventory")
    public void persistsInventory() {
        TileGenerator generator = new TileGenerator(mock(TileEntityType.class));
        generator.inventory.setStackInSlot(0, new ItemStack(Items.COAL, 4));
        CompoundNBT savedData = new CompoundNBT();
        savedData.put("inventory", generator.inventory.serializeNBT());

        TileGenerator restored = new TileGenerator(mock(TileEntityType.class));
        restored.read(savedData);

        assertEquals(4, restored.inventory.getStackInSlot(0).getCount());
    }

    @Test
    @DisplayName("restores stored energy")
    public void restoresEnergy() {
        TileGenerator generator = new TileGenerator(mock(TileEntityType.class));
        CompoundNBT savedData = new CompoundNBT();
        savedData.putInt("energy", 12345);
        generator.read(savedData);

        assertEquals(12345, generator.energyStorage.getEnergyStored());
    }

    @Test
    @DisplayName("consumes fuel once and tracks twice its burn time")
    public void consumesFuelAndTracksBurnTime() {
        TileGenerator generator = new TileGenerator(mock(TileEntityType.class));
        Item fuelItem = new Item(new Item.Properties()) {
            @Override
            public int getBurnTime(ItemStack itemStack) {
                return 100;
            }
        };
        generator.inventory.insertItem(0, new ItemStack(fuelItem, 2), false);

        generator.updateBurnTime();

        assertEquals(200, generator.getBurnTime());
        assertEquals(1, generator.inventory.getStackInSlot(0).getCount());
        assertEquals(50, generator.energyStorage.getEnergyStored());

        generator.updateBurnTime();

        assertEquals(199, generator.getBurnTime());
        assertEquals(1, generator.inventory.getStackInSlot(0).getCount());
        assertEquals(100, generator.energyStorage.getEnergyStored());
    }

    @Test
    @DisplayName("does not start burning fuel while the energy buffer is full")
    public void doesNotConsumeFuelWhenBufferIsFull() {
        TileGenerator generator = new TileGenerator(mock(TileEntityType.class));
        Item fuelItem = new Item(new Item.Properties()) {
            @Override
            public int getBurnTime(ItemStack itemStack) {
                return 100;
            }
        };
        CompoundNBT savedData = new CompoundNBT();
        savedData.putInt("energy", 80_000);
        generator.read(savedData);
        generator.inventory.insertItem(0, new ItemStack(fuelItem, 2), false);

        generator.updateBurnTime();

        assertEquals(0, generator.getBurnTime());
        assertEquals(2, generator.inventory.getStackInSlot(0).getCount());
    }

    @Test
    @DisplayName("fills only the remaining space in the energy buffer")
    public void capsGeneratedEnergy() {
        TileGenerator generator = new TileGenerator(mock(TileEntityType.class));
        Item fuelItem = new Item(new Item.Properties()) {
            @Override
            public int getBurnTime(ItemStack itemStack) {
                return 100;
            }
        };
        generator.inventory.insertItem(0, new ItemStack(fuelItem), false);
        CompoundNBT savedData = new CompoundNBT();
        savedData.putInt("energy", 79_980);
        savedData.putInt("burnTime", 100);
        generator.read(savedData);

        generator.updateBurnTime();

        assertEquals(80_000, generator.energyStorage.getEnergyStored());
    }

    @Test
    @DisplayName("pauses active fuel while the energy buffer is full")
    public void pausesBurnTimeWhenBufferIsFull() {
        TileGenerator generator = new TileGenerator(mock(TileEntityType.class));
        CompoundNBT savedData = new CompoundNBT();
        savedData.putInt("energy", 80_000);
        savedData.putInt("burnTime", 100);
        generator.read(savedData);

        generator.updateBurnTime();

        assertEquals(100, generator.getBurnTime());
    }

    @Test
    @DisplayName("restores its remaining burn time")
    public void restoresBurnTime() {
        TileGenerator restored = new TileGenerator(mock(TileEntityType.class));
        CompoundNBT savedData = new CompoundNBT();
        savedData.putInt("burnTime", 199);
        restored.read(savedData);

        assertEquals(199, restored.getBurnTime());
    }
}
