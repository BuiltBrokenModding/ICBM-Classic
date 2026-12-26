package icbm.classic.content.blocks;

import com.builtbroken.mc.testing.junit.TestManager;
import com.builtbroken.mc.testing.junit.testers.TestPlayer;
import icbm.classic.ReflectionHelpers;
import icbm.classic.content.reg.ContainerReg;
import icbm.classic.prefab.inventory.InventorySlot;
import icbm.classic.prefab.inventory.InventoryWithSlots;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.container.Container;
import net.minecraft.inventory.container.ContainerType;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.registry.Bootstrap;
import net.minecraftforge.fml.RegistryObject;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

final class InventoryScreenTestHelper {
    private static TestManager testManager;
    private static boolean bootstrapped;

    private InventoryScreenTestHelper() {
    }

    static void setUp(String containerTypeField) throws Exception {
        if (!bootstrapped) {
            Bootstrap.register();
            bootstrapped = true;
        }
        testManager = new TestManager("inventory-screen-layout", message -> {
            throw new AssertionError(message);
        });
        mockContainerType(containerTypeField);
    }

    static TestPlayer getPlayer() {
        return testManager.getPlayer();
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

    static void assertPlayerInventory(Container container, int machineSlotCount, int x, int y) {
        assertEquals(machineSlotCount + 36, container.inventorySlots.size());
        assertSlot(container, machineSlotCount, x, y);
        assertSlot(container, machineSlotCount + 26, x + 8 * 18, y + 2 * 18);
        assertSlot(container, machineSlotCount + 27, x, y + 58);
        assertSlot(container, machineSlotCount + 35, x + 8 * 18, y + 58);
    }

    static void assertSlot(Container container, int index, int x, int y) {
        assertEquals(x, container.getSlot(index).xPos, "slot " + index + " x position");
        assertEquals(y, container.getSlot(index).yPos, "slot " + index + " y position");
    }

    static <T> T tileWithInventory(Class<T> tileClass, String inventoryFieldName, int size) throws ReflectiveOperationException {
        return tileWithInventory(tileClass, inventoryFieldName, new InventoryWithSlots(size));
    }

    static <T> T tileWithInventory(Class<T> tileClass, String inventoryFieldName, InventoryWithSlots inventory) throws ReflectiveOperationException {
        final T tile = mock(tileClass);
        final Field inventoryField = tileClass.getDeclaredField(inventoryFieldName);
        inventoryField.setAccessible(true);
        inventoryField.set(tile, inventory);
        return tile;
    }

    static InventoryWithSlots inventoryAcceptingDiamondAtSlot(int size, int validSlot) {
        final InventoryWithSlots inventory = new InventoryWithSlots(size);
        for (int slot = 0; slot < size; slot++) {
            final int slotIndex = slot;
            inventory.withSlot(new InventorySlot(slot, stack -> slotIndex == validSlot && stack.getItem() == Items.DIAMOND));
        }
        return inventory;
    }

    static void assertShiftClickRoundTrip(Container container, InventoryWithSlots machineInventory, PlayerEntity player,
                                         int machineSlotCount, int validSlot) {
        player.inventory.setInventorySlotContents(0, new ItemStack(Items.DIAMOND, 3));

        container.transferStackInSlot(player, machineSlotCount + 27);

        assertEquals(3, machineInventory.getStackInSlot(validSlot).getCount(), "shift-click inserts into a valid machine slot");
        assertTrue(player.inventory.getStackInSlot(0).isEmpty(), "shift-click removes the stack from the hotbar");

        container.transferStackInSlot(player, validSlot);

        assertTrue(machineInventory.getStackInSlot(validSlot).isEmpty(), "shift-click removes the stack from the machine");
        assertEquals(3, container.getSlot(machineSlotCount).getStack().getCount(), "shift-click returns the stack to the player inventory");
    }

    private static void mockContainerType(String fieldName) throws Exception {
        final Field field = ContainerReg.class.getDeclaredField(fieldName);
        ReflectionHelpers.removeFinal(field);
        field.setAccessible(true);
        final RegistryObject<ContainerType<?>> containerType = mock(RegistryObject.class);
        when(containerType.get()).thenReturn(null);
        field.set(null, containerType);
    }
}