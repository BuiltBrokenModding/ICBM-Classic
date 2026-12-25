package icbm.classic.content.blocks;

import com.builtbroken.mc.testing.junit.TestManager;
import com.builtbroken.mc.testing.junit.testers.TestPlayer;
import icbm.classic.ReflectionHelpers;
import icbm.classic.content.reg.ContainerReg;
import icbm.classic.prefab.inventory.InventoryWithSlots;
import net.minecraft.inventory.container.Container;
import net.minecraft.inventory.container.ContainerType;
import net.minecraft.util.registry.Bootstrap;
import net.minecraftforge.fml.RegistryObject;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
        final T tile = mock(tileClass);
        final Field inventoryField = tileClass.getDeclaredField(inventoryFieldName);
        inventoryField.setAccessible(true);
        inventoryField.set(tile, new InventoryWithSlots(size));
        return tile;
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