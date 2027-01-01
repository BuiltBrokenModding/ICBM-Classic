package icbm.classic.content.blocks;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.tileentity.TileEntityType;
import net.minecraft.util.registry.Bootstrap;
import net.minecraftforge.items.CapabilityItemHandler;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

@Tag("unit")
@DisplayName("Generator inventory")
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

        generator.updateBurnTime();

        assertEquals(199, generator.getBurnTime());
        assertEquals(1, generator.inventory.getStackInSlot(0).getCount());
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