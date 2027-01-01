package icbm.classic.content.blocks.generator.gui;

import com.builtbroken.mc.testing.junit.TestManager;
import icbm.classic.content.blocks.generator.TileGenerator;
import icbm.classic.prefab.inventory.InventorySlot;
import icbm.classic.prefab.inventory.InventoryWithSlots;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.util.registry.Bootstrap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;

final class GeneratorMenuTestHelper {
    static final int FUEL_SLOT_INDEX = 0;
    static final int BATTERY_SLOT_START_INDEX = FUEL_SLOT_INDEX + 1;
    static final int BATTERY_SLOT_COUNT = 5;
    static final int MACHINE_SLOT_END_INDEX_EXCLUSIVE = BATTERY_SLOT_START_INDEX + BATTERY_SLOT_COUNT;
    static final int PLAYER_INVENTORY_START_SLOT_INDEX = MACHINE_SLOT_END_INDEX_EXCLUSIVE;
    private static final int PLAYER_INVENTORY_MAIN_SLOT_COUNT = 27;
    private static final int PLAYER_HOTBAR_SLOT_COUNT = 9;
    private static final int PLAYER_INVENTORY_SLOT_COUNT = PLAYER_INVENTORY_MAIN_SLOT_COUNT + PLAYER_HOTBAR_SLOT_COUNT;
    static final int PLAYER_HOTBAR_START_SLOT_INDEX = PLAYER_INVENTORY_START_SLOT_INDEX + PLAYER_INVENTORY_MAIN_SLOT_COUNT;

    private static TestManager testManager;
    private static boolean bootstrapped;

    private GeneratorMenuTestHelper() {
    }

    static void setUp() {
        if (!bootstrapped) {
            Bootstrap.register();
            bootstrapped = true;
        }
        testManager = new TestManager("generator-menu", message -> {
            throw new AssertionError(message);
        });
    }

    static PlayerEntity getPlayer() {
        return testManager.getPlayer();
    }

    static ContainerGenerator createContainer(InventoryWithSlots inventory) {
        return new ContainerGenerator(null, 1, getPlayer(), mock(TileGenerator.class), inventory);
    }

    static void cleanUp() {
        if (testManager != null) {
            testManager.cleanupBetweenTests();
        }
    }

    static void tearDown() {
        if (testManager != null) {
            testManager.tearDownTest();
            testManager = null;
        }
    }

    static void assertSlot(ContainerGenerator container, int index, int x, int y) {
        assertEquals(x, container.getSlot(index).xPos, "slot " + index + " x position");
        assertEquals(y, container.getSlot(index).yPos, "slot " + index + " y position");
    }

    static void assertPlayerInventory(ContainerGenerator container, int x, int y) {
        assertEquals(PLAYER_INVENTORY_START_SLOT_INDEX + PLAYER_INVENTORY_SLOT_COUNT, container.inventorySlots.size());
        assertSlot(container, PLAYER_INVENTORY_START_SLOT_INDEX, x, y);
        assertSlot(container, PLAYER_INVENTORY_START_SLOT_INDEX + PLAYER_INVENTORY_MAIN_SLOT_COUNT - 1, x + 8 * 18, y + 2 * 18);
        assertSlot(container, PLAYER_HOTBAR_START_SLOT_INDEX, x, y + 58);
        assertSlot(container, PLAYER_HOTBAR_START_SLOT_INDEX + PLAYER_HOTBAR_SLOT_COUNT - 1, x + 8 * 18, y + 58);
    }

    static InventoryWithSlots generatorInventory() {
        final InventoryWithSlots inventory = new InventoryWithSlots(MACHINE_SLOT_END_INDEX_EXCLUSIVE)
            .withSlot(new InventorySlot(FUEL_SLOT_INDEX, stack -> stack.getItem() == Items.COAL));
        for (int slot = BATTERY_SLOT_START_INDEX; slot < MACHINE_SLOT_END_INDEX_EXCLUSIVE; slot++) {
            inventory.withSlot(new InventorySlot(slot, stack -> stack.getItem() == Items.DIAMOND));
        }
        return inventory;
    }
}
