package icbm.classic.content.items;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.registry.Bootstrap;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

public class ItemBatteryTest {

    @BeforeAll
    public static void initializeVanillaRegistries() {
        Bootstrap.register();
    }

    @Test
    public void limitsBatteryCraftingItemToOnePerStack() {
        ItemBattery battery = new ItemBattery(new Item.Properties());
        Assertions.assertEquals(1, battery.getItemStackLimit(new ItemStack(battery)));
    }
}